# Modularity audit - Comiqueta

**Plan name:** Modularity audit - keep the seven modules, mend what eroded inside `:core`
**Mode:** FEATURE - an audit first, then the refactors the owner approved.
**Status:** ✅ Complete 2026-12-10. The audit and its four candidates (C1 to C4) are done and committed.
**Id:** `PLAN_45`. The commits, the CHANGELOG, the documents and the code comments cite this plan as "PLAN_45 Step N" or
"PLAN_45 C1", so the steps keep those numbers. They are not consecutive, and none is missing.
**Evidence:** [MODULARITY_AUDIT.md](../../analysis/MODULARITY_AUDIT.md) holds the audit itself: each candidate with its
files and lines, what it buys, what it costs, and the list of what was considered and left alone.
**Governed by:** [PLANNING_RULES.md](../../rules/PLANNING_RULES.md) §7, [CORE_RULES.md](../../rules/CORE_RULES.md) and
[ARCHITECTURE.md](../../rules/ARCHITECTURE.md), whose boundaries Step 7 made true.
**Routing:** Steps 6 to 9 were routed on 2026-12-09 by `Claude Opus 5.5 · Think ON · Effort Extra High`. Steps 2 and 5
keep the routing they had when they ran.

## Task index

| Step | What | Recommended | Fallback | Status |
|---|---|---|---|---|
| 2 | The audit: the repository's particularity, the candidates, and a list of what not to do | `Claude 5.0 Opus · Think ON · Effort Extra High` | `Grok 4.6 · Effort High` | ✅ Done 2026-12-09 (Claude Opus 5.5), `d39c75a` |
| 5 | The documents: where an investigation is written, the analysis index, the CHANGELOG | `Claude 5.0 Sonnet · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` | ✅ Done 2026-12-09 (Claude Opus 5.5), `d39c75a`; the two rules files' names fixed 2026-12-10, `6fb80c4` |
| 6 | C1 - one comic-archive reader for the scanner and the viewer | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` | ✅ Done 2026-12-09 (Claude Opus 5.5), `3c8a1d4`; its last device check passed 2026-12-10, `99d681b` |
| 7 | C2 - make `ARCHITECTURE.md`'s boundaries true, then guard them with detekt | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` | ✅ Done 2026-12-09 (Claude Sonnet 5.5), `fff44b5`; its findings fixed 2026-12-10, `9beb1f3`, `fa602d6`, `2d83bfa` and `e0e8ef0` |
| 8 | C3 - package roots for `feature-home` and `feature-settings` | `Claude Haiku 5.5 · Think ON · Effort Extra High` | `Gemini 3.8 Flash High` | ✅ Done 2026-12-10 (Claude Sonnet 5.5), `2798b65` |
| 9 | C4 - the zoomable page out of `ViewerScreenContent`, with a JVM test for KI-02's guard | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` | ✅ Done 2026-12-10 (Claude Opus 5.5), `9f5cf1b` |

## Scope

**The question:** where would splitting or merging something - a function, a class, a package, a Gradle module - buy
something measurable in this repository, and where would it not?

**The verdict:** keep the seven modules, and do not split `:core` into Gradle modules. Two things were worth doing: one
comic-archive reader in place of three that had drifted apart (C1), and making the boundaries `ARCHITECTURE.md` states
true again, with a lint guard so they stay true (C2). C3 and C4 were smaller.

**Out of scope:** any judgement about code quality that is not about a boundary, and a change to the module graph
presented as a finding: the graph is a contract, so such a change is written as a request to change the rule.

### The rules of the audit

- **A finding names a file and a signal, or it is not a finding.** Each candidate cites the file or package, the signal
  it shows, what a split buys and what it costs. The signals are duplicated code; a function or a class doing more than
  one thing; and anything unwieldy and too glued together.
- **It carries a list of what not to do, and that list is not empty.** Past a sweet spot, more modules only add
  complexity, and an audit that rejected nothing did not look for that spot.
- **The project's rules win** where the principle disagrees with them. [AI_BEHAVIOR.md](../../rules/AI_BEHAVIOR.md) §2
  forbids an abstraction for single-use code, however tempting the split.
- **Meaningful improvements only.** The operator said that "it is good as it is" was an acceptable answer.
- **Nothing is executed without the owner's written yes for that candidate**, and a yes to one is a yes to no other. The
  owner asked on 2026-12-09 for the audit to be read first and the changes proposed after, and that day had every
  candidate saved as a task.
- **No build and no commit without confirmation in the turn** (`AGENTS.md`), so each step's verification started by
  asking for the build.

### The owner's answers

| Question | Answer |
|---|---|
| **Q1 (C1)** - which page order and image filter are canonical? | The viewer's (2026-12-09) |
| **Q2 (C1)** - should the scan index CB7 and CBT? | Yes, and make them work (2026-12-09) |
| **Q3 (C2)** - do folder URIs cross the domain as `String`, or is `android.net.Uri` allowed? | As `String` (2026-12-09) |

---

## Steps

### Step 2 - The audit

- **Recommended:** `Claude 5.0 Opus · Think ON · Effort Extra High`. This is the audit's judgement, argued to the bar
  above. An unsupported finding reads like a supported one, and no check here catches it.
- **Fallback:** `Grok 4.6 · Effort High` - the other judgement-tier model, from another provider.
- **Fallback notes:** read `AGENTS.md` and the plan index before the code. The live queue is part of the repository's
  particularity.
- **Do:** write `conductor/analysis/MODULARITY_AUDIT.md`: the particularity first, then the candidates, then the list of
  what not to do. The question it has to answer is why this repository kept one flat `:core`, and what that cost,
  measured in duplication and in change coupling.
- **Done when:** every cited path exists, every candidate names a signal, the list of what not to do is not empty, and
  no source file changed.

### Step 5 - The documents

- **Recommended:** `Claude 5.0 Sonnet · Think ON · Effort Extra High`. The text is decided, so the risk is a slip, such
  as misplacing the new rule.
- **Fallback:** `Gemini 3.2 Pro High` - the same tier, another provider.
- **Fallback notes:** load the `rule-placement` skill before adding the line to
  [DOC_GOVERNANCE.md](../../rules/DOC_GOVERNANCE.md).
- **Do:** the row in the material-placement table of DOC_GOVERNANCE §16 that says where an investigation of code is
  written, the audit's row in the [analysis index](../../analysis/INDEX.md), and the CHANGELOG line.

### Step 6 - C1: one comic-archive reader

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. Choosing the canonical page order and filter
  changes behaviour in the I/O path every comic goes through, and a wrong choice compiles and passes every test
  written after it.
- **Fallback:** `Grok 4.7` - the T1 model from another provider.
- **Why:** archive reading exists three times, in `core/data/worker/SafFolderScanWorker.kt` (cover and
  ComicInfo.xml), `viewer/domain/usecase/GetComicInfoUseCase.kt` (page list) and `DecodeComicPageUseCase.kt` (one
  page). The copies disagree:
  - **formats:** the scanner indexes only PDF, CBZ and CBR, and the page decoder has no CBT branch;
  - **page filter:** the scanner rejects `.bmp`;
  - **page order:** the scanner sorts case-sensitively and the viewer does not.
  So CB7 and CBT comics never reach the library, and a cover can differ from the viewer's page 1.
- **Do:**
  1. Write one package, `core/data/archive/`: a reader per format that lists pages in reading order, opens one page
     and reads ComicInfo.xml, with one filter, one natural order, one parser and one downsampling rule.
  2. Make the worker take its cover as page 1 of that reader.
  3. Make both viewer use cases call the same reader.
- **Before the code:** the owner answers **Q1** (which order and filter are canonical; the viewer's is
  recommended) and **Q2** (whether to index CB7 and CBT: a one-line change after C1, and a change users see).
- **Done when:**
  - JVM tests cover the order, the filter, the parser, and the ZIP, TAR and 7z readers; RAR uses a small committed
    fixture, and PDF needs an instrumented test;
  - a test pins that the scanner's cover is the viewer's page 1;
  - `SafFolderScanWorker.kt` is under 600 lines;
  - one comic per indexed format opens on a device;
  - the CHANGELOG has its line, and KI-01 and KI-02 still hold.

### Step 7 - C2: make `ARCHITECTURE.md`'s boundaries true, then guard them

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. Once Q3 is answered, every move and the
  guard are written down to the file, so this is specified execution.
- **Fallback:** `Gemini 3.2 Pro High` - the same tier, another provider.
- **Do:**
  1. Move the WorkManager scheduling (`EnqueueSafFolderScanWorkerUseCase`) and the OS-permission resolution
     (`GetRelevantOsPermissionsUseCase`) behind their domain interfaces into `core/data`.
  2. Carry folder URIs across the domain as `String`, or allow `android.net.Uri` as a documented exception,
     according to **Q3**.
  3. Move `IComicsRepository` and `IComicsFolderRepository` into `core/domain/repository/`.
  4. Drop `insertComics(List<ComicEntity>)` from the interface; nothing calls it through the interface.
     **Done 2026-12-09** ahead of this step, by the reading-progress fix (KI-08): `insertComics` left
     both `IComicsRepository` and `ComicsRepository`, with the DAO's whole-row REPLACE path it was the last caller
     of. Nothing is left to do for this item.
  5. Build Home's preview data from `Comic`, not `ComicEntity`.
  6. Delete the unused `core/data/database/converters/UriConverter.kt`.
  7. Document `:feature-ads` as a leaf UI library a feature may use, in the module graph and line 26.
  8. Add detekt `ForbiddenImport`, scoped with `includes`:
     - `android.*` and `androidx.*` under `core/domain/`;
     - `...core.data.database.*` under `feature-*/`.
- **Done when:**
  - `./gradlew detekt` fails on a planted Android import in `core/domain/` and passes without it;
  - no `core/domain` file imports Android;
  - no feature imports a Room entity;
  - the tests stay green, and `ARCHITECTURE.md` matches the build.

### Step 8 - C3: package roots for `feature-home` and `feature-settings`

- **Recommended:** `Claude Haiku 5.5 · Think ON · Effort Extra High`. A package move of about 41 production files
  and their tests, with no decision in it, checked by the compiler.
- **Fallback:** `Gemini 3.8 Flash High` - the same tier, another provider.
- **Do:** move `feature-home`'s code from `dev.diegoflassa.comiqueta.{di, domain.usecase, ui.*}` to
  `dev.diegoflassa.comiqueta.home.*`, and `feature-settings`'s to `dev.diegoflassa.comiqueta.settings.*`, matching
  each module's `namespace` as `categories`, `viewer` and `ads` already do. Fix the imports in `:app`.
- **Order:** the backlog plan for the Home bottom bar (KI-TBD #10) edits
  `ui/widgets/HomeBottomAppBar.kt` and `HomeBottomBarGeometry.kt`. Run this step before that plan starts or after
  it ends, never while it is open.
- **Done when:** no class in either module lives outside its own root, the build and the tests pass, and
  `ARCHITECTURE.md`'s package section still describes them.

### Step 9 - C4: the zoomable page out of `ViewerScreenContent`

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. A refactor of the most fragile gesture code in
  the app, where behaviour must not move and the boundary of the pure function is a judgement.
- **Fallback:** `Grok 4.7` - the T1 model from another provider.
- **Do:** extract the paged reader's pinch-zoom and pan (in `viewer/ui/ViewerScreen.kt`'s `pageCount > 0` branch,
  lines 243-589) into a `ZoomablePage` composable in `viewer/ui/components/`. Make the scale and offset update a
  pure function that a JVM test pins, covering KI-02's NaN guard (line 484), the clamp and the centroid.
- **Done when:**
  - that JVM test exists and fails with the guard removed;
  - `ViewerZoomPanGestureTest` still passes on a device;
  - a hand check covers pinch, pan, double tap, page curl and webtoon;
  - `ViewerScreen.kt` is under 625 lines.
- Best done together with the next change to the viewer.

---

## Execution log

### Step 2 - done 2026-12-09 (Claude Opus 5.5)

Seven modules, listed from `settings.gradle.kts` at `8c45a7f`, with a clean tree. The audit was written to
`conductor/analysis/MODULARITY_AUDIT.md`. **Verdict:** keep the seven modules, and do not split `:core` into Gradle
modules. Four candidates:

- **C1** replaces three drifted copies of archive reading with one reader. The copies disagree on formats (CB7 and
  CBT are never indexed), on the page filter (`.bmp`) and on the page order (case), so a cover can differ from the
  viewer's page 1.
- **C2** makes `ARCHITECTURE.md`'s boundaries true and guards them with detekt. There are nine `core/domain` files
  with Android imports, a Room entity on a repository interface and in Home's previews, `feature-home ->
  feature-ads`, and a dead duplicate `UriConverter`.
- **C3** gives two features their own package roots.
- **C4** pulls the zoomable page out of a 536-line composable, so that KI-02's NaN guard gets a JVM test.
- **Why `:core` stayed one flat module, and what it cost:** the cost is exactly those boundary leaks, and C2 buys the
  enforcement for less than a module split would.
- **The list of what not to do:** 7 items.
- **Q1 to Q3** were left for the owner, who answered them the same day.

### Step 5 - done 2026-12-09 (Claude Opus 5.5)

- One row in the material-placement table of DOC_GOVERNANCE §16, the audit's row in the analysis index, and a CHANGELOG
  line per unit.
- **Checked:** `git status` showed `CHANGELOG.md`, `conductor/analysis/INDEX.md` and
  `conductor/rules/DOC_GOVERNANCE.md`, plus the new `MODULARITY_AUDIT.md`, so no source file changed; re-listing the
  modules reproduced 7; every path the audit cites exists; every candidate names a signal.
- **Found, outside the step:** git tracked `conductor/rules/architecture.md` and `conductor/rules/ai_behavior.md` in
  lowercase (`core.ignorecase=true`), while every link says `ARCHITECTURE.md` or `AI_BEHAVIOR.md`, so those links broke
  on a case-sensitive checkout.
  - **Done 2026-12-10 (Claude Opus 5.5)**, `6fb80c4`, on the operator's yes: both case-only `git mv`s, contents
    unchanged (hashes checked), with a CHANGELOG line. No tracked link used the lowercase names.

### Step 6 - done 2026-12-09 (Claude Opus 5.5), one device check short until 2026-12-10

The operator said yes, answered Q1 (the viewer's order and filter) and Q2 (index CB7 and CBT, and make them work), and
asked for this task only: Step 9 was not started. Builds and device runs were authorised in the turn.

- **Written:** `core/data/archive/` (one reader per archive family, one page order and filter, one
  ComicInfo.xml parser, one downsampling rule, and the Android facade the worker and both viewer use cases call);
  `ComicFileType.forLibrary`, so the scan indexes CB7 and CBT; CB7 and CBT rows in the statistics; `org.tukaani:xz`,
  without which 7z's LZMA fails at run time. `SafFolderScanWorker.kt` went from 1,037 lines to 596.
- **Tests:** 36 JVM tests in 7 `:core` suites; a hand-built RAR4 fixture with the script that writes it; 7 of 7
  mutations killed, every file restored and its hash checked; `ComicDocumentReaderTest` 6 of 6 and
  `SafFolderScanWorkerTest` 1 of 1 on a Moto G100 (Android 12); the viewer's `ViewerZoomPanGestureTest` 3 of 3, so
  KI-01 and KI-02 hold.
- **Found by the verification and fixed (regression test red, then green):** the scan's parallel file count read a
  folder's display name with no guard, so a folder URI that is not a SAF tree failed the whole scope. Every other
  folder's scan was cancelled, and the worker threw instead of returning its message. The test also needed a
  Firebase app in its own process, because the worker reports to Crashlytics before it returns.
- **Device:** a real scan of one comic per format indexed all five, and every cover is page 1 in the viewer's order
  (red `001.png`, not the yellow `Cover.png` stored first). **Not done:** opening them through the library. The
  phone stayed in landscape, and there the Home bar, whose height follows the window's width, leaves the grid no
  room. The test folder, its five files and their five library rows are still on the phone, because the app cannot
  delete a comic from its library and removing the folder keeps its comics.
  - **Done 2026-12-10 (Claude Opus 5.5).** The debug build of `6fb80c4`, installed over the old one with its
    data kept, in portrait: each of the five opened from Home's carousel on "Page: 1", the red `001.png`. KI-07's
    last box is ticked. Then, on the operator's word, the test was cleared: the folder removed in Settings (the SD
    card's folder kept), `Download/Plan45Comics` deleted, and the five rows deleted from `comics` and `comics_fts`,
    as `deleteComicByFilePathAndFts` does, through `run-as` after a hash-checked backup. The library opened with
    23 comics, integrity ok, and the operator's reading progress intact.
  - **Seen on the way, not fixed:** the scan banner is red with green text. The theme sets
    `secondaryContainer` to `0xFFFF0000` and `onSecondaryContainer` to `0xFF00FF00`, in light and dark
    (`core/theme/Color.kt`, since 2025-08-22): placeholder colours, which only the owner can replace.
- **Findings, not fixed (outside the step):**
  - AGP's `android-test-engine` 1.0.1 fails `connectedDebugAndroidTest` even when every test passes
    (a lone passing `ExampleInstrumentedTest` reproduces it), so instrumented evidence came from `am instrument`;
  - the worker's generic `catch` around the suspending folder scan does not rethrow `CancellationException`
    (`ARCHITECTURE.md`);
  - the CI step `./gradlew detekt ktlintCheck` cannot pass, since no project applies ktlint, and detekt is applied
    only to `:app`;
  - `TEST_COVERAGE.md` still counts 0 instrumented tests in `:feature-viewer`;
  - a Crashlytics record in the worker carries the raw folder URI.

### Step 7 - done 2026-12-09 (Claude Sonnet 5.5), one instrumented run short until 2026-12-10

The owner said yes and answered Q3 (folder URIs cross the domain as `String`); builds were authorised in the session.

- **Written:**
  - `ComicFlags` to `core/domain/model/`; `IComicsRepository` and `IComicsFolderRepository` to
    `core/domain/repository/`, the second on `String`, converted at `ComicsFolderRepository`, which takes and releases
    with one read-and-write flag set;
  - the three folder use cases on `String`; `EnqueueSafFolderScanWorkerUseCase` and `GetRelevantOsPermissionsUseCase`
    to `core/data/worker/` and `core/data/permission/`, their interfaces left in the domain; `feature-settings`'
    `UseCasesSettingsModule`, which re-provided core's concretes, deleted;
  - `ClearLibraryUseCase` and `UpdateComicCoverUseCase`, concrete classes under CORE_RULES §5.4, so Settings and
    the viewer reach the library through use cases, and Home adds a folder through `AddMonitoredFolderUseCase`;
  - Settings' folder picker no longer takes the access itself, and **Home now keeps read and write**, as Settings
    already did - a behaviour change, in the CHANGELOG;
  - Home's previews build `Comic`, not `ComicEntity`; the unused `UriConverter.kt` deleted;
  - `SettingsScreen.kt` (883 lines) split by section into `ui/components/` (395 left), a preview per state for each;
  - root `build.gradle.kts`: `detektDomainBoundary` and `detektFeatureBoundary` (`ForbiddenImport`,
    `config/detekt/boundary-*.yml`), which `./gradlew detekt` runs. `androidx.paging.PagingData` is the one `androidx`
    type the domain keeps, allowed by a negative lookahead in `forbiddenPatterns`, because an `imports` entry must
    match the whole import path;
  - docs: `ARCHITECTURE.md`, KI-04 (three rows were stale: Settings' sources, `[ComicsFolder]` at I/E, the enqueue
    breadcrumb at `logI`), `TEST_COVERAGE.md` (with the `ComicFileTypeTest` Step 6 left out and the viewer's
    instrumented suite), `CI.md`, `MODULARITY_AUDIT.md` (C2 done, Q3 answered), `CHANGELOG.md`.
- **Tests:** in `:core`, `ComicsFolderRepositoryTest` (3, Robolectric), `MonitoredFolderUseCasesTest` (5),
  `ClearLibraryUseCaseTest` and `UpdateComicCoverUseCaseTest` (1 each); in `:feature-settings`,
  `SettingsScreenFolderPickTest` (Compose on Robolectric, a fake `ActivityResultRegistry` answering the picker) and
  three new cases in `SettingsViewModelTest`, now on Robolectric; two new cases in `HomeViewModelTest`;
  `ViewerViewModelCoverTest` (2). `:app:assembleDebug testDebugUnitTest :core:compileDebugAndroidTestKotlin detekt
  --continue` passed.
- **Guard, red then green:** a planted `android.net.Uri`, `androidx.paging.cachedIn` and `core.data` import in
  `core/domain`, and a Room entity in `feature-home`, gave four findings and failed both tasks; both files were restored
  byte-identical, and the guards passed.
- **Mutations:** 8 of 8 killed in three batches credited by influence, each by the suite aimed at it; every file
  restored and byte-checked, and the loop ended. The rerun after it came from the build cache of the green build.
- **Run later:** `SafFolderScanWorkerTest`, whose fake moved to `String`, was not run on the day - no device was
  attached. It ran green on the Moto G100 on 2026-12-10, with the rest of core's, the viewer's and Home's
  instrumented suites, after the four fix units below. iOS does not apply.
- **Findings outside the step**, which the operator asked to have fixed (2026-12-10), each with its outcome:
  - Home's ViewModel and its scan observer read WorkManager and `SafFolderScanWorker`'s keys directly, and Settings
    and the viewer read DataStore directly. **Fixed in unit B** (`2d83bfa`): the scan reaches
    Home as a `LibraryScan` through `IObserveLibraryScanUseCase`, the preferences go through
    `GetViewerPreferencesUseCase` / `UpdateViewerPreferenceUseCase` over `IViewerPreferencesRepository`, and
    `detektFeatureBoundary` also forbids `androidx.work.*`, `androidx.datastore.*` and `core.data.worker.*`;
  - `feature-viewer`'s domain use cases depend on the concrete `ComicDocumentReader` and on Android types, and
    `feature-settings`' `RefreshPermissionDisplayStatusUseCase` takes an `Activity`. **Fixed in unit C**
    (`e0e8ef0`): the viewer's page decoder and comic-info reader moved to `viewer/data/`,
    the permission refresh to `ui/permission/`, and `detektDomainBoundary` covers every feature's `domain/` (config
    renamed `boundary-domain.yml`; four planted imports, three in `feature-home`'s domain and one in `core/domain`,
    each failed it);
  - the viewer's set-as-cover `catch (e: Exception)` swallows `CancellationException`. **Fixed** in `9beb1f3`
    (unit A, with the Home collectors, the thumbnail decode, the worker and the scan saves) and `fa602d6` (unit A2,
    ten more `catch (ex: Exception)` sites the first search missed);
  - `SafFolderScanWorker.kt` is at 600 lines, the decomposition target, with nothing to spare. **No change needed:**
    600 is the target, not a breach; unit A's save helper took it to 579;
  - of Step 6's findings, "detekt is applied only to `:app`" and "`TEST_COVERAGE.md` counts 0 instrumented tests in
    `:feature-viewer`" are closed by this step; the `ktlintCheck` one stands.

### Step 8 - done 2026-12-10 (Claude Sonnet 5.5), `2798b65`

The owner said yes (2026-12-10) and answered "Continue" to the build question this step starts with. The Home bottom-bar
plan (KI-TBD #10) had not started.

- **Written:**
  - 56 files moved: 41 of `feature-home` (32 production, 7 JVM test, 2 instrumented) from
    `dev.diegoflassa.comiqueta.{di, domain.usecase, ui.enums, ui.home, ui.stats, ui.widgets}` to the same sub-packages
    under `dev.diegoflassa.comiqueta.home`, and 15 of `feature-settings` (13 production, 2 test) from
    `dev.diegoflassa.comiqueta.{data.model, di, ui, ui.components, ui.permission}` under `...settings`. The package line
    of each was rewritten from its path; references were rewritten in order, the two `*UseCaseModule`s by class name,
    since both modules had used `...di`; touched import blocks were re-sorted with a comparator that first reproduced
    the order of every file in the tree;
  - `:app`: three imports in `NavDisplay.kt`, the only reference outside the two modules; the four
    `strings_widgets.xml` owner-package comments;
  - docs: `ARCHITECTURE.md` (the package section names the root, and says no class of a feature lives outside it),
    `MODULARITY_AUDIT.md` (C3 done; the status line, which still read "proposal only" with C1, C2 and C4 done, now
    says all four are) and the analysis index, `CHANGELOG.md`; the two full paths in the Home bottom-bar plan.
    The KIs name these files as `feature-home/.../ui/...`, which still resolves.
- **Checked:** the boundary guards select `**/domain/**`, which still matches `home/domain/usecase/`.
- **Verification:** `detekt ktlintCheck lint testDebugUnitTest assembleDebug assembleDebugAndroidTest --continue` -
  green, 2m19s, on the second run; the first failed on a Windows lock on `feature-home`'s `classes.jar`
  ("used by another process"), not on code, and the same command passed unchanged. **190 JVM tests in 39 suites, 0
  failures**; by class and test name the same 190 as before the move, and none of either module outside its root.
- **Not run:** no device run. `HomeScreenTest` and `HomeBottomAppBarTest` moved package and compiled in
  `assembleDebugAndroidTest`; their bodies did not change.

### Step 9 - done 2026-12-10 (Claude Opus 5.5), `9f5cf1b`, pinch and pan not checked by hand

The owner asked for every unblocked Opus task (2026-12-10), which is the yes for this step.

- **Written:**
  - `viewer/ui/components/PageTransform.kt`, pure: the page's scale and offsets, `handlesFrame` (which frames the
    gesture handler takes), `afterFrame` (zoom, the centroid, the fit, the clamp) and `settled` (KI-02's recovery and
    snap), with the thresholds as constants (`MIN_PAGE_SCALE`, `MAX_PAGE_SCALE`, `ZOOMED_IN_SCALE`,
    `SNAP_TO_FIT_SCALE`). Written so a NaN scale takes the same branches as before;
  - `viewer/ui/components/ZoomablePage.kt`: one item of the page curl, with the state, the two restore and report
    effects, the pointer loop and the spread's images, previews for idle, loading, page and spread. The pointer loop's
    bare `try`/`catch` became `kotlin.runCatching` - the receiver overload this scope would pick moves the awaits off
    the restricted scope and does not compile - releasing the navigation lock on every exit, rethrowing cancellation,
    and logging an unexpected failure that used to be swallowed in silence: the one change in behaviour;
  - `WebtoonContent.kt` and `ThumbnailNavBar.kt` moved to `ui/components/` unchanged, with previews; in
    `ViewerScreen.kt` the dead `LocalContext.current` and the page-flip sound's empty `try`/`catch` went, and 1.01
    became `ZOOMED_IN_SCALE`. **933 lines to 484**;
  - docs: KI-01 (its contract still named the handler's old variables), KI-02, the KI index, `TEST_COVERAGE.md`,
    `MODULARITY_AUDIT.md` (C4 done), `CHANGELOG.md`; KI-TBD #3 (the gesture regression tests) closed and
    archived in its history.
- **Verification:** `:feature-viewer:testDebugUnitTest :feature-viewer:compileDebugAndroidTestKotlin :app:assembleDebug
  detekt` green, **46 JVM tests, 0 failures** (17 new in `PageTransformTest`). Mutation: 14 mutants of
  `PageTransform.kt` and a control, one Gradle run each - every mutant killed by the test meant for it, the control
  green, the file restored byte-identical (sha256 checked). The first loop ran nothing, because `cmd` could not find
  `gradlew.bat`; it ended with the file restored and was rerun with the path fixed. `ViewerZoomPanGestureTest` **3/3 on
  the Moto G100** - after the operator unlocked it: on the lock screen all three fail with "No compose hierarchies
  found". The task still exits 1 with every test passed, as before.
- **Hand check** on the Moto G100, on the debug build of this tree, in one of the owner's comics: the page curl by
  swipe both ways, the right and left tap zones, a centre double tap (the screen byte-identical before and after: no
  zoom), webtoon scrolling continuously and double-page mode turning by spread. **Pinch and pan were not checked by
  hand**: the phone's SELinux denies the shell's `sendevent`, and `input` drives one finger only. They are covered on
  that phone by the instrumented suite's two-finger pinch and zoomed pan, through the same `ZoomablePage`. Both
  reading-mode switches and the comic's reading position were put back as found.
- **Not run:** iOS (not applicable). The ktlint wiring left uncommitted in this tree from earlier the same day was
  present during these builds; it adds tasks but changes no compilation.

---

## After the plan

The log above is as it was written on the day. Two of the points it leaves open were closed right after, outside this
plan:

- the scan banner's red and green (Step 6): `e2975da`, with a contrast test over both colour schemes;
- the CI step `./gradlew detekt ktlintCheck` (Step 6): `e9a5002`.
