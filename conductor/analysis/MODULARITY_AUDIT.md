# Modularity audit - Comiqueta

**Date:** 2026-12-09, at `8c45a7f`. **Question:** where would splitting or merging something - a function, a class, a
package, a Gradle module - buy something measurable in this repository, and where would it not?
**Verdict:** the seven-module shape is fine and `:core` should **not** be split into Gradle modules. Two things are
worth doing: **one comic-archive reader** in place of the three that have drifted apart (C1), and **making the
boundaries `ARCHITECTURE.md` already states true again**, with a lint guard so they stay true (C2). C3 and C4 are
smaller.

**Status: all four candidates were carried out**, C1 and C2 on 2026-12-09, C3 and C4 on 2026-12-10, each after
the owner's yes; each section below says where. The audit itself changed nothing in this repository. Each candidate is executed only after
the owner approves that candidate in writing; approving one approves nothing else. The candidates' tasks and their
execution log are in [the archived plan](../plannings/archived/modularity_audit_plan.md) (PLAN_45, Steps 6-9). Where
this audit and this repository's rules disagree, the rules win.

**Source of the principle** (opinion, not a contract; the talk is
[`references/MODULARITY_TALK.md`](../references/MODULARITY_TALK.md), reviewed against this repository in
[MODULARITY_TALK_REVIEW.md](MODULARITY_TALK_REVIEW.md)): a module exists at every scale - function, class, package,
library. The signals to split are **duplicated code**, **a function or class doing more than one thing**, and anything
**"unwieldy, too glued together"**; past a sweet spot, more modules only add complexity. Every candidate below names
its file, its signal, what it buys and what it costs. A finding without all four is not a finding.

---

## The particularity

Android-only, Hilt, Room, Nav 3. Seven modules: `:app`, one flat `:core` (90 files, 4,881 lines: `data`, `domain`,
`di`, `model`, `navigation`, `theme`, `ui`), and five `feature-*` modules (`home` 4,634 lines, `viewer` 4,089,
`settings` 1,464, `categories` 668, `ads` 570). About 16,600 lines of production code and 19 test files, six of them
the Android template's `Example*Test` placeholders. Nothing tests the archive readers, the cover extraction or the page
decoder: the worker has one instrumented start test (`SafFolderScanWorkerTest`).

`ARCHITECTURE.md` describes layers inside `:core` that no module boundary enforces: `core/domain` is "pure Kotlin, zero
Android imports", repositories are domain interfaces, entities are Room-only, and features never depend on each other.
Read against the code, **those boundaries are where this repository's modularity cost shows**, not in its module count.

Builds need the owner's confirmation in the turn (`AGENTS.md` rule 2), so every candidate's verification starts by
asking for it.

---

## C1 - One comic-archive reader, used by the scanner and the viewer

**Done 2026-12-09**, after the owner's yes, with Q1 and Q2 answered (below). The reader is `core/data/archive/`, and its contract is [KI-07](../knowledge/KI-07-COMIC-ARCHIVE-READER.md). The evidence below is the state before it.

**Signal: duplicated code.** Archive reading is written three times, and the copies disagree.

| | `core/data/worker/SafFolderScanWorker.kt` | `viewer/domain/usecase/GetComicInfoUseCase.kt` | `viewer/domain/usecase/DecodeComicPageUseCase.kt` |
|---|---|---|---|
| Does | the cover (569-805) and ComicInfo.xml (825-961) at scan time | the page list and ComicInfo.xml | one page's bitmap |
| Formats | **indexes PDF, CBZ, CBR only** (400-404); ComicInfo for **CBZ only** (836) | PDF, CBZ, CBR, CB7, CBT | PDF, CBZ, CBR, CB7 - **no CBT** |
| Page filter | jpg, jpeg, png, webp, gif (962-968) | the same **plus `.bmp`** (65-70) | the same **plus `.bmp`** (31-37) |
| Page order | `AlphanumComparator` (971-1036): **case-sensitive**, `BigInteger` | its own lambda (37-63): **case-insensitive**, `toLong()` | - |
| Downsampling | `calculateInSampleSize` on height and width (806-823) | - | its own, on width only (54-64) |

What that costs today, read from the code (not reproduced on a device):

- **CB7 and CBT comics never reach the library.** `ARCHITECTURE.md` lists five supported formats and
  `core/model/ComicFileType.kt` declares all five, but the scanner only indexes three. The viewer can list a CB7's or
  a CBT's pages, and cannot decode a CBT page at all.
- **The library cover is not always the page the viewer opens on.** The scanner picks the first image under its own
  order and filter, and the viewer's page 1 is the first under different ones. An archive holding `Cover.jpg` and
  `a01.jpg` sorts `Cover.jpg` first for the scanner and `a01.jpg` first for the viewer, and an archive whose first
  page is a `.bmp` gets the second page as its cover.
- `SafFolderScanWorker.kt` is **1,037 lines**, past this repository's 625-line limit (`AGENTS.md` rule 22). It holds
  seven jobs: running the work, the foreground notification, walking SAF folders, extracting covers in every format,
  downsampling, parsing ComicInfo.xml and a natural sort.

**Proposal.** One package, `core/data/archive/`, owning what all three copies do: list an archive's pages in reading
order, open one page, read its ComicInfo.xml. One page filter, one natural order, one ComicInfo parser, one
downsampling rule, with one reader per format (a format family is a genuine second implementation, so a type per
format is warranted here). The worker takes its cover as the first page in that order, and the two viewer use cases
call the same reader.

- **Buys:** format support decided once. The cover is page 1 by construction. Pure JVM tests become possible: the
  natural order, the filter, the ComicInfo parser, and the ZIP, TAR and 7z readers can all be tested, because
  commons-compress can write those archives inside a test. The worker loses about 470 lines and drops under 600
  without an artificial split.
- **Costs:** about 1,000 lines touched across `:core` and `:feature-viewer`, in the most fragile I/O path in the app:
  SAF streams, and the temporary files RAR and 7z need for random access. A RAR test needs a small committed `.cbr`
  fixture, because no Java library writes RAR. A PDF test needs an instrumented run, because `PdfRenderer` is
  Android-only.
- **Owner decisions, before the code:**
  - **Q1.** Which order and filter are canonical. I recommend the viewer's: case-insensitive and `.bmp` included,
    because that is what the reader sees. The covers of affected archives then change on the next scan.
  - **Q2.** Whether CB7 and CBT should be indexed. After C1 it is a one-line change. It changes what users see in
    their library, so it is the owner's call and not the refactor's.
- **Verification:** a JVM test per reader and helper. One test pins that the scanner's cover page equals the viewer's
  page 1 for the same archive. A device check opens one comic of each indexed format.

## C2 - Make `ARCHITECTURE.md`'s boundaries true, then guard them

**Done 2026-12-09**, after the owner's yes, with Q3 answered (below). The guards are two root tasks that
`./gradlew detekt` runs, `detektDomainBoundary` and `detektFeatureBoundary`; a planted `android.net.Uri`, an
`androidx.paging` import other than `PagingData`, a `core.data` import in `core/domain` and a Room entity in a feature
each failed them, and the tree passes. `androidx.paging.PagingData` is the one `androidx` type the domain keeps,
because the paged list is the repository's contract. The ViewModels reach the library through use cases, and Settings
no longer takes a folder's access itself. Since 2026-12-10, Home, Settings and the viewer are off WorkManager and
DataStore as well. The scan reaches Home as a `LibraryScan` through `IObserveLibraryScanUseCase`, and the viewer's
reading preferences go through `GetViewerPreferencesUseCase` and `UpdateViewerPreferenceUseCase` over
`IViewerPreferencesRepository`. `detektFeatureBoundary` now also fails on an `androidx.work.*`, `androidx.datastore.*`
or `core.data.worker.*` import in a feature. The features' own `domain/` packages are pure Kotlin too, since the same
day: the viewer's page decoder and comic-info reader, which open the file through its content `Uri`, moved to
`viewer/data/`, Settings' permission rows, which need an `Activity`, moved to `ui/permission/`, and
`detektDomainBoundary` now covers every feature's `domain/` as well as `core/domain`, with its config renamed
`boundary-domain.yml`. The evidence below is the state before C2.

**Signal: "too glued together".** Inside one module, nothing stops a layer from reaching another, and these did:

- **`core/domain` imports Android in 9 files**, against `ARCHITECTURE.md` lines 19 and 23:
  - `android.net.Uri` in 7 use cases;
  - `android.content.Intent` in 2;
  - `android.Manifest` and `android.os.Build` in `permission/GetRelevantOsPermissionsUseCase.kt`;
  - `androidx.work.*` in `usecase/EnqueueSafFolderScanWorkerUseCase.kt`, which schedules a WorkManager request from
    the domain.
- **Two of the three repository interfaces live in `data`.** `IComicsRepository` and `IComicsFolderRepository` are in
  `core/data/repository/`, while `ICategoryRepository` is in `core/domain/repository/` (line 24 says they are domain
  interfaces).
- **A Room entity crosses into domain and UI**, against line 25:
  - `IComicsRepository.insertComics(List<ComicEntity>)` (`IComicsRepository.kt:25`) exposes one on the interface,
    yet nothing calls it through the interface: the worker calls `ComicsDao.insertComicsAndFts` directly (worker
    lines 380, 530 and 544).
  - `feature-home` builds preview data from `ComicEntity` in `ui/widgets/ComicsContent.kt:37`,
    `ui/home/HomePreviewContent.kt:65` and `ui/widgets/ComicsPreviewContent.kt:38`.
- **One feature depends on another.** `feature-home/build.gradle.kts:17` depends on `:feature-ads`, for `BannerAdView`
  in `ui/home/HomeScreenContent.kt:51` and `HomePreviewContent.kt:62`, against line 26.
- **A dead duplicate converter.** `core/data/database/converters/UriConverter.kt` is an `object` that maps null to
  `Uri.EMPTY` and `""`. Room uses the other one, `converter/UriConverters.kt` (`ComicDatabase.kt:16`), which keeps
  null. The dead copy is a trap for the next `@TypeConverters`.

**Proposal**, in this order:

1. Move the WorkManager scheduling and the OS-permission resolution behind their domain interfaces into `core/data`.
2. Carry folder URIs across the domain as `String`, as `Comic` already carries `filePath` and `coverPath`, and
   convert at the data seam. Or, if the owner prefers (**Q3**), write `android.net.Uri` into line 23 as the one
   allowed exception.
3. Move the two repository interfaces into `core/domain/repository/`, and drop `insertComics` from the interface.
4. Build Home's preview data from `Comic`.
5. Delete `converters/UriConverter.kt`.
6. Amend the module graph and line 26. `:feature-ads` is a leaf UI library that depends only on `:core`, so a feature
   may use it. That beats threading a banner slot through `:app` for one call site, which `AI_BEHAVIOR.md` §2 would
   call premature.
7. Add detekt's `ForbiddenImport`, scoped with `includes`, so the next leak fails `./gradlew detekt` instead of
   waiting for an audit:
   - `android.*` and `androidx.*` under `core/domain/`;
   - `dev.diegoflassa.comiqueta.core.data.database.*` under `feature-*/`.

- **Buys:** what a `:core:domain` Gradle module would enforce, without splitting `:core` (see the do-nothing list).
  This answers why Comiqueta did not converge on the shape of its siblings, and what that cost: the cost is exactly
  these leaks.
- **Costs:** about 20 files. The `Uri` decision touches 7 use cases and their callers. Moving the two interfaces
  changes imports in `:core`, `feature-*` and the tests, and the detekt config changes.
- **Verification:**
  - the guard fails on a planted `import android.net.Uri` in `core/domain/`, and passes once it is removed;
  - the existing tests stay green.

## C3 - Give `feature-home` and `feature-settings` their own package roots

**Done 2026-12-10**, after the owner's yes. Every class of `feature-home` now lives under
`dev.diegoflassa.comiqueta.home` and every class of `feature-settings` under `dev.diegoflassa.comiqueta.settings`,
the sub-packages unchanged (`home.ui.widgets`, `settings.ui.components` and so on), and the two `*UseCaseModule`s no
longer share `...di`. `:app` changed three imports; `ARCHITECTURE.md`'s package section names the root. The
evidence below is the state before it.

**Signal: a package is a module too, and two modules share these.**
- **`feature-home`** has namespace `dev.diegoflassa.comiqueta.home`, but its code is in
  `dev.diegoflassa.comiqueta.{di, domain.usecase, ui.*}`.
- **`feature-settings`** has namespace `...settings`, but its code is in
  `dev.diegoflassa.comiqueta.{data.model, di, domain.usecase, ui}`.
- **The overlap:** both modules put classes in `dev.diegoflassa.comiqueta.di` and
  `dev.diegoflassa.comiqueta.domain.usecase`.
- **The other features** (`categories`, `viewer`, `ads`) already live under `dev.diegoflassa.comiqueta.<feature>`.

- **Buys:** a package name says which module owns a class again. Two same-named classes in the shared packages (each
  module already has a `*UseCaseModule` in `...di`) can no longer collide at dex merge.
- **Costs:** a mechanical move of about 41 production files and their tests in two modules, plus imports in `:app`.
  The compiler checks every one.

## C4 - Pull the zoomable page out of `ViewerScreenContent`

**Done 2026-12-10**, after the owner's yes. The page is `viewer/ui/components/ZoomablePage.kt`, its arithmetic the pure `PageTransform.kt` beside it, pinned by the JVM's `PageTransformTest`; the contract is [KI-01](../knowledge/KI-01-VIEWER-PINCH-ZOOM-FIX.md) and [KI-02](../knowledge/KI-02-VIEWER-PINCH-ZOOM-NAN-FIX.md). `ViewerScreen.kt` went from 933 lines to 484, `WebtoonContent` and `ThumbnailNavBar` moving to `ui/components/` unchanged. The evidence below is the state before it.

**Signal: a function doing more than one thing.** `viewer/ui/ViewerScreen.kt` is **922 lines**, past the 625 limit.
`ViewerScreenContent` runs from line 160 to 695: one composable of 536 lines. Its `pageCount > 0` branch (243-589)
holds the paged reader with the pinch-zoom and pan handler written inline:
- `pointerInput` near line 373;
- the zoom-around-the-centroid arithmetic at 485-488;
- `graphicsLayer` at 522.

KI-01 and KI-02 fixed that code. The device suite `ViewerZoomPanGestureTest` pins the gesture contract: two fingers
zoom, one finger turns the page at 1x, and one finger pans once zoomed. Nothing pins KI-02's NaN guard (line 484),
because the arithmetic it protects is inline, where only a device can reach it.

- **Proposal:** a `ZoomablePage` composable in `viewer/ui/components/`, with the scale and offset update as a pure
  function that a JVM test pins: the NaN guard, the clamp, the centroid.
- **Buys:** KI-02's fix gets the regression test that `CORE_RULES` §12 asks every fix for, on the JVM rather than
  only on a device, and the file goes under the limit.
- **Costs:** it is the most fragile gesture code in the app, and behaviour must not move. A hand check on a device
  covers pinch, pan, double tap, page curl and webtoon. It is best done with the next change to the viewer.

---

## Considered and deliberately not done

1. **Splitting `:core` into Gradle modules** (`:core:domain` as a JVM library, `:core:data`, `:core:ui`, the shape
   BipSale and Slotify have). This was the main question for this repository. At 4,881 lines, the module's only
   measurable cost is the eroded layering, which C2 repairs and its detekt guard enforces at a fraction of the cost.
   A pure-JVM domain would also need every SAF `Uri` wrapped first. Revisit only if leaks come back under the guard.
2. **A Gradle module for the archive reader.** A package in `:core` is the right scale, and both of its consumers
   already depend on `:core`.
3. **Inverting `feature-home -> feature-ads` with a slot** passed from `:app`. That is plumbing for one call site; C2
   documents the dependency instead.
4. **`viewer/ui/anim/pageFlip/`** (11 files, about 1,900 lines). It is already one cohesive package with one consumer.
5. **`GetCategoriesUseCase` (`:core`) and `LoadCategoriesUseCase` (`feature-home`)**: near-identical names, but
   different queries (`getEditableCategories` and `getAllCategories`). They are not duplicates.
6. **`feature-settings/.../ui/SettingsScreen.kt` (896 lines).** It is already split into one function per section. Its size
   breaks rule 22, which the next task touching it fixes by moving the sections into `ui/components/`, the layout
   `ARCHITECTURE.md` already prescribes. That is not a boundary question.
7. **`core/theme/Color.kt` (417 lines)** is one palette with one job. **`core/data/timber/`** is small and cohesive.

## Open questions for the owner

- **Q1 (C1):** which page order and image filter are canonical? I recommend the viewer's. **Answered 2026-12-09: the viewer's.**
- **Q2 (C1):** should CB7 and CBT be indexed, as `ARCHITECTURE.md` says they are supported? **Answered 2026-12-09: yes, with whatever code they need to work** - which was the `xz` library 7z's coders load, a CBT page decoder, and CB7 and CBT counts on the statistics screen.
- **Q3 (C2):** should folder URIs cross the domain as `String` (recommended), or should `android.net.Uri` be allowed
  there as a documented exception? **Answered 2026-12-09: as `String`.**
