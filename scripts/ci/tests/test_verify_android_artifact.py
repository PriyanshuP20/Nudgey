import hashlib
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import verify_android_artifact as verify


SIGNED_CERT = "88A1DF932D1AC6D9C0A33DDB0F56D00BAD3D41F3967028E1006457D89853FF28"
BADGING = """package: name='com.littlebridge.nudgey' versionCode='1001000' versionName='1.1.0' platformBuildVersionName='17'
sdkVersion:'29'
application-debuggable
"""
BADGING_RELEASE = """package: name='com.littlebridge.nudgey' versionCode='1001000' versionName='1.1.0' platformBuildVersionName='17'
sdkVersion:'29'
"""
APKSIGNER = "V2 Signer: certificate SHA-256 digest: 88a1df932d1ac6d9c0a33ddb0f56d00bad3d41f3967028e1006457d89853ff28\n"
KEYTOOL = "Owner: CN=Nudgey CI Test\nSHA256: CF:F7:0C:86:7C:9A:DE:03:BA:BC:E0:BB:51:E3:1B:C4:40:C2:E5:BC:37:F0:16:FE:DC:B4:BD:BF:75:96:A9:A1\n"
MANIFEST = """<manifest xmlns:android="http://schemas.android.com/apk/res/android" android:versionCode="1001000" android:versionName="1.1.0" package="com.littlebridge.nudgey">
  <application android:debuggable="false"/>
</manifest>
"""


def make_zip(path: Path, names: list[str]) -> None:
    with zipfile.ZipFile(path, "w") as archive:
        for name in names:
            archive.writestr(name, b"x")


def make_tool(directory: Path, name: str, body: str) -> Path:
    path = directory / name
    path.write_text("#!/usr/bin/env bash\nset -euo pipefail\n" + body)
    path.chmod(0o755)
    return path


class ParserTest(unittest.TestCase):
    def test_normalize_fingerprint(self):
        self.assertEqual(
            verify.normalize_fingerprint("88:a1:df:93:2d:1a:c6:d9:c0:a3:3d:db:0f:56:d0:0b:ad:3d:41:f3:96:70:28:e1:00:64:57:d8:98:53:ff:28"),
            SIGNED_CERT,
        )

    def test_normalize_fingerprint_rejects_invalid_values(self):
        for value in ("", "00" * 31, "00" * 33, "zz" * 32, "not-a-fingerprint"):
            with self.subTest(value=value):
                with self.assertRaises(verify.VerificationError):
                    verify.normalize_fingerprint(value)

    def test_parse_apksigner_cert(self):
        self.assertEqual(verify.parse_apksigner_cert(APKSIGNER), SIGNED_CERT)
        self.assertIsNone(verify.parse_apksigner_cert("DOES NOT VERIFY"))

    def test_sha256_file_matches_hashlib(self):
        with tempfile.TemporaryDirectory() as temp:
            artifact = Path(temp) / "artifact.bin"
            artifact.write_bytes(b"apk")
            self.assertEqual(
                verify.sha256_file(artifact),
                hashlib.sha256(b"apk").hexdigest(),
            )

    def test_parse_badging(self):
        package, code, name, debuggable = verify.parse_badging(BADGING)
        self.assertEqual((package, code, name, debuggable), ("com.littlebridge.nudgey", 1001000, "1.1.0", True))
        package, code, name, debuggable = verify.parse_badging(BADGING_RELEASE)
        self.assertFalse(debuggable)

    def test_parse_keytool_cert(self):
        self.assertEqual(
            verify.parse_keytool_cert(KEYTOOL),
            "CFF70C867C9ADE03BABCE0BB51E31BC440C2E5BC37F016FEDCB4BDBF7596A9A1",
        )

    def test_parse_bundletool_manifest(self):
        package, code, name, debuggable = verify.parse_bundletool_manifest(MANIFEST)
        self.assertEqual((package, code, name, debuggable), ("com.littlebridge.nudgey", 1001000, "1.1.0", False))

    def test_detect_type_from_content(self):
        with tempfile.TemporaryDirectory() as temp:
            apk = Path(temp) / "thing.apk"
            make_zip(apk, ["AndroidManifest.xml", "classes.dex"])
            self.assertEqual(verify.detect_type(apk), "apk")
            aab = Path(temp) / "thing.aab"
            make_zip(aab, ["BundleConfig.pb", "base/manifest/AndroidManifest.xml"])
            self.assertEqual(verify.detect_type(aab), "aab")
            junk = Path(temp) / "junk.apk"
            make_zip(junk, ["readme.txt"])
            with self.assertRaises(verify.VerificationError):
                verify.detect_type(junk)


class IdentityTest(unittest.TestCase):
    def _check(self, **overrides):
        values = {
            "package": "com.littlebridge.nudgey",
            "version_code": 1001000,
            "version_name": "1.1.0",
            "debuggable": False,
            "expected_package": "com.littlebridge.nudgey",
            "expected_version_name": "1.1.0",
            "expected_version_code": 1001000,
            "expected_debuggable": False,
        }
        values.update(overrides)
        verify._check_identity(**values)

    def test_matching_identity(self):
        self._check()

    def test_package_mismatch(self):
        with self.assertRaisesRegex(verify.VerificationError, "Package mismatch"):
            self._check(package="com.example.other")

    def test_version_name_mismatch(self):
        with self.assertRaisesRegex(verify.VerificationError, "versionName mismatch"):
            self._check(version_name="1.2.0")

    def test_version_code_mismatch(self):
        with self.assertRaisesRegex(verify.VerificationError, "versionCode mismatch"):
            self._check(version_code=1001001)

    def test_debuggable_mismatch(self):
        with self.assertRaisesRegex(verify.VerificationError, "Debuggable mismatch"):
            self._check(debuggable=True)


class ApkVerificationTest(unittest.TestCase):
    def test_signed_debug_apk(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            apk = root / "app-debug.apk"
            make_zip(apk, ["AndroidManifest.xml", "classes.dex"])
            aapt2 = make_tool(root, "aapt2", "cat <<'EOF'\n" + BADGING + "EOF\n")
            apksigner = make_tool(root, "apksigner", "cat <<'EOF'\n" + APKSIGNER + "EOF\n")
            result = verify.verify_apk(
                apk,
                signing="signed",
                package="com.littlebridge.nudgey",
                version_name="1.1.0",
                version_code=1001000,
                debuggable=True,
                expected_cert_sha256=SIGNED_CERT,
                apksigner=apksigner,
                aapt2=aapt2,
            )
            self.assertTrue(result["verified"])
            self.assertEqual(result["cert_sha256"], SIGNED_CERT)

    def test_unsigned_debug_apk(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            apk = root / "app-debug-unsigned.apk"
            make_zip(apk, ["AndroidManifest.xml", "classes.dex"])
            aapt2 = make_tool(root, "aapt2", "cat <<'EOF'\n" + BADGING + "EOF\n")
            apksigner = make_tool(
                root,
                "apksigner",
                "echo 'DOES NOT VERIFY'; echo 'ERROR: Missing META-INF/MANIFEST.MF'; exit 1\n",
            )
            result = verify.verify_apk(
                apk,
                signing="unsigned",
                package="com.littlebridge.nudgey",
                version_name="1.1.0",
                version_code=1001000,
                debuggable=True,
                expected_cert_sha256=None,
                apksigner=apksigner,
                aapt2=aapt2,
            )
            self.assertTrue(result["verified"])
            self.assertIsNone(result["cert_sha256"])

    def test_signed_apk_certificate_mismatch_fails(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            apk = root / "app-debug.apk"
            make_zip(apk, ["AndroidManifest.xml", "classes.dex"])
            aapt2 = make_tool(root, "aapt2", "cat <<'EOF'\n" + BADGING + "EOF\n")
            apksigner = make_tool(root, "apksigner", "cat <<'EOF'\n" + APKSIGNER + "EOF\n")
            with self.assertRaisesRegex(
                verify.VerificationError, "Signing certificate mismatch"
            ):
                verify.verify_apk(
                    apk,
                    signing="signed",
                    package="com.littlebridge.nudgey",
                    version_name="1.1.0",
                    version_code=1001000,
                    debuggable=True,
                    expected_cert_sha256="00" * 32,
                    apksigner=apksigner,
                    aapt2=aapt2,
                )

    def test_signed_apk_requires_expected_certificate(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            apk = root / "app-debug.apk"
            make_zip(apk, ["AndroidManifest.xml", "classes.dex"])
            aapt2 = make_tool(root, "aapt2", "cat <<'EOF'\n" + BADGING + "EOF\n")
            apksigner = make_tool(root, "apksigner", "cat <<'EOF'\n" + APKSIGNER + "EOF\n")
            with self.assertRaisesRegex(
                verify.VerificationError, "certificate fingerprint is required"
            ):
                verify.verify_apk(
                    apk,
                    signing="signed",
                    package="com.littlebridge.nudgey",
                    version_name="1.1.0",
                    version_code=1001000,
                    debuggable=True,
                    expected_cert_sha256=None,
                    apksigner=apksigner,
                    aapt2=aapt2,
                )

    def test_unsigned_apk_with_signature_fails(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            apk = root / "app-debug.apk"
            make_zip(apk, ["AndroidManifest.xml", "classes.dex", "META-INF/CERT.RSA"])
            aapt2 = make_tool(root, "aapt2", "cat <<'EOF'\n" + BADGING + "EOF\n")
            apksigner = make_tool(
                root,
                "apksigner",
                "echo 'DOES NOT VERIFY'; echo 'ERROR: Missing META-INF'; exit 1\n",
            )
            with self.assertRaisesRegex(
                verify.VerificationError, "JAR signature files"
            ):
                verify.verify_apk(
                    apk,
                    signing="unsigned",
                    package="com.littlebridge.nudgey",
                    version_name="1.1.0",
                    version_code=1001000,
                    debuggable=True,
                    expected_cert_sha256=None,
                    apksigner=apksigner,
                    aapt2=aapt2,
                )

    def test_unsigned_apk_with_unrelated_signing_error_fails(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            apk = root / "app-debug.apk"
            make_zip(apk, ["AndroidManifest.xml", "classes.dex"])
            aapt2 = make_tool(root, "aapt2", "cat <<'EOF'\n" + BADGING + "EOF\n")
            apksigner = make_tool(root, "apksigner", "echo 'ERROR: corrupt signature'; exit 1\n")
            with self.assertRaisesRegex(
                verify.VerificationError, "not structurally unsigned"
            ):
                verify.verify_apk(
                    apk,
                    signing="unsigned",
                    package="com.littlebridge.nudgey",
                    version_name="1.1.0",
                    version_code=1001000,
                    debuggable=True,
                    expected_cert_sha256=None,
                    apksigner=apksigner,
                    aapt2=aapt2,
                )


class VerifyDispatchTest(unittest.TestCase):
    def test_content_type_wins_over_expected_type(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            aab = root / "thing.apk"
            make_zip(aab, ["BundleConfig.pb", "base/manifest/AndroidManifest.xml"])
            with self.assertRaisesRegex(
                verify.VerificationError, "Artifact type mismatch"
            ):
                verify.verify(
                    aab,
                    artifact_type="apk",
                    signing="signed",
                    package="com.littlebridge.nudgey",
                    version_name="1.1.0",
                    version_code=1001000,
                    debuggable=False,
                    expected_cert_sha256=SIGNED_CERT,
                )

    def test_unsigned_aab_is_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            aab = root / "thing.aab"
            make_zip(aab, ["BundleConfig.pb", "base/manifest/AndroidManifest.xml"])
            with self.assertRaisesRegex(
                verify.VerificationError, "Only signed AABs are supported"
            ):
                verify.verify(
                    aab,
                    artifact_type="aab",
                    signing="unsigned",
                    package="com.littlebridge.nudgey",
                    version_name="1.1.0",
                    version_code=1001000,
                    debuggable=False,
                    expected_cert_sha256=None,
                )


class AabVerificationTest(unittest.TestCase):
    def _fixtures(self, root: Path):
        aab = root / "app-release.aab"
        make_zip(aab, ["BundleConfig.pb", "base/manifest/AndroidManifest.xml"])
        bundletool = make_tool(
            root,
            "bundletool",
            "if [ \"$1\" = validate ]; then exit 0; fi\n"
            "if [ \"$1\" = dump ]; then cat <<'EOF'\n" + MANIFEST + "EOF\n exit 0; fi\n"
            "exit 1\n",
        )
        jarsigner = make_tool(root, "jarsigner", "echo 'jar verified.'\n")
        keytool = make_tool(root, "keytool", "cat <<'EOF'\n" + KEYTOOL + "EOF\n")
        return aab, bundletool, jarsigner, keytool

    def test_signed_aab(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            aab, bundletool, jarsigner, keytool = self._fixtures(root)
            result = verify.verify_aab(
                aab,
                package="com.littlebridge.nudgey",
                version_name="1.1.0",
                version_code=1001000,
                debuggable=False,
                expected_cert_sha256="CFF70C867C9ADE03BABCE0BB51E31BC440C2E5BC37F016FEDCB4BDBF7596A9A1",
                bundletool=bundletool,
                jarsigner=jarsigner,
                keytool=keytool,
            )
            self.assertTrue(result["verified"])
            self.assertEqual(result["artifact_type"], "aab")
            self.assertEqual(result["cert_sha256"], "CFF70C867C9ADE03BABCE0BB51E31BC440C2E5BC37F016FEDCB4BDBF7596A9A1")

    def test_aab_certificate_mismatch_fails(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            aab, bundletool, jarsigner, keytool = self._fixtures(root)
            with self.assertRaises(verify.VerificationError):
                verify.verify_aab(
                    aab,
                    package="com.littlebridge.nudgey",
                    version_name="1.1.0",
                    version_code=1001000,
                    debuggable=False,
                    expected_cert_sha256="00" * 32,
                    bundletool=bundletool,
                    jarsigner=jarsigner,
                    keytool=keytool,
                )


if __name__ == "__main__":
    unittest.main()
