import json
import sys
import threading
import unittest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from unittest import mock

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import play_preflight as preflight


class Handler(BaseHTTPRequestHandler):
    def log_message(self, *_args):
        return

    def _send(self, status, payload=None):
        body = json.dumps(payload or {}).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_POST(self):
        if self.headers.get("Authorization") != "Bearer test-token":
            self._send(401, {"error": "unauthorized"})
            return
        if self.path.endswith("/edits"):
            self._send(200, {"id": "edit1"})
        else:
            self._send(404, {"error": "not found"})

    def do_GET(self):
        if self.headers.get("Authorization") != "Bearer test-token":
            self._send(401, {"error": "unauthorized"})
            return
        if self.server.fail_get_once:
            self.server.fail_get_once = False
            self._send(429, {"error": "rate limited"})
            return
        if self.path.endswith("/edits/edit1/tracks"):
            self._send(200, self.server.tracks)
        else:
            self._send(404, {"error": "not found"})

    def do_DELETE(self):
        if self.path.endswith("/edits/edit1"):
            self._send(204)
        else:
            self._send(404, {"error": "not found"})


class Server:
    def __init__(self):
        self.httpd = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        self.httpd.tracks = {"tracks": []}
        self.httpd.fail_get_once = False
        self.thread = threading.Thread(target=self.httpd.serve_forever, daemon=True)

    @property
    def url(self):
        return f"http://127.0.0.1:{self.httpd.server_port}/androidpublisher/v3"

    def __enter__(self):
        self.thread.start()
        return self

    def __exit__(self, *_exc):
        self.httpd.shutdown()
        self.httpd.server_close()


TRACKS = {
    "tracks": [
        {"track": "alpha", "releases": [{"versionCodes": ["1000500"]}]},
        {"track": "custom-closed", "releases": [{"versionCodes": ["1000000"]}]},
    ]
}


class PreflightTest(unittest.TestCase):
    def test_allowed_closed_track_with_lower_max(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            result = preflight.preflight(
                "com.littlebridge.nudgey",
                "custom-closed",
                1_001_000,
                "test-token",
                base_url=server.url,
                retry_delay=0,
            )
            self.assertTrue(result["eligible"])
            self.assertEqual(result["max_version_code"], 1_000_500)

    def test_missing_track_fails(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            with self.assertRaisesRegex(preflight.PreflightError, "not present"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "missing",
                    1_001_000,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                )

    def test_conflicting_version_code_fails(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            with self.assertRaisesRegex(preflight.PreflightError, "not greater"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "alpha",
                    1_000_500,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                )

    def test_forbidden_tracks_fail_without_network(self):
        for track in ("production", "beta", "internal", "open", "open-testing"):
            with self.subTest(track=track):
                with self.assertRaises(preflight.PreflightError):
                    preflight.preflight(
                        "com.littlebridge.nudgey",
                        track,
                        1_001_000,
                        "test-token",
                        base_url="http://127.0.0.1:1/never",
                        retry_delay=0,
                    )

    def test_invalid_track_name_fails(self):
        with self.assertRaises(preflight.PreflightError):
            preflight.preflight(
                "com.littlebridge.nudgey",
                "Closed Testing!",
                1_001_000,
                "test-token",
                retry_delay=0,
            )

    def test_unauthorized_fails_without_leaking_token(self):
        with Server() as server:
            with self.assertRaisesRegex(preflight.PreflightError, "HTTP 401") as caught:
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "alpha",
                    1_001_000,
                    "wrong-token",
                    base_url=server.url,
                    retry_delay=0,
                )
            self.assertNotIn("wrong-token", str(caught.exception))

    def test_rate_limit_retries_boundedly(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            server.httpd.fail_get_once = True
            result = preflight.preflight(
                "com.littlebridge.nudgey",
                "alpha",
                1_001_000,
                "test-token",
                base_url=server.url,
                retry_delay=0,
            )
            self.assertTrue(result["eligible"])

    def test_invalid_package_fails(self):
        with self.assertRaises(preflight.PreflightError):
            preflight.preflight("", "alpha", 1_001_000, "test-token")


if __name__ == "__main__":
    unittest.main()
