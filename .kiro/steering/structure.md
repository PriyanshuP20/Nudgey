---
inclusion: always
---
# Structure Steering

## Module map

```
:app                         Android shell: Application, MainActivity, Koin graph, NavHost
:core:common                 ApiState, AppError, TokenProvider, AppDispatchers, AppEnvironment, NetworkConfig
:core:domain                 entities, repository contracts, use cases (pure Kotlin)
:core:network                Ktor client, API classes, DTOs
:core:database               SQLDelight schema + DatabaseDriverFactory
:core:data                   repository implementations, data sources, mappers
:core:designsystem           AppTheme, colors, shared components
:core:navigation             routes + gated DeepLinkResolver
:core:notification           NotificationService (interface)
:core:auth                   auth seam (AuthProvider), AuthRepository, session/local stores
:core:analytics              AnalyticsService, CrashReporter, TelemetryMode
:core:analytics-firebase     Firebase implementations (Android)
:core:featureflags           typed Feature flags, provider seam, local cache/overrides/evaluator
:core:localization           Compose Resources catalogs + runtime locale controller/provider
:feature:*                   screen + ViewModel + feature Koin module
```

## Dependency direction (must hold)

```
feature:*  → core:common | core:domain | core:designsystem | core:navigation | core:auth | core:analytics
core:data  → core:common | core:domain | core:network | core:database
core:auth  → core:common
core:domain→ core:common
core:featureflags → core:common
core:localization → (Compose Resources + platform stores/providers)
others     → core:common (leaf)
```

- `:core:domain` must **never** depend on data/network/database/UI.
- Features must **never** import `:core:data` internals or `:core:network` DTOs.
- `:app` is the only module that knows all feature modules.

## Where does new code go?

| Concern | Module / package |
|---|---|
| Entity / repo contract / use case | `core:domain` |
| API endpoint + DTO | `core:network` |
| SQL query + table | `core:database` (`*.sq`) |
| Repository impl + mapper + data source | `core:data` |
| Theme / reusable component | `core:designsystem` |
| Route / deep-link rule | `core:navigation` |
| New runtime feature flag | `core:featureflags` (`Feature` enum) |
| User-facing string | `core:localization` (`composeResources/values*/strings.xml`) |
| Screen + ViewModel + DI | `feature:<name>` |
| Platform implementation / Koin binding | `:app` `platformModule` (or the module's `androidMain`/`iosMain`) |

## Platform code

Use **interface + implementation + DI**, never `expect`/`actual`:

```kotlin
// commonMain
interface ClipboardService { fun copy(text: String) }

// androidMain
class AndroidClipboardService(context: Context) : ClipboardService { /* ... */ }

// :app platformModule
single<ClipboardService> { AndroidClipboardService(androidContext()) }
```

If no iOS implementation is needed yet, provide a no-op iOS class (see `IosNotificationService`) so the
shared graph still compiles.
