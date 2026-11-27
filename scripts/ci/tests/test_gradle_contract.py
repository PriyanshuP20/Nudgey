import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
BUILD = (ROOT / "app/build.gradle.kts").read_text()


class GradleContractTest(unittest.TestCase):
    def test_ci_properties_are_consumed(self):
        for name in (
            "nudgey.ci.signing",
            "nudgey.ci.buildType",
            "nudgey.versionCode",
            "nudgey.versionName",
        ):
            with self.subTest(name=name):
                self.assertIn(f'providers.gradleProperty("{name}")', BUILD)

    def test_version_code_does_not_silently_default(self):
        self.assertIn(
            'configuredVersionCode.toIntOrNull()?.takeIf { it in 1..2_100_000_000 }',
            BUILD,
        )
        self.assertIn("nudgey.versionCode must be an integer", BUILD)

    def test_version_name_is_validated_when_present(self):
        self.assertIn("nudgey.versionName must be MAJOR.MINOR or MAJOR.MINOR.PATCH", BUILD)

    def test_release_keystore_is_repo_relative_and_checked(self):
        self.assertIn("rootProject.file(releaseStorePath!!)", BUILD)
        self.assertIn("Release keystore not found", BUILD)

    def test_build_type_requires_signing_mode(self):
        self.assertIn(
            'error("nudgey.ci.signing is required when nudgey.ci.buildType is set")',
            BUILD,
        )


if __name__ == "__main__":
    unittest.main()
