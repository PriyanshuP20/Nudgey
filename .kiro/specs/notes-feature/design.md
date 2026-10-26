# Design — Notes (offline)

> Steering: `structure.md`, `ui.md`, `persistence.md`, `di-and-platform.md`, `navigation.md`,
> `auth-and-privacy.md`, `testing.md`.

## Context

Notes is a **local-only** feature: no `:core:network` or auth dependency. It demonstrates the standard
data → domain → UI flow with `ApiState`, SQLDelight reactive reads, Koin DI, navigation, and a gated
deep link.

## Domain (`:core:domain`)

```kotlin
data class Note(
    val id: Long,
    val title: String,
    val body: String,
    val updatedAtEpochSeconds: Long,
)

interface NoteRepository {
    fun observeNotes(): Flow<ApiState<List<Note>>>
    suspend fun addNote(title: String, body: String): ApiState<Unit>
    suspend fun deleteNote(id: Long): ApiState<Unit>
}

class ObserveNotesUseCase(private val repository: NoteRepository) {
    operator fun invoke(): Flow<ApiState<List<Note>>> = repository.observeNotes()
}

class AddNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(title: String, body: String): ApiState<Unit> =
        if (title.isBlank() && body.isBlank()) {
            AppError.Unknown().asError() // validation surfaced by the ViewModel
        } else {
            repository.addNote(title.trim(), body.trim())
        }
}
```

## Data

### Local (`:core:database`)

```sql
-- Note.sq
CREATE TABLE note (
    id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    body TEXT NOT NULL,
    updatedAtEpochSeconds INTEGER NOT NULL
);

selectAll:
SELECT * FROM note ORDER BY updatedAtEpochSeconds DESC;

insertNote:
INSERT INTO note(title, body, updatedAtEpochSeconds) VALUES (?, ?, ?);

deleteById:
DELETE FROM note WHERE id = ?;
```

- New table → no migration file required for v1.
- Reactive reads: `noteQueries.selectAll().asFlow().mapToList(dispatchers.io)`.

### Repository (`:core:data`)

```kotlin
class NoteRepositoryImpl(
    private val local: NoteLocalDataSource,
) : NoteRepository {

    override fun observeNotes(): Flow<ApiState<List<Note>>> =
        local.observeNotes()
            .map<List<Note>, ApiState<List<Note>>> { it.asSuccess() }
            .catch { emit(AppError.Storage(it).asError()) }

    override suspend fun addNote(title: String, body: String): ApiState<Unit> = try {
        local.addNote(title, body, nowEpochSeconds())
        Unit.asSuccess()
    } catch (t: Throwable) {
        AppError.Storage(t).asError()
    }

    override suspend fun deleteNote(id: Long): ApiState<Unit> = try {
        local.deleteNote(id)
        Unit.asSuccess()
    } catch (t: Throwable) {
        AppError.Storage(t).asError()
    }
}
```

Mappers (`NoteEntity`/`Note` → domain) live in `core:data/mapper/NoteMappers.kt`.

## UI (`:feature:notes`)

- `NotesViewModel` exposes `StateFlow<ApiState<List<Note>>>` plus UI-only editor state:
  ```kotlin
  data class NoteEditorState(val title: String = "", val body: String = "", val isVisible: Boolean = false)
  ```
  Editor text is transient UI state (allowed); persisted list state comes from `ApiState`.
- `NotesScreen(viewModel = koinViewModel())` collects with `collectAsStateWithLifecycle` and delegates
  to stateless `NotesContent`, which renders:
  - `LoadingState()` for `Idle`/`Loading`
  - `ErrorState(error.message, onRetry)` for `Error`
  - `EmptyState("No notes yet")` for empty `Success`
  - `LazyColumn` of `Card`s for non-empty `Success`
- Uses only `MaterialTheme.colorScheme/typography` and shared state views. A `FloatingActionButton`
  opens an `AlertDialog` with title/body fields.
- Analytics: `analytics.logEvent("note_created", mapOf("length_bucket" to bucket))` — no content.

## DI (Koin)

```kotlin
// :core:data/di/NotesDataModule.kt
val notesDataModule: Module = module {
    single<NoteLocalDataSource> { NoteLocalDataSourceImpl(get(), get()) }
    single<NoteRepository> { NoteRepositoryImpl(get()) }
}

// :feature:notes/di/NotesFeatureModule.kt
val notesFeatureModule: Module = module {
    factoryOf(::ObserveNotesUseCase)
    factoryOf(::AddNoteUseCase)
    factoryOf(::DeleteNoteUseCase)
    viewModelOf(::NotesViewModel)
}

// :app/.../di/AppModules.kt
val appModules = listOf(/* … */ notesDataModule, notesFeatureModule)
```

## Feature flag

- Add `NOTES("feature.notes", defaultValue = false, "Offline notes")` to `Feature`.
- Gate the bottom-nav item, the `notes` route/deep link, and the add/delete use cases behind
  `Feature.NOTES` (defense in depth). The debug flag switch in Settings enables it locally.

## Navigation & deep links

- `AppRoute.Notes = AppRoute("notes")`.
- `:app` `SampleApp.kt`: add a `NavigationBarItem` + `composable(AppRoute.Notes.route) { NotesScreen() }`.
- Deep link: add `"notes" -> DeepLinkTarget(AppRoute.Notes.route)` in `DefaultDeepLinkResolver` and
  `<data android:scheme="sample" android:host="notes" />` in the manifest.
- Consumption only happens in the authenticated main scaffold (gated).

## Auth & permissions

- No auth required. In `provider`/`on_device` modes the feature is available after login; in `open`
  mode immediately. No permissions.

## Telemetry (no PII)

- `note_created` with `length_bucket`.
- `note_deleted`.
- Storage failures → `crashReporter.recordException(t, mapOf("screen" to "notes"))`.

## Localization

- Add Notes keys (`notes_title`, `notes_empty`, `notes_add`, `notes_delete`, `notes_save`) to
  `values`, `values-hi`, and `values-es` in `:core:localization`.
- Use `stringResource` for all UI text; no literals in `NotesScreen`/`NotesContent`.
- Errors are mapped from `AppError` to localized strings at the UI edge.

## Testing

- `:core:data` `NoteRepositoryImplTest` with a fake `NoteLocalDataSource`:
  - observe emits `Success`; write failure → `AppError.Storage`.
- `:feature:notes` `NotesViewModelTest`: loading → success; add/delete update state.
- No new mode-dependent bindings → no new Koin `verify()` required, but keep the existing auth one.

## Risks / rollout

- SQLDelight schema addition is additive; no migration risk for v1.
- `nowEpochSeconds()` must come from a clock abstraction if it becomes time-sensitive; for now use a
  small `Clock` interface bound in DI or a platform `expect`-free helper (interface + DI).
