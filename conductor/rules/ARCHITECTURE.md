# Architecture SOT — Comiqueta

Single home for the module graph, layer rules, and package structure. `index.md` and `CORE_RULES.md` point here rather than restating it.

---

## Governing Principle

```
UI (Screen + ViewModel) → UseCase → Repository → Room / SAF
```

Dependencies flow one way only. An arrow into a layer the caller must not see crosses an **interface** (`IComicsRepository`, `IEnqueueSafFolderScanWorkerUseCase`), never a concrete class; a use case with one implementation, in a layer its caller may already see, is injected as its class ([`CORE_RULES.md` §5.4](CORE_RULES.md)).

| Layer | Package | Allowed dependencies |
|---|---|---|
| **UI** | `feature-<name>/ui/` | its own ViewModel, `core/ui`, `core/theme`, Compose |
| **ViewModel** | `feature-<name>/ui/` | Use cases, domain models, `TimberLogger`, `core.data.config.Config` (read-only build-time settings), and a platform helper from its own feature's `data/` or `ui/` package (the viewer's page decoder, comic-info reader and cover writer, Settings' permission rows). Never a repository directly, never WorkManager or DataStore, never a `NavController` |
| **Domain / UseCase** | `core/domain/`, `feature-<name>/domain/` | Repository interfaces + models only. **Zero Android imports**, and nothing from `core/data`. |
| **Data** | `core/data/` | Room, SAF (`DocumentFile`), DataStore; implements domain interfaces |

Rules:
- **A domain package is pure Kotlin** - `core/domain` and every feature's `domain/` alike. No `Context`, no `Log`, no Room, no Android framework types. The one androidx type it names is `androidx.paging.PagingData`, from paging-common (plain Kotlin), which `IComicsRepository` pages the library with and `feature-home`'s `GetPaginatedComicsUseCase` hands on. Work that needs the platform - scheduling the scan on WorkManager and reading its progress back, keeping the viewer's reading preferences on DataStore, naming the OS permissions for this SDK level - is implemented in `core/data` behind a domain interface (`IEnqueueSafFolderScanWorkerUseCase`, `IObserveLibraryScanUseCase`, `IViewerPreferencesRepository`, `IGetRelevantOsPermissionsUseCase`). The scan reaches Home as a `LibraryScan`, and the preferences reach Settings and the viewer as `ViewerPreferences`, so no WorkManager or DataStore type, key or worker tag reaches a feature. A feature's own code that needs the platform sits in its `data/` or `ui/` package, never its `domain/`: the viewer's page decoder and comic-info reader open the file through its content `Uri`, and its cover writer saves to app storage (`viewer/data/`), and Settings' permission rows need an `Activity` for the rationale (`ui/permission/`).
- **Folder URIs cross the domain as `String`**, the way `Comic` carries `filePath` and `coverPath`. `ComicsFolderRepository` turns them into `Uri`s at the data seam and owns the permission flags; a ViewModel turns them into `Uri`s for its screen.
- **Repositories are domain interfaces implemented in data.** `IComicsRepository`, `IComicsFolderRepository`, `ICategoryRepository` and `IViewerPreferencesRepository` live in `core/domain/repository/`; `ComicsRepository`, `ComicsFolderRepository` and `CategoryRepository` in `core/data/repository/`, and `ViewerPreferencesRepository` in `core/data/preferences/`, implement them.
- **Entities are Room-only.** Never pass a `*Entity` to domain or UI — map at the data/domain seam.
- **Features never depend on each other, with one exception: `:feature-ads`.** It is a leaf library - the ad formats and `AdConsent`, the consent gate they wait on - that depends on `:core` alone and on no feature, so a feature may use it; `:feature-home` shows its `BannerAdView`, and `:feature-settings` opens its privacy options form through it. A feature that uses it removes the ads SDK's `MobileAdsInitProvider` in its `src/androidTest/AndroidManifest.xml`, or its test app, which has no AdMob app ID, crashes at startup. Every other `feature-*` depends on `core` only.
- **The boundaries are enforced.** `./gradlew detekt` runs three guards besides `:app`'s own detekt run, each one rule - `ForbiddenImport` - over the tree it governs: `detektDomainBoundary` fails on an `android.*`, `androidx.*` (except `PagingData`) or `core.data.*` import under `core/domain/` or any feature's `domain/`, and `detektFeatureBoundary` on a `core.data.database.*`, `core.data.worker.*`, `androidx.work.*` or `androidx.datastore.*` import in any `feature-*/src/main`; and `detektFeatureUiBoundary` on any `core.data.*` import under a feature's `ui/`, other than `core.data.timber` and `core.data.config`. A feature's `data/` package is outside the third, being where its platform adapters sit. Their configs are `config/detekt/boundary-domain.yml`, `boundary-features.yml` and `boundary-feature-ui.yml`. The module graph is guarded too: `detekt` depends on `checkModuleGraph`, which fails when a `feature-*` declares a dependency on a feature other than `:feature-ads`, or when `:feature-ads` declares one on any feature.

## Module Graph

```
:app → :feature-* → :core
:app → :feature-ads          (MainActivity has AdConsent gather the user's consent and hands its gate to the screens)
:feature-home → :feature-ads (the banner on Home; :feature-ads is a leaf that depends on :core only)
:feature-settings → :feature-ads (the privacy options entry)
```

| Module | Owns |
|---|---|
| `:app` | `MainActivity`, `MyApplication`, `NavDisplay` host, Hilt root |
| `:core` | `/domain` (models, use cases), `/data` (Room, repos, SAF), `/di`, `/navigation`, `/theme`, `/ui` |
| `:feature-home` | Library grid, latest/favorites paging, statistics |
| `:feature-viewer` | Page rendering, zoom/pan gestures, decode pipeline |
| `:feature-categories` | Category browsing |
| `:feature-settings` | Folder management, preferences, the entry to the ad privacy options (opened through `AdConsent`, listed only where UMP requires it) |
| `:feature-ads` | AdMob controllers (app-open, interstitial, rewarded, native), `BannerAdView`, and `AdConsent` - the one owner of the user's consent (UMP) and of the ads SDK's start, whose gate reaches the screens as `LocalAdConsentState`; a leaf library a feature may use |
| `build-logic` | Convention plugins |

## MVI Contract

```
XxxUIState    — data class (immutable)
XxxIntent     — sealed
XxxEffect     — sealed, delivered via Channel
XxxViewModel  — the Hilt ViewModel; its screen takes uiState and onIntent, never the ViewModel
```

Screens are stateless: `XxxScreen(uiState, onIntent)`. Wiring lives in the route-level composable.

## Navigation

Nav 3, type-safe. `@Serializable` keys declared in `core/navigation/Screen.kt`. Screens never hold a `NavController` — navigation is triggered through `Effect` or injected `() -> Unit` callbacks.

One screen shows at a time, except Settings and Categories, which share a window from 840 dp through a scene strategy (`app/navigation/SettingsPanes.kt`, KI-11). The back stack is the same list in both layouts: a screen never learns its place from it, only from what the entry hands it.

## Dependency Injection

**Hilt.** Each module provides its own modules under `/di`. ViewModels via `@HiltViewModel` + `hiltViewModel()`. Bind interfaces to implementations with `@Binds`; never inject a concrete repository into a use case. A class with no interface needs no binding: Hilt injects it through its `@Inject` constructor, so a use case with one implementation has no module.

- **A testability seam is a named interface, never a bare lambda.** When a collaborator is injected so tests can swap it — a clock, a device-id reader, a scan-id generator, a randomness source — declare a named `interface XxxProvider` in `core/domain`, `@Binds` the production impl in that module's `/di`, and write a fake for it in the consuming module's `src/test`. Never inject `now: () -> Long` or `idGenerator: () -> String`. A lambda binds under no meaningful key, so two `() -> Long` dependencies in one Hilt graph collide unless every one of them gets a `@Qualifier` you then have to keep straight; an interface can grow a second method when a test needs to advance time, where a lambda forces rebuilding its captured state; and the constructor keeps the dependency visible *as* a dependency. This is the same reasoning as the `IEnqueueSafFolderScanWorkerUseCase` / `IComicsRepository` boundaries above, applied to the small non-domain collaborators that would otherwise arrive as lambdas. It governs the **shape** of a seam once one is warranted — it is not licence to abstract single-call-site code (`AI_BEHAVIOR.md` §2).

## Concurrency

- `suspend` for all async work; ViewModels use `viewModelScope` (Main-safe).
- **A reload cancels the load it replaces.** A paged query is cached in the scope of the load that started it (`cachedIn(loadScope)`), never in `viewModelScope`, where it outlives the filter it answered: every change to the library then makes the old query emit as well, and whichever wrote last decides what the screen shows. Home keeps one load job and cancels it before starting the next.
- I/O wraps in `withContext(Dispatchers.IO)` inside the repository or use case.
- Errors: `runCatching {}` → `Result<T>` / sealed result. No bare try/catch outside a `runCatching` lambda.

### Cancellation must never be swallowed (MANDATORY)

`CancellationException` is an `Exception`. A `catch (e: Exception)` / `catch (t: Throwable)` around a suspending call swallows it unless it re-throws — and that exception is how the coroutine machinery tells a parent scope its child actually stopped. Swallow it and the parent believes the work completed: cleanup runs against an already-dead job, a `viewModelScope` cancelled by screen teardown still walks the success branch, and a retry loop keeps spinning after its scope is gone.

**`runCatching {}` has the identical defect** — it catches `Throwable`. Since this project mandates `runCatching` over bare try/catch, that is where the guard belongs:

```kotlin
runCatching { comicsRepository.index(folder) }
    .onFailure { e ->
        if (e is CancellationException) throw e
        TimberLogger.logE(CLASS, "[Comiqueta][SafFolderScanWorker] index failed", e)
    }
```

For any generic `catch` that does survive — inside a `runCatching` lambda, or in a decode / SAF adapter — the guard is either a `catch (e: CancellationException) { throw e }` clause placed **before** the generic one, or `currentCoroutineContext().ensureActive()` as its first statement (a no-op on the genuine failure path).

- **Not optional inside `SafFolderScanWorker` or the decode pipeline.** WorkManager stops a worker by cancelling its coroutine; a swallowed cancellation there makes the worker return `Result.success()` for a scan that never finished, so the library stays half-indexed and nothing ever retries it. The same holds for a page decode cancelled by a fast page turn — reported as a decode failure, it surfaces a corrupt-page error for a page that was fine.
- **Cancellation is not an error to report.** Never log it via `logE`, never send it to Crashlytics, never map it to a user-facing error state — the user swiping to the next page is not a decode failure.
- **Exception:** a `catch` that only releases a resource and re-throws is already correct. A `catch` inside a `suspendCancellableCoroutine` callback body is not in the suspending context and is out of scope.

## Persistence & I/O

- **Room** — `ComicDatabase`, `ComicsDao`, `CategoryDao`. Schema exports live in `schemas/`. Migration rules: [CORE_RULES §13](CORE_RULES.md). A writer sends only the columns it owns: the library scan saves through `ComicsDao.saveScannedComics`, the reader through `updateReadingProgress`, and neither writes a whole row back from a copy it read earlier ([KI-08](../knowledge/KI-08-READING-PROGRESS.md)).
- **SAF** — `DocumentFile` for all external storage. **Never `java.io.File`** for user-selected content; persisted URI permissions are taken/released through `ComicsFolderRepository`, by `AddMonitoredFolderUseCase` and `RemoveMonitoredFolderUseCase` only - a screen hands the picked folder to its ViewModel and takes nothing itself.
- **Supported formats:** CBZ, CBR, CB7, CBT, PDF - all five indexed by the scan and opened by the viewer.
- **Comic reading** - one reader, `core/data/archive/` (`ComicDocumentReader`), for the scan's cover and ComicInfo.xml and the viewer's page list and pages: one page filter, one reading order, one ComicInfo.xml parser, one downsampling rule, one reader per archive family. The cover is page 1 of the viewer's order by construction. Nothing else opens an archive or a PDF ([KI-07](../knowledge/KI-07-COMIC-ARCHIVE-READER.md)).
- **Background work** — WorkManager (`SafFolderScanWorker`) for folder scanning; enqueued as a unique work request.

**Recovering an interrupted scan is a persistence concern, not a saved-state one.** After process death, whether a folder scan completed is answered by the Room rows and the unique work request's own state — never by a restored "scanning" flag on a UI state object. Saved state and the persisted record must not both own that decision; the record wins, because it is the only one of the two that survived for the right reason. Which UI fields may be saved at all: [`COMPOSE_RULES.md` §2](COMPOSE_RULES.md).

## Package Structure (per feature module)

```
feature-<name>/src/main/java/dev/diegoflassa/comiqueta/<name>/
├── ui/
│   ├── <Name>Screen.kt        # stateless layout
│   ├── <Name>ViewModel.kt
│   ├── <Name>UIState.kt       # State | Intent | Effect
│   └── components/            # feature-local composables
├── domain/                    # feature-specific use cases
└── di/                        # Hilt module(s)
```

A feature's root package is its module's `namespace`, `dev.diegoflassa.comiqueta.<name>`, and no class of the module - production or test - lives outside it, so a package name says which module owns a class.

Shared widgets go in `core/ui/`. Domain models shared across features live in `core/domain/`.

## Build

- Java 21, KSP, convention plugins in `build-logic/`.
- Connected tests: the Android Gradle plugin reports success when a test app crashes before any test runs, so `connected-test-guard-convention`, applied by both Android conventions, fails the build when a run's XML report records a failure.
- Static analysis: detekt (`./gradlew detekt`) - the full rule set over every module by `config/detekt/detekt.yml` (`:app` sets it up in its build file, the library modules through `detekt-convention`), the three layer-boundary guards and the module-graph check (see Governing Principle). What a library module already had is listed in `config/detekt/baseline-<module>.xml`, so only new code is held to the rules. A baselined file is cleared by the next task that touches it, and a baseline is never regenerated to admit a new finding.
- Versioning via `version.properties`.
- Distribution: `appDistributionUploadDebug.ps1` / `appDistributionUploadRelease.ps1`.
