import json
import os
import sys
import threading
import types
import unittest
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import play_preflight as preflight


class Handler(BaseHTTPRequestHandler):
    def log_message(self, *_args):
        return

    def _record(self):
        self.server.requests.append(
            (self.command, self.path, self.headers.get("Authorization"))
        )

    def _send(self, status, payload=None):
        body = json.dumps(payload or {}).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        if status != 204:
            self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        if status != 204:
            self.wfile.write(body)

    def _authorized(self):
        if self.headers.get("Authorization") != "Bearer test-token":
            self._send(401, {"error": "unauthorized"})
            return False
        return True

    def do_POST(self):
        self._record()
        if not self._authorized():
            return
        if self.path.endswith("/edits"):
            if self.server.post_statuses:
                self._send(self.server.post_statuses.pop(0), {"error": "post failed"})
                return
            self._send(200, {"id": "edit1"})
        else:
            self._send(404, {"error": "not found"})

    def do_GET(self):
        self._record()
        if not self._authorized():
            return
        if self.server.get_statuses:
            status = self.server.get_statuses.pop(0)
            if status == 200:
                self._send(200, self.server.tracks)
            else:
                self._send(status, {"error": "get failed"})
            return
        if self.path.endswith("/edits/edit1/tracks"):
            self._send(200, self.server.tracks)
        else:
            self._send(404, {"error": "not found"})

    def do_DELETE(self):
        self._record()
        if not self._authorized():
            return
        if self.path.endswith("/edits/edit1"):
            if self.server.delete_status:
                self._send(self.server.delete_status, {"error": "delete failed"})
                return
            self._send(204)
        else:
            self._send(404, {"error": "not found"})


class Server:
    def __init__(self):
        self.httpd = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        self.httpd.tracks = {"tracks": []}
        self.httpd.requests = []
        self.httpd.get_statuses = []
        self.httpd.post_statuses = []
        self.httpd.delete_status = None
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
        {"track": "internal", "releases": [{"versionCodes": ["1000500"]}]},
        {"track": "alpha", "releases": [{"versionCodes": ["1000000"]}]},
    ]
}


class PreflightTest(unittest.TestCase):
    def test_allowed_internal_track_with_lower_max(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            result = preflight.preflight(
                "com.littlebridge.nudgey",
                "internal",
                1_001_000,
                "test-token",
                base_url=server.url,
                retry_delay=0,
                timeout=2,
            )
            self.assertTrue(result["eligible"])
            self.assertEqual(result["max_version_code"], 1_000_500)
            methods = [method for method, _path, _auth in server.httpd.requests]
            self.assertEqual(methods, ["POST", "GET", "DELETE"])
            self.assertTrue(
                server.httpd.requests[1][1].endswith("/edits/edit1/tracks")
            )
            self.assertTrue(server.httpd.requests[2][1].endswith("/edits/edit1"))
            self.assertTrue(
                all(
                    auth == "Bearer test-token"
                    for _method, _path, auth in server.httpd.requests
                )
            )

    def test_missing_track_fails_and_deletes_edit(self):
        with Server() as server:
            server.httpd.tracks = {
                "tracks": [
                    {"track": "alpha", "releases": [{"versionCodes": ["1000500"]}]}
                ]
            }
            with self.assertRaisesRegex(preflight.PreflightError, "not present"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_001_000,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )
            methods = [method for method, _path, _auth in server.httpd.requests]
            self.assertEqual(methods, ["POST", "GET", "DELETE"])

    def test_conflicting_version_code_fails_and_deletes_edit(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            with self.assertRaisesRegex(preflight.PreflightError, "not greater"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_000_500,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )
            self.assertIn(
                "DELETE", [method for method, _path, _auth in server.httpd.requests]
            )

    def test_forbidden_tracks_fail_without_network(self):
        for track in (
            "production",
            "beta",
            "alpha",
            "custom-closed",
            "open",
            "open-testing",
        ):
            with self.subTest(track=track):
                with self.assertRaisesRegex(
                    preflight.PreflightError, "not the internal testing track"
                ):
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
                "Internal Testing!",
                1_001_000,
                "test-token",
                retry_delay=0,
            )

    def test_unauthorized_fails_without_leaking_token(self):
        with Server() as server:
            with self.assertRaisesRegex(preflight.PreflightError, "HTTP 401") as caught:
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_001_000,
                    "wrong-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )
            self.assertNotIn("wrong-token", str(caught.exception))

    def test_rate_limit_retries_boundedly(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            server.httpd.get_statuses = [429, 429, 200]
            result = preflight.preflight(
                "com.littlebridge.nudgey",
                "internal",
                1_001_000,
                "test-token",
                base_url=server.url,
                retry_delay=0,
                timeout=2,
            )
            self.assertTrue(result["eligible"])
            gets = [
                method for method, _path, _auth in server.httpd.requests
            ].count("GET")
            self.assertEqual(gets, 3)

    def test_retry_exhaustion_is_bounded(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            server.httpd.get_statuses = [429, 429, 429]
            with self.assertRaisesRegex(preflight.PreflightError, "HTTP 429"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_001_000,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )
            gets = [
                method for method, _path, _auth in server.httpd.requests
            ].count("GET")
            self.assertEqual(gets, 3)

    def test_non_retryable_status_is_not_retried(self):
        with Server() as server:
            server.httpd.tracks = TRACKS
            server.httpd.get_statuses = [404]
            with self.assertRaisesRegex(preflight.PreflightError, "HTTP 404"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_001_000,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )
            gets = [
                method for method, _path, _auth in server.httpd.requests
            ].count("GET")
            self.assertEqual(gets, 1)

    def test_edit_creation_is_not_retried(self):
        with Server() as server:
            server.httpd.post_statuses = [500]
            with self.assertRaisesRegex(preflight.PreflightError, "HTTP 500"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_001_000,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )
            posts = [
                method for method, _path, _auth in server.httpd.requests
            ].count("POST")
            self.assertEqual(posts, 1)

    def test_cleanup_failure_preserves_original_error(self):
        with Server() as server:
            server.httpd.tracks = {
                "tracks": [
                    {"track": "alpha", "releases": [{"versionCodes": ["1000500"]}]}
                ]
            }
            server.httpd.delete_status = 500
            with self.assertRaisesRegex(preflight.PreflightError, "not present"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_001_000,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )

    def test_invalid_version_codes_from_play_fail_closed(self):
        with Server() as server:
            server.httpd.tracks = {
                "tracks": [{"track": "internal", "releases": [{"versionCodes": ["abc"]}]}]
            }
            with self.assertRaisesRegex(preflight.PreflightError, "invalid version code"):
                preflight.preflight(
                    "com.littlebridge.nudgey",
                    "internal",
                    1_001_000,
                    "test-token",
                    base_url=server.url,
                    retry_delay=0,
                    timeout=2,
                )

    def test_non_loopback_http_is_rejected_before_network(self):
        with self.assertRaisesRegex(preflight.PreflightError, "base URL"):
            preflight.preflight(
                "com.littlebridge.nudgey",
                "internal",
                1_001_000,
                "test-token",
                base_url="http://example.com/androidpublisher/v3",
                retry_delay=0,
            )

    def test_invalid_package_fails(self):
        with self.assertRaises(preflight.PreflightError):
            preflight.preflight("", "internal", 1_001_000, "test-token")


class AccessTokenResolutionTest(unittest.TestCase):
    def setUp(self):
        self._saved = {
            key: os.environ.get(key)
            for key in ("GOOGLE_PLAY_ACCESS_TOKEN", "GOOGLE_APPLICATION_CREDENTIALS")
        }
        for key in self._saved:
            os.environ.pop(key, None)

    def tearDown(self):
        for key, value in self._saved.items():
            if value is None:
                os.environ.pop(key, None)
            else:
                os.environ[key] = value

    def test_explicit_access_token_is_used(self):
        os.environ["GOOGLE_PLAY_ACCESS_TOKEN"] = "test-token"
        self.assertEqual(preflight.resolve_access_token(), "test-token")

    def test_missing_credentials_raises(self):
        with self.assertRaises(preflight.PreflightError):
            preflight.resolve_access_token()

    def test_service_account_file_mints_local_token(self):
        captured = {}

        class FakeCredentials:
            @classmethod
            def from_service_account_file(cls, path, scopes=None):
                captured["path"] = path
                captured["scopes"] = scopes
                return cls()

            def refresh(self, request):
                captured["request"] = request
                self.token = "from-file-token"

        google = types.ModuleType("google")
        auth = types.ModuleType("google.auth")
        transport = types.ModuleType("google.auth.transport")
        requests = types.ModuleType("google.auth.transport.requests")
        oauth2 = types.ModuleType("google.oauth2")
        service_account = types.ModuleType("google.oauth2.service_account")
        request_sentinel = object()
        requests.Request = lambda: request_sentinel
        service_account.Credentials = FakeCredentials
        transport.requests = requests
        auth.transport = transport
        oauth2.service_account = service_account
        google.auth = auth
        google.oauth2 = oauth2

        os.environ["GOOGLE_APPLICATION_CREDENTIALS"] = "/tmp/sa.json"
        with patch.dict(
            sys.modules,
            {
                "google": google,
                "google.auth": auth,
                "google.auth.transport": transport,
                "google.auth.transport.requests": requests,
                "google.oauth2": oauth2,
                "google.oauth2.service_account": service_account,
            },
        ):
            self.assertEqual(preflight.resolve_access_token(), "from-file-token")

        self.assertEqual(captured["path"], "/tmp/sa.json")
        self.assertEqual(
            captured["scopes"], ["https://www.googleapis.com/auth/androidpublisher"]
        )
        self.assertIs(captured["request"], request_sentinel)


if __name__ == "__main__":
    unittest.main()
