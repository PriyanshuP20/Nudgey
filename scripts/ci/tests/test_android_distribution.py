import contextlib
import io
import json
import sys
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


class VersionCodeTest(unittest.TestCase):
    def test_semver_encoding(self):
        self.assertEqual(distribution.version_code_for("1.0.0"), 1_000_000)
        self.assertEqual(distribution.version_code_for("1.4.2"), 1_004_002)
        self.assertEqual(distribution.version_code_for("2.0.0"), 2_000_000)
        self.assertEqual(distribution.version_code_for("2099.999.999"), 2_099_999_999)
        self.assertEqual(distribution.version_code_for("1.999.999"), 1_999_999)

    def test_version_codes_are_injective_within_the_supported_range(self):
        versions = ["1.0.0", "1.0.1", "1.0.999", "1.1.0", "1.999.0", "2.0.0", "2099.999.999"]
        codes = [distribution.version_code_for(version) for version in versions]
        self.assertEqual(len(codes), len(set(codes)))

    def test_invalid_versions_are_rejected(self):
        for version in (
            "",
            "1",
            "1.2",
            "1.2.3.4",
            "01.2.3",
            "1.02.3",
            "1.2.03",
            "v1.2.3",
            "1.2.-1",
            "1.2.3 ",
            "2100.0.1",
            "1.0.1000",
            "1.1000.0",
            "1.0.10١",
            "0.0.0",
        ):
            with self.subTest(version=version):
                with self.assertRaises(distribution.VersionError):
                    distribution.version_code_for(version)

    def test_non_string_version_is_rejected(self):
        for value in (None, 123):
            with self.subTest(value=value):
                with self.assertRaises(distribution.VersionError):
                    distribution.version_code_for(value)

    def test_cli_parse_and_version_code(self):
        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            self.assertEqual(
                distribution.main(
                    ["parse", "--tag", "prod-release-signed-v1.1.0"]
                ),
                0,
            )
        parsed = json.loads(output.getvalue())
        self.assertEqual(parsed["version_code"], 1001000)
        self.assertTrue(parsed["publish_eligible"])
        self.assertEqual(parsed["artifact_filename"], "nudgey-prod-release-signed-v1.1.0.aab")

        output = io.StringIO()
        with contextlib.redirect_stdout(output):
            self.assertEqual(
                distribution.main(["version-code", "--version", "1.4.2"]), 0
            )
        self.assertEqual(json.loads(output.getvalue())["version_code"], 1004002)

    def test_cli_returns_two_on_invalid_input(self):
        with contextlib.redirect_stderr(io.StringIO()):
            self.assertEqual(
                distribution.main(["parse", "--tag", "not-a-tag"]), 2
            )

    def test_artifact_filename(self):
        parsed = distribution.parse_tag("prod-release-signed-v1.4.2")
        self.assertEqual(
            distribution.artifact_filename(parsed),
            "nudgey-prod-release-signed-v1.4.2.aab",
        )
        parsed = distribution.parse_tag("prod-debug-unsigned-v1.0.0")
        self.assertEqual(
            distribution.artifact_filename(parsed),
            "nudgey-prod-debug-unsigned-v1.0.0.apk",
        )


if __name__ == "__main__":
    unittest.main()
