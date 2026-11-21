# Motion

**Last updated:** 21 November 2026  
**Source of truth:** `core/designsystem/.../Motion.kt`  
**Applies to:** app shell, all `feature/*` modules, shared components

Nudgey uses one motion vocabulary. Raw `tween(220)` / `spring(600f)` values in feature code are a
regression: use the tokens and helpers below.

## Duration tokens

| Token | ms | Use for |
|---|---:|---|
| `NudgeyMotion.Instant` | 0 | Reduced-motion jumps and state resets |
| `NudgeyMotion.Fast` | 160 | Press, hover, colour feedback, icon swaps |
| `NudgeyMotion.Standard` | 220 | Default enter/exit, sheets, tabs, small swaps |
| `NudgeyMotion.Emphasized` | 320 | Expanding cards and hero content |
| `NudgeyMotion.Slow` | 480 | Large surface changes, completion reveals |
| `NudgeyMotion.ExtraSlow` | 700 | Splash and one-off entrances |

## Easing tokens

| Token | Curve | Use for |
|---|---|---|
| `NudgeyMotion.StandardEasing` | `FastOutSlowIn` | Default entrances and state changes |
| `NudgeyMotion.EnterEasing` | cubic-bezier(0.05, 0.7, 0.1, 1) | Hero and expanding surfaces |
| `NudgeyMotion.ExitEasing` | cubic-bezier(0.3, 0, 0.8, 0.15) | Exits and dismissals |
| `NudgeyMotion.Linear` | linear | Ambient loops and indeterminate progress |

## Spring and distance tokens

- `NudgeyMotion.SpringDamping` / `SpringStiffness` — selection bubbles and large moving surfaces.
- `NudgeyMotion.PressSpringDamping` / `PressSpringStiffness` — press feedback.
- Distances: `DistanceXSmall` 4 dp, `Small` 8 dp, `Medium` 16 dp, `Large` 24 dp, `XLarge` 32 dp,
  `Huge` 48 dp.
- `NavigationSlideFraction` — the 10% viewport slide used by forward/back navigation.

## Reduced motion

Two mechanisms are honoured and composed:

1. The in-app **Reduce motion** preference (`MotionPreferences` → `LocalReduceMotion`).
2. The platform animator/transition scale (`Settings.Global.ANIMATOR_DURATION_SCALE` /
   `TRANSITION_ANIMATION_SCALE`) via `rememberReduceMotion()`.

Rules:

- Finite UI motion must use `nudgeyTween(...)` or `nudgeySpring(...)`; both collapse to zero/snap when
  reduced motion is active.
- In non-composable lambda contexts (for example `AnimatedContent.transitionSpec`), capture
  `rememberReduceMotion()` in the surrounding composable and use
  `tween(motionDuration(NudgeyMotion.X, reduceMotion))`.
- Infinite ambient art loops must **not** use `nudgeyTween`. Use a `NudgeyMotion.Ambient` duration and
  freeze the animated value when `rememberReduceMotion()` is true.
- Never leave a loop running at zero duration — it would spin.

## Ambient art durations

`NudgeyMotion.Ambient` holds the authored durations for shimmer, fireflies, bubbles, water, Tide
Garden, gear/whirlpool and similar content loops. They are not UI motion; keep their exact timing and
freeze their phase under reduced motion.

## Usage

```kotlin
// Default enter/exit
AnimatedVisibility(
    visible = visible,
    enter = fadeIn(nudgeyTween(NudgeyMotion.Standard)) +
        slideInVertically(nudgeyTween(NudgeyMotion.Emphasized)) { it / 8 },
)

// Press feedback
val scale by animateFloatAsState(
    targetValue = if (pressed) 0.97f else 1f,
    animationSpec = nudgeySpring(
        dampingRatio = NudgeyMotion.PressSpringDamping,
        stiffness = NudgeyMotion.PressSpringStiffness,
    ),
)

// AnimatedContent (non-composable transition lambda)
val reduceMotion = rememberReduceMotion()
transitionSpec = {
    fadeIn(tween(motionDuration(NudgeyMotion.Standard, reduceMotion))) togetherWith
        fadeOut(tween(motionDuration(NudgeyMotion.Fast, reduceMotion)))
}
```

## Shared elements

The Focus flow uses stable keys in `NudgeySharedKeys`:

| Key | Path |
|---|---|
| `FocusOrb` | Home daily-goal ring → Focus timer ring / break ring → completion art |
| `FocusTitle` | Home hero title → Focus header title → completion title |
| `FocusMark` | App mark on the Home card → Focus header → completion |

Inside a destination that changes state (for example the Focus `AnimatedContent` between running
and completed), re-target the shared layout to that branch:

```kotlin
AnimatedContent(targetState = completed) { isCompleted ->
    val contentTransition = sharedTransition?.withScope(this)
    // pass contentTransition to the branch content
}
```

`nudgeySharedElement(transition, key)` accepts `null` for previews, tests and single-pane hosts.
Shared transitions reverse automatically on back/pop.

## Adding motion

1. Pick the closest duration/easing token; do not add a new value for one screen.
2. Use `nudgeyTween`/`nudgeySpring` unless the animation is infinite ambient art.
3. Verify the reduced-motion path (animator scale 0 and the app toggle) and the 200% font path.
4. Add or update a test if the motion encodes state (for example completion reveals or repeated
   celebration suppression).

## Reduced-motion audit

Run `./gradlew motionAudit` to enumerate animated sources:

- every file with `rememberInfiniteTransition` / `infiniteRepeatable` must reference
  `rememberReduceMotion` or `LocalReduceMotion`;
- every file with `AnimatedVisibility`, `AnimatedContent`, `Crossfade` or
  `animate*AsState` must use `motionDuration`, `nudgeyTween`, `nudgeySpring` or a reduced-motion
  branch.

The Android `rememberReduceMotion` also observes both animator scales, so changing the system
setting updates the UI without restarting the app.
