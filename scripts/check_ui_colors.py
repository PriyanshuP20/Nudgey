#!/usr/bin/env python3
"""Guard against hardcoded theme colors in UI code (task_11 P6).

Rule: colors come from `nudgeyTheme().palette` / MaterialTheme, never raw
hexes or brand constants in feature/app UI. Files that legitimately embed
colors (the theme engine itself, brand artwork chrome) opt out with a
`theme-allow` marker comment.

Exit code 0 = clean, 1 = violations printed.
"""
from __future__ import annotations

import glob
import re
import sys

ROOTS = [
    "feature/*/src/commonMain",
    "app/src/main/kotlin",
    "core/designsystem/src/commonMain",
]

# Raw palette values, brand constants and direct forest drawable access.
BANNED = re.compile(
    r"Color\(0x[0-9A-Fa-f]{6,8}\)"
    r"|Color\.White"
    r"|\bElectricLime\b|\bSoftCoral\b|\bForestNight\b|\bDeepSurface\b"
    r"|\bWarmCanvas\b|\bPureSurface\b|\bMistSurface\b|\bMossText\b",
)
ALLOW_MARKER = "theme-allow"
# Direct themed artwork imports outside a themedBackdrop/themed slot.
DRAWABLE_RE = re.compile(r"Res\.drawable\.\w*(forest_bg|splash_background|auth_background)\w*")

violations: list[str] = []

for root in ROOTS:
    for path in sorted(glob.glob(f"{root}/**/*.kt", recursive=True)):
        if "/build/" in path:
            continue
        text = open(path, encoding="utf-8").read()
        file_allowed = f"theme-allow:" in text
        if file_allowed:
            continue
        for lineno, line in enumerate(text.splitlines(), 1):
            if "theme-allow" in line:
                continue
            drawable_hit = DRAWABLE_RE.search(line)
            if drawable_hit:
                # Direct artwork access is fine when it is handed to the themed
                # backdrop resolver (the theme decides art vs gradient).
                window = "\n".join(text.splitlines()[max(0, lineno - 3):lineno])
                if "themedBackdrop(" in window or "artwork =" in window:
                    drawable_hit = None
            if BANNED.search(line) or drawable_hit:
                violations.append(f"{path}:{lineno}: {line.strip()[:120]}")

if violations:
    print(f"Found {len(violations)} hardcoded theme value(s):\n")
    for v in violations:
        print(f"  {v}")
    print("\nUse nudgeyTheme().palette tokens (see docs/tasks/task_11_theme_implementation/sweep_guide.md).")
    print("If the file legitimately owns raw colors, add a `theme-allow` comment explaining why.")
    sys.exit(1)

print("UI color lint clean.")
