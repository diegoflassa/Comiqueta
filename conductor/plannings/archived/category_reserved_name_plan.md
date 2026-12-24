# Reserved category name - plan (CATEGORY-ALL)

**Plan:** CATEGORY-ALL - the built-in "All" category is protected by its id, and a user who types its name is told so,
in their language, instead of being told the category was added or shown an English exception. **Mode:** BUGFIX: the root
cause is confirmed below. **Status:** Complete 2026-12-23 - written 2026-12-18, approved by the owner 2026-12-23; T1-T3 done, closed 2026-12-23. **Written by:**
`Claude Opus 5.5 · Think ON · Effort Extra High`. **Backlog:** KI-TBD #38 (each task cites it, and its row cites this
plan). **Schema:** none: no entity, query or version changes. **Code as of:** branch `feature/features-update`, HEAD
`18d9be3`.

**Pool (PLANNING_RULES §24.6, pool of 2026-10-30):** Claude Fable 5.1, Claude Opus 5.5, Claude Sonnet 5.5, Claude Opus
4.8, Claude Haiku 5.5, Claude Sonnet 4.6 (primary); GPT-6 Astra, Grok 4.7, GPT-6.1 Sol, Gemini 3.2 Pro High, Grok 4.5,
GPT-6 Luna, Gemini 3.8 Flash High, Grok 4.3 (fallbacks). Each task below was routed on its own (§24.1); all three agree,
because the contract is written into the task bodies (§24.5).

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | The built-in row is guarded by its id, and a refusal is an error, never a sentinel | `:core` | `CategoryTest` (new), `CategoryRepositoryTest` (extend) | - | Done 2026-12-23 |
| T2 | The screen refuses the reserved name with its own message, in four languages | `:feature-categories` | `CategoriesViewModelReservedNameTest` (new) | T1 | Done 2026-12-23 |
| T3 | Build validation, then close #38 | all | - | T1, T2 | Done 2026-12-23 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T2 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T3 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |

## Root cause - confirmed 2026-12-18 at `b4c014c`

Read in the code. Not reproduced on a device: T1 and T2 reproduce each case in a test before the fix.

1. **A refusal that nobody hears.** `CategoryRepository.insertCategory` (L21-26) refuses the reserved name by
   `return -1L`. `AddCategoryUseCase` hands the -1 back unchanged (its KDoc: "-1 if the insert failed"), and
   `CategoriesViewModel.saveCategory` (L180-181) calls `addCategoryUseCase(currentName)`, drops the result, and toasts
   `category_added`: "Category 'All' added." while nothing was added, in any case of the letters.
2. **A refusal the user cannot read.** `updateCategory` (L31-40) throws `IllegalArgumentException("Cannot update
   category to or from 'All' name via this method")` when the **new name** is "All". The view model's catch shows it as
   `error_saving_category` with `ex.message`: an English sentence of the code's, in every locale. `saveCategory` also
   closes the dialog before the write and clears the typed text in `finally`, so the user starts again.
3. **The guards ask the name, not the row.** The built-in row is the one with `Category.ALL_ID`
   (`DatabaseCallback` seeds it with that id and `Category.ALL_NAME`), and its KDoc says it cannot be added, renamed or
   deleted. The code checks the name that was passed in:
   - `deleteCategory(Category(ALL_ID, "Other", ...))` passes the check and deletes the built-in row;
   - `updateCategory(Category(ALL_ID, "Todas", ...))` passes and renames it (`@Update` is keyed on the id);
   - `deleteCategoryById(ALL_ID)` reads the row and compares **its stored name**, so it deletes the row the moment the
     name is anything but "All";
   - `insertCategory(Category(ALL_ID, "Manga", ...))` has no id guard at all, and the DAO's insert is
     `OnConflictStrategy.REPLACE`, so it overwrites the built-in row;
   - `getEditableCategories` leaves the row out by name, so a renamed built-in row would be listed for editing.

   No screen builds any of these today (the management list never shows the row, and a new category has id 0): it is a
   hole in the layer under the screen, found by reading, and closing it is the same change.
4. **Why no test saw it.** TEST-GAPS T3 and T4 pinned what the code did and left these cases open on purpose
   (`CategoryRepositoryTest` pins `insert("All")` returning -1; `CategoriesViewModelGuardTest` was told not to pin
   "-1 still toasts `category_added`").

## Design - decided here, executed by T1-T2

### The rules

- **Two different facts, two checks.** *Which row is the built-in one* is its id (`Category.ALL_ID`). *Which name is
  reserved* is the text "All", in any case, with or without blanks around it. A user category may never carry the
  reserved name, and nothing may touch the built-in row.
- **The domain owns both,** in `Category`, so the repository and the screen read one definition:

  ```kotlin
  data class Category(val id: Long, val name: String, val createdAt: Long) {
      /** True for the built-in "All" row, whatever name it is passed under. */
      val isBuiltIn: Boolean get() = id == ALL_ID

      companion object {
          const val ALL_ID = 1L
          const val ALL_NAME = "All"

          /** True when [name] is the built-in category's, in any case and with blanks around it ignored. */
          fun isReservedName(name: String): Boolean = name.trim().equals(ALL_NAME, ignoreCase = true)
      }
  }
  ```

  Keep the existing KDoc of `ALL_ID` and `ALL_NAME`.

### What is reported, and where

| Operation | Refused when | Reported as |
|---|---|---|
| add | the name is reserved, or the category carries `ALL_ID` | `IllegalArgumentException` from `insertCategory`; the `-1L` is gone |
| rename | the row is the built-in one (by id), or the new name is reserved | `IllegalArgumentException` from `updateCategory` |
| delete | the row is the built-in one (by id) | `IllegalArgumentException` from `deleteCategory` and `deleteCategoryById` |
| the screen's Save, with the reserved name typed (add or rename) | `Category.isReservedName(name)` | a toast with the new string `category_name_reserved`, **before** anything is written; no use case is called; **the dialog stays open with what was typed**, as it already does for an empty name |

- **Why the screen checks first, and the repository still throws.** The screen's check is the feedback: the user sees
  what is wrong and keeps the dialog, as with `category_name_empty`. The repository's refusal is the invariant, which no
  caller can bypass or misread. The exceptions' text is English and for developers: the one case a user can reach is
  caught before it, so no user sees it.
- **Delete by id no longer reads the row.** `deleteCategoryById` refuses `categoryId == Category.ALL_ID` directly: the
  name stored today says nothing about which row it is.
- **The list that management shows** leaves the row out by id: `filterNot { it.isBuiltIn }` on the mapped categories.
- **Unchanged on purpose:** `CategoryDao` (its `ORDER BY name = 'All'` and the statistics' `name != 'All'` name the
  reserved text; after this change only the built-in row can carry it, so they stay right, and #40's plan edits the
  same `ORDER BY`); `CategoriesSection.kt` in Home (it shows the localised label for the row by name, display only);
  `HomeViewModel` (already compares `ALL_ID`).

### Out of scope

Two user categories with the same name (no unique constraint exists; adding one says "added" and lists both); the
localised label of the built-in row ("Todas" in Portuguese): the reserved text is the stored name "All", which is what
the message names; a screen to rename the built-in row.

## Scope

**In:** the files each task names. **Out:** the list above.

**Rules for every task:**

- **No schema change,** so `.agents/rules/db-migration.md` does not fire for an entity or a schema file; it does for
  `CategoryDao.kt` if one is touched, and none is.
- **User-visible text (T2) goes through the `strings` skill:** a per-package file, every locale declares the key.
- **Records in the same turn as each task:** the `conductor/knowledge/TEST_COVERAGE.md` rows, one `CHANGELOG.md` line in
  Portuguese per task (the `changelog` skill, suffix `(CATEGORY-ALL)`), and this plan's task status and revision
  history. No knowledge item covers categories (checked in `conductor/knowledge/INDEX.md`): if one turns out to, update it
  (the `ki-sync` skill). If the owner puts the fix on trial, change only code and tests until they approve it.
- **Logging (the `logging` skill):** the screen's refusal is a path a capture should show. T2 adds one `I` line in the
  view model's existing format, `[Comiqueta][Categories] Save refused: reserved name`, with no name in it.
- **Files stay at 200-400 lines** (AI_BEHAVIOR §9). `CategoriesViewModelGuardTest` is 345 lines, so T2's cases go in a
  new file. Test names are sentences in backticks, assertions use Truth, and each file's KDoc says what it pins.
- **A failing test is never edited into passing** (CORE_RULES §12.1). The one existing case this plan replaces
  (`insert("All")` returning -1) pins the contract the owner's fix changes, and T1 says so where it replaces it.
- **After each task,** run its modules' suites, one Gradle command per call with the daemon on, and
  `./gradlew detekt --continue` before handing over a commit message. No `@Suppress`, no baseline entry.
- **No git** `add`, `commit`, `push`, `mv` or `rm` unless the owner asks in that turn. Never print the app's local
  configuration file or the signing properties file. Never install over, clear or uninstall the app on the Moto G100.

---

## T1 - The built-in row is guarded by its id, and a refusal is an error

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - every guard, signature and case is written below;
  what is left is exact editing, and the new cases catch a slip (§24.5).
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Fallback notes:** read `CategoryRepositoryTest` first (246 lines): its `seed()`, `insert`, `rows()`, `assertRefused` and
  `add` helpers are reused as they are.
- **Backlog:** KI-TBD #38.

**Files:**

- `core/src/main/java/dev/diegoflassa/comiqueta/core/domain/model/Category.kt`
- `core/src/main/java/dev/diegoflassa/comiqueta/core/domain/repository/ICategoryRepository.kt` (KDoc only)
- `core/src/main/java/dev/diegoflassa/comiqueta/core/data/repository/CategoryRepository.kt`
- `core/src/main/java/dev/diegoflassa/comiqueta/core/domain/usecase/category/AddCategoryUseCase.kt`,
  `UpdateCategoryUseCase.kt`, `DeleteCategoryUseCase.kt` (KDoc only)
- `core/src/test/java/dev/diegoflassa/comiqueta/core/domain/model/CategoryTest.kt` (new)
- `core/src/test/java/dev/diegoflassa/comiqueta/core/data/repository/CategoryRepositoryTest.kt` (extend; at most 400 lines)

**Steps, in this order:**

1. **Write the cases first and watch them fail.** Run them against the unchanged code and keep the failure output.
   - **`CategoryTest`** (plain JVM, no Robolectric):
     1. `the reserved name is recognised in any case, with blanks around it` - `"All"`, `"all"`, `"ALL"`, `"aLL"`,
        `" All "` are reserved.
     2. `a name that only looks like it is not reserved` - `"Allied"`, `"All-Star"`, `"Al l"`, `"Small"`, `"All comics"`,
        `""` are not.
     3. `the built-in row is told by its id and not by its name` - `Category(ALL_ID, "Anything", 0).isBuiltIn` is true;
        `Category(ALL_ID + 1, "All", 0).isBuiltIn` is false.
     4. `the built-in id and name are the ones a database is seeded with` - `ALL_ID == 1L`, `ALL_NAME == "All"`: changing
        either breaks every database that was created before.
   - **`CategoryRepositoryTest`**, new cases, each on a database seeded with `seed()`:
     1. `a category cannot take the built-in row's id` - `insertCategory(Category(ALL_ID, "Manga", 0))` is refused
        (`assertRefused`), and the stored row is still `ALL_ID` named `All`. (Fails before: `REPLACE` overwrites it.)
     2. `the built-in row cannot be renamed, whatever name it is given` -
        `updateCategory(Category(ALL_ID, "Todas", 0))` is refused and the row is still `All`.
     3. `the built-in row cannot be deleted under another name` - `deleteCategory(Category(ALL_ID, "Other", 0))` is
        refused and the row is still there.
     4. `the built-in row cannot be deleted by its id after its name was changed` - rename the row straight through the
        DAO (`database.categoryDao().update(CategoryEntity(ALL_ID, "Renamed"))`), then `deleteCategoryById(ALL_ID)` is
        refused and the row is still there. (Fails before: the name lookup no longer matches, so it deletes.)
     5. `the editable list leaves the built-in row out by its id` - rename the row through the DAO to `"Renamed"`:
        `getEditableCategories()` is empty. (Fails before: the name filter lists it.)
   - **Replace** the existing case `the built-in name cannot be added again, in any case` (it asserts the -1 the contract
     no longer has) with `the built-in name cannot be added again, in any case, and the refusal is reported`: for `"All"`,
     `"all"`, `"ALL"` and `" All "`, `assertRefused { insert(it) }`, and the table still holds one row. Say in the
     case's KDoc that it replaces the -1 case when the owner's fix of KI-TBD #38 turned the refusal into an error.
2. **Domain.** Add `isBuiltIn` and `isReservedName` to `Category` exactly as in the Design.
3. **Repository.** `CategoryRepository` becomes (the comments that guess at "a fixed ID" go; each message says what was
   refused and is for developers):

   ```kotlin
   override suspend fun insertCategory(category: Category): Long {
       require(!Category.isReservedName(category.name)) { "The name '${Category.ALL_NAME}' is reserved for the built-in category" }
       require(!category.isBuiltIn) { "Id ${Category.ALL_ID} belongs to the built-in category" }
       return categoryDao.insert(category.asEntity())
   }

   override suspend fun updateCategory(category: Category) {
       require(!category.isBuiltIn) { "The built-in category cannot be changed" }
       require(!Category.isReservedName(category.name)) { "The name '${Category.ALL_NAME}' is reserved for the built-in category" }
       categoryDao.update(category.asEntity())
   }

   override suspend fun deleteCategory(category: Category) {
       require(!category.isBuiltIn) { "The built-in category cannot be deleted" }
       categoryDao.delete(category.asEntity())
   }

   override suspend fun deleteCategoryById(categoryId: Long) {
       require(categoryId != Category.ALL_ID) { "The built-in category cannot be deleted" }
       categoryDao.deleteById(categoryId)
   }

   override fun getEditableCategories(): Flow<List<Category>> =
       categoryDao.getAll().map { entities -> entities.map(CategoryEntity::asExternalModel).filterNot { it.isBuiltIn } }
   ```

   `require` throws `IllegalArgumentException`, which is what the existing cases (`assertRefused`) expect. Remove the
   imports that are no longer used (`firstOrNull`).
4. **KDoc, the contract.** `ICategoryRepository` documents each method: `insertCategory` returns the new row's id and
   throws `IllegalArgumentException` for the reserved name or the built-in id; `updateCategory` and the two deletes throw
   `IllegalArgumentException` for the built-in row; `updateCategory` also for the reserved new name. In
   `AddCategoryUseCase`, replace "@return The new category's row ID, or -1 if the insert failed" with the id it returns and
   a `@throws IllegalArgumentException` line for a blank or reserved name. `UpdateCategoryUseCase` and
   `DeleteCategoryUseCase` gain the matching `@throws` lines. No code changes in the use cases.
5. **Run, in this order, one command per call:**
   - `./gradlew :core:testDebugUnitTest` - the new cases, and every existing suite as it was.
   - Break it on purpose three times, restoring each file and confirming it by `sha1sum`: put the name filter back in
     `getEditableCategories` (case 5 fails alone); put the name lookup back in `deleteCategoryById` (case 4 fails alone);
     put `return -1L` back in `insertCategory` in place of the first `require` (the replaced case fails alone). Report
     which case each break failed.
   - `./gradlew :feature-categories:testDebugUnitTest` and `./gradlew :feature-home:testDebugUnitTest` - they mock the
     repository and the use cases, and must pass as they were.
   - `./gradlew detekt --continue`.
6. **Records,** in the same turn: the TEST_COVERAGE `:core` row (`CategoryTest`, the extended `CategoryRepositoryTest`, the
   JVM file count); one CHANGELOG line in Portuguese
   (`- Corrigido: a categoria "All" é protegida pelo id: nenhuma operação a altera, apaga ou sobrescreve, e uma recusa deixa de ser um -1 silencioso (CATEGORY-ALL)`);
   this plan's T1 status and a "Done" block with the cases, the three breaks and the suites.

**Done when:** the new and replaced cases pass and each failed before the change; every existing `:core` suite passes; the
three breaks failed the one case each names; detekt is clean; the records are written. No device was touched.

**Done (2026-12-23, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Domain:** `Category.isBuiltIn` (by id) and `Category.isReservedName` (trimmed, any case), as in the Design.
- **Repository:** every refusal is an `IllegalArgumentException` and the -1 is gone. `deleteCategoryById` refuses `ALL_ID`
  without reading the row, and `getEditableCategories` filters by id. The reserved-name message is one private constant.
- **KDoc:** `ICategoryRepository` and the three use cases state the contract. No use-case code changed.
- **Cases:** `CategoryTest` (4, new); `CategoryRepositoryTest` 13 to 18 (5 new, 1 replaced by `the built-in name cannot be
  added again, in any case, and the refusal is reported`). Against the unchanged code the six repository cases failed and
  the other 12 passed; `CategoryTest` did not compile (`isReservedName` and `isBuiltIn` unresolved).
- **Suites:** `:core:testDebugUnitTest` 36 suites, 196 tests, 0 failures; `:feature-categories:testDebugUnitTest` and
  `:feature-home:testDebugUnitTest` pass as they were; `detekt --continue` clean, no suppression, no baseline change.
- **Breaks,** each restored and confirmed by `sha1sum` (`b55d7ceea94d6a509d30881702dccac93735b4e5`): the name filter back in
  `getEditableCategories` failed `the editable list leaves the built-in row out by its id` alone; the name lookup back in
  `deleteCategoryById` failed `the built-in row cannot be deleted by its id after its name was changed` alone; `return -1L`
  back in `insertCategory` failed the replaced case alone. The first attempt at the second break did not compile (a fully
  qualified extension call) and was redone with the import; it produced no result.
- **Records:** TEST_COVERAGE `:core` row (36 JVM files) and CHANGELOG. No schema, DAO or entity file changed; no device was
  touched.

---

## T2 - The screen refuses the reserved name with its own message

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the texts in all four languages, the place of the
  check, the logged line and the cases are written below; nothing is left to decide (§24.5).
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Fallback notes:** read `CategoriesViewModelGuardTest` first, in particular `save with no name says so, writes nothing
  and keeps the dialog open`: the new cases are that case for another refusal, and the harness (`word`, `toast`,
  `withCrashlytics`, `collectEffects`, `newViewModel`, `MARVEL`, `DC`) is copied into the new file.
- **Backlog:** KI-TBD #38. **Depends on:** T1.

**Files:**

- `feature-categories/src/main/res/values/strings.xml`, `values-de/strings.xml`, `values-es/strings.xml`,
  `values-pt-rBR/strings.xml` (one key each; the four files are CRLF: fingerprint them before and after, and insert the
  line with CRLF)
- `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesViewModel.kt`
- `feature-categories/src/test/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesViewModelReservedNameTest.kt` (new)

**Steps, in this order:**

1. **Write the cases and watch them fail** against the unchanged view model (they need the new string id, so add the four
   `strings.xml` lines of step 2 first; the cases then fail on the behaviour, not on a missing resource). Cases, each with
   `word(R.string.category_name_reserved, "reserved")` so the toast is told apart from the others:
   1. `adding the built-in name is refused with its own message and nothing is added` - **the bug.** `CategoryAdd`, the
      name `All`, `SaveCategory`: one toast, `reserved`; `addCategoryUseCase` is never called; no `category_added` toast.
   2. `the refusal does not depend on the letters or the blanks` - the same for `all`, `ALL` and `  All  `.
   3. `the refusal keeps the dialog open with what was typed` - `showDialog` true, `newCategoryName` is still what was
      typed, `isSaving` false afterwards, and a second Save with a good name (`Marvel`) goes through
      (`addCategoryUseCase("Marvel")` once, toast `category_added`).
   4. `renaming a category to the built-in name is refused with its own message` - `CategoryEdit(MARVEL)`, the name
      `all`, Save: toast `reserved`, `updateCategoryUseCase` never called, the dialog open, `categoryToEdit` still `MARVEL`.
   5. `a name that only looks like the built-in one is saved` - `Allied` and `All-Star` reach `addCategoryUseCase` and
      toast `category_added`.
   6. `a refusal from the use case is reported as an error and never as added` - `addCategoryUseCase` throws
      `IllegalArgumentException("x")` for `Marvel`: toast `error_saving_category` with the message, the exception reaches
      `recordException` (inside `withCrashlytics`), and no `category_added` toast. This pins that nothing says "added"
      when the use case did not add.
2. **Strings** (the `strings` skill; key beside `category_name_empty`, in the neighbours' style, `\'` for the quote):

   | File | Line |
   |---|---|
   | `values` (EN) | `<string name="category_name_reserved">The name \'All\' is reserved for the built-in category. Choose another name.</string>` |
   | `values-pt-rBR` | `<string name="category_name_reserved">O nome \'All\' é reservado para a categoria padrão. Escolha outro nome.</string>` |
   | `values-es` | `<string name="category_name_reserved">El nombre \'All\' está reservado para la categoría integrada. Elija otro nombre.</string>` |
   | `values-de` | `<string name="category_name_reserved">Der Name \'All\' ist für die integrierte Kategorie reserviert. Bitte wählen Sie einen anderen Namen.</string>` |

   The tone follows each file's existing messages (the Spanish and German ones address the reader formally).
3. **The view model.** In `saveCategory`, after the empty-name check and **before** `_uiState.update { it.copy(showDialog =
   false, isLoading = true) }`:

   ```kotlin
   if (Category.isReservedName(currentName)) {
       TimberLogger.logI(TAG, "[Comiqueta][Categories] Save refused: reserved name")
       _effect.send(CategoriesEffect.ShowToast(context.getString(R.string.category_name_reserved)))
       return
   }
   ```

   Nothing else in the view model changes: the generic catch still reports any other refusal as
   `error_saving_category` and `error_deleting_category`, which is right for the paths no screen reaches.
4. **Run, in this order, one command per call:** `./gradlew :feature-categories:testDebugUnitTest` (the new cases, and
   `CategoriesViewModelGuardTest`, `CategoriesViewModelCancellationTest` and `CategoriesScreenGuardTest` as they were);
   then break it on purpose once, restoring the file and confirming it by `sha1sum`: remove the check from
   `saveCategory`: cases 1-4 fail and 5 and 6 pass; then `./gradlew detekt --continue`. Lint's `MissingTranslation` is
   checked in T3.
5. **Records,** in the same turn: the TEST_COVERAGE `:feature-categories` row (the new suite, the JVM file count); one
   CHANGELOG line in Portuguese
   (`- Corrigido: digitar o nome "All" ao salvar uma categoria mostra uma mensagem própria, em quatro idiomas, em vez de dizer que ela foi adicionada (CATEGORY-ALL)`);
   this plan's T2 status and a "Done" block.

**Done when:** the six cases pass and each failed before the change; the break failed cases 1-4 only; every
`:feature-categories` suite passes; the key is in the four locales; detekt is clean; the records are written. No device
was touched.

**Done (2026-12-23, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Strings:** `category_name_reserved` in `values`, `values-pt-rBR`, `values-es` and `values-de`, beside `category_name_empty`,
  with the wording of the table above. Lint's `MissingTranslation` is checked in T3.
- **View model:** the reserved-name check sits in `saveCategory` after the empty-name check and before the dialog closes, as
  written above: one `I` line under the existing `[Comiqueta][Categories]` filter, the toast, and `return`. Nothing else in
  the file changed (236 lines).
- **Cases:** `CategoriesViewModelReservedNameTest` (6, new, 217 lines), with the harness of `CategoriesViewModelGuardTest`
  copied so that file stays at 345 lines. Against the unchanged view model cases 1-4 failed and 5 and 6 passed, as the plan
  says. The suspend `verify` calls sit after the non-suspend `withCrashlytics` lambda; the first compile failed on that and
  was fixed in the test, not in the case.
- **Suites:** `:feature-categories:testDebugUnitTest` 4 suites, 25 tests, 0 failures (re-run with `--rerun-tasks` on the
  restored file); `detekt --continue` clean, no suppression, no baseline change.
- **Break,** restored and confirmed by `sha1sum` (`82321a9ce84abeb49ab5be6037a826378d18f62d`): the check removed from
  `saveCategory` failed cases 1-4 and left 5 and 6 green. An earlier XML read showed "4 failed" after the restore: it was the
  break run's stale result, and the `--rerun-tasks` run on the restored file was green.
- **Records:** TEST_COVERAGE `:feature-categories` row (4 JVM files) and CHANGELOG. No schema, DAO or entity file changed; no
  device was touched.

---

## T3 - Build validation, then close #38

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the commands and the closing steps are written;
  the work is reading results and fixing what they find in the new code.
- **Fallback:** `Gemini 3.2 Pro High` - same tier, another provider.
- **Backlog:** KI-TBD #38. **Depends on:** T1 and T2.

Running the commands needs the owner's go-ahead in that turn (CORE_RULES §1).
- Run them in order, one command per call, with the Gradle daemon on.
- Fix every finding in project code before the next command, with no `@Suppress` and no baseline entry.
- Report each result with its timing.

1. `./gradlew lint` - before printing its report, blank out the string values: the report echoes the values of the local
   configuration file. `MissingTranslation` must stay clean: it is the check that `category_name_reserved` is in all four
   locales.
2. `./gradlew test`
3. `./gradlew detekt --continue`
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest`
   - Run it on the Moto G100 only, with `ANDROID_SERIAL=192.168.0.221:5555` set for this command.
   - Keep the `-x`: `:app`'s own connected task uninstalls the real app and its library.
   - Ask the owner whether it is the correct device before installing (GRADLE_RULES §27).
   - **The phone has to be upright or locked to portrait.** Lying flat, its screen flips to landscape in the middle of a
     test and `HomeScreenInstrumentedTest.theComicsOfAPageAreShown` and `ViewerZoomPanGestureTest` fail. Locking it
     changes the owner's settings: ask first, and put them back afterwards.
   - These suites install their own test APKs and build their own databases, so none opens the app's.
5. `./gradlew assembleDebug`

**Optional, by the owner,** once they install the build themselves (no schema changed, so the app opens on its existing
data): on the Categories screen, add a category named `all`: the message appears in the phone's language, the dialog
stays with the text, and no category is added.

**Then close it out, in the same turn:**

- **KI-TBD #38:** remove the row from the KI-TBD backlog and add it at the top of its closed-item history, in the format of
  the entries there (PLANNING_RULES §7.4): the closing date and what shipped; the evidence (the cases, the breaks, T3's
  results); the row as it stood at closing. Update "Last verified" and "Ready to Execute Now". In
  the TEST-GAPS table, #38's line no longer says T3 and T4 leave it open.
- **This plan:**
  - Mark it Complete.
  - Replace every link to, or path of, an untracked file with its id - the link to the backlog file becomes `KI-TBD #38` -
    and check each remaining path with `git check-ignore -v` (DOC_GOVERNANCE §26).
  - Move it to `plannings/archived/` as a filesystem move, never `git mv`, and move its INDEX row to Archived Plans.

**Done (2026-12-23, `Claude Sonnet 5.5 · Think ON · Effort Extra High`):**

- **Commands,** in order, one per call: `lint` no issues in the 7 modules (4m 5s, no `MissingTranslation`); `test` 89 suites and
  462 tests, 0 failures (2m 7s); `detekt --continue` clean, baseline unchanged (9s); `connectedDebugAndroidTest -x
  :app:connectedDebugAndroidTest` on the Moto G100 (192.168.0.221:5555, `ANDROID_SERIAL` set for that command only) 57 tests
  in 5 modules, 0 failures (3m 6s), with the phone awake and its rotation locked to portrait, so no setting was changed;
  `assembleDebug` built (28s). The real app stayed installed on the phone.
- **Not run:** the optional check by the owner, adding a category named `all` on the phone.
- **Closed:** KI-TBD #38 is in KI-TBD-HISTORY; the TEST-GAPS table says #38 is fixed; this plan is in `archived/`.

---

## Testing checklist

- [x] `CategoryTest`: the reserved name in any case and with blanks; look-alikes are not reserved; the built-in row is told by
      id; the seeded id and name are pinned.
- [x] `CategoryRepositoryTest`: the reserved name and the built-in id cannot be added; the built-in row cannot be renamed,
      or deleted under another name, or deleted by id after a rename; the editable list leaves it out by id. Each failed
      before the change.
- [x] `CategoriesViewModelReservedNameTest`: the reserved name is refused with its own message, whatever the letters, on add
      and on rename; the dialog stays with the text; look-alikes are saved; nothing says "added" when the use case
      did not add. Each failed before the change.
- [x] Each deliberate break failed the cases its task names, and the files were restored (T1 and T2; T3 has none).
- [x] `category_name_reserved` is in `values`, `values-de`, `values-es` and `values-pt-rBR`, and lint is clean.
- [x] No schema, DAO or entity file changed; no `@Suppress`, no baseline entry.
- [x] Each touched file is at most 400 lines (the longest, `CategoryRepositoryTest`, is 295).
- [x] Records are updated per task: TEST_COVERAGE and CHANGELOG; KI-TBD #38 moved to history in T3.
- [x] Nothing was installed on, cleared on or uninstalled from the Moto G100 by any task: T3's connected run installed only the library modules' own test APKs, and the real app stayed installed.

## Blockers

- None.

## Dependencies

- T2 needs T1 (`Category.isReservedName`). T3 comes last.
- NATURAL-SORT (KI-TBD #40) edits `CategoryDao.getAll`'s `ORDER BY` and `CategoryEntity`; this plan touches neither.

## Revision history

- 2026-12-18 - written by `Claude Opus 5.5 · Think ON · Effort Extra High` (BUGFIX).
  - Root cause confirmed in the code: a refusal returned as -1 that the screen ignores; a refusal shown as an English
    exception; guards that ask the name and not the id, one of which (insert, by `REPLACE`) can overwrite the built-in row.
  - Decided: the domain owns `isBuiltIn` (by id) and `isReservedName`; the repository throws on every refusal, and the -1
    is gone; the screen checks the name first, toasts `category_name_reserved` and keeps the dialog open, as it does for
    an empty name; `CategoryDao` is left alone. No question to the owner: the code and its precedent answered them.
- 2026-12-23 - approved by the owner, without changes. T1 executed by `Claude Sonnet 5.5 · Think ON · Effort Extra High`:
  the six repository cases failed first, then passed; three breaks, each failing one case. T2 and T3 pending.
- 2026-12-23 - T2 executed by `Claude Sonnet 5.5 · Think ON · Effort Extra High`: the view-model check and
  `category_name_reserved` in four locales; the six new cases, of which 1-4 failed first; the break failed 1-4 only;
  `:feature-categories` 25 tests green; detekt clean. T3 pending.
- 2026-12-23 - T3 executed by `Claude Sonnet 5.5 · Think ON · Effort Extra High`: lint, `test`, detekt, the connected tests and
  `assembleDebug` all passed. #38 closed in KI-TBD-HISTORY and this plan archived.
