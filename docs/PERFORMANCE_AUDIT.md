# Scroll and frame-time audit

Device: Samsung SM-X115 (`gta9ins`), Android 15, 800 × 1340 px, 60 Hz, density 213.
Method: `adb shell dumpsys gfxinfo com.littlebridge.nudgey reset`, one or more
`input swipe` flings, then read the summary. The tablet is a low-end 2021 panel, so absolute frame
times are slower than a flagship; the comparison below is before/after on the same device.

## Results

| Surface | Before | After |
| --- | --- | --- |
| Home fling | 65 ms median, 105 ms p99, 2 missed vsync | 38–42 ms median, 73 ms p99, 0 missed vsync |
| Settings fling | 34 ms median, 97 ms p99 | unchanged (static list) |
| Notifications | content fits, no fling | 0 modern janky frames |
| Modern `Janky frames` metric | — | 0% on Home, Settings and Notifications |

`Number High input latency` is high on every run, including a static Settings list; the device's
touch/input pipeline and low-end GPU dominate the legacy frame time. The modern Android jank metric
reports zero deadline misses after the changes.

## Changes

- **Pause ambient art while scrolling.** `HomeScreen` fades out the water/grove/firefly layers and
  pauses the backdrop layer capture while `ScrollState.isScrollInProgress`; they fade back in at rest.
  This removed the largest per-frame cost (animated gradients and particle canvases).
- **Simplified glass during scroll.** `NudgeyGlassEffects.simplified` switches `nudgeyGlassSurface`
  from live backdrop blur/lens to a flat themed tint for the duration of the drag. It is a performance
  hint, not user state, and is reset when Home leaves composition.
- **Removed the redundant global ambient overlay.** Home, Focus, Splash and Tide Garden already own
  their ambience; the shell no longer draws a second full-screen particle canvas over every route.
- **Deferred decorative art.** `NudgeyDeferredArt` waits two frames before composing heavy backdrops
  and skips them on low-RAM devices, with no layout shift.
- **Notification update throttle.** The notification’s remaining time is a countdown `Chronometer`
  rendered by SystemUI, so seconds tick without app wakeups. The service posts every 5 s (10 s paused)
  only for progress/header/copy and keeps `setOnlyAlertOnce`.
- **List hygiene.** Notifications use stable keys, sticky headers, `animateItem()` and a single
  `LazyColumn`; redundant observers are cancelled in `refreshFromPull`.

## Baseline profile status

Not shipped yet. The app has no Baseline Profile Gradle plugin or Macrobenchmark module, and release
signing is supplied only by the protected pipeline (`NUDGEY_RELEASE_STORE_*`), so a release-signed
benchmark APK cannot be produced on this machine. Once those are available:

1. Add `androidx.baselineprofile` 1.5.0 and a `:baselineprofile` `com.android.test` module targeting
   `:app`.
2. Record Startup, Home, Activities, Progress and Notifications journeys with `BaselineProfileRule`.
3. Run `./gradlew :app:generateBaselineProfile` with the signed benchmark build type and commit
   `app/src/main/baseline-prof.txt`.
4. Add `androidx.profileinstaller` so the profile is installed on first run, and include the profile in
   the release verification.

Until then, release builds have no baseline profile; the fixes above are source-level improvements that
do not depend on one.
