# Tasks — Notes (offline)

## 1. Domain

- [ ] `Note` entity in `:core:domain/model`.
- [ ] `NoteRepository` contract returning `ApiState`.
- [ ] `ObserveNotesUseCase`, `AddNoteUseCase`, `DeleteNoteUseCase`.
- [ ] Unit test validation (blank note rejected).

## 2. Data

- [ ] `Note.sq` in `:core:database` (table + `selectAll`/`insertNote`/`deleteById`).
- [ ] `NoteMappers` in `:core:data/mapper`.
- [ ] `NoteLocalDataSource` + impl (reactive read, IO writes).
- [ ] `NoteRepositoryImpl` mapping failures to `AppError.Storage`.
- [ ] `notesDataModule` in `:core:data`.
- [ ] `NoteRepositoryImplTest` (observe, add, delete, storage error).

## 3. UI

- [ ] Add `NotesViewModel` exposing `StateFlow<ApiState<List<Note>>>` + editor state.
- [ ] Add `NotesScreen`/`NotesContent` using `LoadingState` / `EmptyState` / `ErrorState` and theme tokens.
- [ ] Add all Notes strings to **every** `values-*` catalog and use `stringResource` (no literals).
- [ ] Add-note `AlertDialog` and delete action.
- [ ] `notesFeatureModule` (`viewModelOf`, `factoryOf`).
- [ ] `NotesViewModelTest`.

## 4. Navigation

- [ ] Add `NOTES("feature.notes", defaultValue = false, …)` to `Feature`.
- [ ] Add `AppRoute.Notes`.
- [ ] Gate the nav item/route by `Feature.NOTES` (redirect when disabled).
- [ ] Add `NavigationBarItem` + `composable` in `:app`.
- [ ] Add `notes` host to `DefaultDeepLinkResolver` + manifest `<data>`.
- [ ] Register `notesDataModule` + `notesFeatureModule` in `:app` `appModules`.

## 5. Telemetry

- [ ] `note_created` with `length_bucket` (no content).
- [ ] `note_deleted`.
- [ ] Storage error → `CrashReporter.recordException` with `screen = notes`.

## 6. Verification

- [ ] `./gradlew :app:assembleDebug`
- [ ] `./gradlew :core:data:testAndroidHostTest`
- [ ] `./gradlew :feature:notes:testAndroidHostTest`
- [ ] `./gradlew :core:notes:compileKotlinIosSimulatorArm64` (if new shared module)
- [ ] Manual: add/delete persists across relaunch; `adb shell am start -a android.intent.action.VIEW -d "sample://notes"`
