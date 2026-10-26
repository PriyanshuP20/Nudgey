---
inclusion: fileMatch
fileMatchPattern: "**/*Screen.kt,**/*ViewModel.kt,**/composeResources/**,**/core/localization/**,**/core/designsystem/**"
---
# Localization Steering

> **Merge gate:** every user-facing string added to the app must be multilingual. A PR that adds
> literal UI text (labels, buttons, messages, content descriptions, notification copy, permission
> rationale) is not mergeable. Strings live in `:core:localization` and are accessed through `Res`.

**Exemptions:** debug-only/internal diagnostics (feature-flag keys/descriptions, crash context) and
machine-readable identifiers (route names, analytics keys) are not user-facing and may stay English.

Strings live in **Compose Multiplatform Resources** under
`:core:localization/src/commonMain/composeResources/`. Supported languages are declared once in
`AppLanguage.kt` (`supportedLanguages`); the user selects one in **Settings → Language**.

## Adding new text — required workflow

1. **Add the key** to `composeResources/values/strings.xml` (English default).
2. **Add the same key to every `values-<lang>/strings.xml`** (currently `values-hi`, `values-es`).
   If a translation isn't ready, use the English text as a placeholder and flag it for translation —
   parity must pass.
3. **Use the resource**, never a literal:
   - Composable: `stringResource(Res.string.key)` (arguments/plurals: `stringResource(Res.string.key, arg)` /
     `pluralStringResource(Res.plurals.key, count, count)`).
   - Suspend/non-composable: `getString(Res.string.key)`.
4. **Localize incidental text too**: `contentDescription`, dialog titles, Snackbar messages, empty/error
   states, notification title/body, permission rationale, and accessibility labels.
5. **Run the checks**: `:core:localization:testAndroidHostTest` + key parity (CI) + assemble.
6. **Reviewer**: verify the key exists in **all** locales and no literals were introduced.

## Definition of done (any UI change)

- [ ] No new `Text("…")`, `contentDescription = "…"`, or literal message/title/body strings.
- [ ] Every new key exists in `values` **and** all `values-*` catalogs (parity check green).
- [ ] Plurals/format use `pluralStringResource`/`stringResource(..., args)` (no concatenation).
- [ ] Errors are mapped to localized strings (see below), not raw exception text.
- [ ] Notification/permission/accessibility copy is localized.
- [ ] Verified in at least two languages (Settings → Language) on a device.

## Enforcement

- **CI key parity**: every `values-*` file must contain exactly the keys of `values`.
- **CI hardcoded-text check**: `Text("…")` / `contentDescription = "…"` in UI source sets fails the build.
- **Code review**: a hardcoded string is a blocking finding even if CI misses it.
- Roadmap: add a detekt rule for literal strings in `@Composable`/ViewModel code.

## Usage

```kotlin
import com.littlebridge.samplecodebase.localization.Res
import com.littlebridge.samplecodebase.localization.settings_title
import org.jetbrains.compose.resources.stringResource

Text(stringResource(Res.string.settings_title))

// non-composable (suspend)
val title = getString(Res.string.notification_title)
```

## Errors

New error UI must map typed errors to resources at the UI edge:

```kotlin
@Composable
fun authErrorMessage(error: AppError): String = when (error) {
    AuthError.InvalidCredentials -> stringResource(Res.string.error_invalid_credentials)
    AuthError.EmailInUse -> stringResource(Res.string.error_email_in_use)
    is AppError.Network -> stringResource(Res.string.error_network)
    else -> stringResource(Res.string.error_generic)
}
```

> Existing code still surfaces `AppError.message` in a few places (Home/Login). When you touch those
> screens, migrate them to resource-mapped messages. Do not add new `error.message` usages.

## Runtime switching (wired)

- `LocaleController.current` is a `StateFlow<AppLanguage>` (`null` tag = system).
- `MainActivity` wraps the app: `localeProvider.Provide(language.tag) { AppTheme { SampleApp() } }`.
- Android updates `LocalConfiguration` (Compose Resources re-resolve; navigation state preserved).
- iOS updates `AppleLanguages` and forces recomposition.
- The choice persists via `LanguageStore`.

## Adding a language

1. Create `composeResources/values-<tag>/strings.xml` with **every** key.
2. Add `AppLanguage(tag = "<tag>", displayName = "<native name>")` to `supportedLanguages`.
3. Run the parity check and verify on device.

## Do / Don't

- ✅ `stringResource(Res.string.nav_home)`
- ❌ `Text("Home")`
- ✅ `getString(Res.string.notification_body)`
- ❌ `"Notifications are working"` in a ViewModel/service
- ✅ add keys to `values`, `values-hi`, `values-es`
- ❌ add a key only to `values`
- ✅ `stringResource(Res.string.items, count)` / `pluralStringResource(...)`
- ❌ `"$count items"` string interpolation
- ✅ localize `contentDescription`
- ❌ English-only accessibility labels
