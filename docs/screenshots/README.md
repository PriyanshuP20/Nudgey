# Screenshot Registry

Latest verified screenshots of Nudgey screens, captured from the connected device.

Device: LG Wing (LM-F100), Android 13, 1080 x 2460.

| Screen | File | Notes |
|---|---|---|
| Splash | `splash.png` | Custom full-screen splash: leaf background, Mindful Pause icon, “A little more you” |
| Value proposition 1 | `value_props_1.png` | “Less mindless scrolling. More life.” |
| Value proposition 2 | `value_props_2.png` | “Real activities. Real progress.” |
| Value proposition 3 | `value_props_3.png` | “Small changes. A brighter you.” |
| Home | `home.png` | Nudgey home: hero focus card, stats, activity shortcuts, floating nav |
| Focus in progress | `focus_in_progress.png` | Full-screen focus timer, progress ring, optional controls, and quote |
| Focus completed | `focus_completed.png` | Completed focus state with sapling art, real session stats, and Continue |
| Settings | `settings.png` | Settings with appearance, language, notifications, and floating nav |

## Update policy

- One stable file per screen, named `<screen>.png`.
- When a screen changes, replace its existing file with a fresh capture. Do not add dated copies or
  keep superseded images.
- Add a new file when a new screen is developed.
- Capture after installing the current debug build on a physical device.
- Keep the registry table in sync when files are added or renamed.

## Capture commands

```bash
./gradlew :app:installDebug
adb shell am force-stop com.littlebridge.nudgey
adb shell am start -n com.littlebridge.nudgey/.MainActivity
adb exec-out screencap -p > docs/screenshots/splash.png
```

For screens after startup, navigate to the screen, then:

```bash
adb exec-out screencap -p > docs/screenshots/<screen>.png
```

To replay the first-run value-proposition carousel:

```bash
adb shell run-as com.littlebridge.nudgey rm -f shared_prefs/nudgey_onboarding.xml
```
