# KI-07: One Comic Reader for the Library Scan and the Viewer

**Scope:** `core/data/archive/` (the reader), `core/data/worker/SafFolderScanWorker.kt` (the scan's cover and
ComicInfo.xml), `feature-viewer/.../data/GetComicInfoUseCase.kt` and `DecodeComicPageUseCase.kt` (the
viewer's page list and pages)
**Last verified:** 2027-01-01
**Reflects code:** `8af4d7c` and `9d7f4a7` (the reader came in with `3c8a1d4`, `ComicCopies` and `OpenComic` with `3ba8dff`), rule 15 with the commit after `1c0e5e3`, `Manga` in rule 5 with the commit after `49ea9f3`

## Problem

The library scan picks a comic's cover and reads its ComicInfo.xml; the viewer lists the pages and decodes one at
a time. When each kept its own copy of the archive code, the copies disagreed on the formats, the page filter and
the page order. CB7 and CBT comics never reached the library, a CBT page could not be decoded, and a cover could
differ from the page the viewer opens on.

## Root Cause / Rules

1. **Everything that reads a comic goes through `ComicDocumentReader`** (`core/data/archive/`), injected into the
   worker and both viewer use cases. Nothing else opens an archive, a PDF or a page.
2. **Formats.** The scan indexes every comic format `ComicFileType` declares that is not an image: PDF, CBZ, CBR,
   CB7, CBT. `ComicArchiveReader.forType` picks one reader per archive family:
   - CBZ - ZIP, read through the index at its end, so a page far in is reached without reading the ones before. A file
     whose provider gives no seekable descriptor, or whose index is damaged, is streamed from the start instead; a
     stored entry with a data descriptor is read;
   - CBR - RAR 1.5 to 4.x through junrar, from a local copy (RAR 5 is not supported by the library);
   - CB7 - 7z from a local copy; LZMA and LZMA2 need `org.tukaani:xz` on the runtime classpath;
   - CBT - TAR, streamed, recognised as gzip- or bzip2-compressed by its first bytes.

   A PDF is read through `PdfRenderer`, page identifiers `"0"`, `"1"`..., on paper painted white. A single image is a
   one-page comic in the viewer and is never indexed.
3. **One page filter and one reading order** (`ComicPageOrder`, the owner's choice of 2026-12-09):
   - a page is an entry ending in `.jpg`, `.jpeg`, `.png`, `.gif`, `.webp` or `.bmp`, in any case; directories,
     ComicInfo.xml and anything else are not pages;
   - names are split into runs of ASCII digits and runs of anything else and compared run by run: digit runs by
     value, with no length limit; other runs as text, ignoring case. A name that runs out first sorts first, and
     names equal under these rules keep their order in the archive.
4. **The cover is page 1 of that order, by construction.** `ComicArchiveReader.coverPageName` is the first page
   name, and the viewer's page list is the same list. A RAR or 7z is copied once for both its listing and its cover.
   It is kept as a JPEG, so a page with transparent parts is laid on white paper first, here and when the reader makes
   a page the cover (`CoverUtils.saveBitmapToCache`).
5. **ComicInfo.xml** is the entry of that name at the archive's root, matched ignoring case, in every archive
   format. `ComicInfoParser` reads `Title` (the viewer's title, else the file name's stem), `Writer` or `Author`
   (the later wins), `Volume`, `Number`, `Year` and `Manga`. Values are trimmed and blank is null. Of `Manga`, only
   `YesAndRightToLeft`, in any case, says the comic is read right to left ([the schema](../references/ComicInfo.xsd):
   `Yes` only says it is a manga); the viewer takes it and the scan stores nothing of it. A malformed file keeps
   what was read before the fault, and an entry over 1 MiB is not read.
6. **Downsampling** starts from one rule (`PageSampling.inSampleSize`): the largest power of two that keeps the decoded page
   at least as wide as its target and, for a cover, at least as tall. The cover is then scaled to exactly
   `CoverUtils.THUMBNAIL_WIDTH` x `THUMBNAIL_HEIGHT` (300 x 450). **No page passes 24 million pixels**
   (`MAX_PAGE_PIXELS`, 96 MB): Android closes an app that draws a bitmap over 100 MB. **A PDF page is drawn across twice
   the screen's width** (`pdfPageSize`), because its own size is in points, about 600 across on any paper. A page the
   memory cannot hold reaches the viewer as null, like any page that cannot be decoded. **A page image is scaled to what
   it is for** (`imageSize`): one to read keeps its shorter side across twice the screen's width at most, a thumbnail is
   as wide as asked. Nothing is made larger, and what would save less than a tenth of the width is left as it is.
7. **Failures.** A comic whose archive cannot be read is indexed without a cover or metadata, and the worker logs
   and reports it. A cover that cannot be decoded is logged, and the ComicInfo.xml already read is kept. A page that
   cannot be decoded reaches the viewer as null. Every log line in `core/data/archive/` carries
   `[Comiqueta][ComicArchive]` (KI-04). The suspend callers rethrow `CancellationException` before their generic
   `catch`.
8. **A folder that is not a SAF tree** fails its own scan with `LibraryScanError.FOLDER_UNAVAILABLE`
   and nothing else. The file count runs beside the scan in the same scope, so it never throws for such a folder: it
   counts it under a placeholder name. Before 2026-12-09 it threw, which cancelled every other folder's scan and made
   the worker throw instead of returning that message (`SafFolderScanWorkerTest`).
9. **One local copy per open comic.** A RAR or a 7z needs a file it can seek in, and a copy from an SD card takes as long
   as the card needs to read the whole comic.
   - `OpenComic` (one per viewer) keeps the comic the viewer opened, and every page and thumbnail reads that one. A
     comic that is not the open one gets a source of its own and never displaces it.
   - The copy goes when the viewer closes: `ViewerScreen` sends `ReleaseComic` when it leaves the composition, but not
     on a rotation. The view model is the Activity's, so its clearing alone would come too late. A page still being
     decoded keeps the file until it is done.
   - Copies live in `cache/comic_copies` and nowhere else. `ComicCopies` empties that directory once per process, before
     its first use, and `MyApplication` asks for it at start: that is what removes a copy left by a killed process.
   - `ComicSource.localFile()` is safe from several threads. A copy that fails half way is deleted, never handed out,
     and one Android cleared from the cache is made again.
10. **The scan is a foreground service of type `dataSync`**, declared twice: in the `ForegroundInfo` that
    `SafFolderScanWorker` hands over, and on WorkManager's `SystemForegroundService` in `core`'s manifest. Android 14
    refuses a service with no type, with an exception WorkManager does not catch, so the app would close. From Android
    13 its notification needs `POST_NOTIFICATIONS`: Home asks once a folder is kept, and a refusal does not stop the scan.
    From Android 12 the system refuses the foreground to a scan it restarts by itself in the background. The scan then
    goes on with no notification, and does not ask again in that run.
11. **A comic that did not open is forgotten.** `ViewerViewModel` skips a comic it already has, so a failure, a comic with
    no pages clears that memory: opened again, the comic is read again. The reader is told why in their own language.
    The exceptions of `GetComicInfoUseCase` name neither the file nor its address, because their messages reach
    release logs and Crashlytics.
12. **The last comic asked for is the one shown.** The view model outlives the viewer, and a first read can take 15
    seconds, so the reader may go back and open another meanwhile. Opening another cancels the earlier load, whose read
    cannot be interrupted: whatever it ends with is dropped. Each comic starts from `ViewerUIState.opening`: no page,
    thumbnail or zoom of the one before.

13. **Why a scan failed is a code, not a text.** `LibraryScanError` (`FOLDER_UNAVAILABLE`, `FOLDER_NOT_READ`) travels in the
    worker's result, and Home says it in the user's language. No message carries a folder's address: a folder is told by
    its name (`folderLabel`). **Only a scan that just ran is told.** WorkManager lists finished work for days, so
    `ObserveLibraryScanUseCase` leaves out what had already finished when it was first asked. A success closes by itself
    after four seconds, longer where the user's accessibility settings ask for it; a failure stays until OK.
14. **What the reader holds in memory.** Decoded images are most of the app's memory, and the view model outlives the viewer.
    - Leaving the viewer (`ReleaseComic`) drops every page and thumbnail, and the comic opened again loads its page again.
      Each opening of the viewer has an id, so one that closes late takes nothing from the one that replaced it.
    - Behind another app (`InBackground`) only what is on screen is kept; the pages either side come back with the reader.
    - `ThumbnailLoader` keeps the thumbnails within 40 of the last one asked for and decodes three at a time.
    - A page to read is a `HARDWARE` bitmap: drawn from ordinary memory it would be held twice, there and as a texture. One
      with a side over 4096 pixels, such as a webtoon's strip, stays as it is, because it is not one texture. No pixel of a
      `HARDWARE` bitmap can be read, so what is wanted from the pixels, the border colour, is read first (KI-12 rule 16).
    - Coil may keep covers in a tenth of the app's memory, half of what it takes by itself (`MyApplication`).
15. **A page that cannot be had says so.** A decode that gives nothing or throws puts the page in
    `ViewerUIState.failedPages` (`PageLoader`); one given up, because the page was no longer wanted, does not. The page
    reads "This page could not be shown" with Retry, which reads that page alone and turns none. While it stays in hand
    (`pagesToKeep`) it is not read again by itself; once it leaves, it is forgotten and read again on its return.
    - Each half of a spread draws its own art, spinner or failure. Zoom goes by whichever half has art; with none it is off.
    - Only the item being read has the button: its neighbours lie over and under it and would take its taps.
    - The page curl reads a tap before what is on the page does, so it leaves alone a press a control took
      (`TapGesture`); without that, Retry would turn the page.

## Fix / Implementation

| Piece | Role |
|---|---|
| `ComicDocumentReader` | Android facade: `open` (a `ComicDocument`: the comic's address and its source), `readContents` (viewer list), `decodePage` (viewer page), `readForLibrary` (scan cover, ComicInfo.xml and page count - KI-08) |
| `ComicArchiveReader` + `ArchiveReaders.kt` | One reader per archive family, pure JVM |
| `ComicSource` | The comic's stream, reopened per pass, and the lazy local copy RAR and 7z need, deleted on close |
| `ComicCopies` | The directory of local copies, emptied once per process |
| `OpenComic` (`:feature-viewer`) | The comic one viewer has open, shared by its readers and released with the viewer (rule 9) |
| `ComicPageOrder`, `ComicInfoParser`, `PageSampling` | The filter and order, the parser, the downsampling rule |

## Validation

- [x] `ComicPageOrderTest`, `ComicInfoParserTest`, `PageSamplingTest` and `ComicArchiveReaderTest` (JVM) are green:
      every format lists the same pages in the same order, the cover is page 1, every format reads ComicInfo.xml.
      The RAR fixture is `core/src/test/resources/archive/pages.cbr`, built by the script beside it. 2026-12-09:
      36 tests in the 7 `:core` suites, and 7 of 7 mutations killed (case-sensitive order, `.bmp` not a page,
      images indexed, the old three formats, the cover as the last page, gzip CBT unrecognised, no ComicInfo cap).
- [x] `ComicDocumentReaderTest` (instrumented) is green: PDF pages, the white paper, covers and decoded pages of
      CBZ, CB7 and CBT archives on the device's runtime. 2026-12-09: 6 of 6 on a Moto G100, Android 12.
- [x] `SafFolderScanWorkerTest` (instrumented) is green: a folder that is not a tree fails the scan with its message.
      The test starts a Firebase app with no real project and collection off, because the worker reports to
      Crashlytics before it returns and the test APK has no google-services resources. 2026-12-09: red before rule 8's
      fix (`IllegalArgumentException` from the counting task), green after.
- [x] One comic of each indexed format appears in the library with page 1 as its cover and opens in the viewer.
      2026-12-09, on the same phone: a real scan of a folder holding one comic per format indexed all five, and each
      cover is its page 1 in this order (`001.png`, not the `Cover.png` stored first in the archive). 2026-12-10, the
      debug build of `6fb80c4` in portrait: each of the five opened from Home's carousel on "Page: 1", the red
      `001.png`.
- [x] Rule 9: `ComicSourceTest`, `ComicCopiesTest`, `OpenComicTest`, `ViewerScreenReleaseTest` and a start-up case in
      `MyApplicationTest` (JVM) are green. 2026-12-25, debug build 857 on a Moto G100, Android 12: a 30 MB and a 106 MB
      CBR each left one copy while open, through page turns and, for the first, a rotation both ways, and none after
      Back; a copy left by killing the app was gone after the next start. The first open of the 106 MB comic took 15 s:
      the SD card reads a file that is not cached at 5.6 MB/s, so the copy is as fast as the card.

The two instrumented classes run with `am instrument` against the installed test APK. On AGP's
`android-test-engine` 1.0.1, `connectedDebugAndroidTest` fails the task even when every test in it passes (a lone
passing `ExampleInstrumentedTest` reproduces it, 2026-12-09), so its exit status is not evidence either way.
- [x] On the Moto G100 (Android 12), 2026-12-25, build 864 to 866: a PDF page is sharp down to its small print, and the
      last page of a 26-page CBZ opens from the thumbnails at once.
- [x] Rule 14, 2026-12-25: debug build 868 against 867 on a Moto G100, total memory with a comic open 274 and 282 MB in two runs, 318 MB before; back on Home without touching the thumbnails 303 MB, 320 MB before; after twelve swipes along the thumbnails 343 MB, not measured before.
