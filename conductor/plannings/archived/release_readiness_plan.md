# Release readiness - plan (RELEASE-READY)

**Plan:** RELEASE-READY - four fixes the app needs before its first release: release logs that reach logcat, one local
copy per open comic, backup rules that keep the library, and a finished palette. **Mode:** BUGFIX: each root cause is
confirmed below. **Status:** Complete - written, run and closed 2026-12-25; the owner asked for all four on 2026-12-25 ("Apply
them all"). **Written by:** Claude Opus 5.6, on the owner's say-so for this plan. **Backlog:** KI-TBD #42 (T1), #29
(T2), #33 (T3), #24 (T4). **Schema:** none: no entity, query or version changes, so no migration. **Code as of:** branch
`feature/v1.0.0`, HEAD `d4ed46b`.

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | A release writes info, warnings and errors to logcat | `:app`, `:core`, `:feature-settings`, `:feature-viewer` | `ReleaseLogRulesTest` (new); one case in three suites | - | Done 2026-12-25 |
| T2 | The backup holds the database and the preferences, and nothing else | `:app`, `:core` | `BackupRulesTest` (new) | - | Done 2026-12-25 |
| T3 | One local copy per open comic, removed on close and at the next start | `:core`, `:feature-viewer`, `:app` | `ComicSourceTest`, `ComicCopiesTest`, `OpenComicTest`, `ViewerScreenReleaseTest` (new), `MyApplicationTest` (extend) | - | Done 2026-12-25 |
| T4 | The 14 placeholder colour roles get real values, and the dialogs read | `:core`, `:feature-settings`, `:feature-categories` | `ComiquetaColorSchemeContrastTest` (extend) | - | Done 2026-12-25 |
| T5 | Build validation, then close #42, #29, #33 and #24 | all | - | T1-T4 | Done 2026-12-25 |

## Routing

All five run in the session that wrote the plan. The routing holds for whoever picks one up later.

| ID | Recommended | Fallback |
|---|---|---|
| T1-T5 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |

## T1 - Release logs (#42)

**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`; **Fallback:** `Grok 4.7`.

**Root cause.** `app/proguard-rules.pro` declares every `android.util.Log` method free of side effects, `println`, `w` and
`e` included, so R8 removes the calls. `CrashReportingTree` writes to logcat through `Timber.DebugTree`, which ends in
those calls. LOGGING_RULES §8.3 says a redacted release is never a silent one. Crashlytics is not reached through them.

**Fix.** The rule keeps `v` and `d` only: the two levels the release tree drops anyway. The tree stays the gate.
Seven lines and one reported exception that carried a folder's address or a comic's title now go through `LogRedaction`.

**Verify.** The test fails on the old rule. R8's own output, from `:app:minifyReleaseWithR8`, holds the call to
`Log.println`. Not
`assembleRelease`, and not that task alone: both end in `uploadCrashlyticsMappingFileRelease`, which sends a mapping file
to Firebase when the key is present. Exclude it with `-x`.

## T2 - Backup rules (#29)

**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`; **Fallback:** `Grok 4.7`.

**Confirmed first.** A rescan rebuilds the covers: `SafFolderScanWorker` reads a comic again when the file its
`cover_path` names does not exist. One thing lives only in `files/covers`: a cover picked by hand goes back to page 1.

**Fix.** Both files list what is included, which leaves everything else out: `comiqueta_database`, its `-wal` (writes not
yet merged) and `-journal`, and `datastore/user_preferences.preferences_pb`. The same for a cloud backup and a device transfer.

**After a restore.** Folder access does not travel. The comics are listed with their progress and cannot be opened until
the folder is added again; an address that is the same then matches its row, so the progress is kept.

## T3 - One copy per open comic (#33)

**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`; **Fallback:** `Grok 4.7`.

**Root cause.** `ComicDocumentReader` builds a `ComicSource` on every call and a source copies a RAR or a 7z once per
instance, so the page list, each page and each thumbnail copy the whole file. Two faults were hidden by that short life:
`localFile()` is not safe for two threads, and a copy that failed half way is handed out as whole.

**Fix.**
1. `ComicSource`: `localFile()` and `close()` are synchronized; a copy that fails is deleted and forgotten.
2. `ComicCopies` (`:core`, singleton): copies go to `cache/comic_copies`, emptied once per process before its first use.
   `MyApplication` asks for it at start, off the main thread, so a copy left by a killed process goes at the next start.
3. `ComicDocument` (`:core`): a comic's address with its source. The reader opens one, and reads from the one it is given.
4. `OpenComic` (`:feature-viewer`, `@ViewModelScoped`): `open(uri)` starts a comic and retires the one before; `read(uri)`
   uses it. A retired comic closes when its last reader leaves, so a page still being decoded keeps its file. A read of a
   comic that is not the open one gets a source of its own. `GetComicInfoUseCase` opens, `DecodeComicPageUseCase` reads.
5. `ViewerScreen` sends `ReleaseComic` when it leaves the composition, except on a rotation. The first design closed the
   comic when the view model clears, but the navigation gives the viewer the Activity's view model, which outlives it.

**Rejected.** A copy kept across viewers (nothing says when to delete it); reading RAR from the descriptor (junrar and
7z can, but SAF descriptors from cloud providers are pipes); closing without counting readers (a page in flight fails).

## T4 - Palette (#24)

**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`; **Fallback:** `Grok 4.7`.

The approved greys (`C4C7C7`, `444748`, `E5E2E1`, `201F1F`) are Material's neutral tones, so the missing roles take the
rest of that set. Contrast measured 2026-12-25; text needs 4.5:1, an outline 3:1.

| Role | Light | Dark | Contrast, light / dark |
|---|---|---|---|
| `secondary` / `onSecondary` | `5F5E5E` / `FFFFFF` | `C8C6C5` / `313030` | 6.5 / 7.7 |
| `tertiaryContainer` / `onTertiaryContainer` | `E5E2E1` / `1C1B1B` | `474646` / `E5E2E1` | 13.3 / 7.3 |
| `outline` | `747878` | `8E9192` | weakest ground 3.5 / 3.2 |
| `scrim` | `000000` | `000000` | - |
| `inverseSurface` / `inverseOnSurface` | `313030` / `F4F0EF` | `E5E2E1` / `313030` | 11.6 / 10.2 |
| `inversePrimary` on `inverseSurface` | `C8C6C5` | `5F5E5E` | 7.7 / 5.0 |
| `surfaceDim` | `DDD9D9` | `141313` | `onSurface` 12.3 / 17.5 |
| `surfaceBright` | `FCF8F8` | `3A3939` | `onSurface` 16.3 / 10.8 |
| `surfaceContainerLowest` | `FFFFFF` | `0E0E0E` | `onSurface` 17.2 / 18.2 |
| `surfaceContainerLow` | `F6F3F2` | `1C1B1B` | `onSurface` 15.6 / 16.2 |
| `surfaceContainerHigh` | `EBE7E6` | `2A2A2A` | `onSurface` 14.0 / 13.5 |

**The dialogs.** They are drawn on `surfaceContainerHigh`, with the title in `onSurface`, the text in `onSurfaceVariant`
and the buttons in `primary`. The dark scheme's `onSurface` is near-white and its `onSurfaceVariant` and `primary` are
dark, so no ground reads with all three; the light scheme's `primary` is a light grey. Both dialogs draw their content in
`onSurface`, the colour that reads on that ground in either scheme.

## T5 - Build validation and close

**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`; **Fallback:** `Grok 4.7`.

`lint`, `test`, `detekt --continue`, `assembleDebug`, `minifyReleaseWithR8`, the library modules' connected tests on the
Moto G100, and a look at the app there. Then the records.

**Done 2026-12-25.** `test` 96 suites and 507 tests with 0 failures; lint no issues in 7 modules; detekt clean with no
`@Suppress` and no new baseline entry (6 entries of the removed colours deleted); `assembleDebug` built (build 857);
`minifyReleaseWithR8` passed with the upload excluded; 57 device tests in 5 library modules with 0 failures on the Moto G100.

## Testing checklist

- [x] Each new case failed before its fix, or guards a new class and died under a deliberate break
- [x] R8's output keeps `Log.println`, called from Timber's class
- [x] On the phone: a CBR leaves one copy while open and none after closing; a copy left by a kill goes at the next start
- [x] Android's own parser reads the backup rules as written (API 31 and 36, under Robolectric). Not on the phone: `adb
      backup` reads no rules, and a cloud backup would upload to the owner's account
- [x] On the phone: the Settings switches and the category dialog read in both themes, the rescan dialog in the dark one

## Revision history

- 2026-12-25 - written and run by `Claude Opus 5.6`. T3 changed on the way: one class in place of two, and the screen
  releases the comic. T1 gained the redaction, found while reading what a release would now show.
