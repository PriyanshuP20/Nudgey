---
inclusion: fileMatch
fileMatchPattern: "**/di/**,**/*Module.kt,**/*Application.kt"
---
# DI & Platform Services Steering

Koin is the only DI framework. Abstractions live in common modules; implementations are bound per
platform.

## Rules

1. **Each module owns its bindings** in `<module>/src/commonMain/.../di/<Name>Module.kt`.
2. **Platform implementations are bound in the app shell** (`app/.../di/AppModules.kt`
   `platformModule`). The iOS shell would bind the iOS equivalents.
3. **Features use constructor injection** (`viewModelOf`, `factoryOf`). No `get()` inside composables
   except `koinViewModel()` / `koinInject()` at the composition edge.
4. **Lifetimes**: `single` for clients/repositories/stores; `factory` for stateless use cases;
   `viewModelOf` for ViewModels.
5. **Config objects** (`AppEnvironment`, `NetworkConfig`, `AuthMode`, `TelemetryMode`) are bound by the
   app and consumed as interfaces/values by common code.
6. **Every graph must be verifiable**: add/keep a Koin `verify()` test for mode-dependent graphs.

## Module pattern

```kotlin
// :core:orders/di/OrdersModule.kt
val ordersModule: Module = module {
    single<OrderRepository> { DefaultOrderRepository(get(), get(), get()) }
    factoryOf(::ObserveOrdersUseCase)
}

// :feature:orders/di/OrdersFeatureModule.kt
val ordersFeatureModule: Module = module {
    viewModelOf(::OrdersViewModel)
}
```

```kotlin
// :app/.../di/AppModules.kt
private val platformModule: Module = module {
    single { AppEnvironment(BuildConfig.DEBUG) }
    single { NetworkConfig(AppConfig.apiBaseUrl) }
    single<AppDispatchers> { AndroidAppDispatchers() }
    single<HttpClientProvider> { AndroidHttpClientProvider() }
    single<DatabaseDriverFactory> { AndroidDatabaseDriverFactory(androidContext()) }
    single<NotificationService> { AndroidNotificationService(androidContext()) }

    // Feature flags: provider seam + platform cache/overrides.
    single<FeatureFlagProvider> { InMemoryFeatureFlagProvider() }
    single<FeatureFlagLocalStore> { SharedPreferencesFeatureFlagStore(androidContext()) }
}

val appModules = listOf(networkModule, databaseModule, dataModule, navigationModule,
    authModule(AppConfig.authMode), platformModule, /* feature modules */)
```

## Platform capability checklist

1. Interface in a `commonMain` module.
2. Android impl in `androidMain`; iOS impl in `iosMain` (no-op is acceptable initially).
3. Bind in the app `platformModule`.
4. Add a Koin `verify()` or a unit test with fakes.

## Do / Don't

- ✅ `class OrdersViewModel(private val useCase: ObserveOrdersUseCase)`
- ❌ `val repo = KoinPlatform.getKoin().get<OrderRepository>()` inside a ViewModel
- ✅ `single<Foo> { AndroidFoo(androidContext()) }` in the app shell
- ❌ `expect class Foo` / `actual class Foo`
- ✅ `factoryOf(::UseCase)` for cheap stateless objects
- ❌ using `single` for ViewModels
