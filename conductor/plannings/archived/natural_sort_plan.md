# Natural sort - plan (NATURAL-SORT)

**Plan:** NATURAL-SORT - the comics list and the category list compare every run of digits in a name by its value, so
"Issue 2" comes before "Issue 10", and the letters around the numbers keep the user's language order. **Mode:** BUGFIX:
the root cause is confirmed below. **Status:** Complete - written 2026-12-18, approved by the owner 2026-12-23, closed 2026-12-24.
**Written by:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Backlog:** KI-TBD #40
(each task cites it, and the row cited this plan). **Schema:** two columns are
added; the version stays 3 and no `Migration` is written (the app is unreleased: CORE_RULES §13, suspended 2026-12-18).
**Code as of:** branch `feature/features-update`, HEAD `8b8f023` (2026-12-23). SEARCH-INDEX (`5e93dd5`) and HIDDEN-COMICS
(`358fac7`, `420bff7`) have run: `3.json` already holds `comics_fts` and `comics.is_hidden`, and `getComicsPagingSource`
already carries `is_hidden = 0`, which T2's `ORDER BY` change must keep.

**Pool (PLANNING_RULES §24.6, pool of 2026-10-30):** Claude Fable 5.1, Claude Opus 5.5, Claude Sonnet 5.5, Claude Opus
4.8, Claude Haiku 5.5, Claude Sonnet 4.6 (primary); GPT-6 Astra, Grok 4.7, GPT-6.1 Sol, Gemini 3.2 Pro High, Grok 4.5,
GPT-6 Luna, Gemini 3.8 Flash High, Grok 4.3 (fallbacks). Each task below was routed on its own (§24.1).

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | `SortKey`: the one function that turns a name into its sort key | `:core` | `SortKeyTest` (new) | - | Done 2026-12-23 |
| T2 | Comics: the `title_sort` column, the scan writes it, the list orders by it | `:core` | `ComicsRepositorySearchTest` (extend) | T1 | Done 2026-12-23 |
| T3 | Categories: the `name_sort` column, every save writes it, the list orders by it | `:core` | `CategoryRepositoryTest` (extend) | T1 | Done 2026-12-23 |
| T4 | Build validation, then close #40 | all | - | T2, T3 | Done 2026-12-24 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T2 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T3 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T4 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |

All four are routed to the same model because the decisions are all written here: the key's format with worked
examples, the files, the SQL and the cases. Each routing is kept per task anyway (§24.1).

## The owner's choices

- **2026-12-18, asked because categories sort the same way:** the plan covers **comics and categories**, with one rule
  for both: every run of digits is compared by its value, `01` equals `1`, and the letters keep the user's language
  order. The built-in "All" stays first.
- **2026-12-18: no database migration** while the app is unreleased (see the SEARCH-INDEX plan's section of the same
  name). This plan ships no `Migration`, no version bump and no migration test.

## What this does to a database made before it

Two columns are added, so Room's identity hash changes while the version stays 3. A database created by an earlier
build (the owner's phone, any test device) **fails on open** until the app's data is cleared or the app is
reinstalled. A fresh database opens, and a rescan fills `title_sort`.

- Nothing in this plan opens that database: every suite builds its own in-memory one.
- **No task installs the build over the app on the Moto G100**, and none clears its data. Clearing loses the
  categories, the favourites and the reading progress. That step is the owner's, taken once for this plan and
  SEARCH-INDEX together if they ship together; SEARCH-INDEX has shipped, so this plan's clear is the next one.
- There is no destructive fallback, in any build type (CORE_RULES §13 item 1 holds).

## Root cause - confirmed 2026-12-18 at `10d4439`, unchanged at `01d15d3`

Read in the code; the Robolectric reproduction is the owner's of 2026-12-17.

1. The comics list is `ORDER BY title COLLATE LOCALIZED ASC, file_path ASC` (`ComicsDao.getComicsPagingSource`), and the
   categories are `ORDER BY name = 'All' COLLATE NOCASE DESC, name COLLATE LOCALIZED ASC` (`CategoryDao.getAll`).
   Commit `a805584` introduced `LOCALIZED` so that case and accents follow the user's language.
2. `LOCALIZED` is Android's locale collation. It compares characters, and a digit is one character, so `Issue 10`
   (`1` then `0`) comes before `Issue 2`.
3. **Why a stored key.** SQLite has no natural-order collation, and an app cannot register one through Android's
   database API: a collation cannot be added, and a custom function returns nothing. A key written when the row is
   saved is the way to make the query compare numbers by value. The key must keep `LOCALIZED` doing the
   comparison, because a key made in Kotlin with `java.text.Collator` would freeze the locale at the moment of the
   scan and undo `a805584` when the user changes language.
4. **The reader already has the rule.** `ComicPageOrder` (KI-07), by the owner's choice of 2026-12-09, splits a name into
   runs of ASCII digits and of anything else, compares two digit runs by value, `01` equal to `1`, with no length
   limit. The list should read numbers the way the reader does.

## Design - decided here, executed by the tasks

- **The key.** `SortKey.of(text)` returns `text` with each run of ASCII digits (`0`-`9` only, like `ComicPageOrder`)
  rewritten as: the run without its leading zeros, preceded by that digit count written in 5 digits. Everything else
  is copied as it is, case and accents included, so `LOCALIZED` still decides them.

  | Name | Key |
  |---|---|
  | `Issue 2` | `Issue 000012` |
  | `Issue 10` | `Issue 0000210` |
  | `Issue 02` | `Issue 000012` (equal to `Issue 2`) |
  | `Issue 0` | `Issue 00000` (the count of an empty run is 0) |
  | `Batman (2019)` | `Batman (000042019)` |
  | `Vol 1 Issue 12` | `Vol 000011 Issue 0000212` |
  | `Zumbi` | `Zumbi` |
  | `` (empty) | `` |

  A number with more digits has a larger count, so it sorts after one with fewer: the comparison is by value, with
  no limit on the length of the run. A count above 99,999 is written as 99999: no file name holds that many digits.
- **Why a count and not zero-padding.** Padding to a fixed width puts a limit on the number, which `ComicPageOrder`
  does not have.
- **Known difference from `ComicPageOrder`.** That comparator ends a text run where a digit run starts, so `a` sorts
  before `a b1`. A key compares the first digit's character with the next text character, so the order can differ
  between names where one text run is a prefix of another and the next character sorts below `0` (space, hyphen).
  The digit runs compare by value in both. The list is compared by `LOCALIZED`, which has its own idea of space and
  hyphen, so this is not worth a second mechanism.
- **Comics: `title_sort TEXT`**, null exactly when `title` is null (a null title sorts first today and still does).
  `ComicEntity.titleSort` is the last constructor parameter, with `title?.let(SortKey::of)` as its default, so every
  positional or named construction still compiles. **A default is not enough:** the scan builds known comics with
  `existingComic.copy(title = comicTitle, ...)`, and `copy` keeps the old key. So `scanFields()` computes the key
  again from `title`, and `saveScannedComics` writes it with the other scan-owned columns, for every comic it saves.
  `title_sort` is scan-owned (KI-08): the reader never writes it.
- **Categories: `name_sort TEXT NOT NULL`.** `CategoryEntity.nameSort` is the last constructor parameter, with
  `SortKey.of(name)` as its default. Every write builds a fresh entity from the domain model (`Category.asEntity()`)
  or from a name (the seed of "All", the tests), and no write uses `copy`, so the default is always the right key.
  A test pins that, so a future `copy(name = ...)` is caught.
- **The queries.**
  - Comics: `ORDER BY title_sort COLLATE LOCALIZED ASC, file_path ASC`.
  - Categories: `ORDER BY name = 'All' COLLATE NOCASE DESC, name_sort COLLATE LOCALIZED ASC, id ASC`. `id` is new: two
    names with the same key (`Vol 02`, `Vol 2`) must not swap between emissions.
- **No index.** The sort runs over the rows that pass the filters, as it does today, and `LOCALIZED` cannot use the
  existing binary index on `title`.
- **Nothing outside these two lists changes:** the search (`comics_fts`), the page order inside a comic, the top authors
  and the statistics.
- **Not checked on a device by any task.** The ordering is pinned on Robolectric's SQLite. The device's `LOCALIZED`
  also compares characters, so the key should work there, and the owner's look after clearing the phone's data is the
  check. If it ever disagrees, the pinned examples above are what to compare.

## Scope

**In:** the files each task names. **Out:** the list under Design.

**Rules for every task:**

- **Open the file-anchored rule before editing a `*Dao.kt`, `*Entity.kt` or `schemas/` file:**
  `.agents/rules/db-migration.md`. Its migration items are suspended while no version is released; the
  never-destructive item is not.
- **Records in the same turn as each task:** KI-08 (the `ki-sync` skill: `title_sort` and `name_sort` are scan- and
  save-owned columns, and the list's order), the `conductor/knowledge/TEST_COVERAGE.md` row, one `CHANGELOG.md` line in
  Portuguese (the `changelog` skill, suffix `(NATURAL-SORT)`), and this plan's task status and revision history. If the
  owner puts the fix on trial, change only code and tests until they approve it.
- **No logging changes, no user-visible text:** the `logging` and `strings` skills should not fire. If either does,
  follow it.
- **Files stay at 200-400 lines** (AI_BEHAVIOR §9). Test names are sentences in backticks, assertions use Truth, and each
  file's KDoc says what it pins. Robolectric suites use `@Config(sdk = [36])`. `ComicsRepositorySearchTest` is at 335
  lines: T2 adds cases, so it must end under 400, or move the order cases to a new suite named for them.
- **After each task,** run its module's suites, one Gradle command per call with the daemon on. After any Kotlin change,
  run `./gradlew detekt --continue` before handing over a commit message. Fix every finding in the code: no
  `@Suppress`, no baseline entry (name the two constants in `SortKey`, so `MagicNumber` has nothing to report).
- **No git** `add`, `commit`, `push`, `mv` or `rm` unless the owner asks in that turn. Never print
  the app's local config file or its keystore properties file. Never install over, clear or uninstall the app on the
  Moto G100.
- **T2 and T3 both regenerate `3.json`.** Run them one after the other, never in parallel.

---

## T1 - `SortKey`

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a pure function with its format, its limits and
  eight worked examples written above; the risk is a slip, and the suite below catches it.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #40.

**Files:**

- New `core/src/main/java/dev/diegoflassa/comiqueta/core/data/database/SortKey.kt`, package
  `dev.diegoflassa.comiqueta.core.data.database`.
- New `core/src/test/java/dev/diegoflassa/comiqueta/core/data/database/SortKeyTest.kt` (plain JVM; no Robolectric).

**Contract:**

```kotlin
/**
 * The key a name is sorted by, so that the user's language orders the letters and the numbers count by value
 * (KI-08). Every run of ASCII digits is written as its digit count, in [COUNT_WIDTH] digits, then the digits
 * without their leading zeros; everything else is copied as it is. `Issue 2` becomes `Issue 000012` and
 * `Issue 10` becomes `Issue 0000210`, so the second sorts after the first under any collation that orders digits.
 * `ComicPageOrder` reads numbers the same way: by value, `01` equal to `1`, with no limit on the length.
 */
object SortKey {
    private const val COUNT_WIDTH = 5
    private const val MAX_COUNT = 99_999

    fun of(text: String): String
}
```

Build the result in one pass with a `StringBuilder`: copy a non-digit character; at a digit, take the whole run, trim
its leading `0`s, write `min(trimmed.length, MAX_COUNT)` padded to `COUNT_WIDTH`, then the trimmed digits. Only `'0'..'9'`
count as digits: Arabic-Indic and other Unicode digits are copied as text, as in `ComicPageOrder`.

**`SortKeyTest` cases:**

1. `a number is written as its digit count and its digits`: the table's eight rows, exactly.
2. `a number with leading zeros equals the same number without`: `Issue 02`, `Issue 2` and `Issue 002` give one key.
3. `numbers sort by value, however long`: with `String.compareTo` standing in for a collation (only digits differ),
   `Issue 1 < Issue 2 < Issue 9 < Issue 10 < Issue 11 < Issue 100`, and a 28-digit number sorts before a 29-digit one
   that starts with a smaller digit.
4. `a name without digits is copied as it is`: letters, accents, punctuation and an empty string.
5. `only ASCII digits count`: an Arabic-Indic number is copied unchanged.
6. `every run in a name is written`: `Vol 1 Issue 12` gives the table's key, and a name that starts or ends with digits
   (`2000 AD`, `Chapter 7`) is written whole.
7. `the digit runs compare as ComicPageOrder compares them`: for lowercase names that differ only in their numbers
   (`page1`, `page2`, `page10`, `page01`), sorting by key with `compareTo` and sorting with `ComicPageOrder.naturalOrder`
   give the same order. The test names the known difference (see Design) in its KDoc and does not try names that hit it.

**Done when:** `./gradlew :core:testDebugUnitTest --tests "*SortKeyTest"` passes, detekt is clean, and the two breaks
each fail the one case named: leaving the zeros in the run (case 2) and writing the digits without the count (case 3).
Restore each file and confirm it by `sha1sum`.

**Done (2026-12-23, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Code:** `SortKey.of` and its two constants, as written in this task.
- **Cases:** `SortKeyTest`, 8 cases: the 7 above and `a run longer than the count can hold is counted as the largest count`.
  The first run passed 7 and failed 1: my expected key for `2000 AD` had one zero too few (`00042000 AD`); the key is
  `000042000 AD`, as the table's `Batman (000042019)` shows. The expectation was corrected; `SortKey.kt` was not touched.
- **Suites:** `./gradlew :core:testDebugUnitTest --tests "*SortKeyTest"` 8 tests, 0 failures; `detekt --continue` clean,
  no suppression, no baseline change.
- **Breaks,** each restored and confirmed by `sha1sum` (`5052508b8159de026caf2224f2d7fff1a4e4badd`): keeping the zeros in
  the run (`val digits = run`) failed 3 cases (the table, `a number with leading zeros equals the same number without`,
  `the digit runs compare as ComicPageOrder compares them`), not case 2 alone; dropping the count line failed 5 (the
  table, `every run in a name is written`, `numbers sort by value, however long`, the `ComicPageOrder` case and the
  over-long-run case), not case 3 alone. Every failed case exercises the broken part: the plan's "one case each"
  understated the spread.
- **Records:** TEST_COVERAGE `:core` row (+1 JVM file), CHANGELOG, this plan, the plans index and KI-TBD #40. KI-08 waits
  for T2, where the behaviour changes.
- **Commit:** none made; the step's PowerShell command is in the owner's saved commit scripts (step 01).
- No device was touched.

---

## T2 - Comics: `title_sort`

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the files, the SQL, the stale-`copy` trap and the
  cases are written; the risk is a slip.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Fallback notes:** read `ComicsRepositorySearchTest`'s existing order cases first: the new ones sit beside them.
  Do the steps in order, because the pinning cases must be seen failing before the production change.
- **Backlog:** KI-TBD #40. **Depends on:** T1.

**Files:** `ComicEntity.kt`, `ComicScanFields.kt` (the class and `scanFields()`), `ComicsDao.kt` (the page query and its
KDoc), `schemas/.../3.json` (regenerated by the build, never by hand), `ComicsRepositorySearchTest.kt`.

**Steps, in this order:**

1. **Write the cases and watch them fail.** In `ComicsRepositorySearchTest`, beside `the page is ordered by title`, with
   `comic(index, title)` and `titlesWhere(Criteria())`. Run them against the unchanged code and keep the output.
   1. `numbers in a title are compared by value`: `Issue 10`, `Issue 2`, `Issue 1`, `Issue 100`, `Issue 11` saved in that
      order; the page lists `Issue 1`, `Issue 2`, `Issue 10`, `Issue 11`, `Issue 100`. Fails before the fix.
   2. `the language still orders the letters around the numbers`: `Zumbi 2`, `akira 10`, `Ébano 1`, `akira 9`; the page
      lists `akira 9`, `akira 10`, `Ébano 1`, `Zumbi 2`. It guards `a805584`; it passes before and after.
   3. `a number with leading zeros ties with the same number, and ties go by path`: `Issue 02` at path 9 and `Issue 2`
      at path 8 come out path 8 first, both before `Issue 10`, which was saved first. Fails before the fix.
   4. `a renamed comic is sorted by its new title`: save `Issue 20` (path 8) and `Issue 5` (path 9); save path 8 again
      as `comic(8, ...).copy(title = "Issue 1")`, which keeps the old key unless the scan writes it again; the page
      lists `Issue 1`, `Issue 5`. Fails after a fix that forgets `scanFields()`.
   5. `a comic with no title is listed first, as before`: a null title and `Akira`; the null one is first.
2. **`ComicEntity`:** add as the last constructor parameter, after `created`, with a KDoc that says it is derived and
   that `copy` keeps the old value:

   ```kotlin
   @ColumnInfo(name = "title_sort")
   val titleSort: String? = title?.let(SortKey::of)
   ```
3. **`ComicScanFields`:** add `@ColumnInfo(name = "title_sort") val titleSort: String?`, and in `scanFields()` set
   `titleSort = title?.let(SortKey::of)`, not `titleSort` of the entity. Say why in a comment: the scan builds known comics
   with `copy`. The class's KDoc lists `title_sort` among the scan-owned columns.
4. **`ComicsDao`:** `ORDER BY title_sort COLLATE LOCALIZED ASC, file_path ASC`, and the KDoc says the key makes numbers
   compare by value. No other query changes.
5. **Regenerate the schema:** `./gradlew :core:kspDebugKotlin`, then check `git diff` of `3.json`: `comics` gained
   `title_sort`; nothing else in it differs except the identity hashes (`comics_fts` and `comics.is_hidden` are already in it).
6. **Run, one command per call:** `./gradlew :core:testDebugUnitTest` (the new cases pass, every existing suite as it
   was); then two breaks, restoring the files and confirming them by `sha1sum`: the query back to `ORDER BY title ...`
   (case 1 fails); `scanFields()` taking the entity's key (case 4 fails); then `./gradlew detekt --continue`.
7. **Records:** KI-08, TEST_COVERAGE (the `:core` row and its file count), the CHANGELOG line, this plan's status and a
   "Done" block.

**Done when:** the five cases pass and the first, third and fourth failed before; the two breaks failed the cases named;
detekt is clean; the records are written; no device was touched.

**Done (2026-12-23, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Code:** `ComicEntity.titleSort` (last parameter, default `title?.let(SortKey::of)`, with the KDoc that says `copy` keeps the
  old value), `ComicScanFields.titleSort` and `scanFields()` computing it from `title`, and the page query ordered by
  `title_sort COLLATE LOCALIZED ASC, file_path ASC`. `3.json` was regenerated by `:core:kspDebugKotlin` and differs by
  the identity hash, `title_sort` in the `comics` `createSql` and the new field; `comics_fts`, `is_hidden`, `categories`
  and the version (3) are unchanged.
- **Cases:** five in `ComicsRepositorySearchTest` (now 386 lines), with two helpers. On the unchanged code three failed
  and two passed: cases 1, 2 and 3 failed, 4 and 5 passed. The plan expected 1, 3 and 4 to fail and 2 to pass; case 2
  holds `akira 9` and `akira 10`, digit runs the old query ordered digit by digit, and case 4 passes before the fix (the
  old query orders `Issue 1` before `Issue 5` as well) and is pinned by its break.
- **An existing test changed, under rule 12.1:** `ComicsDaoReadingProgressTest.a rescan refreshes what the file says and
  keeps what the reader did` failed on the first full run. The application was right: the stored row carries the key of
  `New title`. The expected row was `first.copy(title = "New title", ...)`, which keeps the old title's key, a row that
  cannot exist once the scan writes the key. The expectation now adds `titleSort = SortKey.of("New title")`; it is still
  a whole-entity equality, and it fails if the scan writes a stale key.
- **Suites:** `:core:testDebugUnitTest` 37 suites, 209 tests, 0 failures; `detekt --continue` clean, no suppression, no
  baseline change.
- **Breaks,** each restored and confirmed by `sha1sum` (`a1b67072c28574204c52371708107b906387299b` for `ComicsDao.kt`,
  `66f9435a633b82ed5cd2e7f27d4f6ea55c377b68` for `ComicScanFields.kt`, `7cc6384a588b266a02475e514c51536391d3d879` for
  `ComicEntity.kt`): the query back to `ORDER BY title` failed cases 1, 2 and 3; `scanFields()` taking the entity's key
  failed case 4 and no other.
- **Records:** KI-08 (rules 1, 9 and the new 13, the table, the validation list), TEST_COVERAGE, CHANGELOG, this plan, the
  plans index and KI-TBD #40.
- **Commit:** none made; the step's PowerShell command is in the owner's saved commit scripts (step 02).
- No device was touched.

---

## T3 - Categories: `name_sort`

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the same shape as T2 on a smaller table, with the
  exemplar written next to it.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Fallback notes:** read T2's result first and copy its structure. Do the steps in order.
- **Backlog:** KI-TBD #40. **Depends on:** T1. **Run after T2** (both regenerate `3.json`).

**Files:** `CategoryEntity.kt`, `CategoryDao.kt` (`getAll` and its KDoc), `schemas/.../3.json`,
`CategoryRepositoryTest.kt`. The mappers, the seed in `DatabaseCallback` and the repository build fresh entities and
need no change; the test below proves it.

**Steps, in this order:**

1. **Write the cases and watch them fail.** In `CategoryRepositoryTest`, beside the existing case that checks "All" is
   first and the rest are in the language's order (the one using `names.forEach { ... insert(CategoryEntity(name = it)) }`).
   1. `numbers in a category name are compared by value, and All stays first`: `Vol 10`, `Vol 2`, `vol 1`, `Action`;
      the list is `All`, `Action`, `vol 1`, `Vol 2`, `Vol 10`. Fails before the fix.
   2. `a renamed category is sorted by its new name`: add `Vol 20` and `Vol 5` through the repository, rename the first
      to `Vol 1` through `updateCategory`; the list is `All`, `Vol 1`, `Vol 5`. It reads the key the repository's own
      write stored. Fails before the fix only if the order was wrong: it is the guard against a `copy(name = ...)`.
   3. `names with the same key keep one order`: `Vol 02` and `Vol 2` added in that order list in the same order every
      time the list is read (by `id`).
2. **`CategoryEntity`:** add as the last constructor parameter, with a KDoc that says it is derived:

   ```kotlin
   @ColumnInfo(name = "name_sort")
   val nameSort: String = SortKey.of(name)
   ```
3. **`CategoryDao.getAll`:**
   `ORDER BY name = 'All' COLLATE NOCASE DESC, name_sort COLLATE LOCALIZED ASC, id ASC`, and the KDoc says the key makes
   numbers compare by value.
4. **Regenerate the schema** and check `3.json` as in T2: `categories` gained `name_sort TEXT NOT NULL`.
5. **Run, one command per call:** `./gradlew :core:testDebugUnitTest`, including `ComicsDaoReadingProgressTest` and
   `ComicsRepositorySearchTest`, whose `CategoryEntity(name = "Manga")` and `isEqualTo(CategoryEntity(id, "Manga", ...))`
   must pass unchanged; two breaks: the query back to `name` (case 1 fails), and `COLLATE LOCALIZED` removed from the
   new query (the existing language case fails); then `./gradlew detekt --continue`.
6. **Records:** KI-08's note on the key, TEST_COVERAGE, the CHANGELOG line, this plan.

**Done when:** the three cases pass and the first failed before; the breaks failed the cases named; detekt is clean; the
records are written; no device was touched.

**Done (2026-12-23, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Code:** `CategoryEntity.nameSort` (last parameter, `SortKey.of(name)` by default, with the KDoc) and `CategoryDao.getAll`
  ordered by `name = 'All' COLLATE NOCASE DESC, name_sort COLLATE LOCALIZED ASC, id ASC`. `3.json` was regenerated by
  `:core:kspDebugKotlin` and compared with HEAD column by column: `comics` gained `title_sort`, `categories` gained
  `name_sort TEXT NOT NULL`, `comics_fts`, `is_hidden` and the version (3) are unchanged. No other production file
  needed a change: the mapper, the seed and the repository build fresh entities, and nothing copies a category.
- **Cases:** three in `CategoryRepositoryTest` (now 329 lines). On the unchanged query case 1 failed and cases 2 and 3
  passed, as the plan said. The existing rename and equality cases, `ComicsDaoReadingProgressTest` and
  `ComicsRepositorySearchTest` passed without a change in this task.
- **Suites:** `:core:testDebugUnitTest` 37 suites, 212 tests, 0 failures; `detekt --continue` clean, no suppression, no
  baseline change.
- **Breaks,** each restored and confirmed by `sha1sum` (`cf774c03d65c32d649cadb8b36173b9eba4fe117` for `CategoryDao.kt`,
  `a20c5ab3ca43f7a16139e744a3e6e7648a3394cc` for `CategoryEntity.kt`): the query back to `ORDER BY name` failed case 1
  alone; `COLLATE LOCALIZED` removed failed case 1 and the existing language case.
- **Records:** KI-08 (rules 9 and 13, the table, the validation list), TEST_COVERAGE, CHANGELOG, this plan, the plans
  index and KI-TBD #40.
- **Commit:** none made; the step's PowerShell command is in the owner's saved commit scripts (step 03).
- No device was touched.

---

## T4 - Build validation, then close #40

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the commands and the closing steps are written;
  the work is reading results and fixing what they find in the new code.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #40. **Depends on:** T2 and T3.

Running the commands needs the owner's go-ahead in that turn (CORE_RULES §1).
- Run them in order, one command per call, with the Gradle daemon on.
- Fix every finding in project code before the next command, with no `@Suppress` and no baseline entry.
- Report each result with its timing.

1. `./gradlew lint` - before printing its report, blank out the string values: the report echoes the app's local config file.
2. `./gradlew test`
3. `./gradlew detekt --continue`
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest`
   - Run it on the Moto G100 only, with `ANDROID_SERIAL=192.168.0.221:5555` set for this command.
   - Keep the `-x`: `:app`'s own connected task uninstalls the real app and its library.
   - Ask the owner whether it is the correct device before installing (GRADLE_RULES §27).
   - These suites install their own test APKs and build their own databases, so none opens the app's.
5. `./gradlew assembleDebug`

**Then close it out, in the same turn:**

- **KI-TBD #40:** remove the row from the backlog and add it at the top of the closed-item history, in the format of the
  entries there (PLANNING_RULES §7.4): the closing date and what shipped; the evidence (the suites, the breaks and T4's
  results); the row as it stood at closing. Update "Last verified" and "Ready to Execute Now".
- **This plan:** mark it Complete; replace every link to, or path of, an untracked file with its id (the backlog file
  becomes `KI-TBD #40`) and check each remaining path with `git check-ignore -v` (DOC_GOVERNANCE §26); move it to
  `plannings/archived/` as a filesystem move, never `git mv`, and move its INDEX row to Archived Plans.
- **Tell the owner** that the phone's app data has to be cleared before this build opens there (see "What this does to
  a database made before it"), and leave that step to them. After it, a rescan fills `title_sort`.

**Done (2026-12-24, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Commands,** on HEAD `7d881ff` plus the working tree, one per call, in this order: `./gradlew lint` no issues in 7 modules
  (3 min 24 s); `./gradlew test` 90 suites, 478 tests, 0 failures (3 min 20 s); `./gradlew detekt --continue` clean, baseline
  unchanged (9 s); `connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` 57 tests, 0 failures (3 min 29 s; core 9,
  categories 9, home 19, settings 8, viewer 12) on the Moto G100, which the owner had confirmed on 2026-12-23 and which was
  by then attached over USB, so `ANDROID_SERIAL` was set to its USB serial for that one command; `./gradlew assembleDebug`
  built build 853 (36 s).
- **On the Moto G100,** with the owner's permission of 2026-12-24 to install, clear and uninstall the app: the old database was
  copied off the phone first; build 853 was installed over build 851 and the app's data was cleared once, the step this plan
  leaves to the owner. The app opened on the new schema with no fatal exception in the log. The SD-card comics folder was
  added again through the system picker and the first scan read 23 comics (`shown=23 unseen=0 gone=0`, no failed folder).
- **Stored keys,** read on the host from the database pulled off the phone: `comics.title_sort` and `categories.name_sort`
  exist; 23 comics, none with a null key, none hidden, none whose key differs from the rule; the categories table holds
  only `All`, with the key `All`. The one numbered series lists in numeric order on screen.
- **Not seen:** the fix itself. No two titles in that library order differently by key than by plain text, so the device
  proves the build, the schema and the stored keys, and the unit cases pin the rule. No comic was added to the library.
- **Records:** KI-08 (the device check), this plan, the plans index and the closed-item history (#40 moved out of the backlog).
- **Commit:** none made; the step's PowerShell command is in the owner's saved commit scripts (step 04).
- **Result:** #40 is closed.

---

## Testing checklist

- [x] `SortKeyTest` passes (8 cases), and its two breaks each failed the cases that exercise the broken part (3 and 5).
- [x] T2: cases 1, 2 and 3 failed on the unchanged code and pass after (the plan expected 1, 3 and 4: case 2 holds digit runs, and case 4 passes before and is pinned by its break); cases 4 and 5 pass in both.
- [x] T3 case 1 failed on the unchanged code and passes after; cases 2 and 3 pass in both.
- [x] Every existing `:core` suite passes as it was (one expected row corrected under rule 12.1 in T2), `ComicsDaoReadingProgressTest` and the `CategoryEntity` equality
      checks included.
- [x] `3.json` differs from its old self only by `comics.title_sort` and `categories.name_sort`, plus the identity hashes
      (`comics_fts` and `comics.is_hidden` are already in it).
- [x] No `fallbackToDestructiveMigration`, no `@Suppress`, no baseline entry.
- [x] Each touched file is at most 400 lines (the largest, `ComicsRepositorySearchTest`, has 386).
- [x] Records are updated: KI-08, TEST_COVERAGE and CHANGELOG; KI-TBD #40 has moved to history.
- [x] Nothing was installed on, cleared on or uninstalled from the Moto G100 by T1-T3.
- [x] T4: lint, `test`, detekt, the connected tests and `assembleDebug` passed, and build 853 opens on the Moto G100 after the
      one data clear, with every stored key matching the rule.

## Blockers

- None.

## Dependencies

- T2 and T3 come after T1 and run one after the other; T4 comes after both.
- Independent of SEARCH-INDEX (KI-TBD #32, shipped) and HIDDEN-COMICS (#31, shipped): each regenerated `3.json`, and this plan builds on theirs.

## Revision history

- 2026-12-18 - written by `Claude Opus 5.5 · Think ON · Effort Extra High` (BUGFIX).
  - The root cause was confirmed in the code. The key keeps `LOCALIZED` in charge of the letters and gives digit runs
    their value, as `ComicPageOrder` does for pages.
  - The owner chose comics and categories.
  - Rejected: a key made with `java.text.Collator` (it freezes the locale and undoes `a805584`); zero-padding to a fixed
    width (it limits the number); sorting categories in Kotlin (a second collation that could differ from `LOCALIZED`).

- 2026-12-23 - T1 done by `Claude Sonnet 5.5 · Think ON · Effort Extra High`: `SortKey` and `SortKeyTest` (8 cases) added. The two breaks failed more cases than the plan named, and a typo in one expected key was fixed in the test, not in the code.
- 2026-12-23 - T2 done by `Claude Sonnet 5.5 · Think ON · Effort Extra High`: `title_sort` on the comics, written by the scan and read by the page query. Three of the five cases failed on the unchanged code, not the plan's 1, 3 and 4; `ComicsDaoReadingProgressTest`'s expected row was corrected under rule 12.1 (it was built by `copy` and carried the old key).
- 2026-12-23 - T3 done by `Claude Sonnet 5.5 · Think ON · Effort Extra High`: `name_sort` on the categories, read by `CategoryDao.getAll`. As the plan said, case 1 failed on the unchanged query and cases 2 and 3 passed; both breaks failed the cases named.
- 2026-12-24 - T4 done by `Claude Sonnet 5.5 · Think ON · Effort Extra High`: the five commands passed and the device check ran on the Moto G100; the plan is complete and archived. The phone's app data was cleared once, with the owner's permission of that day.
