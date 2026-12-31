# KI-04: App Log Filters Catalogue

**Scope:** all modules (cross-cutting)
**Last verified:** 2026-12-31
**Reflects code:** `f8296ef` with AD-CONSENT T1 (2026-12-17)

## Problem

This KI is the **single source of truth** for every runtime log filter the app emits: the filter tag, the class it lives in, and what it lets an engineer diagnose from `logcat`. **Every filter listed here is protected** — none may be stripped by `/remove-filter`, `/clean`, or any "log hygiene" sweep unless the user explicitly names it and confirms (see `LOGGING_RULES.md` §8 "Log Filter Management" and `workflows/remove-filter.md`).

## Filter convention (LOGGING_RULES.md §8)

- **Format:** `[FILTER_PAI][FILTRO_FILHO]` → in this project, `[Comiqueta][FILTER_NAME]`. One filter per log message, leading the message.
- **Emitted via** `TimberLogger.logD/logI/logW/logE/logA(CLASS, "[Comiqueta][FILTER_NAME] message")` — never raw `Timber.*` or `android.util.Log` outside the `TimberLogger`/`CrashReportingTree` wrapper files themselves.
- `logI` / `logW` / `logE` are intentional production signal and are never stripped regardless of filter.
- **Long messages are split, not truncated.** `TimberLogger` routes every message through `LogChunker`, which cuts on a UTF-8 byte budget and repeats the filter on each piece as `[Comiqueta][Filter][part 2/5]`. A `grep` on a filter therefore returns the whole message. Timber's own splitter counts characters and drops the filter, so it could not do this.
- **Redaction is a call-site helper**, `LogRedaction` (§8.3): `uri`, `path`, `fileName`, `text`. Only `release` redacts. A SAF tree URI embeds the library path and that routinely contains the device owner's real name, so `uri=${'$'}{LogRedaction.uri(uri)}` is the required shape — never `${'$'}uri`.
- **A tag may arrive through a parameter.** `BounceGuard` (`core/.../ui/guard`) logs each edge as `$name bounce claimed|blocked|released`, under the caller's filter: every `rememberBounceGuard` call, previews included, passes a name that leads with one, such as `[Comiqueta][Home] Statistics`. It has no filter of its own.
- **MANDATORY:** every new log with a filter MUST be added to the catalogue below in the same turn.

## Catalogue

### App lifecycle / bootstrap

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][MyApplication]` | `app/.../MyApplication.kt` | App process bootstrap: the `onCreate` entry. | I — production signal |
| `[Comiqueta][SessionRecording]` | `app/.../SessionRecording.kt` | Microsoft Clarity's recording, which follows the user's answer in Settings: each answer obeyed with whether Clarity has started, an answer that could not be read (taken as a no), and the session's address kept with the crash reports, redacted in `release`. | Mixed I/W/E — production signal |
| `[Comiqueta][UsageData]` | `app/.../UsageData.kt` | Firebase Analytics and Performance, which follow the user's answer in Settings: each answer handed to both, and an answer that could not be read (taken as a no). | Mixed I/E — production signal |
| `[Comiqueta][CrashReports]` | `app/.../CrashReports.kt` | Firebase Crashlytics' own sending, which follows the user's answer in Settings: each answer handed over, and an answer that could not be read (Crashlytics keeps the last one). | Mixed I/E — production signal |
| `[Comiqueta][LastScreen]` | `app/.../LastScreen.kt` | The return to the last screen after Android closed the app (KI-08 rule 17): the user's choice, a choice that could not be read (taken as on), the kind of screen gone back to, saved screens that could not be read. No comic's address. | Mixed I/E |
| `[Comiqueta][AppTheme]` | `app/.../AppTheme.kt` | The theme the app is drawn in: each value read, a choice that could not be read, or not within a second (the phone's theme is followed). | Mixed I/W/E |
| `[Comiqueta][Preferences]` | `core/.../data/preferences/AppPreferencesRepository.kt` | A stored value this version does not know (the theme: the phone's is followed). | W |
| `[Comiqueta][PageSound]` | `core/.../ui/sound/PageTurnSound.kt` | The page-turn sound: a recording that did not load, after which turning pages is silent. | `logW` |
| `[Comiqueta][Ime]` | `core/.../extensions/ContextExtensions.kt` | The keyboard show/hide pair failing to resolve a Window — i.e. being called with an application or service Context, which has none. Previously this branch returned silently, so a keyboard that never appeared looked like a broken field rather than a miswired call. | `logW` |

### Ads (`feature-ads`)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][AdConsent]` | `feature-ads/.../AdConsent.kt` | The user's ad consent and the ads SDK's start, for every format: UMP's consent update with its status, `canRequestAds()` and privacy-options requirement; the consent form answered or failed; the update failing; `RequestConfiguration` set and `MobileAds` initialized with its adapters' status, once per process; each change of the consent gate (open or closed, privacy options required or not); the privacy options form shown, closed or failed. UMP's error code in full, its text redacted in `release`. | Mixed D/I/E — production signal |
| `[Comiqueta][AppOpenAdController]` | `feature-ads/.../AppOpenAdController.kt` | App Open ads: loading skipped (disabled or blank `adUnitId`, or the consent gate closed), requested, loaded, and failed with the SDK's error code, domain and text. `release` redacts the ad unit and the text and keeps the code and domain. | Mixed I/E — production signal |
| `[Comiqueta][InterstitialAdController]` | `feature-ads/.../InterstitialAdController.kt` | The same lines for interstitial ads. | Mixed I/E — production signal |
| `[Comiqueta][RewardedAdController]` | `feature-ads/.../RewardedAdController.kt` | The same lines for rewarded ads. | Mixed I/E — production signal |
| `[Comiqueta][NativeAdView]` | `feature-ads/.../NativeAdView.kt` | The same lines for native ads, plus impression, click and disposal of the ad view. | Mixed D/I/E — production signal |
| `[Comiqueta][BannerAdView]` | `feature-ads/.../BannerAdView.kt`, `feature-home/.../HomeScreenContent.kt` | The same lines for the banner, impression, click and disposal included. It is skipped for a blank `adUnitId` or a closed consent gate; Home, which leaves the banner out of its layout while the gate is closed, says so under this filter. The SDK refreshes a banner, so loaded and impression repeat while it is shown. | Mixed D/I/E — production signal |

### Home

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Home]` | `feature-home/.../HomeScreen.kt`, `HomeScreenWiring.kt`, `HomeViewModel.kt`, `HomeLayoutViewModel.kt` (the list or grid choice saved, or not), `HomeScanObserver.kt` | Home screen lifecycle: folder add/scan triggering and the Add folder guard's edges, the answer to the scan notification permission, Paging `loadState` of comics/latest/favorites lists, a comics, latest, favorites or categories query that failed (with the toast's text), a scan that succeeded and reloads the lists (`HomeScanObserver.kt`). | Mixed D/I/E — production signal |
| `[Comiqueta][Organize]` | `feature-home/.../ComicOrganizingViewModel.kt` | The favourite mark and the category set from a comic's menu: the guard's blocked, claimed and released edges, a comic that is not in the library (W), a change that could not be saved (E, also to Crashlytics). No title and no path. | Mixed I/W/E |

### Settings

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Settings]` | `feature-settings/.../SettingsScreen.kt`, `SettingsScreenWiring.kt`, `AppChoicesViewModel.kt` (the return choice and the theme saved, or not), `ui/components/SettingsActionSections.kt`, `SettingsViewModel.kt`, `SettingsLibraryActions.kt`, `PendingConfirmation.kt`, `GuardedFlag.kt` | Folder picked (the screen hands it over; the access is kept under `[ComicsFolder]`), folder add/remove outcome, page-preload preference, database-clear/rescan actions, the Add folder and library-clear guards' edges, the tap on the privacy options entry and a missing Activity for it (the form itself and its failure are under `[AdConsent]`), a folder path that fails to decode. | Mixed D/I/W/E — production signal |

### Categories

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Categories]` | `feature-categories/.../CategoriesScreen.kt`, `CategoriesViewModel.kt`, `CategoryNameCheck.kt` | Screen entry breadcrumb; the blocked, claimed and released edges of the Save and delete guards; a save refused because the name is reserved or taken; a load, save, delete or read of the names in use that failed, with its throwable (`logE`). | Mixed I/E |

### Viewer (`feature-viewer`)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Viewer]` | `feature-viewer/.../ViewerViewModel.kt`, `ThumbnailLoader.kt`, `ReadingProgressRecorder.kt`, `ViewerScreen.kt`, `ui/components/ViewerBars.kt` | Full viewer lifecycle: preload-count settings, MVI intent reduction (the comic's address redacted in release), comic/page loading, thumbnail loading, per-page decode errors, set-as-cover, cleanup; the reading-progress save after the 3-second dwell - saved (I), not in the library (W), failed (E) (KI-08). | Mixed I/W/E — production signal |
| `[Comiqueta][GetComicInfo]` | `feature-viewer/.../GetComicInfoUseCase.kt` | Comic-info retrieval errors: a type that cannot be determined, an archive or PDF that cannot be read (URI redacted in release). ComicInfo.xml parsing logs under `[Comiqueta][ComicArchive]`. | `logE` only — production signal |
| `[Comiqueta][DecodeComicPage]` | `feature-viewer/.../DecodeComicPageUseCase.kt` | Per-page decode trace (URI and page name redacted in release) + decode errors with their throwable. | Mixed I (trace) + E (error) |
| `[Comiqueta][ZoomablePage]` | `feature-viewer/.../PageZoom.kt` | The page's gesture handler stopped on an error, with the page index. | `logE` |

### Comics data / repository (`core`)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Comics]` | `core/.../ComicsRepository.kt` | Filtered-count queries, reactive stats `combine()` (total/read/in-progress/favorites/categories/CBZ/CBR/CB7/CBT/PDF/top-authors), DataStore read errors, the reading-progress write - saved (D), no comic at that path (W, path redacted in release) (KI-08), the comics a removed monitored folder hid (I, a count) (KI-08). | Mostly `logD` + 2 `logI` + 1 `logW` + 1 `logE` |
| `[Comiqueta][ComicsFolder]` | `core/.../ComicsFolderRepository.kt` | SAF persisted-folder-permission lifecycle: fetch, take/release (success + failure), with the read-and-write flags it keeps. The only place a folder's access is taken or released. | Mixed I/E |
| `[Comiqueta][CoverUtils]` | `core/.../CoverUtils.kt` | Comic-cover cache: dir creation failure, save success/error, old-cover deletion. | Mixed D/E |
| `[Comiqueta][ContextExtensions]` | `core/.../ContextExtensions.kt` | Network-interface enumeration during local-IP resolution. | `logI` |

### SAF folder scanning (`core`, background work)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][SafFolderScanWorker]` | `core/.../SafFolderScanWorker.kt`, `ScannedComicsSaving.kt` (largest filter in the codebase, 32 tagged call sites) | Background comic-folder scan: specific vs. general scan start, persisted-folder fetch errors, parallel file-counting, per-folder document-tree traversal, a comic's cover and ComicInfo.xml that could not be read, each save of scanned comics and a save that failed, completion/failure per folder and overall. A stopped scan logs no failure. | Mixed D/I/W/E — production signal |
| `[Comiqueta][ComicArchive]` | `core/data/archive/` (`ComicDocumentReader`, `ComicInfoParser`, `ComicSource`, `ComicCopies`, `ComicArchiveReader`, `ArchiveReaders`) | The one comic reader (KI-07): a comic with no page or whose page 1 is not an image (no cover), a cover read failure, a malformed or oversized ComicInfo.xml, a temporary copy made, with its size (I), or that could not be deleted, a PDF with no page. File names redacted in release. | Mixed I/W/E — production signal |
| `[Comiqueta][MissingComics]` | `core/data/worker/MissingComicsHider.kt` | The scan's reconciliation of a walked monitored folder (KI-08): the counts shown / unseen / gone (D), the comics hidden (I), a folder that stopped answering so nothing was hidden (W), a failure that hid nothing and was reported to Crashlytics (E). The folder is redacted in release; no title and no file name. | `logD` + `logI` + `logW` + `logE` |
| `[Comiqueta][UnusedCovers]` | `core/data/worker/UnusedCovers.kt` | The covers no comic points at, deleted at the end of a scan (KI-08 rule 16): how many of how many, or the failure, which never fails the scan. | `logI` + `logE` |
| `[Comiqueta][EnqueueSafFolderScanWorker]` | `core/data/worker/EnqueueSafFolderScanWorkerUseCase.kt` | WorkManager unique scan-request enqueue breadcrumb. | `logI` |

### Navigation (`core`)

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Navigation]` | `core/.../NavigationViewModel.kt` | A navigation request dropped: the target is already on top, or back on the first screen. | `logD` |

### Statistics

| Filter | Primary class | What it monitors | Level |
|---|---|---|---|
| `[Comiqueta][Statistics]` | `feature-home/.../StatisticsViewModel.kt` | Statistics load: started (`logD`), loaded with its counts (`logI`), failed with its throwable (`logE`); the back and Retry guards' edges (KI-09). The loaded line is kept in release because nothing else in a release log tells an empty library from a load that never answered. Author names are never logged. | Mixed D/I/E — production signal |

## Compliance gaps

None. Every `TimberLogger.log*` call in main sources carries one leading `[Comiqueta][Child]` filter; `BounceGuard`'s three take it from the caller's name (see the convention above). No 3-segment `[Comiqueta][X][Y]` tag exists. No `android.util.Log`/raw `Timber.*` logging exists outside the sanctioned wrapper (`TimberLogger.kt`, `CrashReportingTree.kt`); `TimberManager.kt` only plants the trees.

## Adding / renaming procedure

Filter names are **public string contracts**. Renaming or removing any one requires updating, **in the same turn**:
1. this KI (the row),
2. `LOGGING_RULES.md` §8 (Log Filter Management), if it names the filter as an example,
3. `workflows/remove-filter.md`, if it names the filter,
4. every production `TimberLogger.log*` call site that emits the tag,
5. every test assertion on the removed/renamed tag.

One-turn change or none.

## Validation
- [x] 23 filter tags catalogued, each one used in code (every call parsed, 2026-12-16)
- [x] No `TimberLogger.log*` call without a filter (190 calls, 2026-12-16)
- [x] No 3-segment `[Comiqueta][X][Y]` tags exist (2026-12-16)
- [x] No `android.util.Log`/raw `Timber.*` logging outside `TimberLogger`/`CrashReportingTree` (2026-12-16)
