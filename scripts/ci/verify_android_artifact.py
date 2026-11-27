#!/usr/bin/env python3
"""Verify an Android APK or AAB before distribution.

The artifact type is detected from its contents. Signed and unsigned paths use
different tools: APKs use apksigner/aapt2; AABs use bundletool/jarsigner/keytool.
No filename is trusted for signing or artifact-type decisions.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import subprocess
import sys
import zipfile
from pathlib import Path
from typing import Any
from xml.etree import ElementTree

_ANDROID_NS = "{http://schemas.android.com/apk/res/android}"


class VerificationError(RuntimeError):
    """The artifact failed a mandatory distribution check."""


def normalize_fingerprint(value: str) -> str:
    normalized = re.sub(r"[^0-9a-fA-F]", "", value).upper()
    if len(normalized) != 64 or not re.fullmatch(r"[0-9A-F]{64}", normalized):
        raise VerificationError(f"Invalid SHA-256 certificate fingerprint: {value!r}")
    return normalized


def parse_apksigner_cert(output: str) -> str | None:
    match = re.search(r"certificate SHA-256 digest:\s*([0-9a-fA-F:]+)", output)
    return normalize_fingerprint(match.group(1)) if match else None


def parse_badging(output: str) -> tuple[str, int, str, bool]:
    match = re.search(
        r"package: name='([^']+)' versionCode='([^']+)' versionName='([^']*)'",
        output,
    )
    if not match:
        raise VerificationError("Could not parse aapt2 badging output")
    package, version_code, version_name = match.groups()
    try:
        code = int(version_code)
    except ValueError as error:
        raise VerificationError(f"Invalid versionCode in APK: {version_code}") from error
    debuggable = re.search(r"^application-debuggable$", output, re.MULTILINE) is not None
    return package, code, version_name, debuggable


def parse_keytool_cert(output: str) -> str:
    match = re.search(r"SHA256:\s*([0-9A-Fa-f:]+)", output)
    if not match:
        raise VerificationError("Could not parse keytool certificate fingerprint")
    return normalize_fingerprint(match.group(1))


def parse_bundletool_manifest(output: str) -> tuple[str, int, str, bool]:
    try:
        root = ElementTree.fromstring(output)
    except ElementTree.ParseError as error:
        raise VerificationError("Could not parse bundletool manifest XML") from error
    package = root.get("package")
    version_code = root.get(_ANDROID_NS + "versionCode")
    version_name = root.get(_ANDROID_NS + "versionName")
    if not package or not version_code or not version_name:
        raise VerificationError("Bundle manifest is missing package/version attributes")
    try:
        code = int(version_code)
    except ValueError as error:
        raise VerificationError(f"Invalid versionCode in AAB: {version_code}") from error
    application = root.find("application")
    debuggable = (
        application is not None
        and (application.get(_ANDROID_NS + "debuggable") or "false").lower() == "true"
    )
    return package, code, version_name, debuggable


def detect_type(path: Path) -> str:
    try:
        with zipfile.ZipFile(path) as archive:
            names = set(archive.namelist())
    except (OSError, zipfile.BadZipFile) as error:
        raise VerificationError(f"Artifact is not a readable ZIP archive: {error}") from error
    if "BundleConfig.pb" in names or "base/manifest/AndroidManifest.xml" in names:
        return "aab"
    if "AndroidManifest.xml" in names and any(name.endswith(".dex") for name in names):
        return "apk"
    raise VerificationError("Artifact is neither a valid APK nor an AAB")


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def _run(command: list[str]) -> subprocess.CompletedProcess[str]:
    try:
        return subprocess.run(command, capture_output=True, text=True, check=False)
    except FileNotFoundError as error:
        raise VerificationError(f"Required tool is not available: {command[0]}") from error


def _check_identity(
    package: str,
    version_code: int,
    version_name: str,
    debuggable: bool,
    *,
    expected_package: str,
    expected_version_name: str,
    expected_version_code: int,
    expected_debuggable: bool,
) -> None:
    if package != expected_package:
        raise VerificationError(f"Package mismatch: expected {expected_package}, got {package}")
    if version_name != expected_version_name:
        raise VerificationError(
            f"versionName mismatch: expected {expected_version_name}, got {version_name}"
        )
    if version_code != expected_version_code:
        raise VerificationError(
            f"versionCode mismatch: expected {expected_version_code}, got {version_code}"
        )
    if debuggable != expected_debuggable:
        raise VerificationError(
            f"Debuggable mismatch: expected {expected_debuggable}, got {debuggable}"
        )


def verify_apk(
    path: Path,
    *,
    signing: str,
    package: str,
    version_name: str,
    version_code: int,
    debuggable: bool,
    expected_cert_sha256: str | None,
    apksigner: str | Path,
    aapt2: str | Path,
) -> dict[str, Any]:
    badging = _run([str(aapt2), "dump", "badging", str(path)])
    if badging.returncode != 0:
        raise VerificationError(f"aapt2 rejected the APK: {badging.stderr.strip()}")
    actual_package, actual_code, actual_name, actual_debuggable = parse_badging(
        badging.stdout
    )
    _check_identity(
        actual_package,
        actual_code,
        actual_name,
        actual_debuggable,
        expected_package=package,
        expected_version_name=version_name,
        expected_version_code=version_code,
        expected_debuggable=debuggable,
    )

    apksigner_result = _run([str(apksigner), "verify", "--print-certs", str(path)])
    combined = f"{apksigner_result.stdout}\n{apksigner_result.stderr}"
    cert = parse_apksigner_cert(combined)
    if signing == "signed":
        if apksigner_result.returncode != 0:
            raise VerificationError(f"APK signature verification failed: {combined.strip()}")
        if cert is None:
            raise VerificationError("Signed APK has no signing certificate")
        if not expected_cert_sha256:
            raise VerificationError("Expected signing certificate fingerprint is required")
        if cert != normalize_fingerprint(expected_cert_sha256):
            raise VerificationError(
                f"Signing certificate mismatch: expected {expected_cert_sha256}, got {cert}"
            )
    elif signing == "unsigned":
        if apksigner_result.returncode == 0:
            raise VerificationError("Unsigned APK unexpectedly contains a signature")
        if "Missing META-INF" not in combined and "DOES NOT VERIFY" not in combined:
            raise VerificationError(
                f"APK is not structurally unsigned: {combined.strip()}"
            )
        with zipfile.ZipFile(path) as archive:
            signature_files = [
                name
                for name in archive.namelist()
                if re.fullmatch(r"META-INF/.*\.(RSA|DSA|EC|SF)", name, re.IGNORECASE)
            ]
        if signature_files:
            raise VerificationError(
                "Unsigned APK contains JAR signature files: " + ", ".join(signature_files)
            )
        cert = None
    else:
        raise VerificationError(f"Unsupported signing mode: {signing}")

    return {
        "verified": True,
        "artifact_type": "apk",
        "package": actual_package,
        "version_name": actual_name,
        "version_code": actual_code,
        "debuggable": actual_debuggable,
        "signing": signing,
        "cert_sha256": cert,
        "sha256": sha256_file(path),
        "size": path.stat().st_size,
    }


def verify_aab(
    path: Path,
    *,
    package: str,
    version_name: str,
    version_code: int,
    debuggable: bool,
    expected_cert_sha256: str | None,
    bundletool: str | Path,
    jarsigner: str | Path,
    keytool: str | Path,
) -> dict[str, Any]:
    validate = _run([str(bundletool), "validate", f"--bundle={path}"])
    # bundletool prints informational output to stdout/stderr; only the exit code is authoritative.
    if validate.returncode != 0:
        raise VerificationError(f"bundletool rejected the AAB: {validate.stderr.strip()}")

    dump = _run([str(bundletool), "dump", "manifest", f"--bundle={path}"])
    if dump.returncode != 0:
        raise VerificationError(f"Could not dump AAB manifest: {dump.stderr.strip()}")
    actual_package, actual_code, actual_name, actual_debuggable = parse_bundletool_manifest(
        dump.stdout
    )
    _check_identity(
        actual_package,
        actual_code,
        actual_name,
        actual_debuggable,
        expected_package=package,
        expected_version_name=version_name,
        expected_version_code=version_code,
        expected_debuggable=debuggable,
    )

    signature = _run([str(jarsigner), "-verify", str(path)])
    if signature.returncode != 0 or "jar verified" not in signature.stdout.lower():
        raise VerificationError(
            "AAB JAR signature verification failed: "
            + (signature.stdout + signature.stderr).strip()
        )

    cert_output = _run([str(keytool), "-printcert", "-jarfile", str(path)])
    if cert_output.returncode != 0:
        raise VerificationError(f"Could not read AAB certificate: {cert_output.stderr.strip()}")
    cert = parse_keytool_cert(cert_output.stdout)
    if not expected_cert_sha256:
        raise VerificationError("Expected signing certificate fingerprint is required")
    if cert != normalize_fingerprint(expected_cert_sha256):
        raise VerificationError(
            f"Signing certificate mismatch: expected {expected_cert_sha256}, got {cert}"
        )

    return {
        "verified": True,
        "artifact_type": "aab",
        "package": actual_package,
        "version_name": actual_name,
        "version_code": actual_code,
        "debuggable": actual_debuggable,
        "signing": "signed",
        "cert_sha256": cert,
        "sha256": sha256_file(path),
        "size": path.stat().st_size,
    }


def verify(
    path: Path,
    *,
    artifact_type: str,
    signing: str,
    package: str,
    version_name: str,
    version_code: int,
    debuggable: bool,
    expected_cert_sha256: str | None,
    apksigner: str | Path = "apksigner",
    aapt2: str | Path = "aapt2",
    bundletool: str | Path = "bundletool",
    jarsigner: str | Path = "jarsigner",
    keytool: str | Path = "keytool",
) -> dict[str, Any]:
    actual_type = detect_type(path)
    if actual_type != artifact_type:
        raise VerificationError(
            f"Artifact type mismatch: expected {artifact_type}, detected {actual_type}"
        )
    if artifact_type == "apk":
        return verify_apk(
            path,
            signing=signing,
            package=package,
            version_name=version_name,
            version_code=version_code,
            debuggable=debuggable,
            expected_cert_sha256=expected_cert_sha256,
            apksigner=apksigner,
            aapt2=aapt2,
        )
    if signing != "signed":
        raise VerificationError("Only signed AABs are supported")
    return verify_aab(
        path,
        package=package,
        version_name=version_name,
        version_code=version_code,
        debuggable=debuggable,
        expected_cert_sha256=expected_cert_sha256,
        bundletool=bundletool,
        jarsigner=jarsigner,
        keytool=keytool,
    )


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--artifact", required=True, type=Path)
    parser.add_argument("--type", required=True, choices=("apk", "aab"))
    parser.add_argument("--signing", required=True, choices=("signed", "unsigned"))
    parser.add_argument("--package", required=True)
    parser.add_argument("--version-name", required=True)
    parser.add_argument("--version-code", required=True, type=int)
    parser.add_argument("--debuggable", required=True, choices=("true", "false"))
    parser.add_argument("--expected-cert-sha256", default=None)
    parser.add_argument("--apksigner", default="apksigner")
    parser.add_argument("--aapt2", default="aapt2")
    parser.add_argument("--bundletool", default="bundletool")
    parser.add_argument("--jarsigner", default="jarsigner")
    parser.add_argument("--keytool", default="keytool")
    parser.add_argument("--output-json", type=Path, default=None)
    args = parser.parse_args(argv)

    try:
        result = verify(
            args.artifact,
            artifact_type=args.type,
            signing=args.signing,
            package=args.package,
            version_name=args.version_name,
            version_code=args.version_code,
            debuggable=args.debuggable == "true",
            expected_cert_sha256=args.expected_cert_sha256,
            apksigner=args.apksigner,
            aapt2=args.aapt2,
            bundletool=args.bundletool,
            jarsigner=args.jarsigner,
            keytool=args.keytool,
        )
    except VerificationError as error:
        print(f"error: {error}", file=sys.stderr)
        return 1

    payload = json.dumps(result, sort_keys=True, separators=(",", ":"))
    print(payload)
    if args.output_json:
        args.output_json.parent.mkdir(parents=True, exist_ok=True)
        args.output_json.write_text(payload + "\n")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
