# Search index - plan (SEARCH-INDEX)

**Plan:** SEARCH-INDEX - the library search matches what the user typed against the title and the author of a comic,
and nothing else: no word of the folder's address and no file extension. **Mode:** BUGFIX: the root cause is confirmed
below. **Status:** Complete 2026-12-18 - approved by the owner on 2026-12-18 and revised the same day to ship no migration;
T1 and T2 done. **Written by:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Backlog:** KI-TBD #32
(each task cites it, and its row cited this plan until it was closed). **Schema:** `comics_fts` changes;
the version stays 3 and no `Migration` is written (see "The owner's choices"). **Code as of:** branch
`feature/features-update`, HEAD `01d15d3` (the database migrations removed, 2026-12-18).

**Pool (PLANNING_RULES §24.6, pool of 2026-10-30):** Claude Fable 5.1, Claude Opus 5.5, Claude Sonnet 5.5, Claude Opus
4.8, Claude Haiku 5.5, Claude Sonnet 4.6 (primary); GPT-6 Astra, Grok 4.7, GPT-6.1 Sol, Gemini 3.2 Pro High, Grok 4.5,
GPT-6 Luna, Gemini 3.8 Flash High, Grok 4.3 (fallbacks). Each task below was routed on its own (§24.1).

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | `comics_fts` indexes title and author only; the pinning suite | `:core` | `ComicSearchIndexTest` (new) | - | Done |
| T2 | Build validation, then close #32 | all | - | T1 | Done |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T2 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |

## The owner's choices

- **2026-12-18, asked because `file_name` is indexed too:** the index holds **title and author only**. Neither the path
  nor the file name is indexed. The file name stays searchable through the title, which is the file name without its
  extension. **Consequence the owner accepted:** typing a whole file name with its extension, such as
  `Spider-Man 01.cbz`, finds nothing, because `cbz` is no longer a word of any comic.
- **2026-12-18, on approving this plan: no database migration.** The app has not been released, so no migration is
  needed, and the existing ones were removed from the repository the same day (`ComicDatabaseMigrations`, its test, the
  exported schemas of versions 1 and 2, and the `room-testing` dependency). CORE_RULES §13's migration items are
  suspended until the first release. This plan therefore ships no `Migration`, no version bump and no migration test.

## What this does to a database made before it

`comics_fts` is declared differently, so Room's identity hash changes while the version stays 3. A database created by
an earlier build (the owner's phone, any test device) **fails on open** with Room's "cannot verify the data integrity"
until the app's data is cleared or the app is reinstalled. A fresh database is made from the entities and opens.

- Nothing in this plan opens that database: every suite builds its own in-memory one.
- **No task installs the build over the app on the Moto G100**, and none clears its data. Clearing it loses the
  categories, the favourites and the reading progress (a rescan rebuilds the library from the comic files, not these).
  When the owner wants the new build on the phone, that is their step, taken knowing it.
- There is no destructive fallback, in any build type (CORE_RULES §13 item 1 holds).

## Root cause - confirmed 2026-12-18 at `10d4439`, unchanged at `01d15d3`

Read in the code. Reproduced only in a desktop SQLite, not in Room and not on a device (T1 pins it in Room).

1. `ComicFtsEntity` (`core/.../database/entity/ComicFtsEntity.kt`) is `@Fts4` and indexes all four of its columns:
   `file_path`, `title`, `author` and `file_name`. `ComicsDao.saveScannedComics` fills `file_path` with the comic's URI
   string and `file_name` with the file's name.
2. Both queries match the whole table: `comics_fts MATCH :ftsQuery` (`ComicsDao.kt`, the page and the count). A
   table-wide `MATCH` searches every indexed column.
3. **The path.** A document picked through the system picker has a URI of the shape
   `content://com.android.externalstorage.documents/tree/primary%3A.../document/...`. The `simple` tokenizer splits on
   every non-alphanumeric character, so each comic's row holds the words `content`, `com`, `android`,
   `externalstorage`, `documents`, `tree`, `primary` and more. The search treats the last typed word as a prefix
   (KI-10 rule 2), so `an`, `co`, `tree` or `primary` match every comic.
4. **The extension, found while planning.** The title is the file name without its last extension
   (`SafFolderScanWorker.kt` L450), so `file_name` is the title plus `.cbz`, `.cbr`, `.cb7`, `.cbt` or `.pdf`.
   Typing `c`, `cb`, `cbz` or `pdf` matches every comic of that type. It is the same defect as the path's, and #32's
   row did not list it.
5. **Why no test saw it.** `ComicsRepositorySearchTest.comic()` builds paths as `content://lib/$index` and file names as
   `$index.cbz`, and its KDoc says so: "so neither carries a word of any title". The test dodged the defect instead of
   pinning it.

**What was run:** a throwaway in-memory FTS4 table in desktop SQLite 3.50.4 (Python, outside the repository), declared
`notindexed=file_path`, with three rows at paths of the picker's shape. `"an*"`, `"co*"`, `"tree*"` and `"primary*"`
matched nothing; `WHERE file_path = ?` and `DELETE ... WHERE file_path = ?` still worked; `"cb*"` and `"pdf*"` matched
the file-name column. Nothing in Room or on a device has run it yet.

## Design - decided here, executed by T1

- **How a result finds its comic: the link stays `file_path`, stored in the FTS table and declared not indexed.**
  `@Fts4(notIndexed = ["file_path"])`. The DAO's `file_path IN (SELECT file_path FROM comics_fts WHERE comics_fts MATCH
  :ftsQuery)`, `deleteFromFts` and `deleteListFromFtsInternal` do not change, and neither does the repository's
  `ftsQueryFor`. Room 2.8.5 offers the option, and its exported schema records it (`notIndexedColumns`).
- **Rejected: an external-content table** (`@Fts4(contentEntity = ComicEntity::class)`). It links an FTS row to its
  comic by `comics`' implicit rowid. `comics` has a text primary key, so that rowid is not a key the app owns, and Room
  would add synchronisation triggers on `comics` that this fix does not need.
- **Rejected: column filters in the query.** "Every typed word is in the title or the author" cannot be written in
  FTS4's standard syntax, which has no grouping, and KI-10 rule 2 keeps the query in the syntax both of SQLite's
  builds read.
- **`file_name` leaves the FTS entity.** Nothing queries it once it is not indexed, and a column nobody reads is only
  a second copy of every file name. `comics.file_name` is untouched.
- **No migration, no version bump.** The version stays 3 and `schemas/.../3.json` is regenerated in place by the build.
  No schema history is kept before the first release.
- **Out of scope:** ranking; accent folding; searching by folder name (there is no folder index, and a picker address
  holds the folder as `primary%3AComics%2F...`, not as a word); KI-TBD #40's sort key and #31's hidden flag, which add
  to the same two queries later.

## Scope

**In:** the files each task names. **Out:** the list under Design.

**Rules for every task:**

- **Open the file-anchored rule before editing a `*Dao.kt`, `*Entity.kt` or `schemas/` file:**
  `.agents/rules/db-migration.md`. Its migration items are suspended while no version is released; the
  never-destructive item is not.
- **Records in the same turn as the task:** KI-10 (the `ki-sync` skill), the `conductor/knowledge/TEST_COVERAGE.md`
  row, one `CHANGELOG.md` line in Portuguese (the `changelog` skill, suffix `(SEARCH-INDEX)`), and this plan's task
  status and revision history. If the owner puts the fix on trial, change only code and tests until they approve it.
- **No logging changes:** no line is added, so the `logging` skill should not fire. No user-visible text changes, so
  `strings` should not fire. If either does, follow it.
- **Files stay at 200-400 lines** (AI_BEHAVIOR §9). Test names are sentences in backticks, assertions use Truth, and each
  file's KDoc says what it pins. Robolectric suites use `@Config(sdk = [36])`.
- **After each task,** run its modules' suites, one Gradle command per call with the daemon on. After any Kotlin change,
  run `./gradlew detekt --continue` before handing over a commit message. Fix every finding in the code: no
  `@Suppress`, no baseline entry.
- **No git** `add`, `commit`, `push`, `mv` or `rm` unless the owner asks in that turn. Never print the app's local
  configuration file (it holds the ad and analytics ids) or the signing properties file. Never install over, clear or
  uninstall the app on the Moto G100.

---

## T1 - `comics_fts` indexes title and author only

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - every decision is written below and the new
  entity is given in full, so what is left is a slip, which the pinning suite catches. What made this a T1 task, a
  migration that loses the index and compiles, is gone with the owner's choice of 2026-12-18 (§24.5).
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Fallback notes:** read `ComicsRepositorySearchTest` first: the new suite copies its harness. Do the steps in order,
  because the pinning suite must be seen failing before the production change.
- **Backlog:** KI-TBD #32.

**Files:**

- `core/src/main/java/dev/diegoflassa/comiqueta/core/data/database/entity/ComicFtsEntity.kt`
- `core/src/main/java/dev/diegoflassa/comiqueta/core/data/database/dao/ComicsDao.kt` (the `ComicFtsEntity(...)` built in
  `saveScannedComics` only)
- `schemas/dev.diegoflassa.comiqueta.core.data.database.ComicDatabase/3.json` (regenerated by the build, never by hand)
- `core/src/test/java/dev/diegoflassa/comiqueta/core/data/database/ComicSearchIndexTest.kt` (new: the index has no suite
  of its own, and `ComicsRepositorySearchTest`, whose subject is the query the repository builds, would pass 400
  lines)
- `core/src/test/java/dev/diegoflassa/comiqueta/core/data/repository/ComicsRepositorySearchTest.kt` (the KDoc of
  `comic()` only)

**Steps, in this order:**

1. **Write `ComicSearchIndexTest` and watch it fail.** Run it against the unchanged code and keep the failure output.
   - Harness as `ComicsRepositorySearchTest`: Room in memory on Robolectric, `allowMainThreadQueries`, comics saved with
     `saveScannedComics`, and the DAO's `getComicsCountByCriteriaFlow(null, null, null, null, ftsQuery)` and
     `getComicsPagingSource` with a literal FTS expression. The index is the subject, so `ComicsRepository.ftsQueryFor`
     (private, unchanged) is not used.
   - Library: three comics at addresses of the picker's shape,
     `content://com.android.externalstorage.documents/tree/primary%3AComics/document/primary%3AComics%2F<name>`,
     with the folder `.../tree/primary%3AComics`:
     - title `Akira`, author `Katsuhiro Otomo`, file `Akira.cbz`;
     - title `Saga 02`, no author, file `Saga 02.cbr` (the address holds `Saga%2002.cbr`);
     - title `Batman`, no author, file `Batman.pdf`.
   - Cases:
     1. `a word of the folder's address matches no comic`: `"an*"`, `"co*"`, `"content*"`, `"android*"`, `"tree*"`,
        `"primary*"` and `"documents*"` each count 0. Fails before the fix: 3 each.
     2. `the extension of the file matches no comic`: `"cb*"`, `"cbz*"`, `"cbr*"` and `"pdf*"` each count 0. Fails
        before the fix.
     3. `the title and the author are still searched, and a result is still its comic`: `"Akira*"` and `"Otomo*"`
        list `Akira`; `"Saga*" "02*"` lists `Saga 02`; `"Bat*"` lists `Batman`. Passes before and after: it guards
        the link through `file_path`, so a fix that cut it would fail here.
   - No title or author starts with any word case 1 or 2 searches. Say so in the KDoc, so the next author does not add
     a title that does.
   - `ComicsDaoReadingProgressTest` already pins that a rescan leaves one search row per comic and that a delete or a
     clear takes it away. It must pass unchanged: it is the proof that the link still works.
2. **Change the entity.** `ComicFtsEntity` becomes:

   ```kotlin
   /**
    * What the library search matches: the title and the author of one comic. [filePath] is the comic's address as a
    * string and only links a row back to `comics`: it is declared not indexed, so no word of it - `content`, `com`,
    * `android`, `tree` - matches a search. The file name is not here: it is the title plus the extension, and the
    * extension would match every comic of its type.
    */
   @Entity(tableName = "comics_fts")
   @Fts4(notIndexed = ["file_path"])
   data class ComicFtsEntity(
       @ColumnInfo(name = "file_path")
       val filePath: String,

       @ColumnInfo(name = "title")
       val title: String?,

       @ColumnInfo(name = "author")
       val author: String?
   )
   ```

   Keep the existing note about the implicit `rowid`. In `saveScannedComics`, drop `fileName = comic.fileName` from the
   `ComicFtsEntity(...)` it builds and update that function's KDoc if it names the columns. `ComicDatabase.kt`'s
   `version` stays 3, and nothing is added to the builder.
3. **Regenerate the schema.** Build the module (`./gradlew :core:kspDebugKotlin`): Room rewrites `3.json`. Then
   check, in `git diff` for that file:
   - the `comics` and `categories` entries are unchanged, and only `comics_fts` and the identity hashes differ;
   - `comics_fts`' `notIndexedColumns` is `["file_path"]` and its `createSql` lists `file_path`, `title` and `author`
     with `notindexed=` on `file_path`.
4. **`ComicsRepositorySearchTest.comic()`'s KDoc** says "The search also covers the path and the file name, so neither
   carries a word of any title." That stops being true. Rewrite it to say the paths and names are short on purpose and
   that `ComicSearchIndexTest` pins what the index holds. No code and no assertion in that file changes.
5. **Run, in this order, one command per call:**
   - `./gradlew :core:testDebugUnitTest` - the new suite 3/3, and every existing suite as it was.
   - Break it on purpose twice, restoring the files each time and confirming them by `sha1sum`:
     - remove `notIndexed` from the entity: case 1 fails, and cases 2 and 3 pass;
     - put the file name back into the index (the `fileName` column and the argument that fills it): case 2 fails, and
       cases 1 and 3 pass.

     Report which case each break failed.
   - `./gradlew detekt --continue`.
6. **Records,** in the same turn:
   - **KI-10:** rule 5 says what is matched now (`title` and `author`; `file_path` stored for the link, not indexed;
     no file name) and drops "a known fault, KI-TBD #32"; the Problem section says what the index holds; add the
     owner's accepted consequence (a whole file name with its extension finds nothing) and the fact that a database
     made before the change fails on open until its app data is cleared; Validation lists `ComicSearchIndexTest`;
     refresh Last verified and Reflects code.
   - **TEST_COVERAGE:** the `:core` row gains `ComicSearchIndexTest`; update the JVM file count.
   - **CHANGELOG:** one line, in Portuguese, under Unreleased, newest first, for example
     `- Corrigido: a busca da biblioteca deixou de casar palavras do endereço da pasta e a extensão do arquivo: o índice guarda só o título e o autor (SEARCH-INDEX)`.
   - **This plan:** T1's status and a "Done" block with the suites and the two breaks.

**Done when:** the new suite and every existing `:core` suite pass; `3.json` differs from its old self only in
`comics_fts`; the two breaks each failed the one case named; detekt is clean; the records are written. No device was
touched.

**Done (2026-12-18, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Step 1, the suite before the fix.** `ComicSearchIndexTest` against the unchanged code: 3 tests, 2 failed, case 3
  passed. Case 1 listed all three comics for each address word the failure showed (`an`, `co`, `content`, `android`,
  `tree`, `primary`). Case 2 listed `cb` -> Akira and Saga 02, `cbz` -> Akira, `cbr` -> Saga 02 and `pdf` -> Batman.
- **Steps 2-4.** `ComicFtsEntity` is `@Fts4(notIndexed = ["file_path"])` with `file_path`, `title` and `author`;
  `saveScannedComics` no longer passes the file name; `ComicDatabase.kt` is untouched (version 3). `:core:kspDebugKotlin`
  rewrote `3.json`, and its diff is only `comics_fts` (`notindexed=` on `file_path` in `createSql`, the `file_name` field
  gone, `notIndexedColumns` of `["file_path"]`) and the two identity-hash lines; `comics` and `categories` did not change.
  The KDoc of `comic()` in `ComicsRepositorySearchTest` is rewritten; no code or assertion in that file changed.
- **Step 5.** `./gradlew :core:testDebugUnitTest`: 30 suites, 148 tests, 0 failures - `ComicSearchIndexTest` 3/3,
  `ComicsRepositorySearchTest` 16, `ComicsDaoReadingProgressTest` 12.
  - **Break 1, `notIndexed` removed:** cases 1 **and 2** failed, case 3 passed. The plan expected case 1 alone. A picker
    address ends in the file name, so once `file_path` is indexed again the extension is one of its words, and case 2
    fails with case 1. The suite is right and the prediction was not; nothing in the suite changed.
  - **Break 2, the file name back in the index (the entity's column and the DAO's argument):** case 2 only, as planned.
  - After each break the entity, the DAO and `3.json` were restored from copies and confirmed by `sha1sum`; the full
    `:core` run after the last restore passed, and `3.json` was byte-identical.
  - `./gradlew detekt --continue`: BUILD SUCCESSFUL, `checkModuleGraph` included; no `@Suppress`, no baseline entry.
- **Step 6, records.** KI-10 (Last verified, Reflects code, Problem, rule 5, Validation); the `:core` row of
  TEST_COVERAGE (30 JVM files); the CHANGELOG line; KI-TBD #32's status, "Ready to Execute Now" and "Last verified",
  and `ComicDatabaseMigrations.kt` taken out of #32's files cell (the file no longer exists).
- No device was touched.

---

## T2 - Build validation, then close #32

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the commands and the closing steps are written;
  the work is reading results and fixing what they find in the new code.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #32. **Depends on:** T1.

Running the commands needs the owner's go-ahead in that turn (CORE_RULES §1).
- Run them in order, one command per call, with the Gradle daemon on.
- Fix every finding in project code before the next command, with no `@Suppress` and no baseline entry.
- Report each result with its timing.

1. `./gradlew lint` - before printing its report, blank out the string values: the report echoes the values of the
   local configuration file.
2. `./gradlew test`
3. `./gradlew detekt --continue`
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest`
   - Run it on the Moto G100 only, with `ANDROID_SERIAL=192.168.0.221:5555` set for this command.
   - Keep the `-x`: `:app`'s own connected task uninstalls the real app and its library.
   - Ask the owner whether it is the correct device before installing (GRADLE_RULES §27).
   - These suites install their own test APKs and build their own databases, so none opens the app's.
5. `./gradlew assembleDebug`

**Then close it out, in the same turn:**

- **KI-TBD #32:** remove the row from the KI-TBD backlog and add it at the top of its closed-item history, in the
  format of the entries there (PLANNING_RULES §7.4): the closing date and what shipped; the evidence (the suites, the
  breaks and T2's results); the row as it stood at closing. Update "Last verified" and "Ready to Execute Now".
- **This plan:**
  - Mark it Complete.
  - Replace every link to, or path of, an untracked file with its id - the link to the backlog file becomes
    `KI-TBD #32` - and check each remaining path with `git check-ignore -v` (DOC_GOVERNANCE §26).
  - Move it to `plannings/archived/` as a filesystem move, never `git mv`, and move its INDEX row to Archived Plans.
- **Tell the owner** that the phone's app data has to be cleared before this build opens there (see "What this does to
  a database made before it"), and leave that step to them.

**Done (2026-12-18, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):** the owner gave the go-ahead in the turn and
confirmed the Moto G100 (192.168.0.221:5555) as the device.

1. `./gradlew lint`: BUILD SUCCESSFUL in 5m 33s; 0 issues in the 7 module reports.
2. `./gradlew test`: BUILD SUCCESSFUL in 2m 42s; 82 suites, 408 tests, 0 failures. It printed 10 compiler warnings in
   `AdConsentTest.kt` (`:feature-ads`), a missing opt-in for `ExperimentalCoroutinesApi` on `advanceUntilIdle()`. Fixed
   with `@OptIn(ExperimentalCoroutinesApi::class)` on the class, no suppression; `:feature-ads` recompiled with no
   warning and passed (41s).
3. `./gradlew detekt --continue`: BUILD SUCCESSFUL in 7s, `checkModuleGraph` included.
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest`, with `ANDROID_SERIAL` set for the command:
   - **First run, 6m 12s, BUILD FAILED:** `:core` 9, `:feature-categories` 9 and `:feature-settings` 8 passed. Two
     failed: `HomeScreenInstrumentedTest.theComicsOfAPageAreShown` ("is not shown") and
     `ViewerZoomPanGestureTest.singleFingerDragPansInsteadOfTurningThePageWhenZoomed` ("one finger produced no pan at
     all"). The phone lay flat (accelerometer 0.02, -0.18, 9.87) and each test's logcat shows the display flipping to
     landscape in the middle of it.
   - **The owner chose** to lock the phone to portrait for a rerun and restore it afterwards. Auto-rotate was off and
     rotation 0 for the rerun of `:feature-home` and `:feature-viewer` alone (module tasks, so `:app`'s own device
     tests were not in it): BUILD SUCCESSFUL in 1m 30s; 19 and 12 tests, 0 failures. Auto-rotate was put back on
     afterwards and checked (on, rotation 0, as before).
   - **Total 57 of 57** on the phone: the 60 of the last full run minus the 3 cases of the migration test removed on
     2026-12-18. Nothing was installed over Comiqueta and its data was not touched.
5. `./gradlew assembleDebug`: BUILD SUCCESSFUL in 2m 21s; version code 2850; not installed.

Closed: KI-TBD #32 moved to the closed-item history; this plan marked Complete, its link to an untracked file replaced
by an id, and moved to `plannings/archived/`. The owner is told that the phone's app data has to be cleared before this
build opens there.

---

## Testing checklist

- [x] `ComicSearchIndexTest` cases 1 and 2 fail on the unchanged code and pass after T1; case 3 passes in both.
- [x] Every existing `:core` suite passes as it was, `ComicsDaoReadingProgressTest` included.
- [x] `3.json` differs from its old self only in `comics_fts` and the identity hashes.
- [x] Each of the two deliberate breaks failed the cases named in T1's Done block (break 1 failed cases 1 and 2, not 1
      alone), and the files were restored.
- [x] No `fallbackToDestructiveMigration`, no `@Suppress`, no baseline entry.
- [x] Each touched file is at most 400 lines.
- [x] Records are updated: KI-10, TEST_COVERAGE and CHANGELOG (T1); KI-TBD #32 has moved to history (T2).
- [x] Nothing was installed on, cleared on or uninstalled from the Moto G100 by T1.

## Blockers

- None. The owner decides when the phone's app data is cleared.

## Dependencies

- T2 comes after T1.
- KI-TBD #40 and #31 are planned against the schema T1 leaves, with no migration either.

## Revision history

- 2026-12-18 - written by `Claude Opus 5.5 · Think ON · Effort Extra High` (BUGFIX).
  - The root cause was confirmed in the code; a desktop SQLite showed that `notindexed=file_path` stops the path
    matches and keeps the link.
  - Found while planning: `file_name`'s extension matches every comic of its type. The owner chose title and author
    only, accepting that a whole file name with its extension finds nothing.
  - Decided: the link stays `file_path`, not indexed; an external-content table and column filters were rejected.
  - First version: version 4, `MIGRATION_3_4`, a migration test, T1 routed to Claude Opus 5.5.
- 2026-12-18 - approved by the owner, who also decided that no database migration is needed while the app is
  unreleased, and had the existing ones removed. Revised the same day:
  - T1 loses the version bump, `MIGRATION_3_4`, `4.json` and the device migration test, and gains the section "What this
    does to a database made before it".
  - T1 is re-routed from Claude Opus 5.5 to Claude Sonnet 5.5 (§24.5): its one judgement was the migration, and the
    rest is written in the task body.
- 2026-12-18 - T1 executed by `Claude Sonnet 5.5 · Think ON · Effort Extra High`; see T1's Done block.
  - One correction to step 5: removing `notIndexed` fails cases 1 and 2, not case 1 alone, because a picker address ends
    in the file name. The suite and the design are unchanged.
  - KI-TBD #32's files cell no longer lists `ComicDatabaseMigrations.kt`, which was removed the same day.
- 2026-12-18 - T2 executed by `Claude Sonnet 5.5 · Think ON · Effort Extra High`; see T2's Done block. The plan is
  Complete and archived.
  - Found by T2: the device run needs the phone upright or locked to portrait; lying flat, its screen flips to
    landscape in the middle of a test, and `theComicsOfAPageAreShown` and the viewer's one-finger gesture test fail.
  - Found by T2: 10 compiler warnings in `AdConsentTest.kt` (a missing opt-in), fixed in the same turn.
