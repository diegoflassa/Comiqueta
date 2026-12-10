# KI-07: One Comic Reader for the Library Scan and the Viewer

**Scope:** `core/data/archive/` (the reader), `core/data/worker/SafFolderScanWorker.kt` (the scan's cover and
ComicInfo.xml), `feature-viewer/.../domain/usecase/GetComicInfoUseCase.kt` and `DecodeComicPageUseCase.kt` (the
viewer's page list and pages)
**Last verified:** 2026-12-09
**Reflects code:** `d39c75a` plus the uncommitted change that introduced the reader (restamp with its commit)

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
   - CBZ - ZIP, streamed; a stored entry with a data descriptor is read;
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
5. **ComicInfo.xml** is the entry of that name at the archive's root, matched ignoring case, in every archive
   format. `ComicInfoParser` reads `Title` (the viewer's title, else the file name's stem), `Writer` or `Author`
   (the later wins), `Volume`, `Number` and `Year`. Values are trimmed and blank is null. A malformed file keeps
   what was read before the fault, and an entry over 1 MiB is not read.
6. **Downsampling** has one rule (`PageSampling.inSampleSize`): the largest power of two that keeps the decoded page
   at least as wide as its target and, for a cover, at least as tall. The cover is then scaled to exactly
   `CoverUtils.THUMBNAIL_WIDTH` x `THUMBNAIL_HEIGHT` (300 x 450).
7. **Failures.** A comic whose archive cannot be read is indexed without a cover or metadata, and the worker logs
   and reports it. A cover that cannot be decoded is logged, and the ComicInfo.xml already read is kept. A page that
   cannot be decoded reaches the viewer as null. Every log line in `core/data/archive/` carries
   `[Comiqueta][ComicArchive]` (KI-04). The suspend callers rethrow `CancellationException` before their generic
   `catch`.
8. **A folder that is not a SAF tree** fails its own scan with *"Error accessing folder. Please check permissions."*
   and nothing else. The file count runs beside the scan in the same scope, so it never throws for such a folder: it
   counts it under a placeholder name. Before 2026-12-09 it threw, which cancelled every other folder's scan and made
   the worker throw instead of returning that message (`SafFolderScanWorkerTest`).

## Fix / Implementation

| Piece | Role |
|---|---|
| `ComicDocumentReader` | Android facade: `readContents` (viewer list), `decodePage` (viewer page), `readForLibrary` (scan cover, ComicInfo.xml and page count - KI-08) |
| `ComicArchiveReader` + `ArchiveReaders.kt` | One reader per archive family, pure JVM |
| `ComicSource` | The comic's stream, reopened per pass, and the lazy local copy RAR and 7z need, deleted on close |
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
- [ ] One comic of each indexed format appears in the library with page 1 as its cover and opens in the viewer.
      2026-12-09, on the same phone: a real scan of a folder holding one comic per format indexed all five, and each
      cover is its page 1 in this order (`001.png`, not the `Cover.png` stored first in the archive). Opening them
      through the library was not done: the phone stayed in landscape, where the Home bar leaves the grid no room.

The two instrumented classes run with `am instrument` against the installed test APK. On AGP's
`android-test-engine` 1.0.1, `connectedDebugAndroidTest` fails the task even when every test in it passes (a lone
passing `ExampleInstrumentedTest` reproduces it, 2026-12-09), so its exit status is not evidence either way.
