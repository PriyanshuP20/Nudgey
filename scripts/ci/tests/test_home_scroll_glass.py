"""Guard: scrolling must not flatten Home/Today glass or fade the ambient art.

A previous performance optimization coupled both effects to
`isScrollInProgress`, which made the cards read as transparent and the top
ambient animation disappear while scrolling. The user-facing rule is that
glass and ambient art look identical at rest and in motion, so a regression
here is a defect, not an optimization.
"""

import sys
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
SCREENS = {
    "HomeScreen.kt": ROOT
    / "feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/HomeScreen.kt",
    "TodayScreen.kt": ROOT
    / "feature/home/src/commonMain/kotlin/com/littlebridge/nudgey/feature/home/TodayScreen.kt",
}

# Patterns that re-introduce the scroll-driven flattening/fade.
FORBIDDEN = (
    ("scroll-driven glass flattening", "simplifyGlass = scrolling"),
    ("scroll-driven ambient fade", "if (scrolling) 0f else 1f"),
    ("scroll-derived simplification", "isScrollInProgress }"),
)


class HomeScrollGlassContractTest(unittest.TestCase):
    def test_scroll_does_not_drive_glass_or_ambient_art(self):
        for name, path in SCREENS.items():
            with self.subTest(screen=name):
                text = path.read_text(encoding="utf-8")
                for label, pattern in FORBIDDEN:
                    self.assertNotIn(
                        pattern,
                        text,
                        f"{name} reintroduced {label}: {pattern!r}",
                    )

    def test_backdrop_is_always_sampled(self):
        for name, path in SCREENS.items():
            with self.subTest(screen=name):
                text = path.read_text(encoding="utf-8")
                self.assertNotIn(
                    "if (simplifyGlass) Modifier else",
                    text,
                    f"{name} conditionally drops layerBackdrop during scroll",
                )


if __name__ == "__main__":
    unittest.main()
