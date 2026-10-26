# Tasks — {{Feature Name}}

> Work top-down. Tick as you go. Each task should be a reviewable commit.

## 1. Domain

- [ ] Add `{{Entity}}` to `:core:domain/model`.
- [ ] Add `{{Name}}Repository` contract (returns `ApiState`).
- [ ] Add `Observe{{Entity}}sUseCase` (+ tests if rules are non-trivial).

## 2. Data

- [ ] Add `{{Entity}}Dto` + `{{Name}}Api` in `:core:network` (uses injected `HttpClient` + `NetworkConfig.baseUrl`).
- [ ] Add `{{Entity}}.sq` + queries in `:core:database` (migration if needed).
- [ ] Add mapper(s) in `:core:data/mapper`.
- [ ] Implement remote/local data sources + `{{Name}}RepositoryImpl`.
- [ ] Bind repository in the data Koin module.
- [ ] Tests: success, typed error, cached read.

## 3. UI

- [ ] Add shared components to `:core:designsystem` (only if reusable).
- [ ] Add `{{Name}}ViewModel` exposing `StateFlow<ApiState<…>>`.
- [ ] Add stateless `{{Name}}Screen`/`{{Name}}Content` using theme tokens + state views.
- [ ] Add feature Koin module (`viewModelOf`).
- [ ] Accessibility: content descriptions, touch targets, RTL.

## 4. Navigation

- [ ] Add `Feature.{{NAME}}` to `:core:featureflags` (default off).
- [ ] Gate the nav item/route by the flag (and redirect when disabled).
- [ ] Add `AppRoute.{{Name}}`.
- [ ] Add NavHost `composable(...)` in `:app`.
- [ ] (Optional) Add gated deep link host + manifest `<data>`.
- [ ] Register feature module in `:app` `appModules`.

## 5. Localization (mandatory)

- [ ] Add every new key to `composeResources/values/strings.xml`.
- [ ] Add the same keys to **every** `values-*` catalog (parity must pass; English placeholder is
      acceptable until translated).
- [ ] Use `stringResource`/`getString` for all labels, buttons, errors, empty states,
      `contentDescription`, notifications, and permission copy — no literals.
- [ ] Map typed `AppError`/`AuthError` to `Res` strings at the UI edge.
- [ ] Verify the screen in at least two languages (Settings → Language).

## 6. Telemetry

- [ ] Log `{{event}}` (no PII).
- [ ] Non-fatal errors via `CrashReporter` with non-sensitive context.

## 7. Verification

- [ ] `./gradlew :app:assembleDebug`
- [ ] `./gradlew :core:data:testAndroidHostTest` (and feature tests)
- [ ] `./gradlew :core:localization:testAndroidHostTest`
- [ ] Key parity green (CI) and no hardcoded UI text
- [ ] Koin `verify()` if bindings are mode-dependent
- [ ] iOS compile of touched shared modules
- [ ] Update `design.md` if implementation diverged
