# Nudgey Play Store visuals — 2026-12-30

Generated from real app captures on the physical **LM-F100** running Nudgey **1.4.0**
(`versionCode 1002002`), with sample progress seeded for the capture. Status and
navigation bars were cropped, and the frames were composed onto Nudgey's own
Forest/Ocean backdrops.

## Files

| File | Size | Purpose |
|---|---|---|
| `phone/01-home.png` | 1080×2400 | Calm focus timer — “Focus without the fight.” |
| `phone/02-break.png` | 1080×2400 | Mindful breaks — “A pause that resets you.” |
| `phone/03-completion.png` | 1080×2400 | Gentle celebration — “Every session adds a leaf.” |
| `phone/04-progress.png` | 1080×2400 | A living world — “Watch your focus grow.” |
| `phone/05-missions.png` | 1080×2400 | Small missions — “Small steps. Real progress.” |
| `phone/06-activities.png` | 1080×2400 | Try something instead — “Better than scrolling.” |
| `phone/07-focus-mode.png` | 1080×2400 | Focus mode — “Your rhythm. Your breaks.” |
| `phone/08-ocean-home.png` | 1080×2400 | Make it yours — “A theme for every mood.” (Ocean theme) |
| `feature-graphic-1024x500.png` | 1024×500 | Play Store feature graphic |
| `contact-sheet.png` | 1550×1666 | Preview of the phone set (not for upload) |

## Feature graphic copy

- Headline: **Focus doesn't have to feel like a fight.**
- Subtitle: *Start a session, take mindful breaks, and watch a living world grow with every minute you spend on what matters.*
- Chips: Flexible focus sessions · Mindful breaks & missions · Grow a living world · Track streaks & progress
- Badges: Calm by design · Guest mode (replaces the old “No ads” badge)

## Notes

- Screenshots show the real 1.4.0 UI (Forest theme, plus one Ocean-theme Home shot).
- Sample stats (75 min today, 1-day streak, 3/20 living grove sessions, level 2)
  were produced with the debug build's `DEBUG_SYNC` seed actions; the device was
  restored to its prior data afterwards.
- Captions avoid price/promotional wording (no “free”, “no ads”, “best”, etc.).
- Tablet screenshots (8) still need a fresh capture on the tablet (e.g. SM-X115);
  the previous 2026-11-21 tablet set is stale.

## Reproduce

Raw captures are kept locally under
`build/ui-verification/playstore-2026-12-30/raw/`. Regenerate with:

```bash
python3 scripts/playstore/compose_phone_screenshots.py
python3 scripts/playstore/compose_feature_graphic.py
```
