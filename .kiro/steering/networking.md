---
inclusion: fileMatch
fileMatchPattern: "**/core/network/**,**/core/data/**"
---
# Networking Steering

All HTTP goes through the shared Ktor client. Networking already handles Bearer auth, token refresh,
auto-logout, retry/backoff, timeouts, and debug-only logging.

## Rules

1. **Never create an `HttpClient` outside `:core:network`.** Inject the singleton `HttpClient`.
2. **Never set `Authorization` manually.** `TokenProvider` + the Ktor Bearer plugin attach/refresh it.
3. **Base URL comes from `NetworkConfig`** (`BuildConfig.API_BASE_URL`). Never hardcode a URL.
4. **API classes** live in `core:network/api`, take `HttpClient` + `baseUrl`, and return **DTOs**.
5. **DTO → domain mapping** lives in `core:data/mapper`. DTOs never leak to features.
6. **Repositories return `ApiState<T>`.** Catch failures into `AppError` subtypes; never throw across
   layers.
7. **Do not add per-call retry loops.** `HttpRequestRetry` + Bearer refresh already cover transient
   failures and `401`.
8. Logging is enabled only when `AppEnvironment.debug` (no tokens/PII in logs).

## Adding an endpoint

```kotlin
// :core:network — dto
@Serializable data class OrderDto(val id: Long, val total: Double)

// :core:network — api
class OrderApi(private val client: HttpClient, private val baseUrl: String) {
    suspend fun getOrders(): List<OrderDto> = client.get("$baseUrl/orders").body()
}

// :core:network — di
single { OrderApi(client = get(), baseUrl = get<NetworkConfig>().baseUrl) }
```

```kotlin
// :core:data — mapper
fun OrderDto.toDomain() = Order(id = id, total = total)

// :core:data — data source
class OrderRemoteDataSourceImpl(private val api: OrderApi, private val dispatchers: AppDispatchers) {
    suspend fun getOrders(): List<Order> = withContext(dispatchers.io) {
        api.getOrders().map { it.toDomain() }
    }
}

// :core:data — repository
override suspend fun refresh(): ApiState<Unit> = try {
    local.saveOrders(remote.getOrders())
    Unit.asSuccess()
} catch (t: Throwable) {
    AppError.Network(t).asError()
}
```

## Anti-patterns

- ❌ `HttpClient(OkHttp)` inside a feature or repository.
- ❌ `header("Authorization", "Bearer …")` by hand.
- ❌ `baseUrl = "https://…"` hardcoded.
- ❌ throwing `IOException` up to the ViewModel.
- ❌ returning DTOs from a repository.
