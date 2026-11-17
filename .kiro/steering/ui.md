---
inclusion: fileMatch
fileMatchPattern: "**/core/designsystem/**,**/feature/**"
---
# UI / Design System Steering

All UI is **Compose Multiplatform + Material 3**. Features must look and behave like the rest of the app.

## Non-negotiables

1. **Never hardcode colors.** Use `MaterialTheme.colorScheme.primary/surface/error/onSurface…`.
2. **Never hardcode typography.** Use `MaterialTheme.typography.titleMedium/bodyMedium/labelMedium`.
3. **Never hardcode user-facing strings.** Every label, message, button, content description and
   notification copy must come from `:core:localization` via `stringResource(Res.string.key)` (or
   `getString` outside composition). A literal is a blocking review finding; see
   [`localization.md`](localization.md).
4. **Never create a theme inside a feature.** `AppTheme` is applied once in `MainActivity`.
5. **Theme selection comes from the shared theme controller** (`:core:designsystem`):
   `System` follows the device (White on light OS, Dark on dark OS), and `Forest` (default), `Ocean`,
   `White`, and `Dark` are explicit. The choice persists via `ThemeStore`. Never keep a feature-local
   theme flag or a second theme.
6. **Never render `error.message`.** Map typed `AppError`/`AuthError` values to localized resources at
   the UI edge (`error_generic`, `error_network`, `error_invalid_credentials`, …). `.message` exists
   only as a non-UI fallback.
7. **Reuse shared state views**: `LoadingState`, `EmptyState`, `ErrorState` from
   `:core:designsystem` (`component/StateViews.kt`).
8. **UI is stateless.** Render an immutable state and emit callbacks. No business logic in composables.
9. **State comes from the ViewModel** (`collectAsStateWithLifecycle`), never `remember { mutableStateOf(...) }`
   for server/domain data.
10. **Icons** come from `material-icons-core` only (`Icons.Default.Home/Settings/Refresh/...`) — no
    custom icon libraries.
11. **Accessibility**: every `Icon` needs `contentDescription` (or `null` if decorative); touch targets
    ≥ 48.dp; text must scale; support RTL (`start`/`end`, not left/right).

## Locked components

### Bottom navigation

The floating bottom navigation bar is an approved, **locked** product contract.

- Component: [`NudgeyBottomNavigationBar.kt`](../../core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/component/NudgeyBottomNavigationBar.kt).
- App wiring and destinations: [`NudgeyApp.kt`](../../app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt).
- Current destinations, in order: **Home, Missions, Progress, Settings**.
- Locked surface: geometry, dimensions, spacing, colors, typography, selected bubble, icons, labels,
  badges, animation, touch/accessibility behavior, visibility rules, and route wiring.
- Any UI, UX, styling, or code-logic change to this component or its app wiring requires
  **explicit user permission**. A feature task that merely says “reuse the existing navigation” is
  not permission. Do not change it as a side effect, cleanup, or refactor.
- The component-local `NavColors` and sizing values are part of the approved contract and are
  intentionally colocated in that file. This is the sole sanctioned exception to the global
  no-hardcoded-color/typography rules and must not be generalized or copied elsewhere.

## Screen pattern

```kotlin
@Composable
fun OrdersScreen(
    modifier: Modifier = Modifier,
    viewModel: OrdersViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrdersContent(state, onRetry = viewModel::refresh, modifier = modifier)
}

@Composable
private fun OrdersContent(
    state: ApiState<List<Order>>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(Res.string.orders_title)) }) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (state) {
                ApiState.Idle, ApiState.Loading -> LoadingState()
                is ApiState.Error -> ErrorState(
                    message = state.error.localizedMessage(),
                    onRetry = onRetry,
                )
                is ApiState.Success -> if (state.data.isEmpty()) {
                    EmptyState(stringResource(Res.string.orders_empty)) // add the key to every locale
                } else {
                    OrderList(state.data)
                }
            }
        }
    }
}
```

## Spacing & shape

- Spacing scale: `4, 8, 12, 16, 24, 32` dp. Use `Modifier.padding`, `Arrangement.spacedBy`.
- Prefer `Card`, `ListItem`, `Scaffold`, `NavigationBar`, `TopAppBar` from Material 3.
- `TopAppBar` requires `@OptIn(ExperimentalMaterial3Api::class)`.

## Do / Don't

- ✅ `color = MaterialTheme.colorScheme.error`
- ❌ `color = Color(0xFFB3261E)`
- ✅ state hoisted; callbacks passed down
- ❌ composable calling a repository or launching network work directly
- ✅ `LoadingState()` / `ErrorState(...)`
- ❌ re-implementing spinners/error layouts per screen
- ✅ previews wrapped in `AppTheme`
- ❌ adding a second theme or a parallel color palette
- ✅ `Text(stringResource(Res.string.nav_home))` and `contentDescription = stringResource(...)`
- ❌ `Text("Home")`, `contentDescription = "Home"`, or a key added only to the default locale
