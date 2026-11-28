import contextlib
import io
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import collect_android_artifact as collect


class CollectArtifactTest(unittest.TestCase):
    def test_finds_one_nested_artifact(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            nested = root / "release"
            nested.mkdir()
            artifact = nested / "app-release-unsigned.apk"
            artifact.write_bytes(b"apk")
            self.assertEqual(collect.find_artifact(root, "apk"), artifact)

    def test_rejects_zero_artifacts(self):
        with tempfile.TemporaryDirectory() as temp:
            with self.assertRaisesRegex(collect.ArtifactError, "Expected exactly one APK"):
                collect.find_artifact(Path(temp), "apk")

    def test_rejects_multiple_artifacts(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "a.apk").write_bytes(b"a")
            (root / "b.apk").write_bytes(b"b")
            with self.assertRaisesRegex(collect.ArtifactError, "Expected exactly one APK"):
                collect.find_artifact(root, "apk")

    def test_rejects_wrong_type(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "app.aab").write_bytes(b"aab")
            with self.assertRaisesRegex(collect.ArtifactError, "found 0"):
                collect.find_artifact(root, "apk")

    def test_rejects_unsupported_type(self):
        with tempfile.TemporaryDirectory() as temp:
            with self.assertRaisesRegex(collect.ArtifactError, "Unsupported artifact type"):
                collect.find_artifact(Path(temp), "zip")

    def test_extension_match_is_case_insensitive(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            artifact = root / "APP.APK"
            artifact.write_bytes(b"apk")
            self.assertEqual(collect.find_artifact(root, "apk"), artifact)

    def test_directory_with_extension_is_ignored(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "fake.apk").mkdir()
            with self.assertRaisesRegex(collect.ArtifactError, "found 0"):
                collect.find_artifact(root, "apk")

    def test_missing_outputs_directory(self):
        with tempfile.TemporaryDirectory() as temp:
            with self.assertRaisesRegex(collect.ArtifactError, "found 0"):
                collect.find_artifact(Path(temp) / "missing", "apk")

    def test_cli_copies_and_prints_destination(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "app.aab"
            source.write_bytes(b"aab")
            destination = root / "dist" / "nudgey.aab"
            output = io.StringIO()
            with contextlib.redirect_stdout(output):
                status = collect.main(
                    ["--outputs", str(root), "--type", "aab", "--dest", str(destination)]
                )
            self.assertEqual(status, 0)
            self.assertEqual(destination.read_bytes(), b"aab")
            self.assertIn(str(destination), output.getvalue())

    def test_cli_returns_two_on_missing_artifact(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            with contextlib.redirect_stderr(io.StringIO()):
                status = collect.main(
                    ["--outputs", str(root), "--type", "apk", "--dest", str(root / "x.apk")]
                )
            self.assertEqual(status, 2)

    def test_copies_to_destination(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            source = root / "app.aab"
            source.write_bytes(b"aab")
            destination = root / "dist" / "nudgey.aab"
            copied = collect.copy_artifact(source, destination)
            self.assertEqual(copied, destination)
            self.assertEqual(destination.read_bytes(), b"aab")


if __name__ == "__main__":
    unittest.main()
