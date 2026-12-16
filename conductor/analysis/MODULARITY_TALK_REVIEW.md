# Modularity talk review - Comiqueta

**Date:** 2026-12-16, at `791390d`. **Question:** which tips of the modularity talk
([MODULARITY_TALK.md](../references/MODULARITY_TALK.md)) could still be applied to Comiqueta?
**Verdict:** most of it is already applied. [MODULARITY_AUDIT.md](MODULARITY_AUDIT.md) (2026-12-09, PLAN_45) was
built on the same principle, and its four candidates are done. Four proposals remain, **P1 to P4**. P3 also carries
an existing defect the review found: "Set as cover" writes its files on the main thread. Every proposal was shown to
the owner before anything was applied. All four were approved and all four are applied (Status, below).

**Status: approved and carried out 2026-12-16.** The owner left the decisions to the reviewer ("do whatever you think
should be done").
- **P1 to P4 are approved with the recommended answers:** P1 baselines today's findings; P3 takes all four rows,
  with `Config` as a documented exception.
- **P4 was applied the same day.**
- **P1 to P3 were applied the same day as backlog work:** P1 was KI-TBD #14, P2 #15, P3's cover write #16 and the
  rest of P3 #17. All four are closed. The proposals below describe the code as it was at `791390d`.
- **P3's design is decided below** ("P3 - decided design"), so its rows are execution, not design.

---

## Each tip against this repository

| # | Tip (talk) | Here | Evidence |
|---|---|---|---|
| 1 | Patterns rest on principles, and modularity is the main one | **Applied** | `MODULARITY_AUDIT.md` takes it as its "source of the principle" |
| 2 | A module exists at every scale | **Applied** | The audit weighed every scale: a function (C4, `PageTransform`), a class and package (C1, `core/data/archive/`; C3, package roots) and a Gradle module (kept at seven; `:core` not split) |
| 3 | Duplicated code is the signal to extract | **Applied** | C1 replaced three diverging archive readers with one ([KI-07](../knowledge/KI-07-COMIC-ARCHIVE-READER.md)) |
| 4 | Functions that form a unit are a class | **Applied** | C1 (`ComicDocumentReader`, one reader per archive family), C4 (`ZoomablePage` with the pure `PageTransform`) |
| 5 | There is a sweet spot; past it, more modules only add complexity | **Already decided** | `:core` stays one module and the archive reader one package (audit, "not done" 1 and 2). An interface only with a second implementation (`interfaces` skill, CORE_RULES §5.4); `2c0f507` removed 17 single-implementation interfaces |
| 6 | Discipline: split when a signal appears (a unit doing more than one thing, code glued together) | **Partly applied - P1** | File size is a rule (AGENTS.md rule 22): every hand-written `src/main` file is at or under 582 lines today. The per-function signal has no check outside `:app` (P1) |
| 7a | Testability: small units, swappable for a test double | **Applied** | A testability seam is a named interface ([ARCHITECTURE.md](../rules/ARCHITECTURE.md), Dependency Injection) |
| 7b | Collaboration: modules that do not know each other, dependencies arranged correctly | **Partly applied - P2** | The rule is written (ARCHITECTURE.md, line 27), and `detektFeatureBoundary` guards imports. Nothing guards the Gradle module graph itself (P2) |
| 7c | Implementation detail hidden behind the call | **Partly applied - P3** | The two detekt guards hold the domain and the database, worker, WorkManager and DataStore boundaries. Four `core.data` packages still reach feature code outside ARCHITECTURE.md line 18's allow-list (P3) |
| - | Cohesion and coupling (named, not developed) | - | Nothing separate: P3 is the cohesion finding |

---

## P1 - Run detekt's complexity rules over `:core` and the features

**Tip 6.** The talk's signals for a split - a function doing more than one thing, code that is unwieldy - have a
mechanical proxy in detekt's `complexity` rule set: `LongMethod`, `LargeClass`, `CyclomaticComplexMethod`,
`NestedBlockDepth`, `TooManyFunctions` and `LongParameterList`.

- **Today:** detekt runs its full rule set (`buildUponDefaultConfig = true`, `allRules = true`,
  `config/detekt/detekt.yml`) in `:app` only. Its last report analysed **6 files, 494 lines** (2026-12-10).
  `:core` and the five features, 17,079 lines of `src/main` Kotlin at `791390d`, get only the two `ForbiddenImport` boundary guards. So a
  600-line composable or a 30-branch function in a feature fails nothing.
- **Change:** apply the same detekt configuration to `:core` and every `feature-*`, either in the
  `android-library-convention` plugin or from the root build. Then either fix the findings or record them in a
  per-module `baseline.xml`, so that only new code is held to the rules.
- **Files:** `build-logic/` (the convention plugin) or `build.gradle.kts`; `config/detekt/detekt.yml`; one
  `config/detekt/baseline-<module>.xml` per module if a baseline is chosen; `ARCHITECTURE.md` (Build) and
  `TEST_COVERAGE.md` (verification commands).
- **Risk:** the number of findings is **not measured**; measuring it is the first step. Compose code commonly
  trips `LongMethod`, `LongParameterList` and `FunctionNaming`, which `detekt.yml` already relaxes for
  PascalCase. Editing a convention plugin recompiles every module (about 4 minutes). It is behaviour-neutral:
  no production code changes unless a finding is fixed.
- **Owner decision:** fix every finding, or baseline today's and hold new code only (recommended: baseline,
  then fix within the next task that touches each file).

## P2 - Guard the module graph

**Tip 7b.** "Modules that do not know each other" is written in `ARCHITECTURE.md` line 27 (a feature depends on
`:core` and, by exception, `:feature-ads`), but only imports are guarded. Adding
`implementation(project(":feature-viewer"))` to `feature-home/build.gradle.kts` would compile and pass every check
this repository has.

- **Change:** a root check task, run by `./gradlew detekt` like the two boundary guards (or by `check`). It
  fails when a `feature-*` project's dependencies name another `feature-*` other than `:feature-ads`, or when
  `:feature-ads` names any feature.
- **Files:** `build.gradle.kts` (about 20 lines, configuration-cache safe); `ARCHITECTURE.md` (the
  "boundaries are enforced" rule, line 28).
- **Risk:** low. It reads only the dependency declarations; the graph passes it today (each `feature-*` names
  `:core`, and `feature-home` also names `:feature-ads`). Verification: a planted feature-to-feature dependency
  fails it, and removing it passes.

## P3 - Make ARCHITECTURE.md line 18 true for `core.data`, and guard it

**Tips 7c and cohesion.** Feature code imports six `core.data` packages. Two are sanctioned: `timber` (logging,
25 imports) and `archive` (the viewer's `data/` package opens comics through `ComicDocumentReader`, as line 23
says). Four are not, and `detektFeatureBoundary` does not see them because it forbids only `core.data.database`,
`core.data.worker`, `androidx.work` and `androidx.datastore`.

| Import | Where | What it is | Proposed home |
|---|---|---|---|
| `core.data.util.CoverUtils` | `viewer/ui/ViewerViewModel.kt:253-262` | A ViewModel writing and deleting cover files with the `Application` context, **on the main thread**: `handleSetAsCover` runs in `viewModelScope.launch` with no `withContext(Dispatchers.IO)`, and `CoverUtils.saveBitmapToCache` and `deleteOldCover` are not `suspend`. That breaks ARCHITECTURE.md's Concurrency rule (I/O on `Dispatchers.IO` inside the repository or use case); it is an existing defect, read from the code and not measured on a device | Behind the data layer on `Dispatchers.IO`, so "Set as cover" reaches it through a use case (beside `UpdateComicCoverUseCase`). `CoverUtils` has no tests (TEST_COVERAGE.md, `:core`) |
| `core.data.config.Config` | `home/ui/home/HomeViewModel.kt:17` | Build-time ad and Clarity settings read from resources | Owner's call: a domain-side read (only what Home needs), or a documented exception in line 18 |
| `core.data.preferences.UserPreferencesKeys` | `HomeViewModel.kt:370`, `home/ui/widgets/CategoriesSection.kt:66` | The "All" category's identity (`DEFAULT_CATEGORY_ID_ALL`, `DEFAULT_CATEGORY_ALL`) kept in the object that holds the DataStore keys; `DatabaseCallback` and `CategoryRepository` use it too | The domain, beside the category model; `UserPreferencesKeys` keeps only DataStore keys |
| `core.data.extensions.toDp` | `home/ui/widgets/ComicsPreviewContent.kt:36` | A Compose `Dp` helper filed under `data` | `core/ui` |

- **Change:** move each as in the table, then widen `boundary-features.yml` to forbid `core.data.*` except
  `core.data.timber` and `core.data.archive` (one `forbiddenPatterns` regex). Update ARCHITECTURE.md lines 18
  and 28.
- **Files:** the four call sites, `CoverUtils.kt`, `UserPreferencesKeys.kt`, `DatabaseCallback.kt`,
  `CategoryRepository.kt`, `IntExtensions.kt`, a new use case or data class for the cover write,
  `config/detekt/boundary-features.yml`, `ARCHITECTURE.md`, and the tests that name the moved types.
- **Risk:** medium, on one row only. The cover write is on the "Set as cover" path, which
  `ViewerViewModelCoverTest` and `ViewerScreenGuardTest` pin (KI-09). The move must keep its single-activation
  guard, its cancellation handling and its messages, and it changes the thread the write runs on: that part is a
  bug fix, so it ships a test that pins the write off the main thread (CORE_RULES §12). The other three are
  mechanical moves the compiler checks. The guard is verified by a
  planted import, as C2's were.
- **Owner decisions:** where `Config` goes (see the table); all four rows or a subset.

### P3 - decided design (2026-12-16)

**Cover write (#16).** This is a bug fix (CORE_RULES §12), so it ships first and on its own.

1. **New `feature-viewer/.../viewer/data/ReplaceComicCoverUseCase.kt`**, beside `DecodeComicPageUseCase`, which is
   the exemplar for the `withContext(Dispatchers.IO)` shape:
   - `class ReplaceComicCoverUseCase internal constructor(private val context: Context, private val ioDispatcher: CoroutineDispatcher)`,
     with `@Inject constructor(@ApplicationContext context: Context) : this(context, Dispatchers.IO)` as its only
     injected constructor. A test reaches the dispatcher; Hilt needs no binding; no interface is added.
   - `suspend operator fun invoke(oldCoverPath: String?, bitmap: Bitmap, title: String): Uri?` runs, inside
     `withContext(ioDispatcher)`:
     `CoverUtils.deleteOldCover(context, oldCoverPath?.toUri())`, then
     `CoverUtils.saveBitmapToCache(context, bitmap, title)`.
   - A `const val THUMBNAIL_WIDTH = CoverUtils.THUMBNAIL_WIDTH` in its companion, so the ViewModel stops naming
     `CoverUtils`.
2. **`ViewerViewModel.handleSetAsCover`** calls the use case instead of `CoverUtils`. Every other line stays as it
   is: the guard claim and release, `isSettingCover`, the `CancellationException` rethrow, the Crashlytics report,
   the two messages and the log lines.
3. **Regression test.** `ReplaceComicCoverUseCaseTest`, on Robolectric for `filesDir` and `Bitmap`:
   - built with a dispatcher that counts its `dispatch` calls and delegates to the test's dispatcher, it asserts
     the count is above zero and the cover file exists under `filesDir/covers`;
   - with the old body (no `withContext`), the count is zero, so the test fails on the defect.

   `ViewerViewModelCoverTest` and `ViewerScreenGuardTest` must stay green, unchanged in meaning.

**The other three rows and the guard (#17).** These come after #16, because the guard would flag the ViewModel's
`CoverUtils` import until #16 lands.

1. **The "All" category's identity** moves into the domain: `Category`'s companion object
   (`core/domain/model/Category.kt`) gets `ALL_ID = 1L` and `ALL_NAME = "All"`.
   - `DatabaseCallback`, `CategoryRepository`, `HomeViewModel` and `CategoriesSection` use them.
   - `UserPreferencesKeys` keeps only DataStore keys.
   - The values do not change, so no migration is needed: the seeded row keeps id 1.
2. **`Int.toDp()`** moves from `core/data/extensions/IntExtensions.kt` to `core/ui/`, unchanged, and its callers are
   re-imported.
3. **`Config` stays where it is, as a documented exception.** It is read-only build-time settings, and wrapping it
   for one call site would be plumbing (AI_BEHAVIOR §2, as the audit's "not done" 3 reasoned). ARCHITECTURE.md
   line 18 names it among a ViewModel's allowed dependencies.
4. **A third guard, `detektFeatureUiBoundary`**, in the root `build.gradle.kts` beside the two that exist.
   - One `ForbiddenImport` rule over `feature-*/src/main/**/ui/**/*.kt`, with
     `forbiddenPatterns: 'dev\.diegoflassa\.comiqueta\.core\.data\.(?!timber\.|config\.).*'`.
   - Its config is `config/detekt/boundary-feature-ui.yml`, and `detekt` depends on it.
   - It covers features' `ui/` only, because a feature's `data/` package is where line 23 puts platform adapters
     (`viewer/data/` uses `core.data.archive` and, after #16, `core.data.util`).
   - **Verification:** a planted `import dev.diegoflassa.comiqueta.core.data.util.CoverUtils` in a feature's `ui/`
     fails it, and the tree passes.
   - Update ARCHITECTURE.md lines 18 and 28.

## P4 - Cite the talk from the audit

`MODULARITY_AUDIT.md` paraphrases the talk under "Source of the principle" but names no source, because none was in
the repository. **Change:** one link to `../references/MODULARITY_TALK.md` in that paragraph. **Risk:** none.
**Done 2026-12-16.**

---

## Considered and not proposed

1. **Splitting `:core` into Gradle modules.** The talk adds nothing to the audit's reasoning ("not done" 1).
2. **An `internal` sweep of `:core`.** It would hide the same packages P3's guard covers, but it would have to
   exempt everything features legitimately reach (`timber`, `archive`, every type a Hilt module binds across
   modules), and its benefit over the guard is not measured.
3. **File-size splits.** None is due: the largest hand-written file is `SafFolderScanWorker.kt` at 582 lines,
   under the 600 decomposition target.
4. **More interfaces for test doubles.** The interfaces rule went the other way on purpose (`2c0f507`); a seam is
   added when a test needs one (ARCHITECTURE.md, Dependency Injection).

## Questions for the owner

All three were answered on 2026-12-16; the owner left the choice to the reviewer.

- **Q1.** Which of P1, P2, P3 and P4 do you approve? **All four.**
- **Q2 (P1).** Baseline today's findings and hold new code only, or fix every finding? **Baseline.** Then fix each
  file within the next task that touches it.
- **Q3 (P3).** Should `Config` reach Home through the domain, or stay as a documented exception? And all four rows,
  or a subset? **A documented exception, and all four rows.**
