# Haptic map

One semantic vocabulary lives in `core/designsystem/NudgeyHaptics.kt`. Screens call
`rememberNudgeyHaptics()` and pass a `NudgeyHaptic`; they never use
`HapticFeedbackType` directly.

| Semantic value | Platform type | Trigger |
| --- | --- | --- |
| `NAVIGATION` | `TextHandleMove` | bottom nav / rail selection |
| `SELECTION` | `SegmentTick` | theme, launcher icon and inline choices |
| `BREATH_CUE` | `TextHandleMove` | paced-breathing phase during a break |
| `TIMER_START` | `ToggleOn` | Home **Start Focus**, Focus READY control |
| `TIMER_PAUSE` | `ToggleOff` | Focus / break pause |
| `TIMER_RESUME` | `ToggleOn` | Focus / break resume |
| `COMPLETION` | `Confirm` | a focus session completes |
| `MISSION_CLAIM` | `Confirm` | manual mission confirmation |
| `STREAK_MILESTONE` | `Confirm` | longest streak crosses 3/7/14/30/60 |
| `DESTRUCTIVE_CONFIRM` | `LongPress` | delete local data/account, end a live focus session |

## Rules

- `LocalHapticsEnabled` gates every call; when the in-app **Haptics** setting is
  off, no app haptic fires. The platform's own haptic setting still applies on
  top.
- Only deliberate actions trigger haptics. Scrolling, background sync, loading
  and refresh never do.
- The milestone haptic is relative: the first value seen after opening Progress
  is recorded without feedback, so a returning user is not buzzed again for an
  old milestone.
- Haptics accompany confirmation, not replace it: destructive actions still
  show their dialog and only pulse when the user confirms.
