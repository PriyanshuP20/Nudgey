# Design — {{Feature Name}}

> Read the relevant steering docs first: `structure.md`, `ui.md`, `networking.md`, `persistence.md`,
> `di-and-platform.md`, `navigation.md`, `auth-and-privacy.md`, `testing.md`.

## Context

<!-- How does this fit the existing architecture? What already exists that we reuse? -->

## Domain (`:core:domain`)

```kotlin
data class {{Entity}}(/* … */)

interface {{Name}}Repository {
    fun observe{{Entity}}s(): Flow<ApiState<List<{{Entity}}>>>
    suspend fun refresh(): ApiState<Unit>
}

class Observe{{Entity}}sUseCase(private val repository: {{Name}}Repository) {
    operator fun invoke() = repository.observe{{Entity}}s()
    suspend fun refresh() = repository.refresh()
}
```

## Data (`:core:network` · `:core:database` · `:core:data`)

- **Remote**: `{{Name}}Api(client, baseUrl)` → `{{Entity}}Dto` (mapped in `:core:data/mapper`).
- **Local**: `{{Entity}}.sq` table + reactive `selectAll` query.
- **Repository**: `{{Name}}RepositoryImpl(remote, local)` returning `ApiState`; failures mapped to
  `AppError.Network/Storage`.
- **Migration**: {{none (new table) / `1.sqm` …}}

## UI (`:feature:<name>` + `:core:designsystem`)

- Screen is stateless: `{{Name}}Screen(state, callbacks)`; `{{Name}}Content` renders
  `ApiState<List<{{Entity}}>>` with shared `LoadingState` / `EmptyState` / `ErrorState`.
- Theme: `MaterialTheme.colorScheme/typography` only.
- Shared components reused: {{list}}.

## State (MVVM)

```kotlin
class {{Name}}ViewModel(private val useCase: Observe{{Entity}}sUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow<ApiState<List<{{Entity}}>>>(ApiState.Idle)
    val uiState: StateFlow<ApiState<List<{{Entity}}>>> = _uiState.asStateFlow()
}
```

## DI (Koin)

- `:core:data` → `{{name}}DataModule` (`single<{{Name}}Repository>`).
- `:feature:<name>` → `{{name}}FeatureModule` (`factoryOf(usecase)`, `viewModelOf(vm)`).
- `:app` `appModules` += feature module; platform bindings unchanged.

## Feature flag

- `Feature.{{NAME}}` in `:core:featureflags` (default **off**).
- Gated at: navigation entry, route/deep link, use case (defense in depth).
- Debug overrides available in Settings (debug build).

## Navigation & deep links

- Route: `AppRoute.{{Name}}` in `:core:navigation`.
- NavHost entry in `:app/SampleApp.kt`.
- Deep link (optional): host `{{host}}` in `DefaultDeepLinkResolver` + manifest `<data>`.

## Auth & permissions

- {{requires auth? how does the gate behave?}}

## Telemetry (no PII)

- Events: `{{event}}` with `{{params}}`.
- Errors: `crashReporter.recordException` with `mapOf("screen" to "…")` only.

## Localization (mandatory)

- New keys (all locales): {{keys}}
- Plurals/format: {{pluralStringResource / stringResource(args)}}
- Errors: map typed `AppError`/`AuthError` to `Res` strings at the UI edge (no raw `.message` in new UI).
- No literal UI text; key-parity and hardcoded-text CI checks must pass.

## Testing

- `:core:data` — repository success/error/cache.
- `:feature:<name>` — ViewModel state transitions.
- Koin `verify()` if new mode-dependent bindings.
- Compose test (optional) for the primary flow.

## Risks / rollouts

- {{risk + mitigation}}
- {{flag / staged rollout}}
