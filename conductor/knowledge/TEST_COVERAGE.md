# Test Coverage Inventory — Comiqueta

Per-module test inventory. Counts are `*.kt` files hosting `@Test` methods — each file may host many, so this is a structural map, not a method count. IDE-generated `ExampleUnitTest` / `ExampleInstrumentedTest` placeholders are excluded from the counts and called out in Notes.

**Last verified:** 2026-12-10

| Module | JVM test files | Instrumented test files | Notes |
|---|---|---|---|
| `:app` | 0 | 0 | Only the two IDE placeholders (`ExampleUnitTest`, `ExampleInstrumentedTest`). `MyApplication` bootstrap and AdMob/UMP consent wiring in `MainActivity` are untested. |
| `:core` | 14 | 3 | JVM: `EnqueueSafFolderScanWorkerUseCaseTest`, `ScannedComicsSavingTest` (a cancelled save stops the scan instead of being reported), `LogChunkerTest`, `ComicFileTypeTest` (which files the library indexes), the comic reader's four (KI-07): `ComicPageOrderTest`, `ComicInfoParserTest`, `PageSamplingTest`, `ComicArchiveReaderTest` (every archive format, the RAR one from the committed fixture `resources/archive/pages.cbr`), the reading progress's two (KI-08): `ComicsDaoReadingProgressTest` (Room on Robolectric, FTS4 included: which writer owns which column, one search row per comic) and `UpdateComicProgressUseCaseTest`, and the folder and library seams the domain boundary runs through: `ComicsFolderRepositoryTest` (Robolectric: a taken folder keeps read and write access on that URI and is listed as its string, a released one is gone, access already held at start is listed), `MonitoredFolderUseCasesTest`, `ClearLibraryUseCaseTest` and `UpdateComicCoverUseCaseTest`. Instrumented: `SafFolderScanWorkerTest` (an invalid folder fails the scan with its message; built through a `WorkerFactory`, because the worker is Hilt-built), `ComicDocumentReaderTest` (PDF rendering, covers, page counts and decoded pages of CBZ, CB7 and CBT) and `ComicDatabaseMigrationTest` (`MigrationTestHelper` against `schemas/`, every step to version 3). Placeholder excluded. **`CategoryDao`, the rest of `ComicsDao`, `ComicsRepository` and `CoverUtils` have no tests.** |
| `:feature-home` | 6 | 2 | JVM: `HomeViewModelTest` (with: a new search lets go of the previous query, and a reload is not reported as a failure), `GetPaginatedComicsUseCaseTest`, `LoadCategoriesUseCaseTest`, `HomeBottomBarGeometryTest`, and the reading position's two (KI-08): `ReadingPositionTest` and `ComicListItemTest` (Compose on Robolectric) (green via `:feature-home:testDebugUnitTest`). Instrumented: `HomeBottomAppBarTest` (5/5 green) and `HomeScreenTest` (green) on Moto G100. Placeholder `ExampleInstrumentedTest` still fails (`featuresettings` vs `home.test`) and is excluded. |
| `:feature-viewer` | 7 | 1 | JVM: `ViewerViewModelTest`, `ViewerViewModelCoverTest` (Robolectric: a page set as cover is saved under `filesDir/covers` and recorded through `UpdateComicCoverUseCase`; an undecodable page changes no cover), `ViewerViewModelCancellationTest` (Robolectric: leaving the viewer mid-cover, mid-thumbnail or while its preload setting is read reports nothing), and the reading progress's four (KI-08): `ReadingProgressRecorderTest` (the dwell on virtual time), `ViewerViewModelReadingProgressTest`, `ViewerScreenResumeTest` (Compose on Robolectric). Instrumented: `ViewerZoomPanGestureTest` (which gesture zooms, which pans and which turns the page). Placeholder excluded. **The zoom clamping and NaN guard behind KI-01 and KI-02 have no regression test** — both were fixed without a pinning test, which `CORE_RULES §12` now forbids for future fixes, and the gesture suite pins only the routing. |
| `:feature-settings` | 2 | 0 | `SettingsViewModelTest` (on Robolectric, because the folder list is parsed back into `Uri`s: a picked folder, a removed folder and a library clear each go through their use case, the clear only after the confirmation; leaving the screen while the folders load or the preload count is saved reports nothing) and `SettingsScreenFolderPickTest` (Compose on Robolectric, with a fake `ActivityResultRegistry` answering the folder picker: the picked folder reaches `AddMonitoredFolderUseCase` and the screen keeps no access of its own). Placeholder excluded. |
| `:feature-categories` | 1 | 0 | `CategoriesViewModelCancellationTest`: leaving the screen mid-save, mid-delete or mid-delete-by-id reports nothing. Placeholder excluded; the rest of `CategoriesViewModel` has no tests. |
| `:feature-ads` | 0 | 0 | No tests. Ad controllers are thin SDK wrappers, but the guard clauses (disabled / blank `adUnitId`) are cheap to pin. |

**Priority gaps** (highest value first):
1. **Viewer zoom regression tests** — KI-01/KI-02 describe two real, subtle bugs (zoom clamping, NaN corruption) with no test pinning either fix.
2. **`ComicsRepository` reactive stats** — the `combine()` over 8 flows is untested.

Robolectric suites need `--add-opens=java.base/jdk.internal.access=ALL-UNNAMED`, which `android-library-convention` passes to every unit-test task: the API 36 runtime writes `FileDescriptor` internals through that package, and without it every Robolectric suite fails in its setup.

**Verification commands:**

| Command | Purpose |
|---|---|
| `./gradlew test` | All JVM unit suites |
| `./gradlew connectedAndroidTest` | Instrumented suites on an attached device/emulator |
| `./gradlew detekt` | Static analysis, and the two architecture-boundary guards (`detektDomainBoundary`, `detektFeatureBoundary`), which fail the build on any forbidden import — `ARCHITECTURE.md` |
| `./gradlew assembleDebug assembleRelease` | Release runs R8 + resource shrink |

> **Update protocol:** on every test-coverage boundary, re-count the files and update the rows. If a module's count grows by 1+ without an entry here, the row is stale.
