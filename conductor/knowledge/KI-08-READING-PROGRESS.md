# KI-08: Reading Progress - the Saved Page, the Page Count and Who Writes Which Column

**Scope:** `core/data/database/` (the `comics` table, its migrations and `ComicsDao`), `core/data/worker/SafFolderScanWorker.kt`
(what a scan writes), `core/domain/usecase/comic/UpdateComicProgressUseCase.kt`, `feature-viewer/.../ui/ReadingProgressRecorder.kt`,
`ViewerViewModel.kt`, `ViewerScreen.kt` (the save on leaving), `feature-viewer/.../ui/components/CurlPages.kt` (resuming
the page curl), `feature-viewer/.../ui/components/WebtoonContent.kt`
(which page a webtoon scroll reports), `feature-home/.../ui/widgets/` (what the library shows)
**Last verified:** 2026-12-16
**Reflects code:** `b938b17`

## Problem

Every Home row read "Chapter 0 - Page 0", whatever had been read. The row printed two model fields nothing ever
filled in; the page count it needed was never stored; and the page save wrote the whole row back from a lossy copy,
blanking the file name and the ComicInfo.xml fields, while a rescan's whole-row REPLACE could wipe the reading
progress. In double-page mode the viewer could open on the wrong page, because its page-curl state was seeded with a
page index where a spread index belongs.

## Root Cause / Rules

1. **Column ownership.** The library scan owns `file_path`, `folder_path`, `file_name`, `cover_path`, `title`,
   `author`, `volume`, `number`, `year`, `page_count` and `last_modified` - the set `ComicScanFields` names. The reader
   owns `last_page`, `was_read`, `is_favorite` and `comic_category_id`. `created` is written once, on insert. No
   writer sends a column it does not own, so neither can overwrite the other from a copy it read earlier.
2. **A scan saves through `ComicsDao.saveScannedComics`**, one transaction: a comic seen for the first time is
   inserted whole (`IGNORE` on a known one), a known one has only its `ComicScanFields` updated, and each comic's
   search row is deleted and written again. `comics_fts` is FTS4 and keys on an implicit rowid, so an insert never
   replaces a row - the delete is what keeps exactly one search row per comic. The delete binds at most 500 paths
   at a time, under SQLite's 999-argument limit.
3. **The reader saves through `ComicsDao.updateReadingProgress`**: `last_page`, `page_count` and `was_read`, nothing
   else; it returns the rows changed, and 0 - no comic at that path - is logged as not saved.
4. **What a saved page means** (`UpdateComicProgressUseCase`): `last_page` is the 0-based index of the page; the comic
   is read when that page is its last, and unread on any other page, going back included. A comic with no counted
   pages is never marked read.
5. **The dwell rule** (`ReadingProgressRecorder`): a page is saved only after it has stayed on screen for
   `PAGE_DWELL_BEFORE_SAVE`, **3 seconds**, with no other page replacing it. Turning or flicking a page takes well
   under a second and reading one ten seconds or more; three seconds sits between, so browsing - flicking, or
   glancing through the thumbnails - never moves the saved place, and a page read faster costs only reopening one
   page earlier. The same page shown again keeps its clock; the page already saved schedules nothing; a save the
   library refused is tried again when the reader comes back to the page. Closing the viewer (`ViewerIntent.ViewerClosed`,
   sent from the screen's `onDispose`) and opening another comic cancel the pending save.
6. **The page count** comes from the scan - the archive's page list, a PDF's page count through the same renderer
   as its cover, 1 for any other format - and from the viewer, which stores its own count with every save. A
   comic scanned before version 3, or whose archive could not be read, reads 0 - not counted - until either counts
   it; a rescan that cannot read a known comic keeps the count already stored.
7. **Resuming.** The viewer opens on the saved page, clamped into the comic. The page-curl state is created once per
   comic and per page layout (`rememberPageCurlState(comicPath, isDoublePageMode, ...)`), seeded with the page the
   reader is on - or, two pages to a spread, the spread holding it - and then moved only by the screen's two effects.
   A saved right-hand page of a spread opens the spread from its left-hand page, which becomes the page saved.
   Reopening the comic still loaded restarts the dwell on the page it shows, without reading the library again.
8. **What the library shows** (`ReadingPosition.kt`): the page number - the saved index plus one - as "Page X of Y",
   or "Page X" while the pages are not counted, in every locale (`strings_widgets.xml`). The number never passes a
   counted total, since a file replaced by a shorter one keeps its old index until it is opened again. The list row
   shows it for every comic, a placeholder row keeps the empty line; a progress bar, in the list row and on the
   cover, marks a comic started and not finished whose pages are counted.
9. **Schema.** Version 3 added `page_count INTEGER NOT NULL DEFAULT 0` and rebuilt `comics_fts` once from `comics`,
   clearing the duplicate rows earlier rescans had left. Every step is a real migration in `ComicDatabaseMigrations`
   (CORE_RULES §13); there is no destructive fallback in any build type.
10. **Which page webtoon mode reports** (`WebtoonContent`): the first visible item, except at the end of the list.
    A list cannot scroll a short last page to the top, so once it cannot scroll further and every page on screen
    shows its image, the last page is reported - a comic shorter than the screen included. Until then (before the
    first layout, or while a page on screen is a placeholder) the end says nothing, and the page the viewer is on is
    never moved back from there: it is still on screen, which is how a comic reopened on a short last page stays on
    it. A jump near the end is clamped while its pages are placeholders, so the list goes to the page again once its
    image arrives, unless the reader is scrolling. The position is observed through `snapshotFlow`, and a report is
    sent only when it differs from the page the viewer is on; the collector lives as long as the list, so it reads
    that page and the callback through `rememberUpdatedState`; captured directly they go stale, and scrolling back to
    the opening page is lost. A page the viewer sets scrolls the list and is not reported back.
11. **Which pages are decoded** (`pagesToKeep`): what is on screen and the page the viewer is on, each with the preload
    count either side, however small that count is. A webtoon's list reports the range it shows
    (`ViewerIntent.PagesOnScreen`), which loads pages without moving the current page or recording anything; a spread is
    both its pages. A kept page stays in the state even when the bitmap cache has dropped it, since decoding it again
    would put a placeholder in the list for a moment, and a change of layout reloads for the new one.

## Fix / Implementation

| Piece | Role |
|---|---|
| `ComicScanFields` + `scanFields()` | The scan-owned column subset, for Room's partial `@Update` |
| `ComicDatabaseMigrations` | `MIGRATION_1_2`, `MIGRATION_2_3`, registered together as `ALL` |
| `ScannedComic.pageCount` | The page count `ComicDocumentReader.readForLibrary` returns with the cover and ComicInfo.xml |
| `ReadingProgressRecorder` | The dwell clock, scoped to the view model |
| `WebtoonContent` | Scrolls to the page the viewer sets and reports the page at the top, or the last page at the end |
| `ReadingPosition`, `readingPosition()`, `isReadingInProgress()` | The Home label and the progress-bar condition, shared by the list row and the cover |

## Validation

- [x] `ViewerViewModelPageWindowTest` (5, `:feature-viewer`, Robolectric): the pages a webtoon shows are decoded and a
      shown one keeps its image when the current page moves; both pages of a spread are decoded with nothing preloaded,
      a layout chosen after the comic opened included; paged mode ignores a webtoon's range. 2026-12-16.
- [x] `ComicsDaoReadingProgressTest` (`:core`, Room on Robolectric, FTS4 included): a page turn writes the progress
      and nothing else; a rescan refreshes the scan's columns and keeps the reader's; one search row per comic after a
      rescan. 2026-12-09: 7 of 7.
- [x] `UpdateComicProgressUseCaseTest` (5), `ReadingProgressRecorderTest` (9, the dwell on virtual time),
      `ViewerViewModelReadingProgressTest` (5), `ViewerScreenResumeTest` (5, Compose on Robolectric),
      `ReadingPositionTest` (8) and `ComicListItemTest` (6, Compose on Robolectric) are green. 2026-12-09: 45 new JVM
      tests, 107 in every module, 0 failures.
- [x] Mutations, each credited only where no other mutation in its run could break the suite: no search-row delete,
      the scan's insert back to REPLACE, read without a page count, no dwell, the page index shown as the page number
      (one run); close keeping the pending save, the curl state seeded with the page index (a second run). 2026-12-09:
      7 of 7 killed. The old seed is caught only by a saved right-hand page, which it asks for twice: on an even page
      the screen's first effect corrects the seed before the second reads it.
- [x] `ComicDatabaseMigrationTest` (instrumented, `MigrationTestHelper` against `schemas/`): 1 to 3 and 2 to 3 keep
      every row and its progress, 2 to 3 leaves one search row per comic, and the app's own builder opens a version 1
      file. `ComicDocumentReaderTest` counts a PDF's pages and an archive's. 2026-12-09, on a Moto G100 with Android 12: 11 of 11 with
      `SafFolderScanWorkerTest`, and 2 of 2 mutations killed (2 to 3 without the rebuild, archives reporting 0 pages).
- [x] `WebtoonContentTest` (11, `:feature-viewer`, Compose on Robolectric): the page at the top is reported, nothing is
      reported on opening, a page the viewer moves to is not reported back, and scrolling back to the opening page is
      reported. At the end of the list: a short last page and a comic shorter than the screen report the last page;
      placeholders report nothing; a comic reopened on its last page stays on it and shows it once the images arrive;
      scrolling back from the end reports the top page again; a jump away from the end is not undone. 2026-12-16: 5 of
      the 7 new cases fail on the old body (the other two are guards), and 3 of 3 mutations are killed (the end taken
      from placeholders, the viewer's page moved back at the end, no second scroll once the image arrives).
- [x] The Home rows show the page on a device after a real read, and a reopened comic resumes there. 2026-12-16, on a
      Moto G100 with Android 12 (debug build 813), in portrait: a comic saved at page 12 of 30 opened there; one page
      forward, held past the dwell, made its Home row read "Page 13 of 30"; after a force-stop it reopened on 13 / 30;
      turned back and held, the row read "Page 12 of 30" again.
