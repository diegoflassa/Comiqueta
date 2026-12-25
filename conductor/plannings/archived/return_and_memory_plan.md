# Return to the comic, and the reader's memory - plan (RETURN-AND-MEMORY)

**Plan:** RETURN-AND-MEMORY - the app goes back to the comic after Android closed it, and the reader keeps fewer and smaller
images. **Mode:** BUGFIX, with one setting.
**Status:** Complete - written, run and closed 2026-12-25; the owner asked for both that day.
**Written by:** Claude Opus 5.6. **Backlog:** KI-TBD #70 and #71. **Schema:** none. **Code as of:** branch `feature/v1.0.0`,
HEAD `dc5cf4e`.

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | Images scaled to what they are for, pages in graphics memory | `:core`, `:feature-viewer` | `PageSamplingTest`, `DecodeComicPageUseCaseTest`, `ComicDocumentReaderTest` (extend) | - | Done 2026-12-25 |
| T2 | The viewer lets go of images it does not show | `:feature-viewer`, `:app` | `ViewerViewModelMemoryTest`, `ThumbnailLoaderTest` (new), `ViewerScreenReleaseTest`, `MyApplicationTest` (extend) | T1 | Done 2026-12-25 |
| T3 | The back stack survives the app being closed by Android | `:core`, `:app` | `BackStackStateTest`, `NavigationViewModelRestoreTest`, `LastScreenTest`, `MainActivityReturnTest` (new) | - | Done 2026-12-25 |
| T4 | A switch for it in Settings, in four languages | `:core`, `:feature-settings` | `AppPreferencesRepositoryTest` (extend), `AppStartSwitchTest` (new) | T3 | Done 2026-12-25 |
| T5 | Build validation and the phone, then close #70 and #71 | all | - | T1-T4 | Done 2026-12-25 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1-T5 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |

## Root cause

- **Memory (#70).** The viewer's view model belongs to the Activity, so it kept its pages and up to 200 thumbnails after the
  viewer was left. Images were only halved in size, never scaled, so a 200 pixel thumbnail could be decoded almost twice as
  wide, and a scan far larger than the screen was kept whole. Each page drawn from ordinary memory was held twice.
- **Return (#71).** The back stack lived in a view model, which goes with the process. Nothing saved it.

## Design

- **Memory:** KI-07 rules 6 and 14 describe what is kept and how large. A page keeps twice the screen's width, so zooming in
  stays sharp.
- **Return:** KI-08 rule 17. The stack is saved in the Activity's saved state, which Android hands back only to an app it
  closed itself; the setting decides whether it is written at all. On by default: the fault was that it did not happen.

**Rejected.** Keeping the last comic in a preference: the app would also open on it after the user swiped the app away, which
is a way of saying they were done. `RGB_565` pages: half the memory, but visible bands in the colours. A disk cache of
thumbnails: more storage for something that decodes in a moment.

## Validation

- 663 unit tests, lint, ktlint, detekt and the release shrinker pass.
- Memory: debug build 868 against 867 on a Moto G100, total memory with a comic open 274 and 282 MB in two runs, 318 MB before; back on Home without touching the thumbnails 303 MB, 320 MB before; after twelve swipes along the thumbnails 343 MB, not measured before.
- With the switch on, the app killed in the background came back to the comic, and Back reached Home; with it off it came
  back on Home.

## Revision history

- 2026-12-25: written and run in one session.
