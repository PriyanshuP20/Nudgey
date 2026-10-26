---
inclusion: fileMatch
fileMatchPattern: "**/src/commonTest/**,**/src/test/**,**/src/androidHostTest/**"
---
# Testing Steering

## Layers

| What | Where | Tools |
|---|---|---|
| Rules / mappers / use cases | `core:*/src/commonTest` | `kotlin.test` |
| Repositories / data sources | `core:data/src/commonTest` | fakes + `kotlinx-coroutines-test` |
| ViewModels | `feature:*/src/commonTest` | fakes + Turbine (add when needed) |
| DI graph | `core:*/src/commonTest` | `koin-test` `verify()` |
| Compose UI | `*/src/commonTest` | `compose.uiTest` (add when needed) |

Host tests are enabled by the `samplecodebase.kmp.library` convention plugin (`withHostTest {}`).

## Rules

1. **No Android framework in `commonTest`.** Use fakes for interfaces; inject `AppDispatchers`.
2. **Test the contract, not the implementation.** Repositories return `ApiState`; assert on
   `Success`/`Error`.
3. **Every mode-dependent DI graph gets a `verify()` test** (see `AuthModuleTest`).
4. **Fakes over mocks.** Small hand-written fakes are preferred; keep them in the test source set.
5. **Deterministic coroutines**: `runTest` + `UnconfinedTestDispatcher` (or a `TestDispatchers`
   implementation of `AppDispatchers`).
6. **Name tests by behaviour**: `signInFailureReturnsTypedError`.
7. **Do not test the framework** (Ktor, SQLDelight internals); test your wiring.

## Example — repository

```kotlin
@Test
fun refreshFailureMapsToNetworkError() = runTest {
    val repository = PostRepositoryImpl(
        remote = FakeRemoteDataSource(error = IllegalStateException("boom")),
        local = FakeLocalDataSource(),
    )

    val result = repository.refresh()

    assertIs<AppError.Network>(assertIs<ApiState.Error>(result).error)
}
```

## Example — DI graph

```kotlin
@Test
fun providerModeGraphIsValid() {
    val graph = module {
        includes(authModule(AuthMode.PROVIDER), module {
            single<AuthProvider> { FakeProvider() }
            single<SessionStore> { FakeStore() }
            single<AppDispatchers> { TestDispatchers() }
        })
    }
    graph.verify()
}
```

## Commands

```bash
./gradlew :core:auth:testAndroidHostTest
./gradlew :core:data:testAndroidHostTest
./gradlew :core:navigation:testAndroidHostTest
./gradlew :core:featureflags:testAndroidHostTest
./gradlew :core:localization:testAndroidHostTest
./gradlew :app:testDebugUnitTest
```

## Do / Don't

- ✅ assert `ApiState.Success` / typed `AppError`
- ❌ asserting on private implementation details
- ✅ a fake provider/store for auth
- ❌ instantiating Firebase, Ktor engines, or SQLite drivers in `commonTest`
