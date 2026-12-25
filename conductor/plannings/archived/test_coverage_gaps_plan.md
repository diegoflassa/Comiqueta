# Test coverage gaps - plan (TEST-GAPS)

**Plan:** TEST-GAPS - tests for what KI-TBD #27 lists as untested. **Mode:** FEATURE: the behaviour exists, and the
tests pin it as it is. **Status:** Complete 2026-12-25. **Written by:**
`Claude Opus 5.5 · Think ON · Effort Extra High`. **Backlog:** KI-TBD #27 (each task cites it; the row cites this plan
and its tasks). **Code as of:** branch `feature/features-update`, HEAD `4adcaa3`.

**Pool (PLANNING_RULES §24.6, pool of 2026-10-30):** Claude Fable 5.1, Claude Opus 5.5, Claude Sonnet 5.5, Claude Opus
4.8, Claude Haiku 5.5, Claude Sonnet 4.6 (primary); GPT-6 Astra, Grok 4.7, GPT-6.1 Sol, Gemini 3.2 Pro High, Grok 4.5,
GPT-6 Luna, Gemini 3.8 Flash High, Grok 4.3 (fallbacks). Each task below was routed on its own (§24.1).

## Task index

| ID | Task | Module | Test file | Depends on | Status |
|---|---|---|---|---|---|
| T1 | `ComicsDao` writes: delete one comic, clear the library, change a cover | `:core` | `ComicsDaoReadingProgressTest` (extend) | - | Done 2026-12-17 |
| T2 | What Home's list holds: the DAO's four filters, the repository's flags, its writes by path | `:core` | `ComicsRepositorySearchTest` (extend) | - | Done 2026-12-17 |
| T3 | `CategoryRepository` and `CategoryDao` on Room | `:core` | `CategoryRepositoryTest` (extend) | - | Done 2026-12-17 |
| T4 | `CategoriesViewModel`: loading, saving, and each failure | `:feature-categories` | `CategoriesViewModelGuardTest` (extend) | - | Done 2026-12-17 |
| T5 | App start-up: `MyApplication.onCreate` | `:app` | `MyApplicationTest` (new: the class has none) | - | Done 2026-12-17 |
| T6 | Ad start-up in `MainActivity` that #36's fix leaves untested | `:app` | `MainActivityAdConsentTest` (new) | KI-TBD #36 (AD-CONSENT T1) | Done 2026-12-25 |
| T7 | Build validation | all | - | T1-T5, then T6 | Green for T1-T5 on 2026-12-17 and after T6 on 2026-12-25 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T2 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T3 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T4 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T5 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |
| T6 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |
| T7 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |

## Scope

**In:** tests for the functions each task names, as the code is at `4adcaa3`.
**Out:** production changes (T5 may need one small seam, shown to the owner first); the four defects found while
planning, each its own KI-TBD row (below); Home's ViewModel and use cases, already covered.

**Rules for every task:**

- **The tests pin what the code does now.** A case that finds a defect is not pinned: drop that case, add a KI-TBD row
  (the `models` skill routes it), and go on with the rest. Never bend a test until it passes.
- **Add to the suite the task names.** A new file only where the class has none. Each file stays at 200-400 lines
  (AI_BEHAVIOR §9). If a named suite would pass 400, split it by responsibility into a topic file named
  `<Class><Topic>Test`, as the module already does (`ComicsRepositoryStatsTest`, `ComicsRepositorySearchTest`), and say
  so in the task's records.
- **Room tests copy `ComicsDaoReadingProgressTest`:** `@RunWith(RobolectricTestRunner::class)`, `@Config(sdk = [36])`,
  `Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java).allowMainThreadQueries().build()`, closed in
  `@After`. The in-memory builder runs no `DatabaseCallback`, so the built-in "All" row exists only when a test seeds it.
- **Style of the suites named:** test names are sentences in backticks, assertions use Truth, and each file's KDoc says
  what it pins. Widen the KDoc when a task widens the file's scope.
- **After each task,** run its module's suite, one Gradle command per call with the daemon on, for example
  `./gradlew :core:testDebugUnitTest --tests "*ComicsDaoReadingProgressTest"`.
- **Records, in the same turn as each task:** the module's row in `conductor/knowledge/TEST_COVERAGE.md` (its update
  protocol; remove the "untested" words for what is now tested), one `CHANGELOG.md` line (the `changelog` skill), and
  this plan's task status. No KI changes: no behaviour changes.

## Defects found while planning - not pinned, each its own row

| KI-TBD | Defect | Task that must not pin it |
|---|---|---|
| #36 | The user's ad consent does not gate the Home banner | T6 waits for its fix |
| #37 | `MyApplication` logs the Clarity session URL in full at `logI`, which `release` keeps (LOGGING_RULES §8.3) - fixed 2026-12-17 | T5: do not assert that line's text |
| #38 | Adding a category named "All" said it was added and added nothing; the guards for the built-in row checked the name, not the id - fixed 2026-12-23 (CATEGORY-ALL), now pinned there | T3 and T4 are done: their "Do not pin (#38)" notes predate the fix |
| #39 | Three `CategoryDao` queries nothing calls (`getAllWithComics`, `getByIdWithComics`, `getByNameWithComics`) | T3: do not test them |

**Decided 2026-12-17:** the lists follow the user's language. `CategoryDao.getAll` and the comic list ordered by
SQLite's binary collation, so lowercase names and accented initials ("Água", "Ébano") fell after "Zumbi"; this note
first gave "Ação" as the example, which was wrong: it starts with a plain "A". Both now order by `LOCALIZED`, with
"All" first. Numbers still sort digit by digit (KI-TBD #40).

---

## T1 - `ComicsDao` writes

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - every case is named and the suite already has
  the helpers it needs; the risk is a slip, not a decision.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider; no case leaves a decision open.
- **Backlog:** KI-TBD #27.

**File:** `core/src/test/java/dev/diegoflassa/comiqueta/core/data/database/dao/ComicsDaoReadingProgressTest.kt` (171
lines). Reuse its `comic(...)` and `searchRowsFor(...)` helpers. Widen its KDoc: who writes which column of a comic, and
what removes one.

**Code under test:** `core/src/main/java/dev/diegoflassa/comiqueta/core/data/database/dao/ComicsDao.kt` -
`deleteComicByFilePathAndFts(filePath: Uri)` (L52), `clearAllComicsAndFts()` (L58),
`updateCoverPath(filePath: Uri, coverPath: Uri)` (L126). The `*Internal` and FTS helpers (L32-48, L138-141) are reached
through these and get no test of their own.

**Cases:**

1. Deleting one comic removes its row and its search row; another comic and its search row stay.
2. Deleting a path the library does not hold changes nothing.
3. Clearing the library leaves no comic and no search row, and leaves the categories alone (a category inserted first
   is still there).
4. A cover change writes `cover_path` and nothing else: the stored row equals the saved one with the new cover, in the
   style of the existing case `a page turn writes the reading progress and nothing else of the row`.
5. A cover change for a path the library does not hold changes no row.

**Done when** the suite passes, the file is under 400 lines and the records are written.

---

## T2 - What Home's list holds

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the cases and the capture technique are
  written, and the suite already shows both.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #27.

**File:** `core/src/test/java/dev/diegoflassa/comiqueta/core/data/repository/ComicsRepositorySearchTest.kt` (144
lines). Its `setUp` saves eight titles with no category, not favourite, unread, created at `1_700_000_000_000`. New
cases save their own extra comics in the test body, so the search cases keep their data. Widen its KDoc: what Home's
list holds for a category, its flags and the search text.

**Code under test:**

- `ComicsDao.getComicsPagingSource` (L89) and `getComicsCountByCriteriaFlow` (L117): one WHERE clause, written twice.
- `ComicsRepository` (`core/src/main/java/dev/diegoflassa/comiqueta/core/data/repository/ComicsRepository.kt`):
  `getComicsPaginated` (L67), `deleteComicByFilePath` (L142), `clearAllComics` (L146), `updateComicCover` (L150).

**Covered today:** only `ftsQuery` runs against Room. The category, favourite, created-after and read filters never do:
the statistics test mocks the DAO.

**Cases - the DAO on Room:**

1. Each filter alone gives the same rows from the paging source as the count says: `categoryId` (that category's
   comics; null is every comic), `filterByFavorite = true`, `createdAfterTimestamp` (inclusive: a comic created exactly
   at the threshold is in), `filterByRead = true`. These are the values the repository passes; it never passes `false`.
2. The filters combine with AND, the search text included (a favourite in one category that matches the words).
3. The page is ordered by title.

**Cases - the repository's arguments to the DAO.** Use the mock-DAO capture of `ftsQueryBuiltFor`, widened to capture
all five arguments of both calls:

4. No flag: every filter argument is null. `FAVORITE` gives `filterByFavorite = true`; `READ` gives
   `filterByRead = true`; `NEW` gives `createdAfterTimestamp` = now minus 7 days. No clock is injected, so bracket it:
   read `System.currentTimeMillis()` before and after the call. The category id passes through unchanged, and all three
   flags together set all three arguments.
5. The count query gets the same five arguments as the paging source.

**Cases - the repository's writes on Room,** with `ComicsRepository` built as `CategoryRepositoryTest` builds it:

6. `deleteComicByFilePath` with a SAF-shaped path string
   (`content://com.android.externalstorage.documents/tree/primary%3AComics/document/primary%3AComics%2FA.cbz`) removes
   that comic from the list and from the search. It has no production caller yet; #31's fix keeps it, so pin it.
7. `clearAllComics` leaves the list and the search empty.
8. `updateComicCover` with path strings: `getComicByFilePath` returns the new cover.

**Beware:** each paging source that `getComicsPaginated` builds starts a detached count on `Dispatchers.IO` (L94). With
the mock DAO that count returns at once. Do not run `getComicsPaginated` against a Room database that the test then
closes, or the detached query can reach a closed database after the test ends.

**If the file passes 400 lines,** cases 1-5 move to a new `ComicsRepositoryFilterTest`.

---

## T3 - Categories on Room

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the cases, the seed and the one finding to
  watch for are written.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #27.

**File:** `core/src/test/java/dev/diegoflassa/comiqueta/core/data/repository/CategoryRepositoryTest.kt` (72 lines).
Widen its KDoc.

**Code under test:** `core/src/main/java/dev/diegoflassa/comiqueta/core/data/repository/CategoryRepository.kt` -
`getAllCategories` (L17), `insertCategory` (L21), `updateCategory` (L31), `deleteCategory` (L43), `deleteCategoryById`
(L51). Through it, the real SQL of `CategoryDao.getAll`, `getById`, `insert`, `update`, `delete` and `deleteById`.
`getUserCategoryCount` and `getEditableCategories` are already covered.

**Seed the built-in row as production does:** `DatabaseCallback(Provider { database.categoryDao() }).populateInitialData()`
puts "All" at id `Category.ALL_ID` (1). That also pins the seed.

**Cases:**

1. After `populateInitialData` there is one category: id 1, named "All".
2. `getAllCategories` lists every row, the built-in one included, ordered by name (same-case ASCII names only - see the
   note for the owner), each mapped with its id, name and creation time.
3. `insertCategory` returns the new id and the row reads back. "All", "all" and "ALL" return -1 and add no row.
4. `updateCategory` renames the row and keeps its id and its comics: a comic in it keeps its `comic_category_id`. A new
   name "All", in any case, throws `IllegalArgumentException` and leaves the row as it was.
5. `deleteCategory` removes the row, and its comics stay in the library with no category (`ComicEntity`'s foreign key is
   `onDelete = SET_NULL`). A category named "All" throws and stays.
6. `deleteCategoryById` does the same by id. The seeded id 1 throws and the row stays. An unknown id changes nothing and
   throws nothing.

**Do not pin (#38):** renaming or deleting the "All" row when it is passed under another name succeeds.
**Do not test (#39):** the three `*WithComics` queries.
**If case 5's comics keep their category id,** Room is not enforcing the foreign key. That is a defect: drop the case and
add a KI-TBD row.

---

## T4 - `CategoriesViewModel`

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the cases are named, and the static-mock pattern
  and its one trap are written below.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #27.

**File:** `feature-categories/src/test/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesViewModelGuardTest.kt`
(158 lines). It already pins one save's outcome (the dialog closes, one toast) and holds the mocks, `collectEffects` and
`newViewModel`. Widen its KDoc: what the screen loads and how each write reports.

**Code under test:** `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesViewModel.kt` -
`loadCategories` (L148), `saveCategory` (L169), `deleteCategory` (L202), `deleteCategoryById` (L217).

**Crashlytics:** each failure branch calls `FirebaseCrashlytics.getInstance().recordException(e)`, which throws on the
JVM, where no `FirebaseApp` exists. Wrap each failure case in
`Mockito.mockStatic(FirebaseCrashlytics::class.java).use { ... }`, stubbing `getInstance()` to return a mock - the
pattern of `feature-ads/src/test/java/dev/diegoflassa/comiqueta/ads/AdLoadGuardTest.kt`. A static mock holds only on the
thread that opened it. The ViewModel runs on the test's `StandardTestDispatcher`, on that same thread, so build the
ViewModel and call every `advanceUntilIdle()` inside the `use` block. mockito-core 5.25, whose inline mock maker
`mockStatic` needs, is already on the module's test classpath through `mockito-kotlin`.

**Messages:** to tell them apart, stub `context.getString` per resource id in the new cases only:
`R.string.category_name_empty`, `category_added`, `category_updated`, `error_saving_category`,
`category_deleted_named`, `category_deleted_generic`, `error_deleting_category`, `error_loading_categories`. The existing
cases keep their catch-all "message".

**Cases:**

1. Load: on creation the state lists what `GetCategoriesUseCase` emits, `isLoading` is false and `error` null; a second
   emission replaces the list.
2. Load failure (the flow throws): `isLoading` false, `error` is the exception's message, one toast
   `error_loading_categories`, and the exception reaches `recordException`.
3. Save with a blank or spaces-only name, the dialog open (`CategoryAdd` first): toast `category_name_empty`, no use case
   called, the dialog still open.
4. Add trims the name: `" Marvel "` reaches `addCategoryUseCase("Marvel")`; toast `category_added`.
5. Edit: `CategoryEdit(MARVEL)`, then the name "Marvel Comics", then Save, calls
   `updateCategoryUseCase(MARVEL.copy(name = "Marvel Comics"))` with the same id and creation time; toast
   `category_updated`.
6. Save failure (the use case throws): `recordException`, toast `error_saving_category`, the dialog closed,
   `categoryToEdit` null, `newCategoryName` empty, `isLoading` false.
7. Delete, by category and by id. On success, toast `category_deleted_named` or `category_deleted_generic`. On failure,
   `recordException`, toast `error_deleting_category`, and `isLoading` false.

**Do not pin (#38):** `addCategoryUseCase` returning -1 still toasts `category_added`.

---

## T5 - App start-up

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - the harness is an open decision. Hilt injects
  `MyApplication` inside `super.onCreate()`, three SDKs are reached through statics, and WorkManager is a process-wide
  singleton. A wrong seam would change how the app starts.
- **Fallback:** `Grok 4.7` - same tier, another provider.
- **Backlog:** KI-TBD #27.

**File:** new `app/src/test/java/dev/diegoflassa/comiqueta/MyApplicationTest.kt`.

**Done 2026-12-17** by `Claude Opus 5.5 · Think ON · Effort Extra High`. 9 cases, 216 lines, harness (a), no production
change:

- **App:** Robolectric starts a plain `Application`. The test builds `MyApplication` itself, gives it Robolectric's
  context through `ContextWrapper.attachBaseContext` (by reflection), and calls `onCreate`, so Hilt injects the real
  graph.
- **Stubbed:** `mockStatic` for `Clarity`, `FirebaseApp`, `FirebaseCrashlytics` and `WorkManagerImpl`. Kotlin's
  `WorkManager.initialize` goes through the companion, which hands over to the Java static
  `WorkManagerImpl.initialize`, so that is the one stubbed.
- **Config:** `mockConstruction(Config)` sets the project id, so the real `config.xml` is never read.
- **Debuggable:** set in Robolectric's package info for each case.
- **Manifest:** read from Robolectric's parsed package, because Robolectric 4.18 answers no `getProviderInfo` that
  takes flags.
- **Dependencies:** `testImplementation` of mockito-kotlin and Timber in `app/build.gradle.kts`.

Results:

- `:app:testDebugUnitTest`: 13/13. `:app` has no release unit-test task.
- `detekt --continue`: passed.
- Mutation check: dropping the worker factory, always starting Clarity, and StrictMode in release each failed exactly
  their own case. `MyApplication.kt` was restored and verified by SHA-1.

**Code under test:** `app/src/main/java/dev/diegoflassa/comiqueta/MyApplication.kt` (98 lines) - `onCreate` (L33-46),
`habilitarStrictMode` (L48), `inicializarClarity` (L65), `associateClarityWithCrashlytics` (L79),
`workManagerConfiguration` (L94). `app/src/main/AndroidManifest.xml` removes `androidx.work.WorkManagerInitializer` from
`InitializationProvider`, which is what lets `onCreate` call `WorkManager.initialize`.

**What to pin:**

1. WorkManager is initialized with the injected `HiltWorkerFactory`, and `workManagerConfiguration` hands over the same
   factory. Without it, WorkManager cannot build a Hilt-built worker such as `SafFolderScanWorker`.
2. The merged manifest still removes `WorkManagerInitializer`. Robolectric reads the merged manifest, because
   `android-application-convention` turns `isIncludeAndroidResources` on. Without that removal, App Startup would
   initialize WorkManager first, and the call in `onCreate` would throw.
3. Clarity is initialized with the configured id when there is one, and not called when the id is empty.
4. When a Clarity session starts, its URL becomes the Crashlytics key `clarity_session_url`; an empty URL sets nothing.
5. StrictMode's thread and VM policies are set only when the app is debuggable, and Timber gets `DebugTree` when it is
   debuggable and `CrashReportingTree` when it is not. `modoDebugHabilitado()` reads `ApplicationInfo.FLAG_DEBUGGABLE`,
   so set that flag through Robolectric's package manager in each case: `./gradlew test` runs this suite in both the
   debug and the release unit-test variant, so neither branch may depend on the variant. Call `Timber.uprootAll()` in
   `@After`.
6. `FirebaseApp` is initialized.

**Do not assert** the text of the Clarity log lines (L72-75, L85): #37 changes L85.

**Harness - decide in this order:**

- **(a) No production change.** `ComiquetaRootBackTest` runs under `@Config(application = Application::class)` to keep
  `MyApplication` out; this test needs the real class. Two candidates, each with a known obstacle:
  - `@Config(application = MyApplication::class)`: Hilt injects the real graph, and `Config` reads `R.string.CLARITY_ID`
    from the real `config.xml`. But `onCreate` runs before any `@Before`, so no static mock is in place yet, and the
    real Clarity SDK would start.
  - Build `MyApplication` inside the test, under `Mockito.mockStatic` for `Clarity`, `FirebaseApp` and `WorkManager`.
    First check that Clarity's entry points are Java statics and not a Kotlin `object`'s instance methods, which
    `mockStatic` cannot stub.
  - Either way, WorkManager's singleton survives from one test to the next in a Robolectric sandbox: stub its statics or
    reset it between tests.
- **(b) Only if no harness works without a change:** the smallest seam that keeps start-up identical (the same calls, in
  the same order, under the same conditions). Run the `interfaces` skill's check before adding any interface. **Show
  the seam to the owner before writing it.**

**Test dependencies:** `:app` declares only junit, truth, robolectric and compose ui-test (`app/build.gradle.kts`
L88-92). Adding `libs.org.mockito.kotlin`, and `libs.org.jetbrains.kotlinx.coroutines.test` if needed, edits a Gradle
file: open `.agents/rules/gradle.md` first.

**Never print** `app/src/main/res/values/config.xml`, or a failure message that echoes its values: it holds the Clarity
and ad ids.

---

## T6 - Ad start-up after #36

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - its scope is unknown until #36's fix decides where
  consent lives. Route it again when #36's plan names that code (§24.5); a Sonnet routing is possible then, once these
  cases are rewritten against it.
- **Fallback:** `Grok 4.7` - same tier, another provider.
- **Backlog:** KI-TBD #27; **blocked by** KI-TBD #36. Start only after #36 is fixed and its regression test is in.
- **#36's plan:** AD-CONSENT. It moves all three functions below
  into `AdConsent` in `:feature-ads`, and its `AdConsentTest` covers each case listed here (its section "What this leaves
  for TEST-GAPS T6"). What stays for T6 is `MainActivity`'s own wiring: `gather` on every creation, and the consent
  state and privacy-options locals provided around `ComiquetaRoot`. AD-CONSENT's T5 rewrites this task and routes it
  again; its advice: Opus/Grok 4.7 while no Hilt test harness exists, Sonnet/Gemini 3.2 Pro High once one does.

**Today, in** `app/src/main/java/dev/diegoflassa/comiqueta/MainActivity.kt` (all private, all calling SDK statics):

- `configureAdRequestFlags` (L55): the maximum ad content rating is PG, and `AgeRestrictedTreatment.UNSPECIFIED`.
- `requestConsentInfo` (L67): the EEA debug geography only in a debuggable build, the consent form, and the error path.
- `initializeMobileAdsSdkIfNeeded` (L127): `MobileAds.initialize` at most once, off the main thread.

**When it is unblocked:** read #36's fix and its tests, and list what of the above still exists and is untested. Pin
that, with the `mockStatic` pattern of `AdLoadLogTest` and `AdLoadGuardTest`, or through the seam #36 adds. Do not pin
again what #36's tests pin. No case may assert that an ad is requested without consent.

**Done 2026-12-25** (Claude Opus 5.6), with no production change.

- **It was not blocked.** #36's code and `AdConsentTest` were in since 2026-12-17; only its device check waits on AdMob.
- **The harness:** `hilt-android-testing`, `HiltTestApplication` and `@BindValue` for `AdConsent`, in `:app`'s unit tests.
- **`MainActivityAdConsentTest`, 3 cases:** every creation asks for consent over itself; the privacy card in Settings
  follows the consent state while the app runs; a tap on it opens the form over the Activity.
- **Seen to fail:** asking only on the first creation, the state not provided, and the opener not wired each failed
  their own cases. The file was restored.

---

## T7 - Build validation (the last step)

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the commands and the device guard are written;
  the work is reading the results and fixing what they find in the new test code.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #27.

Run it once T1-T5 are done, and again after T6. Running the commands needs the owner's go-ahead in that turn (CORE_RULES
§1). Run them in order, one command per call with the Gradle daemon on. Fix every finding in project code before the
next command, with no `@Suppress` and no baseline entry. Report each result with its timing.

1. `./gradlew lint`
2. `./gradlew test`
3. `./gradlew detekt --continue` - two recent commits went in failing it.
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest`
   - Run it on the Moto G100 over Wi-Fi only, with `ANDROID_SERIAL=192.168.0.221:5555` set for this command. The
     environment's default serial points at a device that must never be used.
   - Keep the `-x`: `:app`'s own connected task uninstalls the real app and its library.
   - Ask the owner whether it is the correct device before installing (GRADLE_RULES §27).
   - This plan changes no instrumented test, so the run only proves that nothing else broke.
5. `./gradlew assembleDebug`

**Done when** every command ends `BUILD SUCCESSFUL` with no suppression and TEST_COVERAGE's rows match the new suites.
After the run that follows T6, #27 leaves the backlog for its history in the same turn (PLANNING_RULES §7.3),
and this plan moves to `archived/`.

---

## Testing checklist

- [x] The suites of T1-T5 pass under `./gradlew test` (only the debug unit-test variant exists).
- [x] No production file changed by T1-T5 (#37, fixed outside this plan, changed `MyApplication`).
- [x] No case pins #36, #37, #38 or #39.
- [x] Each touched test file is at most 400 lines.
- [x] TEST_COVERAGE's `:app`, `:core` and `:feature-categories` rows are updated.
- [x] One CHANGELOG line per task.
- [x] T7 is green, after T1-T5 and again after T6.

## Blockers

- None. T6 needed the code of KI-TBD #36, which the owner chose on 2026-12-17 to fix first, in its own row.

## Dependencies

- T1-T5 are independent: any order, any session.
- T6 after #36.
- T7 after T1-T5, and again after T6.

## Revision history

- 2026-12-17 - written by `Claude Opus 5.5 · Think ON · Effort Extra High`. The owner chose that the consent defect gets
  its own row (#36) and is fixed first, so that only T6 waits on it. #37, #38 and #39 were added for the other defects
  found while planning.
- 2026-12-17 - T5 done (Claude Opus 5.5), with no production change; #37 is unblocked.
- 2026-12-17 - T1 done (Claude Sonnet 5.5): the five cases, no production change; the suite passes 12/12.
- 2026-12-17 - T2 done (Claude Sonnet 5.5): the eight cases, no production change; the suite passes 14/14 at 312 lines, so
  nothing moved to a new file.
- 2026-12-17 - T3 done (Claude Sonnet 5.5): the six cases, no production change; the suite passes 12/12. A temporary
  break of the code under T1-T3 (seven at once) failed eight of the new cases and no other; the files were restored.
- 2026-12-17 - T4 done (Claude Sonnet 5.5): the seven cases as eight tests, no production change; the module passes 19/19.
  Temporary breaks of the ViewModel failed each of the eight; the file was restored.
- 2026-12-17 - #37 fixed outside this plan; `MyApplicationTest` gained three cases (12 in all).
- 2026-12-17 - outside this plan, the comic and category lists now follow the user's language (Claude Sonnet 5.5); three
  cases added to T2's and T3's suites.
- 2026-12-17 - T7 for T1-T5 (Claude Sonnet 5.5): `lint` with no issue; `test` 373/373; `detekt --continue` passed after one
  finding in T2's test was fixed; the feature and core connected tests 60/60 on the Moto G100; `assembleDebug` built. It
  ran before the connected tests, while the phone was locked.
- 2026-12-17 - #36 planned (AD-CONSENT, Claude Opus 5.5): T6 links to that plan, which says which of T6's cases its
  `AdConsentTest` covers. What is left for T6 is `MainActivity`'s own wiring; AD-CONSENT's T5 rewrites T6 and routes it again.
- 2026-12-25 - T6 done, and T7 after it (Claude Opus 5.6). `lint`, `ktlintCheck` and `detekt` clean, `test` 533/533, the library modules' connected tests 57/57 on the Moto G100, `assembleDebug` built. #27 closed; this plan moved to `archived/`.
