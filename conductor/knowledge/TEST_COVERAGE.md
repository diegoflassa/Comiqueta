# Test Coverage Inventory — Comiqueta

Per-module test inventory. Counts are `*.kt` files hosting `@Test` methods — each file may host many, so this is a structural map, not a method count. IDE-generated `ExampleUnitTest` / `ExampleInstrumentedTest` placeholders are excluded from the counts and called out in Notes.

**Last verified:** 2026-09-20

| Module | JVM test files | Instrumented test files | Notes |
|---|---|---|---|
| `:app` | 0 | 0 | Only the two IDE placeholders (`ExampleUnitTest`, `ExampleInstrumentedTest`). `MyApplication` bootstrap and AdMob/UMP consent wiring in `MainActivity` are untested. |
| `:core` | 8 | 3 | JVM: `EnqueueSafFolderScanWorkerUseCaseTest`, `LogChunkerTest`, the comic reader's four (KI-07): `ComicPageOrderTest`, `ComicInfoParserTest`, `PageSamplingTest`, `ComicArchiveReaderTest` (every archive format, the RAR one from the committed fixture `resources/archive/pages.cbr`), and the reading progress's two (KI-08): `ComicsDaoReadingProgressTest` (Room on Robolectric, FTS4 included: which writer owns which column, one search row per comic) and `UpdateComicProgressUseCaseTest`. Instrumented: `SafFolderScanWorkerTest` (an invalid folder fails the scan with its message; built through a `WorkerFactory`, because the worker is Hilt-built), `ComicDocumentReaderTest` (PDF rendering, covers, page counts and decoded pages of CBZ, CB7 and CBT) and `ComicDatabaseMigrationTest` (`MigrationTestHelper` against `schemas/`, every step to version 3). Placeholder excluded. **`CategoryDao`, the rest of `ComicsDao`, `ComicsRepository`, `ComicsFolderRepository`, and `CoverUtils` have no tests.** |
| `:feature-home` | 6 | 2 | JVM: `HomeViewModelTest`, `GetPaginatedComicsUseCaseTest`, `LoadCategoriesUseCaseTest`, `HomeBottomBarGeometryTest`, and the reading position's two (KI-08): `ReadingPositionTest` and `ComicListItemTest` (Compose on Robolectric) (green via `:feature-home:testDebugUnitTest`). Instrumented: `HomeBottomAppBarTest` (5/5 green) and `HomeScreenTest` (green) on Moto G100. Placeholder `ExampleInstrumentedTest` still fails (`featuresettings` vs `home.test`) and is excluded. |
| `:feature-viewer` | 5 | 0 | `ViewerViewModelTest`, and the reading progress's four (KI-08): `ReadingProgressRecorderTest` (the dwell on virtual time), `ViewerViewModelReadingProgressTest`, `ViewerScreenResumeTest` (Compose on Robolectric). Placeholder excluded. **The pinch-zoom/pan gesture math behind KI-01 and KI-02 has no regression test** — both were fixed without a pinning test, which `CORE_RULES §12` now forbids for future fixes. |
| `:feature-settings` | 1 | 0 | `SettingsViewModelTest`. Placeholder excluded. |
| `:feature-categories` | 0 | 0 | Only the IDE placeholder. |
| `:feature-ads` | 0 | 0 | No tests. Ad controllers are thin SDK wrappers, but the guard clauses (disabled / blank `adUnitId`) are cheap to pin. |

**Priority gaps** (highest value first):
1. **Viewer gesture regression tests** — KI-01/KI-02 describe two real, subtle bugs (zoom clamping, NaN corruption) with no test pinning either fix.
2. **`ComicsRepository` reactive stats** — the `combine()` over 8 flows is untested.

Robolectric suites need `--add-opens=java.base/jdk.internal.access=ALL-UNNAMED`, which `android-library-convention` passes to every unit-test task: the API 36 runtime writes `FileDescriptor` internals through that package, and without it every Robolectric suite fails in its setup.

**Verification commands:**

| Command | Purpose |
|---|---|
| `./gradlew test` | All JVM unit suites |
| `./gradlew connectedAndroidTest` | Instrumented suites on an attached device/emulator |
| `./gradlew detekt` | Static analysis |
| `./gradlew assembleDebug assembleRelease` | Release runs R8 + resource shrink |

> **Update protocol:** on every test-coverage boundary, re-count the files and update the rows. If a module's count grows by 1+ without an entry here, the row is stale.
