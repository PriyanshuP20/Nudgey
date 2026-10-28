---
inclusion: fileMatch
fileMatchPattern: "**/core/navigation/**,**/app/**"
---
# Navigation & Deep Links Steering

## Rules

1. **Routes are centralized** in `core:navigation` `AppRoute`. Features never own routes.
2. **The NavHost lives in `:app`** (`NudgeyApp.kt`). Features expose plain composables.
3. **Every external entry point is gated.** Intents and notification taps go through
   `DeepLinkController` → `DeepLinkResolver` (whitelist + `DeepLinkGate`). Never parse URIs in a screen
   or call `navigate()` from a notification/`Intent` directly.
4. **Deep links are only consumed when authenticated** (the main scaffold is the only consumer).
5. **Declare deep links in two places**: the Android manifest intent-filter and
   `DefaultDeepLinkResolver` allowed hosts.
6. **Bottom-navigation destinations are locked.** Keep the order **Home, Missions, Progress,
   Settings**. Do not add, remove, reorder, rename, or redirect a bottom-nav destination, or change
   its selected/visible behavior, without **explicit user permission**. See
   [`ui.md`](ui.md#bottom-navigation).

## Adding a destination

```kotlin
// :core:navigation
sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Orders : AppRoute("orders")
}

// :app NudgeyApp.kt
composable(AppRoute.Orders.route) { OrdersScreen() }
```

## Adding a deep link

```kotlin
// :core:navigation/DefaultDeepLinkResolver.kt
val target = when (host) {
    "home" -> DeepLinkTarget(AppRoute.Home.route)
    "orders" -> DeepLinkTarget(AppRoute.Orders.route)
    else -> return DeepLinkResolution.Unknown
}
```

```xml
<!-- app/src/main/AndroidManifest.xml -->
<data android:scheme="nudgey" android:host="orders" />
```

Gate it:

```kotlin
DefaultDeepLinkResolver(gate = DeepLinkGate { target -> userCanAccess(target) })
```

## Do / Don't

- ✅ `navController.navigate(AppRoute.Orders.route)`
- ❌ `navController.navigate("orders/${id}")` string-building scattered across features
- ✅ `DeepLinkController.handle(intent?.data?.toString())`
- ❌ `navController.handleDeepLink(intent)` bypassing the gate
- ✅ pass arguments via `navArgument` + a typed destination contract
- ❌ storing navigation state in a singleton or ViewModel ad hoc
