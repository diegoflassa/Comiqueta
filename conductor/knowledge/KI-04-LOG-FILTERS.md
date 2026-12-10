# KI-04: App Log Filters Catalogue

**Scope:** all modules (cross-cutting)
**Last verified:** 2026-12-10

## Problem

This KI is the **single source of truth** for every runtime log filter the app emits: the filter tag, the class it lives in, and what it lets an engineer diagnose from `logcat`. **Every filter listed here is protected** — none may be stripped by `/remove-filter`, `/clean`, or any "log hygiene" sweep unless the user explicitly names it and confirms (see `LOGGING_RULES.md` §8 "Log Filter Management" and `workflows/remove-filter.md`).

## Filter convention (LOGGING_RULES.md §8)

- **Format:** `[FILTER_PAI][FILTRO_FILHO]` → in this project, `[Comiqueta][FILTER_NAME]`. One filter per log message, leading the message.
- **Emitted via** `TimberLogger.logD/logI/logW/logE/logA(CLASS, "[Comiqueta][FILTER_NAME] message")` — never raw `Timber.*` or `android.util.Log` outside the `TimberLogger`/`CrashReportingTree` wrapper files themselves.
- `logI` / `logW` / `logE` are intentional production signal and are never stripped regardless of filter.
- **Long messages are split, not truncated.** `TimberLogger` routes every message through `LogChunker`, which cuts on a UTF-8 byte budget and repeats the filter on each piece as `[Comiqueta][Filter][part 2/5]`. A `grep` on a filter therefore returns the whole message. Timber's own splitter counts characters and drops the filter, so it could not do this.
- **Redaction is a call-site helper**, `LogRedaction` (§8.3): `uri`, `path`, `fileName`, `text`. Only `release` redacts. A SAF tree URI embeds the library path and that routinely contains the device owner's real name, so `uri=${'$'}{LogRedaction.uri(uri)}` is the required shape — never `${'$'}uri`.
- **MANDATORY:** every new log with a filter MUST be added to the catalogue below in the same turn.

## Catalogue

### App lifecycle / bootstrap

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][MyApplication]` | `app/.../MyApplication.kt` | App process bootstrap: `onCreate` entry, Clarity session-recording SDK init, propagating the Clarity session URL to Crashlytics. | Mixed I/W/E — production signal |
| `[Comiqueta][Ime]` | `core/.../extensions/ContextExtensions.kt` | The keyboard show/hide pair failing to resolve a Window — i.e. being called with an application or service Context, which has none. Previously this branch returned silently, so a keyboard that never appeared looked like a broken field rather than a miswired call. | `logW` |
| `[Comiqueta][Main]` | `app/.../MainActivity.kt` | AdMob bootstrap: `RequestConfiguration`, UMP consent-info update/status, consent form shown/errors, MobileAds SDK init status, ad-request gating. | Mixed D/I/W/E — production signal |

### Ads (`feature-ads`)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][AppOpenAdController]` | `feature-ads/.../AppOpenAdController.kt` | Guard-clause notice when App Open ad loading is disabled or `adUnitId` is blank. | `logI` — debug-level |
| `[Comiqueta][InterstitialAdController]` | `feature-ads/.../InterstitialAdController.kt` | Same guard pattern for interstitial ads. | `logI` — debug-level |
| `[Comiqueta][RewardedAdController]` | `feature-ads/.../RewardedAdController.kt` | Same guard pattern for rewarded ads. | `logI` — debug-level |
| `[Comiqueta][NativeAdView]` | `feature-ads/.../NativeAdView.kt` | Same guard pattern for native ads. | `logI` — debug-level |

### Home

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Home]` | `feature-home/.../HomeScreen.kt`, `HomeViewModel.kt`, `HomeScanObserver.kt` | Home screen lifecycle: storage-permission flow, folder add/scan triggering, Paging `loadState` of comics/latest/favorites lists, a comics/latest/favorites query that failed (with the toast's text), a scan that succeeded and reloads the lists (`HomeScanObserver.kt`). | Mixed D/I/W/E — production signal |

### Settings

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Settings]` | `feature-settings/.../SettingsScreen.kt`, `ui/components/MonitoredFoldersSection.kt`, `ui/components/SettingsActionSections.kt`, `SettingsViewModel.kt` | Folder picked (the screen hands it over; the access is kept under `[ComicsFolder]`), folder add/remove outcome, page-preload preference, database-clear/rescan actions, UMP privacy-options form, a folder path that fails to decode. | Mixed D/I/W/E — production signal |

### Categories

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Categories]` | `feature-categories/.../CategoriesScreen.kt` | Screen composition/entry breadcrumb. | `logI` |

### Viewer (`feature-viewer`)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Viewer]` | `feature-viewer/.../ViewerViewModel.kt`, `ReadingProgressRecorder.kt` | Full viewer lifecycle: preload-count settings, MVI intent reduction, comic/page loading, thumbnail loading, per-page decode errors, set-as-cover, cleanup; the reading-progress save after the 3-second dwell - saved (I), not in the library (W), failed (E) (KI-08). | Mixed I/W/E — production signal |
| `[Comiqueta][GetComicInfo]` | `feature-viewer/.../GetComicInfoUseCase.kt` | Comic-info retrieval errors: a type that cannot be determined, an archive or PDF that cannot be read (URI redacted in release). ComicInfo.xml parsing logs under `[Comiqueta][ComicArchive]`. | `logE` only — production signal |
| `[Comiqueta][DecodeComicPage]` | `feature-viewer/.../DecodeComicPageUseCase.kt` | Per-page decode trace (URI and page name redacted in release) + decode errors with their throwable. | Mixed I (trace) + E (error) |

### Comics data / repository (`core`)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Comics]` | `core/.../ComicsRepository.kt` | Filtered-count queries, reactive stats `combine()` (total/read/in-progress/favorites/categories/CBZ/CBR/CB7/CBT/PDF/top-authors), DataStore read errors, the reading-progress write - saved (D), no comic at that path (W, path redacted in release) (KI-08). | Mostly `logD` + 1 `logI` + 1 `logW` + 1 `logE` |
| `[Comiqueta][ComicsFolder]` | `core/.../ComicsFolderRepository.kt` | SAF persisted-folder-permission lifecycle: fetch, take/release (success + failure), with the read-and-write flags it keeps. The only place a folder's access is taken or released. | Mixed I/E |
| `[Comiqueta][CoverUtils]` | `core/.../CoverUtils.kt` | Comic-cover cache: dir creation failure, save success/error, old-cover deletion. | Mixed D/E |
| `[Comiqueta][ContextExtensions]` | `core/.../ContextExtensions.kt` | Network-interface enumeration during local-IP resolution. | `logI` |

### SAF folder scanning (`core`, background work)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][SafFolderScanWorker]` | `core/.../SafFolderScanWorker.kt`, `ScannedComicsSaving.kt` (largest filter in the codebase, 32 tagged call sites) | Background comic-folder scan: specific vs. general scan start, persisted-folder fetch errors, parallel file-counting, per-folder document-tree traversal, a comic's cover and ComicInfo.xml that could not be read, each save of scanned comics and a save that failed, completion/failure per folder and overall. A stopped scan logs no failure. | Mixed D/I/W/E — production signal |
| `[Comiqueta][ComicArchive]` | `core/data/archive/` (`ComicDocumentReader`, `ComicInfoParser`, `ComicSource`, `ComicArchiveReader`) | The one comic reader (KI-07): a comic with no page or whose page 1 is not an image (no cover), a cover read failure, a malformed or oversized ComicInfo.xml, a temporary copy that could not be deleted, a PDF with no page. File names redacted in release. | Mixed W/E — production signal |
| `[Comiqueta][EnqueueSafFolderScanWorker]` | `core/data/worker/EnqueueSafFolderScanWorkerUseCase.kt` | WorkManager unique scan-request enqueue breadcrumb. | `logI` |

### Statistics

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Statistics]` | `feature-home/.../StatisticsViewModel.kt` | Stats loading — message text is self-labeled `"DEBUG:"`, load error, stats-received success. | Mixed D/E — debug scaffolding, candidate for eventual cleanup |

## Compliance gaps (found during the 2026-07-13 sweep, not yet fixed — code changes deferred per user instruction)

Roughly a quarter of `TimberLogger.log*` call sites in the repo (31 of ~205) emit **no `[Comiqueta][...]` tag at all** — not a wrong shape, a missing one:

| File | Total calls | Tagged | Untagged | Detail |
|---|---|---|---|---|
| `feature-ads/AppOpenAdController.kt` | 4 | 1 | 3 | Request/loaded/failed-to-load ad callbacks untagged. |
| `feature-ads/InterstitialAdController.kt` | 4 | 1 | 3 | Same pattern. |
| `feature-ads/RewardedAdController.kt` | 4 | 1 | 3 | Same pattern. |
| `feature-ads/NativeAdView.kt` | 7 | 1 | 6 | Same pattern + untagged impression/click/dispose logs. |
| `core/.../SafFolderScanWorker.kt` | 36 | 36 | 0 | Closed 2026-12-09: the six untagged calls left with the ComicInfo.xml parser, which moved to `core/data/archive/` (KI-07), and the three in `doWork` were tagged, their folder URI redacted. The 36th is the warning for a folder that is not a tree, counted under a placeholder name (KI-07 rule 8). |
| `feature-home/.../HomeViewModel.kt` | 19 | 12 | 7 | 7 calls use a localized error string resource as the raw message with no `[Comiqueta][...]` prefix. |

No 3-segment `[Comiqueta][X][Y]` tags exist. No `android.util.Log`/raw `Timber.*` usage outside the sanctioned wrapper (`TimberLogger.kt`, `CrashReportingTree.kt`).

## Adding / renaming procedure

Filter names are **public string contracts**. Renaming or removing any one requires updating, **in the same turn**:
1. this KI (the row),
2. `LOGGING_RULES.md` §8 (Log Filter Management), if it names the filter as an example,
3. `workflows/remove-filter.md`, if it names the filter,
4. every production `TimberLogger.log*` call site that emits the tag,
5. every test assertion on the removed/renamed tag.

One-turn change or none.

## Validation
- [x] 18 distinct filter tags catalogued (full-repo grep, 2026-07-13)
- [x] No 3-segment `[Comiqueta][X][Y]` tags exist
- [x] No `android.util.Log`/raw `Timber.*` usage outside `TimberLogger`/`CrashReportingTree`
- [ ] 31 untagged `TimberLogger.log*` call sites (6 files, see Compliance gaps) — not fixed yet, code changes deferred
