# Library and reader fixes - plan (LIBRARY-FIXES)

**Plan:** LIBRARY-FIXES - what a third audit found in the reader, the scan, the search and Home. **Mode:** BUGFIX, with one
feature (T3). **Status:** Complete, 2026-12-25. **Written by:** Claude Opus 5.6. **Backlog:** KI-TBD #52-#62. **Schema:** `comics_fts` takes
another tokenizer; version 3 stays and `3.json` is regenerated, as no version is released. **Code as of:** branch
`feature/v1.0.0`, HEAD `902da51`.

The owner approved the findings, the two tab names and one clear of the app's data on the Moto G100 on 2026-12-25 ("Fix it
all, please!").

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | The reader: huge pages, sharp PDFs, long CBZ (#53, #54, #55) | `:core`, `:feature-viewer` | `PageSamplingTest`, `ComicArchiveReaderTest`, `DecodeComicPageUseCaseTest` (new), `ComicDocumentReaderTest` | - | Done 2026-12-25, `8af4d7c` |
| T2 | The library: refused foreground, scan errors, nested folders, search accents, old covers (#56-#60) | `:core`, `:feature-home`, `:feature-settings` | `FolderNestingTest`, `SafFolderScanWorkerFoldersTest`, `ComicsRepositoryOrganizingTest` (new), four extended | - | Done 2026-12-25, `9d7f4a7` |
| T3 | Favourites and categories from each comic's menu, and the tab names (#52) | `:core`, `:feature-home` | `ComicOrganizingViewModelTest`, `ComicMenuTest` (new) | T2 | Done 2026-12-25, `02e1d59`, `3fddcfc` |
| T4 | No storage permission, and pull requests checked in CI (#61, #62) | `:core`, `:feature-home`, `:feature-settings` | `HomeViewModelPermissionTest`, `GetRelevantOsPermissionsUseCaseTest` | - | Done 2026-12-25, `572dbb8` |
| T5 | Build validation, the phone, then close #52-#62 | all | - | T1-T4 | Done 2026-12-25 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1-T5 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |

## Root causes and design

- **#52** Two columns, two filters and a tab had no writer. The menu writes one column at a time, and a view model of its own
  carries it out: `HomeViewModel` is at its size limit. "Catalog" listed the comics read and "Bookmarks" those of the last 7
  days, so the tabs took the names of what they show.
- **#53** Pages were decoded whole, and Android closes an app that draws a bitmap over 100 MB. One limit, 24 million pixels.
- **#54** A PDF page's size is in points. It is drawn across twice the screen's width, inside the same limit.
- **#55** `ZipArchiveInputStream` reads from the start for every page. The index at the end of the file is used where the
  provider gives a seekable descriptor, and the stream where it does not or the index is damaged.
- **#56** Android 12 refuses the foreground to work it restarts in the background. The scan goes on without it.
- **#57** The worker returned English text, some with the folder's address. It returns a code, which Home translates.
- **#58** A comic's path carries the folder it was found through. Nesting is read from the storage provider's document ids.
- **#59** FTS4's default tokenizer folds ASCII only. `unicode61` folds every script, accents included.
- **#60** Each new cover is a new file and nothing deleted the old one. A scan ends by deleting what no comic points at.
- **#61** The system's folder picker grants the folder by itself, on every version the app runs on.
- **#62** The workflow ran on a push only, after the merge it should have guarded.

**Rejected.** One category per tap in the menu itself: a long list does not fit a menu. Merging a file found through two
folders into one row: its path is its key, and reading progress hangs on it. Tiling huge pages: a page is scaled to the
screen anyway, and 24 million pixels are more than any phone shows.

## Validation

- **Unit tests:** 597, none failed. Each fix's test was seen to fail first, or failed when the fix was broken on purpose.
- **Lint, detekt, ktlint, the debug build and the release shrinker:** clean.
- **Device tests** on the Moto G100 (Android 12): 57 of 57, on `02e1d59`. What came after changes colours only.
- **On the phone,** builds 864 to 866, the app's data cleared once as approved: the folder is added with no storage
  question; the scan finds the 23 comics; the menu marks a favourite and sets a category, and each shows in its place; the
  search finds a word with an accent however it is typed; a PDF is sharp; the last page of a CBZ opens at once; Read and New list what
  they say; a rescan keeps the 23 covers.
- **Found there and fixed:** the menu's icons and the category choice were dark grey on near-black (`3fddcfc`), and so was the
  viewer's menu button, an older fault (KI-TBD #63, `89fa968`).
- **Not seen on a device:** a page over the bitmap limit, a scan Android restarts, a folder inside another, and anything from
  Android 13 on. Tests cover them.

## Left open

A privacy policy address; Firebase Analytics and Performance collect without asking; the AdMob consent message (KI-TBD #36);
a signing key for the workflow's release builds. Each needs the owner.

## Revision history

- 2026-12-25: written and run in one session.
