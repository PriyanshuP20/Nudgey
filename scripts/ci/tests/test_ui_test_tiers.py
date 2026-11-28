import subprocess
import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / "scripts/ci"))
import ui_test_tiers as tiers  # noqa: E402

WRAPPER = ROOT / "scripts/ci/run_ui_test_tier.sh"
DOCS = ROOT / "docs/UI_TEST_TIERS.md"


class UiTestTierContractTest(unittest.TestCase):
    def test_every_source_class_is_assigned_exactly_once(self):
        self.assertEqual(tiers.validate(), [])
        self.assertTrue(tiers.source_classes())

    def test_p0_is_a_method_level_subset_of_p1(self):
        source = tiers.source_classes()
        p1 = set(tiers.PRIMARY_TIERS["p1"])
        for cls, method in tiers.P0_METHODS:
            with self.subTest(test=f"{cls}#{method}"):
                self.assertIn(cls, p1)
                self.assertIn(method, source[cls])

    def test_filters_are_fully_qualified_and_unique(self):
        for tier in tiers.TIER_NAMES:
            with self.subTest(tier=tier):
                value = tiers.tier_filter(tier)
                self.assertTrue(value)
                entries = value.split(",")
                self.assertEqual(len(entries), len(set(entries)))
                for entry in entries:
                    self.assertTrue(
                        entry.startswith(f"{tiers.PACKAGE}."), entry
                    )
                    self.assertNotIn(" ", entry)

    def test_all_tier_has_no_class_filter(self):
        self.assertEqual(tiers.tier_filter("all"), "")

    def test_adaptive_argument_is_set_for_adaptive_and_full_tiers(self):
        for tier in tiers.TIER_NAMES:
            with self.subTest(tier=tier):
                self.assertEqual(
                    tiers.needs_adaptive(tier),
                    tier in (tiers.ADAPTIVE_TIER, tiers.ALL_TIER),
                )
        self.assertTrue(tiers.needs_adaptive("all"))

    def test_wrapper_uses_supported_instrumentation_arguments(self):
        text = WRAPPER.read_text()
        self.assertIn("android.testInstrumentationRunnerArguments.class", text)
        self.assertIn("android.testInstrumentationRunnerArguments.adaptive", text)
        # --tests may appear only in the explanatory comment, never as an arg.
        self.assertNotIn('"--tests"', text)
        self.assertNotIn("GRADLE_ARGS+=(--tests", text)
        self.assertIn('TIER="p0"', text)
        self.assertIn("shell pm clear", text)

    def test_wrapper_treats_pm_clear_as_best_effort(self):
        text = WRAPPER.read_text()
        self.assertIn("if ! adb -s \"$SERIAL\" shell pm clear", text)
        self.assertIn("Continuing with existing app state", text)

    def test_wrapper_does_not_pass_broken_serial_flag_to_gradle(self):
        text = WRAPPER.read_text()
        self.assertNotIn("GRADLE_ARGS+=(--serial", text)
        self.assertIn('ANDROID_SERIAL="$SERIAL" ./gradlew', text)

    def test_wrapper_dry_run_builds_the_expected_command(self):
        result = subprocess.run(
            [str(WRAPPER), "--tier", "p0", "--serial", "test-serial",
             "--dry-run", "--hermetic"],
            capture_output=True, text=True, check=True,
        )
        out = result.stdout
        self.assertIn("adb -s test-serial shell pm clear", out)
        self.assertIn("ANDROID_SERIAL=test-serial ./gradlew", out)
        self.assertIn(":app:connectedDebugAndroidTest", out)
        self.assertIn("--rerun", out)
        self.assertNotIn(" --serial ", out)
        self.assertIn(
            "-Pandroid.testInstrumentationRunnerArguments.class=", out
        )
        self.assertIn("-Pnudgey.authMode=open", out)
        self.assertIn("-Pnudgey.telemetry=none", out)
        self.assertNotIn(":app:connectedDebugAndroidTest --tests", out)

    def test_wrapper_dry_run_all_tier_has_no_class_filter(self):
        result = subprocess.run(
            [str(WRAPPER), "--tier", "all", "--serial", "test-serial",
             "--dry-run"],
            capture_output=True, text=True, check=True,
        )
        self.assertNotIn(
            "android.testInstrumentationRunnerArguments.class=",
            result.stdout,
        )
        self.assertIn(
            "-Pandroid.testInstrumentationRunnerArguments.adaptive=true",
            result.stdout,
        )

    def test_wrapper_dry_run_can_preview_without_a_device(self):
        result = subprocess.run(
            [str(WRAPPER), "--tier", "p1", "--dry-run"],
            capture_output=True, text=True, check=True,
        )
        self.assertIn("ANDROID_SERIAL=DRY_RUN_DEVICE ./gradlew", result.stdout)
        self.assertNotIn("No attached adb device", result.stderr)

    def test_wrapper_dry_run_adaptive_tier_sets_adaptive_flag(self):
        result = subprocess.run(
            [str(WRAPPER), "--tier", "p3-adaptive", "--serial",
             "test-serial", "--dry-run"],
            capture_output=True, text=True, check=True,
        )
        self.assertIn(
            "-Pandroid.testInstrumentationRunnerArguments.adaptive=true",
            result.stdout,
        )

    def test_wrapper_rejects_unknown_tier(self):
        result = subprocess.run(
            [str(WRAPPER), "--tier", "p9", "--serial", "test-serial",
             "--dry-run"],
            capture_output=True, text=True,
        )
        self.assertNotEqual(result.returncode, 0)
        self.assertIn("Unknown tier", result.stderr)

    def test_docs_describe_every_tier(self):
        text = DOCS.read_text()
        for tier in tiers.TIER_NAMES:
            with self.subTest(tier=tier):
                self.assertIn(tier, text)
        for cls in ("AppLaunchTest", "AdaptiveLayoutTest", "EmptyStateTest"):
            self.assertIn(cls, text)


if __name__ == "__main__":
    unittest.main()
