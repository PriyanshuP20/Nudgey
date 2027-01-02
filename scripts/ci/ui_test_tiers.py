#!/usr/bin/env python3
"""Single source of truth for Nudgey's tiered instrumented UI test suite.

Tiers are explicit allow-lists of test classes (P0 is a method-level view over
P1 classes). Keeping the lists here lets the wrapper script and the contract
tests agree on one definition, and lets us detect a newly added test class that
was never assigned to a tier.

Android's Gradle plugin does not support `--tests` for connectedAndroidTest, so
filters are passed through `-Pandroid.testInstrumentationRunnerArguments.class`.
"""

from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PACKAGE = "com.littlebridge.nudgey"
TEST_SOURCE_DIR = ROOT / "app/src/androidTest/kotlin/com/littlebridge/nudgey"


def qualified(class_name: str) -> str:
    return f"{PACKAGE}.{class_name}"


# P0: fast smoke gate. No seeded state, no system-setting mutation, no long
# waits, no real hardware. Every class here must also be present in P1.
P0_METHODS: tuple[tuple[str, str], ...] = (
    ("AppLaunchTest", "appLaunchesWithoutFinishing"),
    ("CriticalFlowTest", "onboardingContinueEntersHome"),
    ("CriticalFlowTest", "onboardingSkipEntersHomeWithDefaultGoal"),
    ("CriticalFlowTest", "focusStartPauseResumeAndCancelEnd"),
    ("CriticalFlowTest", "rapidStartTapsDoNotCreateDuplicateFocusScreens"),
    ("ActivityFlowTest", "rapidStartTapCreatesOneSession"),
    ("StartFocusShortcutTest", "focusDeepLinkOpensTheFocusScreen"),
)

# Primary tiers: every instrumented test class belongs to exactly one.
PRIMARY_TIERS: dict[str, tuple[str, ...]] = {
    "p1": (
        "AppLaunchTest",
        "CriticalFlowTest",
        "ActivityFlowTest",
        "FocusCompletionTest",
        "AppGateOverlayTest",
        "AppGateOverlayLayoutTest",
        "NotificationFeedbackTest",
        "MindfulNotificationCenterTest",
        "GoogleLinkDialogTest",
        "ProgressDeepLinkTest",
        "StartFocusShortcutTest",
        "NavigationMotionTest",
        "CsvBackupTest",
    ),
    "p2": (
        "ThemeAndIconPreferenceTest",
        "FocusSoundSettingsTest",
        "AccessibilityPreferencesTest",
        "LocalizationTest",
        "StatusBannerTest",
        "HomeAppLimitsDiscoveryTest",
        "ProgressScrollTest",
        "TideGardenTest",
        "TideResetTest",
        "TideWidgetTest",
        "AppGateRepositoryTest",
        "EmptyStateTest",
        "ActivityLandingTest",
        "GardenGroveTest",
        "MissionsQuestTrailTest",
        "SettingsWorkshopTest",
        "EmberlandsHomeFocusTest",
        "FireIdentityTest",
        "FireProgressIdentityTest",
        "FireEmberlandsDiscoveryTest",
        "FireNotificationThemeTest",
        "HomeWeeklyHeaderTest",
        "FocusPostcardTest",
    ),
    "p3-core": (
        "AccessibilityTargetTest",
        "TalkBackSemanticsTest",
        "PullToRefreshAccessibilityTest",
        "KeyboardFocusTest",
        "RtlLayoutTest",
        "UndoSnackbarTest",
        "HapticFeedbackTest",
        "LayoutRegressionTest",
        "LauncherIconResourcesTest",
        "ForestGroveTest",
        "OceanAquariumTest",
        "ThemeAmbientBubblesTest",
        "ThemeAmbientFirefliesTest",
        "FoldPostureTest",
        "OceanOnboardingTest",
        "BottomNavLabelCollapseTest",
        "EmberlandsGalleryCaptureTest",
        "FireAmbientEmbersTest",
    ),
    "p3-device": (
        "ReducedMotionTest",
        "SoundscapePlaybackTest",
        "DeviceIdentityTest",
    ),
    "p3-adaptive": ("AdaptiveLayoutTest",),
}

TIER_NAMES: tuple[str, ...] = ("p0",) + tuple(PRIMARY_TIERS)
ADAPTIVE_TIER = "p3-adaptive"
ALL_TIER = "all"

TIER_DESCRIPTIONS: dict[str, str] = {
    "p0": "Smoke gate: launch, onboarding, focus happy path, one deep link",
    "p1": "Critical flows: sessions, user data, external entry points, app gate",
    "p2": "Feature regressions: preferences, widgets, offline UI, local data",
    "p3-core": "A11y, semantics, layout, theme art (no special device args)",
    "p3-device": "Global settings / audio / hardware-dependent tests",
    "p3-adaptive": "Opt-in window-size and posture tests (-e adaptive true)",
}


def source_classes() -> dict[str, set[str]]:
    """Return {class name: set of @Test method names} from the source tree."""
    result: dict[str, set[str]] = {}
    for path in sorted(TEST_SOURCE_DIR.rglob("*.kt")):
        text = path.read_text(encoding="utf-8")
        match = re.search(r"\bclass\s+(\w+)", text)
        if not match:
            continue
        methods = set(
            re.findall(r"@Test\s*(?:\([^)]*\))?\s*fun\s+(\w+)", text, re.DOTALL)
        )
        result[match.group(1)] = methods
    return result


def tier_filter(tier: str) -> str:
    """Return the runner `class` filter value, or '' when the tier runs all."""
    if tier == "p0":
        return ",".join(
            f"{qualified(cls)}#{method}" for cls, method in P0_METHODS
        )
    if tier == ALL_TIER:
        return ""
    classes = PRIMARY_TIERS.get(tier)
    if classes is None:
        raise ValueError(f"unknown tier: {tier}")
    return ",".join(qualified(cls) for cls in classes)


def needs_adaptive(tier: str) -> bool:
    # `all` must set the flag too, otherwise AdaptiveLayoutTest self-skips and
    # a "full suite" run reports green without actually running everything.
    return tier in (ADAPTIVE_TIER, ALL_TIER)


def validate() -> list[str]:
    """Check the tier map against the sources. Returns a list of problems."""
    problems: list[str] = []
    classes = source_classes()

    assigned: dict[str, str] = {}
    for tier, members in PRIMARY_TIERS.items():
        for cls in members:
            if cls in assigned:
                problems.append(
                    f"{cls} is assigned to both {assigned[cls]} and {tier}"
                )
            else:
                assigned[cls] = tier
    # A tier may forward-reference a class that has not landed on disk yet
    # (in-flight work). We deliberately do not fail on that: the check below
    # still catches real drift, because the moment such a class exists in the
    # tree it must be assigned, and a typo in a tier entry leaves the real
    # class unassigned.

    for cls in sorted(set(classes) - set(assigned)):
        problems.append(f"{cls} is not assigned to any tier")

    p1_classes = set(PRIMARY_TIERS["p1"])
    for cls, method in P0_METHODS:
        if cls not in p1_classes:
            problems.append(f"P0 class {cls} is missing from P1")
        if cls in classes and method not in classes[cls]:
            problems.append(f"P0 method {cls}#{method} does not exist")

    return problems


def describe() -> str:
    classes = source_classes()
    lines = []
    for tier in TIER_NAMES:
        if tier == "p0":
            count = len(P0_METHODS)
            unit = "methods"
        else:
            count = len(PRIMARY_TIERS[tier])
            unit = "classes"
        extra = " (+ -e adaptive true)" if needs_adaptive(tier) else ""
        lines.append(
            f"{tier:<12} {count:>2} {unit:<8} {TIER_DESCRIPTIONS[tier]}{extra}"
        )
    lines.append(f"{'source':<12} {len(classes):>2} classes, "
                 f"{sum(len(v) for v in classes.values())} @Test methods")
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--filter", metavar="TIER",
                        help="print the runner class filter for TIER")
    parser.add_argument("--needs-adaptive", metavar="TIER",
                        help="print yes/no if TIER requires -e adaptive true")
    parser.add_argument("--names", action="store_true",
                        help="print all valid tier names")
    parser.add_argument("--list", action="store_true",
                        help="print tier summary and source counts")
    parser.add_argument("--validate", action="store_true",
                        help="verify the tier map against test sources")
    args = parser.parse_args(argv)

    if args.names:
        print(" ".join(TIER_NAMES))
        return 0
    if args.list:
        print(describe())
        return 0
    runnable_tiers = TIER_NAMES + (ALL_TIER,)
    if args.filter:
        if args.filter not in runnable_tiers:
            print(f"unknown tier: {args.filter}", file=sys.stderr)
            return 2
        print(tier_filter(args.filter))
        return 0
    if args.needs_adaptive:
        if args.needs_adaptive not in runnable_tiers:
            print(f"unknown tier: {args.needs_adaptive}", file=sys.stderr)
            return 2
        print("yes" if needs_adaptive(args.needs_adaptive) else "no")
        return 0
    if args.validate:
        problems = validate()
        if problems:
            print("Tier map is out of date:", file=sys.stderr)
            for problem in problems:
                print(f"  - {problem}", file=sys.stderr)
            return 1
        print(describe())
        print("Tier map OK: every test class assigned exactly once.")
        return 0

    parser.print_help()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
