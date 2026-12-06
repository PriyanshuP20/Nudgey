import contextlib
import io
import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import android_distribution as distribution


class TagParsingTest(unittest.TestCase):
    def test_all_supported_prod_combinations(self):
        expected = {
            "prod-release-signed-v1.0.0": ("release", "signed", "aab", "bundleRelease", True),
            "prod-release-unsigned-v1.0.0": ("release", "unsigned", "apk", "assembleRelease", False),
            "prod-debug-signed-v1.0.0": ("debug", "signed", "apk", "assembleDebug", False),
            "prod-debug-unsigned-v1.0.0": ("debug", "unsigned", "apk", "assembleDebug", False),
        }
        for tag, values in expected.items():
            with self.subTest(tag=tag):
                parsed = distribution.parse_tag(tag)
                self.assertEqual(parsed.build_type, values[0])
                self.assertEqual(parsed.signing, values[1])
                self.assertEqual(parsed.artifact_type, values[2])
                self.assertEqual(parsed.gradle_task, values[3])
                self.assertEqual(parsed.publish_eligible, values[4])
                self.assertEqual(parsed.version_name, "1.0.0")
                self.assertEqual(parsed.package_name, "com.littlebridge.nudgey")

    def test_invalid_tags_are_rejected(self):
        invalid = [
            "",
            "prod",
            "prod-release-signed",
            "prod-release-signed-v",
            "prod-release-signed-v1.0",
            "prod-release-signed-v1.0.0.0",
            "prod-release-signed-v01.0.0",
            "prod-release-signed-v1.00.0",
            "prod-release-signed-v1.0.00",
            "staging-release-signed-v1.0.0",
            "prod-beta-signed-v1.0.0",
            "prod-release-signed-v1.0.0-extra",
            "Prod-release-signed-v1.0.0",
            "prod-Release-signed-v1.0.0",
            "prod-release-Signed-v1.0.0",
            "prod-release-signed-v1.0.0;rm -rf /",
            "prod-release-signed-v1.0.0$(whoami)",
            "prod-release-signed-v1.0.0`id`",
            "prod-release-unsigned-v1.0.0\nprod-release-signed-v2.0.0",
            " staging-release-signed-v1.0.0",
            "prod-release-signed-v 1.0.0",
            "prod-release-signed-v١.٠.٠",
            "prod-release-signed-v1.0.10١",
            "prod-release-signed-v1.0.1000",
            "prod-release-signed-v1.1000.0",
            "prod_release_signed_v1.0.0",
        ]
        for tag in invalid:
            with self.subTest(tag=tag):
                with self.assertRaises(distribution.TagError):
                    distribution.parse_tag(tag)

    def test_non_string_tag_is_rejected(self):
        for value in (None, 123):
            with self.subTest(value=value):
                with self.assertRaises(distribution.TagError):
                    distribution.parse_tag(value)

    def test_unsupported_staging_is_rejected_with_clear_error(self):
        with self.assertRaisesRegex(distribution.TagError, "Unsupported flavour: staging"):
            distribution.parse_tag("staging-release-signed-v1.0.0")

    def test_only_prod_release_signed_is_publish_eligible(self):
        for tag in (
            "prod-release-unsigned-v1.0.0",
            "prod-debug-signed-v1.0.0",
            "prod-debug-unsigned-v1.0.0",
        ):
            self.assertFalse(distribution.parse_tag(tag).publish_eligible, tag)
        self.assertTrue(distribution.parse_tag("prod-release-signed-v1.0.0").publish_eligible)


class GradleVersionTest(unittest.TestCase):
    def _write(self, directory, code="1002001", name="1.2.1"):
        path = Path(directory) / "gradle.properties"
        path.write_text(
            f"# test fixture\nnudgey.versionCode={code}\nnudgey.versionName={name}\n",
            encoding="utf-8",
        )
        return path

    def test_reads_counter_from_gradle_properties(self):
        with tempfile.TemporaryDirectory() as directory:
            version = distribution.read_gradle_version(self._write(directory))
        self.assertEqual(version.version_code, 1002001)
        self.assertEqual(version.version_name, "1.2.1")

    def test_parse_tag_uses_the_explicit_counter(self):
        parsed = distribution.parse_tag(
            "prod-release-signed-v1.2.0", version_code=1002001
        )
        self.assertEqual(parsed.version_code, 1002001)
        self.assertEqual(parsed.version_name, "1.2.0")

    def test_publish_tag_requires_previous_plus_one(self):
        parsed = distribution.parse_tag(
            "prod-release-signed-v1.3.0",
            version_code=1002001,
            previous_version_code=1002000,
        )
        self.assertEqual(parsed.version_code, 1002001)

        for code in (1002000, 1002002):
            with self.subTest(code=code):
                with self.assertRaisesRegex(distribution.VersionError, "previous"):
                    distribution.parse_tag(
                        "prod-release-signed-v1.3.0",
                        version_code=code,
                        previous_version_code=1002000,
                    )

    def test_merged_publish_tag_allows_rerun_code(self):
        for code in (1002001, 1002000):
            with self.subTest(code=code):
                parsed = distribution.parse_tag(
                    "prod-release-signed-v1.3.0",
                    version_code=code,
                    previous_version_code=1002001,
                    tag_merged=True,
                )
                self.assertEqual(parsed.version_code, code)

        with self.assertRaisesRegex(distribution.VersionError, "--tag-merged"):
            distribution.parse_tag(
                "prod-release-signed-v1.3.0",
                version_code=1002001,
                previous_version_code=1002001,
            )

    def test_artifact_only_tag_does_not_require_increment(self):
        parsed = distribution.parse_tag(
            "prod-debug-unsigned-v1.3.0",
            version_code=1002000,
            previous_version_code=1002000,
        )
        self.assertEqual(parsed.version_code, 1002000)
        self.assertFalse(parsed.publish_eligible)

    def test_cli_requires_increment_for_publish_tags(self):
        with tempfile.TemporaryDirectory() as directory:
            current_dir = Path(directory) / "current"
            previous_dir = Path(directory) / "previous"
            current_dir.mkdir()
            previous_dir.mkdir()
            current = self._write(current_dir, code="1002001", name="1.3.0")
            previous = self._write(previous_dir, code="1002000", name="1.2.0")
            output = io.StringIO()
            with contextlib.redirect_stdout(output):
                self.assertEqual(
                    distribution.main(
                        [
                            "parse",
                            "--tag",
                            "prod-release-signed-v1.3.0",
                            "--version-code-file",
                            str(current),
                            "--previous-version-code-file",
                            str(previous),
                        ]
                    ),
                    0,
                )
            self.assertEqual(json.loads(output.getvalue())["version_code"], 1002001)

            current = self._write(directory, code="1002002", name="1.3.0")
            with contextlib.redirect_stderr(io.StringIO()):
                self.assertEqual(
                    distribution.main(
                        [
                            "parse",
                            "--tag",
                            "prod-release-signed-v1.3.0",
                            "--version-code-file",
                            str(current),
                            "--previous-version-code-file",
                            str(previous),
                        ]
                    ),
                    2,
                )

    def test_cli_allows_merged_tag_rerun(self):
        with tempfile.TemporaryDirectory() as directory:
            current = self._write(directory, code="1002001", name="1.3.0")
            output = io.StringIO()
            with contextlib.redirect_stdout(output):
                self.assertEqual(
                    distribution.main(
                        [
                            "parse",
                            "--tag",
                            "prod-release-signed-v1.3.0",
                            "--version-code-file",
                            str(current),
                            "--previous-version-code-file",
                            str(current),
                            "--tag-merged",
                        ]
                    ),
                    0,
                )
            self.assertEqual(json.loads(output.getvalue())["version_code"], 1002001)

    def test_missing_code_is_rejected(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "gradle.properties"
            path.write_text("nudgey.versionName=1.2.1\n", encoding="utf-8")
            with self.assertRaisesRegex(distribution.VersionError, "versionCode"):
                distribution.read_gradle_version(path)

    def test_invalid_codes_are_rejected(self):
        for code in ("0", "-1", "2100000001", "abc", "1.5", "", "١٠٠٢٠٠١"):
            with self.subTest(code=code):
                with tempfile.TemporaryDirectory() as directory:
                    path = self._write(directory, code=code)
                    with self.assertRaises(distribution.VersionError):
                        distribution.read_gradle_version(path)

    def test_invalid_names_are_rejected(self):
        for name in ("1.2", "01.2.0", "1.2.3.4", "v1.2.0"):
            with self.subTest(name=name):
                with tempfile.TemporaryDirectory() as directory:
                    path = self._write(directory, name=name)
                    with self.assertRaises(distribution.VersionError):
                        distribution.read_gradle_version(path)

    def test_cli_parse_uses_file_code(self):
        with tempfile.TemporaryDirectory() as directory:
            path = self._write(directory, code="1002001", name="1.2.0")
            output = io.StringIO()
            with contextlib.redirect_stdout(output):
                self.assertEqual(
                    distribution.main(
                        [
                            "parse",
                            "--tag",
                            "prod-release-signed-v1.2.0",
                            "--version-code-file",
                            str(path),
                        ]
                    ),
                    0,
                )
        parsed = json.loads(output.getvalue())
        self.assertEqual(parsed["version_code"], 1002001)
        self.assertTrue(parsed["publish_eligible"])
        self.assertEqual(
            parsed["artifact_filename"], "nudgey-prod-release-signed-v1.2.0.aab"
        )

    def test_cli_rejects_tag_version_name_mismatch(self):
        with tempfile.TemporaryDirectory() as directory:
            path = self._write(directory, code="1002001", name="1.2.0")
            with contextlib.redirect_stderr(io.StringIO()):
                self.assertEqual(
                    distribution.main(
                        [
                            "parse",
                            "--tag",
                            "prod-release-signed-v1.2.1",
                            "--version-code-file",
                            str(path),
                        ]
                    ),
                    2,
                )

    def test_cli_returns_two_on_invalid_input(self):
        with contextlib.redirect_stderr(io.StringIO()):
            self.assertEqual(
                distribution.main(["parse", "--tag", "not-a-tag"]), 2
            )

    def test_artifact_filename(self):
        parsed = distribution.parse_tag(
            "prod-release-signed-v1.4.2", version_code=1002001
        )
        self.assertEqual(
            distribution.artifact_filename(parsed),
            "nudgey-prod-release-signed-v1.4.2.aab",
        )
        parsed = distribution.parse_tag(
            "prod-debug-unsigned-v1.0.0", version_code=1002001
        )
        self.assertEqual(
            distribution.artifact_filename(parsed),
            "nudgey-prod-debug-unsigned-v1.0.0.apk",
        )


if __name__ == "__main__":
    unittest.main()
