# KI-08: Reading Progress - the Saved Page, the Page Count and Who Writes Which Column

**Scope:** `core/data/database/` (the `comics` table, `ComicsDao` and `SortKey.kt`), `core/data/util/FolderDocumentPrefix.kt` (which
comics a monitored folder holds), `core/domain/usecase/folder/RemoveMonitoredFolderUseCase.kt` (the removal of a folder),
`core/data/worker/MissingComicsHider.kt` (the scan's reconciliation), `core/data/worker/SafFolderScanWorker.kt` (what a scan writes), `core/domain/usecase/comic/UpdateComicProgressUseCase.kt`, `feature-viewer/.../ui/ReadingProgressRecorder.kt`,
`ViewerViewModel.kt`, `PageArranger.kt` (a change of layout), `ViewerScreen.kt` (the save on leaving), `feature-viewer/.../ui/components/CurlPages.kt` (resuming
the page curl), `feature-viewer/.../ui/components/WebtoonContent.kt`
(which page a webtoon scroll reports), `feature-home/.../ui/widgets/` (what the library shows)
**Last verified:** 2027-01-01
**Reflects code:** `02e1d59` (2026-12-25), with rule 10 as of the commit after `1c0e5e3` and rule 8 as of the commit after `4b01f50`

## Problem

Every Home row read "Chapter 0 - Page 0", whatever had been read. The row printed two model fields nothing ever
filled in; the page count it needed was never stored; and the page save wrote the whole row back from a lossy copy,
blanking the file name and the ComicInfo.xml fields, while a rescan's whole-row REPLACE could wipe the reading
progress. In double-page mode the viewer could open on the wrong page, because its page-curl state was seeded with a
page index where a spread index belongs.

## Root Cause / Rules

1. **Column ownership.** The library scan owns `file_path`, `folder_path`, `file_name`, `cover_path`, `title`,
   `author`, `volume`, `number`, `year`, `page_count`, `last_modified`, `is_hidden` and `title_sort` - the set `ComicScanFields` names;
   the scan always writes `is_hidden` false (rule 12) and `title_sort` from the title it read (rule 13). The reader owns `last_page` and `was_read`, and the
   comic's menu on Home `is_favorite` and `comic_category_id` (rule 14); neither writes `is_hidden`. `reading_direction`, the user's choice of
   which way that comic is read (null until made), is written by `updateReadingDirection` alone. `created` is written
   once, on insert. No writer sends a column
   it does not own, so neither can overwrite the other from a copy it read earlier.
2. **A scan saves through `ComicsDao.saveScannedComics`**, one transaction: a comic seen for the first time is
   inserted whole (`IGNORE` on a known one), a known one has only its `ComicScanFields` updated, and each comic's
   search row is deleted and written again. `comics_fts` is FTS4 and keys on an implicit rowid, so an insert never
   replaces a row - the delete is what keeps exactly one search row per comic. The delete binds at most 500 paths
   at a time, under SQLite's 999-argument limit.
3. **The reader saves through `ComicsDao.updateReadingProgress`**: `last_page`, `page_count` and `was_read`, nothing
   else; it returns the rows changed, and 0 - no comic at that path - is logged as not saved.
4. **What a saved page means** (`UpdateComicProgressUseCase`): `last_page` is the 0-based index of the page; the comic
   is read when that page is its last, and unread on any other page, going back included. A comic with no counted
   pages is never marked read. With two pages to a spread, the spread that shows the last page saves the last page,
   whichever of the two the reader is on (`reachedPage` in `PageSpread.kt`); any other spread saves the current page.
   A change of layout is no change of page: when the last page was on screen beside the current one and is no longer,
   the comic stays read (`ViewerUIState.hasSeenLastPage`), over a rotation too, until the reader is on another page.
5. **The dwell rule** (`ReadingProgressRecorder`): a page is saved only after it has stayed on screen for
   `PAGE_DWELL_BEFORE_SAVE`, **3 seconds**, with no other page replacing it. Turning or flicking a page takes well
   under a second and reading one ten seconds or more; three seconds sits between, so browsing - flicking, or
   glancing through the thumbnails - never moves the saved place, and a page read faster costs only reopening one
   page earlier. The same page shown again, in another layout too, keeps its clock; the page already saved schedules nothing; a save the
   library refused is tried again when the reader comes back to the page. Closing the viewer (`ViewerIntent.ViewerClosed`,
   sent from the screen's `onDispose`) and opening another comic cancel the pending save.
6. **The page count** comes from the scan - the archive's page list, a PDF's page count through the same renderer
   as its cover, 1 for any other format - and from the viewer, which stores its own count with every save. A
   comic scanned before version 3, or whose archive could not be read, reads 0 - not counted - until either counts
   it; a rescan that cannot read a known comic keeps the count already stored.
7. **Resuming.** The viewer opens on the saved page, clamped into the comic. `ViewerBody` keys the whole of `CurlPages`
   on the comic, the page layout and the reading direction, so the page-curl state, the taps and the page zoom are all made
   again for a new one: keyed on the state alone, the taps went on turning the old one. It is seeded with the page the
   reader is on - or, two pages to a spread, the spread holding it - and then moved only by the screen's two effects.
   The two effects compare spreads, not pages, so the second page of a spread - saved, or chosen from the thumbnails -
   stays the current page while its spread is on screen.
   Reopening the comic still loaded restarts the dwell on the page it shows, without reading the library again.
8. **What the library shows** (`ReadingPosition.kt`): the page number - the saved index plus one - as "Page X of Y",
   or "Page X" while the pages are not counted, in every locale (`strings_widgets.xml`). The number never passes a
   counted total, since a file replaced by a shorter one keeps its old index until it is opened again. The list row
   shows it for every comic, a placeholder row keeps the empty line; a progress bar, in the list row and on the
   cover, marks a comic started and not finished whose pages are counted. On a cover it stands on a band of the
   cover scrim, wider than the bar, so that a pale page does not swallow the part read (`ComicCoverImageTest`).
9. **Schema.** Version 3 added `page_count INTEGER NOT NULL DEFAULT 0` and rebuilt `comics_fts` once from `comics`,
   clearing the duplicate rows earlier rescans had left, and the version also carries `is_hidden INTEGER NOT NULL
   DEFAULT 0` (rule 12), `reading_direction TEXT` (rule 1), `title_sort TEXT` and `categories.name_sort TEXT NOT NULL`
   (rule 13). The database keeps no `Migration`, because no version has been
   released (CORE_RULES §13): the two steps that existed until 2026-12-18 were removed, and a development device whose
   database no longer matches clears the app's data. There is no destructive fallback in any build type.
10. **Which page webtoon mode reports** (`WebtoonContent`): the first visible item, except at the end of the list.
    A list cannot scroll a short last page to the top, so once it cannot scroll further and every page on screen
    shows its image, the last page is reported - a comic shorter than the screen included. Until then (before the
    first layout, or while a page on screen is a placeholder, a failed page's 400 dp one included) the end says nothing, and the page the viewer is on is
    never moved back from there: it is still on screen, which is how a comic reopened on a short last page stays on
    it. A jump near the end is clamped while its pages are placeholders, so the list goes to the page again once its
    image arrives, unless the reader is scrolling. The position is observed through `snapshotFlow`, and a report is
    sent only when it differs from the page the viewer is on; the collector lives as long as the list, so it reads
    that page and the callback through `rememberUpdatedState`; captured directly they go stale, and scrolling back to
    the opening page is lost. A page the viewer sets scrolls the list and is not reported back.
11. **Which pages are decoded** (`pagesToKeep`): what is on screen and the page the viewer is on, each with the preload
    count either side, however small that count is. A webtoon's list reports the range it shows
    (`ViewerIntent.PagesOnScreen`), which loads pages without moving the current page or recording anything; a spread is
    both its pages. A kept page stays in the state, since decoding it again
    would put a placeholder in the list for a moment. A change of layout forgets the range of the webtoon and reloads for
    the new one; the other layouts do not read the range, so a webtoon already gone that still reports one changes nothing
    (`PageArranger`).
12. **A hidden comic.** `comics.is_hidden` (default false) marks a comic whose file cannot be found. The row stays,
    with its reading progress, read flag, favourite, category, cover path and search row, so all of it is there when the
    file returns; the library only leaves the comic out. **Left out, all together, so the numbers agree:** the list and
    the search (`getComicsPagingSource`), the count behind them (`getComicsCountByCriteriaFlow`, which is also the
    statistics' total and favourites) and every statistic that reads `comics` - read, in progress, the five file types
    and the top authors. The statistics derive `unreadComics = total - read - in progress`, so one that kept a hidden
    comic while the total dropped it would push the unread count below zero. **Not left out:** `getComicByFilePath`
    (a scan finds a hidden row to show it again, and the viewer opens a comic by path), `updateReadingProgress` (a page
    saved on a comic hidden while it was open is still saved) and `clearAllComicsAndFts`. **A scan shows a comic again
    by seeing it:** `scanFields()` writes `is_hidden` false and never copies it from the entity, because the scan builds
    a known comic as `existing.copy(...)`, which still carries the old true. `ComicsDao.hideComics(filePaths)` (chunked
    at 500 paths, one transaction) and `hideComicsUnder(prefix)` write true and leave the search row alone. **Which
    comics a monitored folder holds:** `FolderDocumentPrefix.of(folder)` rebuilds
    `content://<authority>/tree/<tree id>/document/` from the folder's authority and tree id, in the encoding
    `DocumentFile` builds the comics' paths in, so a stored folder written with `%3a` and a document URI under the tree
    give the same prefix; `hideComicsUnder` and `visibleFilePathsUnder` match it with
    `substr(file_path, 1, length(:prefix)) = :prefix` and not `LIKE`, because a tree id holds `%` and `_`. There is no
    index on `is_hidden`: two values, almost all false. **Removing a monitored folder hides its comics,** once the user
    has confirmed a question that names the folder and says so:
    `RemoveMonitoredFolderUseCase` releases the access first and, only if the release succeeded, hides the folder's
    comics (`IComicsRepository.hideComicsOfFolder`, one `hideComicsUnder` statement, the count logged). A failed release
    changes nothing and reports false. The user said to stop monitoring, so no file is checked. A hide that throws after
    the release reaches `SettingsLibraryActions.remove`'s catch - logged, sent to Crashlytics, an error toast - and the
    comics stay visible. Adding the folder back and scanning shows them again, with their progress.
    **A scan hides a comic only when three witnesses agree** (`MissingComicsHider`, which `SafFolderScanWorker` runs
    after a folder's walk returns normally; a walk that throws, and a cancellation, skip it): the walk did not see the
    comic (the worker records the path of every comic file it finds, before its cover is read and before its save can
    fail); the comic's own document does not answer (`DocumentFile.fromSingleUri(...).exists()`); and the folder still
    answers as a directory (`rootDoc.exists() && rootDoc.isDirectory`, asked once, after the files and just before the
    write). The reason is that `DocumentFile` reports a failed query - a card pulled, a provider dead, a document the
    provider cannot find - as an empty listing or `false`, never as an error: a listing that stopped half way leaves
    comics unseen whose files are fine, and an outage makes every document look gone. A reachable folder that lists
    nothing hides what is gone. What the three cannot tell apart is a provider that keeps answering the root and the
    comic's own document while it is wrong; hiding is reversible, so the comics come back, with their progress, at the
    next scan that reads the folder properly. The checks run on `Dispatchers.IO` and stop when the scan is cancelled.
    A failure in the reconciliation is reported to Crashlytics and hides nothing; it never fails a scan that saved its
    comics.
13. **The sort key.** `comics.title_sort` (nullable) holds the title with every number written by its value:
    `SortKey.of` writes each run of ASCII digits as its digit count in five digits and then the digits without their
    leading zeros (`Issue 2` is `Issue 000012`, `Issue 10` is `Issue 0000210`), so a plain comparison orders numbers by
    value and `Issue 02` ties with `Issue 2`; a run longer than 99,999 digits is counted as 99,999. Letters, accents and
    punctuation are copied, so `LOCALIZED` still orders them as the user's language reads them (`a805584`).
    `getComicsPagingSource` orders by `title_sort COLLATE LOCALIZED ASC, file_path ASC`; a comic with no title has a null
    key and is listed first. The key is derived: `ComicEntity` computes it from `title` when none is given, and the scan
    owns it - `scanFields()` computes it again from `title` and never copies the entity's, because the scan builds a
    known comic as `existing.copy(title = ...)`, which keeps the old title's key (the same trap as `is_hidden`, rule 12).
    The reader and `updateReadingProgress` never write it. A page of a comic is ordered by value the same way
    (`ComicPageOrder`, KI-07). **Categories carry the same key:** `categories.name_sort` (`TEXT NOT NULL`,
    `CategoryEntity.nameSort`, `SortKey.of(name)` by default). Every write builds its entity from the name it saves
    (`Category.asEntity()`, the seed), so none sets the key by hand and none copies it. `CategoryDao.getAll` orders by
    `name = 'All' COLLATE NOCASE DESC, name_sort COLLATE LOCALIZED ASC, id ASC`: the built-in row first, then by key,
    and names with one key (`Vol 02`, `Vol 2`) in the order they were added.

14. **The favourite mark and the category** are set from the menu on each comic, in the list, on the covers and on the
    shelves: by its button, or by a long press on the comic, which never opens it (`ComicMenu`, `comicPress`). The
    category is chosen under the comic's title, "No category" first and the current one ticked
    (`ComicCategoryDialog`, KI-11 rule 13). `ComicOrganizingViewModel` saves them one at a time through `updateFavorite` and
    `updateCategory`, which write their one column; Home's lists follow the table. A comic has one category or none: the
    built-in "All" holds every comic, so it is not offered, and asked for it means none. A change that is not saved is told.
    A category's comics lose it for good when it is deleted, so the bin on its row asks first (`CategoryDeleteDialog`). No
    two categories go by one name, in any case and with blanks around it ignored (`Category.hasName`): `CategoryNameCheck`
    refuses the second, and the dialog stays open with what was typed and the reason under the field. A write that fails
    keeps it the same way: the dialog closes only once the name is stored.
15. **A file belongs to one monitored folder.** A comic's path carries the folder it was found through, so a file reached
    through two folders would be two comics. `FolderNesting` reads the nesting from the document ids, which are paths in the
    system's storage provider: a folder inside a monitored one is not added (`AddFolderResult.ALREADY_INCLUDED`), and when the
    outer one is added second, its scan leaves the inner one to its own. A comic listed through the outer folder before is
    hidden by that scan. A provider whose ids are not paths is read as it always was.
16. **Cover files.** A new cover is a new file, so a scan that succeeded ends with `UnusedCovers`: it deletes the
    covers no comic points at, a hidden comic's excepted, and leaves files younger than an hour, which may belong to a comic
    not saved yet. Clear Local Database deletes them all. It keeps the settings and the monitored folders, and says so.
17. **Where the app reopens.** Android may close the app while it is in the background. `MainActivity` then saves the back
    stack in its saved state (`LastScreen`, `BackStackState.kt`) and a new start goes back to it: a comic opens on its saved
    page (rule 7), and Back from it reaches Home. Settings > App Start turns it off (`return_to_last_screen`, on until
    changed): nothing is saved then, so the app opens on Home. `NavigationViewModel.restore` changes only a start that has
    gone nowhere yet, so a rotation keeps the live stack. Saved screens that cannot be read, as after an update that
    dropped one, start the app on Home. Android drops the saved state when the user swipes the app away or restarts the
    phone, so those starts are on Home either way.
18. **A comic that does not open** leaves its reason on the screen (`ViewerUIState.openError`) with Retry, Back and the top
    bar, and no message besides. Retry (`ViewerIntent.RetryOpen`) opens the same comic again through the normal path, once
    for any number of taps; the reason goes when a comic is opened, and nothing else clears it.

## Fix / Implementation

| Piece | Role |
|---|---|
| `ComicScanFields` + `scanFields()` | The scan-owned column subset, for Room's partial `@Update` |
| `ComicEntity.isHidden`, `ComicsDao.hideComics`, `hideComicsUnder`, `visibleFilePathsUnder` | The hidden flag, and the calls that write and read it |
| `RemoveMonitoredFolderUseCase`, `IComicsRepository.hideComicsOfFolder` | Release the folder's access, then hide the comics under it |
| `MissingComicsHider`, `SafFolderScanWorker`'s `seenComicPaths` | The scan's reconciliation: the walk's record of the comics it found, and the three-witness hide |
| `FolderDocumentPrefix` | The start of the `file_path` of every comic scanned through one monitored folder |
| `SortKey`, `ComicEntity.titleSort`, `ComicScanFields.titleSort`, `CategoryEntity.nameSort` | The sort key of a name, the columns it is stored in and the scan writing the comics' |
| `ScannedComic.pageCount` | The page count `ComicDocumentReader.readForLibrary` returns with the cover and ComicInfo.xml |
| `ReadingProgressRecorder` | The dwell clock, scoped to the view model |
| `WebtoonContent` | Scrolls to the page the viewer sets and reports the page at the top, or the last page at the end |
| `ReadingPosition`, `readingPosition()`, `isReadingInProgress()` | The Home label and the progress-bar condition, shared by the list row and the cover |

## Validation

- [x] `ViewerViewModelLayoutTest` (10, `:feature-viewer`, Robolectric): another mode on the first, a middle and the last
      page keeps the page and the dwell clock; a comic finished two pages at a time stays finished one page at a time,
      after a rotation too, and is unread again on another page; the automatic mode follows the window at fit; a webtoon
      already gone says nothing; another reading direction keeps the page, the dwell clock and a finished comic finished.
      `ViewerScreenReadingModeTest` (6, Compose on Robolectric): a tap after a change of mode
      turns the new layout, and a zoomed first page is at fit in the next one.
- [x] `ViewerViewModelPageWindowTest` (5, `:feature-viewer`, Robolectric): the pages a webtoon shows are decoded and a
      shown one keeps its image when the current page moves; both pages of a spread are decoded with nothing preloaded,
      a layout chosen after the comic opened included; paged mode ignores a webtoon's range. 2026-12-16.
- [x] `PageSpreadTest` (3), `ViewerScreenResumeTest` (6), `ViewerViewModelReadingProgressTest` (8), `ViewerScreenOpenFailureTest`
      (4) and `ViewerViewModelLoadFailureTest` (9), all Robolectric: spreads keep their second page, the last spread saves
      the last page, and a comic that does not open says why with Retry and Back. 2026-12-26: on the old code the four
      cases that pin these faults failed. Not tried on a phone yet.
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
      7 of 7 killed. The old seed is caught only by a saved second page of a spread, which it asks for twice: on an even page
      the screen's first effect corrects the seed before the second reads it.
- [x] `ComicDocumentReaderTest` (instrumented) counts a PDF's pages and an archive's. 2026-12-09, on a Moto G100 with
      Android 12, with `SafFolderScanWorkerTest`: the mutation that made archives report 0 pages was killed. The
      migration test that ran with them was removed on 2026-12-18, with the migrations (CORE_RULES §13).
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
- [x] `HiddenComicsTest` (9, `:core`, Room on Robolectric, FTS4 included) and `FolderDocumentPrefixTest` (6, Robolectric).
      2026-12-23: 15 of 15, and the 6 exclusion cases failed on the queries as they were. Mutations: `is_hidden = 0`
      dropped from `getReadCount` fails the two statistics cases and no other; `scanFields()` copying the flag fails
      the scan-shows-it-again case and no other.
- [x] `RemoveMonitoredFolderHidesComicsTest` (4, `:core`, the real use case and repository on Room in memory) and
      `MonitoredFolderUseCasesTest` (8): removing a folder takes its comics out of the library and keeps their progress,
      favourite and category; a release that failed hides nothing; adding the folder back and scanning shows the comics
      again with their progress; a folder written with lowercase hex still matches. 2026-12-23: 12 of 12. Mutation:
      hiding before the release is known fails the two "a failed release hides nothing" cases and no other.
- [x] `MissingComicsHiderTest` (11, `:core`, Room on Robolectric) and `SafFolderScanWorkerHidesGoneComicsTest` (6,
      Robolectric, `doWork()` run more than once on one database, the real `DocumentFile` reading a fake content
      provider): a deleted file leaves the library at the next scan with its progress and comes back with the file; a scan
      that sees every comic hides none; a folder that stops answering after the walk, or does not answer at the start,
      or whose walk fails, changes nothing; a comic the walk missed whose file answers is kept. 2026-12-23: 17 of 17.
      Mutations, each failing one case and no other: no record of the comics the walk found (the case that sees every
      comic), the folder check always true (the folder that stops answering), the file check always false (the comic
      whose file answers).
- [x] On the Moto G100 (2026-12-23, build 851, the owner's real SD-card library, 23 comics): a deleted file is hidden by the
      next scan (`shown=23 unseen=1 gone=1`, `hidden=1`), leaves Home and every statistic (22 / 0 in progress / 22 unread),
      and returns on the page it had been left on once the file is back; removing the monitored folder hides all 23
      (`folder removed: 23 comic(s) hidden`) and adding it back and rescanning shows them again with their progress; with
      the SD card unmounted a rescan fails ("Invalid directory"), logs no reconciliation line and leaves Home unchanged, and
      with the card mounted again it reads `shown=23 unseen=0 gone=0`. Not seen: a physical pull of the card (an unmount
      stood in for it). The same scan on build 845, before the change, left the deleted comic in Home.
- [x] `SortKeyTest` (8, plain JVM) and the five order cases of `ComicsRepositorySearchTest` (Room on Robolectric): numbers
      in a title are compared by value (`Issue 1, 2, 10, 11, 100`); the language still orders the letters around them;
      `Issue 02` ties with `Issue 2` and ties go by path; a renamed comic is sorted by its new title; a comic with no
      title is first. 2026-12-23: `SortKeyTest` 8 of 8; on the unchanged query three of the five search cases failed (value
      order, the language case, leading zeros) and two passed (renamed, no title). Mutations, each restored and checked by
      `sha1sum`: the zeros kept in the run fails three `SortKeyTest` cases; the digit count dropped fails five; the query
      back to `ORDER BY title` fails the same three search cases; `scanFields()` copying the entity's key fails the
      renamed-comic case and no other. `ComicsDaoReadingProgressTest`'s expected row now carries the new title's key: it
      was built by `copy`, which keeps the old key, so it described a row that cannot exist; the stored row was right.
- [x] `CategoryRepositoryTest` (21, three new, `:core`, Room on Robolectric): numbers in a category name are compared by
      value with the built-in row first; a renamed category follows its new name; names with one key keep the order they
      were added in. 2026-12-23: 21 of 21; on the unchanged query the first case failed and the other two passed.
      Mutations, each restored and checked by `sha1sum`: the query back to `ORDER BY name` fails the first case and no
      other; `COLLATE LOCALIZED` removed fails it and the existing language case.
- [x] On the Moto G100 (2026-12-24, build 853, the owner's real SD-card library, 23 comics, after the one authorised data
      clear): the app opens on the new schema without a crash and the first scan reads `shown=23 unseen=0 gone=0`. The
      database pulled off the phone and read on the host holds `comics.title_sort` on all 23 comics (none null, none
      differing from `SortKey`'s rule, none hidden) and `categories.name_sort` on the only row, `All`; the one numbered
      series lists in numeric order on screen. Not seen: the fix itself, because no two titles in that library order
      differently by key than by plain text; the rule is pinned by the unit cases above.
- [x] Category names and deleting on the Moto G100 (Android 12), 2026-12-25, build 870: a second category with the same
      name in other letters is refused with the dialog left open, the bin asks, Cancel keeps the category and Delete
      removes it.
- [x] Favourites and categories on the Moto G100 (Android 12), 2026-12-25, build 864 to 866: a comic marked from its menu
      shows in "Your favorites", one given a category shows alone under that category's tab, and both can be taken back. A
      rescan of the 23 comics hid none and deleted none of their 23 covers. A folder inside another was not tried there:
      `SafFolderScanWorkerFoldersTest` covers it.
