#!/usr/bin/env python3
"""Read-only Google Play preflight for the Closed Testing publication job.

Creates a temporary Play edit, reads tracks/releases, verifies the configured
track exists, rejects duplicate/older version codes, and always deletes the edit.
It never commits an edit or uploads an artifact.
"""

from __future__ import annotations

import argparse
import json
import os
import re
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from typing import Any

DEFAULT_BASE_URL = "https://androidpublisher.googleapis.com/androidpublisher/v3"
FORBIDDEN_TRACKS = {"production", "beta", "internal", "open", "open-testing"}
TRACK_RE = re.compile(r"^[a-z][a-z0-9-]{0,62}$")
PACKAGE_RE = re.compile(r"^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$")
RETRYABLE_STATUS = {429, 500, 502, 503, 504}
ALLOWED_HOSTS = {"androidpublisher.googleapis.com"}
LOOPBACK_HOSTS = {"127.0.0.1", "::1", "localhost"}
PLAY_SCOPE = "https://www.googleapis.com/auth/androidpublisher"


class PreflightError(RuntimeError):
    """The configured Play destination or version cannot be published."""


class _NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):  # noqa: ANN001
        raise urllib.error.HTTPError(
            req.full_url, code, "Play API redirect refused", headers, fp
        )


_OPENER = urllib.request.build_opener(_NoRedirect())


def _validate_base_url(base_url: str) -> None:
    parsed = urllib.parse.urlparse(base_url)
    host = (parsed.hostname or "").lower()
    if parsed.scheme == "https" and host in ALLOWED_HOSTS:
        return
    if parsed.scheme == "http" and host in LOOPBACK_HOSTS:
        return
    raise PreflightError(
        "Play API base URL must be https://androidpublisher.googleapis.com "
        "or a loopback HTTP URL for tests"
    )


def validate_destination(package: str, track: str, version_code: int) -> None:
    if not isinstance(package, str) or not PACKAGE_RE.fullmatch(package):
        raise PreflightError(f"Invalid Google Play package name: {package!r}")
    if not isinstance(track, str) or not TRACK_RE.fullmatch(track):
        raise PreflightError(f"Invalid Closed Testing track identifier: {track!r}")
    if track in FORBIDDEN_TRACKS:
        raise PreflightError(
            f"Track {track!r} is not Closed Testing; refusing to publish to it"
        )
    if not isinstance(version_code, int) or version_code <= 0:
        raise PreflightError(f"Invalid version code: {version_code!r}")
    if version_code > 2_100_000_000:
        raise PreflightError(f"Version code {version_code} exceeds the Play limit")


def _request_once(
    method: str,
    url: str,
    token: str,
    *,
    data: dict[str, Any] | None = None,
    timeout: float = 30.0,
) -> dict[str, Any]:
    body = json.dumps(data).encode() if data is not None else None
    request = urllib.request.Request(
        url,
        data=body,
        method=method,
        headers={
            "Authorization": f"Bearer {token}",
            "Content-Type": "application/json",
            "Accept": "application/json",
        },
    )
    with _OPENER.open(request, timeout=timeout) as response:
        raw = response.read()
    return json.loads(raw) if raw else {}


def api_request(
    method: str,
    url: str,
    token: str,
    *,
    data: dict[str, Any] | None = None,
    timeout: float = 30.0,
    retry_delay: float = 2.0,
    max_attempts: int = 3,
) -> dict[str, Any]:
    if not token:
        raise PreflightError("Google Play access token is missing")
    for attempt in range(max_attempts):
        try:
            return _request_once(method, url, token, data=data, timeout=timeout)
        except urllib.error.HTTPError as error:
            detail = error.read().decode(errors="replace")[:300]
            if error.code in RETRYABLE_STATUS and attempt + 1 < max_attempts:
                time.sleep(retry_delay * (attempt + 1))
                continue
            raise PreflightError(f"HTTP {error.code}: {detail}") from error
        except urllib.error.URLError as error:
            if attempt + 1 < max_attempts:
                time.sleep(retry_delay * (attempt + 1))
                continue
            raise PreflightError(f"Play API network failure: {error.reason}") from error
    raise PreflightError("Play API retry budget exhausted")


def preflight(
    package: str,
    track: str,
    version_code: int,
    token: str,
    *,
    base_url: str = DEFAULT_BASE_URL,
    timeout: float = 30.0,
    retry_delay: float = 2.0,
) -> dict[str, Any]:
    validate_destination(package, track, version_code)
    _validate_base_url(base_url)
    if not token:
        raise PreflightError("Google Play access token is missing")

    encoded_package = urllib.parse.quote(package, safe="")
    edits_url = f"{base_url.rstrip('/')}/applications/{encoded_package}/edits"
    edit_id: str | None = None
    try:
        edit = api_request(
            "POST",
            edits_url,
            token,
            data={},
            timeout=timeout,
            retry_delay=retry_delay,
            max_attempts=1,
        )
        edit_id = edit.get("id")
        if not edit_id:
            raise PreflightError("Play API did not return an edit id")

        tracks_response = api_request(
            "GET",
            f"{edits_url}/{urllib.parse.quote(edit_id, safe='')}/tracks",
            token,
            timeout=timeout,
            retry_delay=retry_delay,
        )
        tracks = tracks_response.get("tracks") or []
        target = next((item for item in tracks if item.get("track") == track), None)
        if target is None:
            available = sorted(item.get("track", "") for item in tracks)
            raise PreflightError(
                f"Track {track!r} is not present in Play; available tracks: {available}"
            )

        try:
            version_codes = [
                int(code)
                for item in tracks
                for release in item.get("releases") or []
                for code in release.get("versionCodes") or []
            ]
        except (TypeError, ValueError) as error:
            raise PreflightError("Play API returned an invalid version code") from error
        max_version_code = max(version_codes, default=0)
        if version_code <= max_version_code:
            raise PreflightError(
                f"Version code {version_code} is not greater than the Play maximum "
                f"{max_version_code}; refusing to upload"
            )

        return {
            "eligible": True,
            "package": package,
            "track": track,
            "max_version_code": max_version_code,
            "requested_version_code": version_code,
        }
    finally:
        if edit_id:
            try:
                api_request(
                    "DELETE",
                    f"{edits_url}/{urllib.parse.quote(edit_id, safe='')}",
                    token,
                    timeout=timeout,
                    retry_delay=retry_delay,
                )
            except Exception as error:  # noqa: BLE001
                # Preserve the original failure; a stale read-only edit expires.
                print(
                    f"warning: could not delete Play edit {edit_id}: {error}",
                    file=sys.stderr,
                )


def resolve_access_token() -> str:
    """Read a Play token from the environment or mint one from a local key.

    The local-key path signs a JWT and exchanges it at Google's OAuth token
    endpoint. It does not call the IAM Credentials API, so it needs no
    ``iam.serviceAccounts.getAccessToken`` permission.
    """
    explicit = os.environ.get("GOOGLE_PLAY_ACCESS_TOKEN", "")
    if explicit:
        return explicit
    credentials_path = os.environ.get("GOOGLE_APPLICATION_CREDENTIALS", "")
    if not credentials_path:
        raise PreflightError(
            "Google Play access token is missing; set GOOGLE_PLAY_ACCESS_TOKEN "
            "or GOOGLE_APPLICATION_CREDENTIALS"
        )
    try:
        from google.auth.transport.requests import Request
        from google.oauth2.service_account import Credentials
    except ImportError as error:
        raise PreflightError(
            "google-auth is required when using GOOGLE_APPLICATION_CREDENTIALS"
        ) from error
    try:
        credentials = Credentials.from_service_account_file(
            credentials_path, scopes=[PLAY_SCOPE]
        )
        credentials.refresh(Request())
    except Exception as error:
        raise PreflightError(
            f"Failed to mint a Google Play access token from the service account: {error}"
        ) from error
    if not credentials.token:
        raise PreflightError("Google Play access token is empty after refresh")
    return credentials.token


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--package", required=True)
    parser.add_argument("--track", required=True)
    parser.add_argument("--version-code", required=True, type=int)
    parser.add_argument("--base-url", default=DEFAULT_BASE_URL)
    parser.add_argument("--timeout", type=float, default=30.0)
    parser.add_argument("--retry-delay", type=float, default=2.0)
    args = parser.parse_args(argv)
    try:
        token = resolve_access_token()
        result = preflight(
            args.package,
            args.track,
            args.version_code,
            token,
            base_url=args.base_url,
            timeout=args.timeout,
            retry_delay=args.retry_delay,
        )
    except PreflightError as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    print(json.dumps(result, sort_keys=True, separators=(",", ":")))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
