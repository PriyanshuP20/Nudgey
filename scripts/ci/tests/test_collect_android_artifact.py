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
            with self.assertRaises(collect.ArtifactError):
                collect.find_artifact(root, "apk")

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
