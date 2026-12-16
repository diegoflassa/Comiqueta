# Compose Screen UI Tests: Instrumented-Test Standard Conformance

**Plan code:** UI-TESTS. **Owns:** KI-TBD #7. **Mode:** FEATURE (test coverage and the screen refactors it needs; no
root-cause phase). **Written:** 2026-12-16 at `791390d`, by `Claude Opus 5.5 · Think ON · Effort Extra High`.
**Status:** ✅ Complete 2026-12-16 - T1-T6 done; evidence in the Execution Record. Archived; KI-TBD #7 is closed.

**Pool (2026-10-30)**, as declared in PLANNING_RULES §24.6: Gemini 3.2 Pro High, Gemini 3.8 Flash High, Grok 4.7,
Grok 4.5, Grok 4.3, Claude Opus 5.5, Claude Sonnet 5.5, Claude Haiku 5.5, Claude Fable 5.1, Claude Opus 4.8,
Claude Sonnet 4.6, GPT-6 Astra, GPT-6 Luna, GPT-6.1 Sol. Every task below was routed on its own (§24.1). They happen
to agree, because each one is specified execution against a written standard with exemplars in the repository
(KI-05 tier T2); the per-task routing stays so a task can be moved or split on its own.

## Task Index

| ID | Task | Status | Depends on |
|---|---|---|---|
| T1 | Statistics: two-layer split, test tags, instrumented test | Complete 2026-12-16 | None (plan approved 2026-12-16) |
| T2 | Settings: navigation and dialog out of the content, tags, instrumented test | Complete 2026-12-16 | None (plan approved 2026-12-16) |
| T3 | Viewer: navigation out of the content, tags, instrumented test | Complete 2026-12-16 | None (plan approved 2026-12-16) |
| T4 | Categories: visibility, tags, instrumented test | Complete 2026-12-16 | None (plan approved 2026-12-16) |
| T5 | Home: visibility, tags, instrumented test | Complete 2026-12-16 | None (plan approved 2026-12-16) |
| T6 | Final build validation, then close #7 | Complete 2026-12-16 | T1-T5 |

T1 to T5 are independent: each is one screen, end to end, and can be applied and committed on its own, in any order.

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T2 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T3 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T4 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T5 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T6 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |

## Execution Record (2026-12-16)

**Evidence.** `lint`, `ktlintCheck`, `detekt`, `test`, `compileDebugAndroidTestKotlin` and `assembleDebug` end
`BUILD SUCCESSFUL` for the whole project, in one Gradle call. `internal` content is visible to `androidTest`, as the
recipe's step 2 asked to be proven. Each new test class was seen red and then green on a temporary Robolectric copy of
it, with the screen deliberately broken: Statistics 4/4, Settings 7/7, Viewer 8/8, Categories 8/8, Home 7/7.
On the Moto G100 (USB, serial `0075942121`), `connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` ran 59
instrumented tests with 0 failures, 34 of them the five new classes, and left the installed app as it was. The debug
build was then installed over it and walked by hand, because these tests render each content without its wiring:
Statistics and back, Settings (folder picker opened and cancelled twice, app settings, rescan confirmation
cancelled), Categories and back, a comic opened and left, with no crash, ANR or app error in the log.
Committed as `b938b17`.

**Deviations from the tasks below.**

- Settings: the three dialog parameters are one `SettingsConfirmation(dialog, onDismiss, onConfirm)`.
- Home: the UI state and the three paged lists are one `HomeContentState`.
- Categories: `CategoriesContent` and `CategoryEditDialog` take the UI state.
- D5 did not hold: private widgets moved out of the screen files. detekt covers these modules since KI-TBD #14, and a
  baselined file is cleared by the task that touches it (ARCHITECTURE.md).
- Found and fixed on the way: the read tick and the page thumbnails had no content description; `lint` rejected two
  `LocalContext` casts in Settings and an unused `Scaffold` padding in the viewer.

---

## Scope And Provenance

**#7's premise is out of date, and this plan re-scopes it.** The row says "no Compose UI tests for any screen".
At `791390d` there are 14 Compose UI test classes:

- Robolectric, on the JVM: `ComiquetaRootBackTest`, `CategoriesScreenGuardTest`, `HomeScreenGuardTest`,
  `StatisticsScreenGuardTest`, `ComicListItemTest`, `HomeWidgetGuardTest`, `SettingsRowGuardTest`,
  `SettingsScreenFolderPickTest`, `SettingsScreenGuardTest`, `ViewerScreenGuardTest`, `ViewerScreenResumeTest`.
- Instrumented, on a device: `HomeScreenTest` and `HomeBottomAppBarTest` (HOME-BAR geometry), and
  `ViewerZoomPanGestureTest` (gestures).

They pin single activation (KI-09), reading position (KI-08), the Home bar's geometry (KI-06) and the viewer's
gestures (KI-01, KI-02). **The real gap is the standard,**
[INSTRUMENTED_TEST_STANDARD.md](../../rules/INSTRUMENTED_TEST_STANDARD.md), measured screen by screen:

| Screen | §1 two layers | §1 content visibility | §1/§5 no ViewModel in content | §2.1 `XxxScreenTestTags` | §2 tags in screen | §6 instrumented test (idle, primary action, error/loading) |
|---|---|---|---|---|---|---|
| Home (`home/ui/home/HomeScreenContent.kt`) | yes | **public** | yes | **none** | 8, all in widgets (`ComicListItemTestTags`, `HomeBottomAppBarTestTags`) | **no** (HomeScreenTest is geometry) |
| Statistics (`home/ui/stats/StatisticsScreen.kt`) | **no**: the Scaffold, top bar, back guard and every state's layout are inside `StatisticsScreen`, beside two `hiltViewModel()`s | - | - | **none** | 0 | **no** |
| Settings (`settings/ui/SettingsScreen.kt`) | partly: the confirmation `AlertDialog` (lines 178-202) is drawn by `SettingsScreen` | **public** | **no**: `navigationViewModel: NavigationViewModel?` (lines 221, 228, 242) | **none** | 0 | **no** |
| Viewer (`viewer/ui/ViewerScreen.kt`) | yes | **public** | **no**: `navigationViewModel: NavigationViewModel?` (lines 145, 153, 363) | **none** | 0 | **no** (ViewerZoomPanGestureTest is gestures) |
| Categories (`categories/ui/CategoriesScreen.kt`) | yes (`CategoriesScreenContent` is private) | `CategoriesContent` (line 144) **public** | yes | **none** | 0 | **no** |

Other facts the tasks rely on:

- **Every screen test so far finds nodes by text or content description**, except `HomeScreenTest`,
  `HomeBottomAppBarTest` and `ComicListItemTest`, which use tags.
- **No screen collects a one-shot event inside its content.** Effects are collected in `XxxScreen`, as §5 asks.
- **Interactive icons:** four `contentDescription = null` exist in `src/main`, three in `feature-home` and one in
  `feature-viewer`. Each must be judged against §3: decorative, or the purpose of a control.
- **Test dependencies are already in place.** All four feature modules declare `ax-compose-ui-test`,
  `ax-compose-ui-test-junit4` (androidTest) and `ax-compose-ui-test-manifest` (debug). The existing device tests use
  `androidx.compose.ui.test.junit4.v2.createComposeRule` with `AndroidJUnit4`. **No dependency is added.**

## Decisions

- **D1. The tests are instrumented**, in `src/androidTest`, because §6 is mandatory and names that source set. The
  Robolectric guard tests stay where they are; they pin behaviour, not conformance.
- **D2. Test location.** Each test goes to
  `feature-<name>/src/androidTest/java/dev/diegoflassa/comiqueta/<name>/ui/.../<Screen>InstrumentedTest.kt`, in the
  screen's own package. The standard's sample paths (`presentation/`, `:core:ui`) came from another layout and were
  corrected to this one on 2026-12-16 (Q3).
- **D3. One `<Screen>InstrumentedTest` per screen** holds §6's minimum. The focused suites that already exist
  (`HomeScreenTest`, `HomeBottomAppBarTest`, `ViewerZoomPanGestureTest`) stay as they are, because KI-06, KI-01 and
  KI-02 cite them by name.
- **D4. `modifier`'s position follows COMPOSE_RULES.md §8.** It is the first optional parameter, right after the
  required ones. The standard's "last parameter" was corrected to say the same on 2026-12-16 (Q2): the two agree
  whenever every callback is required. Every content function puts `modifier` **first**, ahead of the required
  `uiState`. Each task is rewriting that signature anyway, so it reorders it in the same edit (recipe step 2).
- **D5. §7's "local `private fun` widget inside the screen file" is out of scope.** No test needs those widgets
  moved, and moving them is a refactor with its own risk. A task only moves one if its test cannot reach it
  otherwise.
- **D6. Home keeps its paging parameters.** `HomeScreenContent` takes three `LazyPagingItems<Comic>`, because the
  paged list is the repository's contract (ARCHITECTURE.md line 23). Its test builds them with
  `flowOf(PagingData.from(list)).collectAsLazyPagingItems()` (or `PagingData.empty(...)`) inside `setContent`.
  That is §6's "single UiState value" in spirit, and the plan does not reshape Home for the letter of it.

## The recipe every screen task follows

Each of T1-T5 does these steps, in this order, for its own screen only:

1. **Read first:** the screen file(s); its UI state, intent and effect files; its existing Robolectric tests; the
   KIs its tests cite (KI-09 for every back arrow and guard).
2. **Make the content stateless (§1, §5).**
   - `XxxScreenContent` becomes `internal`.
     - Unit tests see a module's `internal`; that is already relied on.
     - Test compilations are associated with `main`, so `androidTest` should see it too, but no instrumented test in
       this repository relies on that yet. The first task to run makes `compileDebugAndroidTestKotlin` prove it.
     - If it fails, stop and ask the owner. Never make the content public to get round it.
   - It takes no ViewModel. Navigation arrives as typed lambdas (`onBack: () -> Unit`, and so on). `XxxScreen` wires
     them as `{ navigationViewModel.goBack() }`, never as a method reference inside the content.
   - **Parameter order (D4):**
     - required parameters first (`uiState`, then every callback without a default);
     - then `modifier: Modifier = Modifier`;
     - then the optional ones (for example the existing nullable `onIntent: ((XxxIntent) -> Unit)? = null`).

     Callers pass these by name. A positional call the reorder breaks fails to compile, and is fixed to named
     arguments.
   - **Single activation is kept exactly** (UI_RULES §19, KI-09). A guard that the arrow and the system back share
     stays one guard, in the same layer as the `BackHandler` it serves. A guard's log tag text does not change.
3. **Tag (§2).**
   - Declare `object XxxScreenTestTags` in the screen's file, in snake_case with the screen's prefix (`home_`,
     `stats_`, `settings_`, `viewer_`, `categories_`).
   - Give it one `ROOT` on the outermost node, plus a tag for every actionable control, dialog, loading indicator,
     error text and list the test asserts. Tags are constants; never inline a literal at the call site.
   - A `core/ui` widget the screen tags must take `modifier` and apply it to its root (§2.2). If one does not, fix
     the widget in this task.
4. **Semantics (§3).** Judge each `contentDescription = null` in the screen. A control's purpose gets a string
   resource in EN, PT-BR, ES and DE (`strings` skill); a truly decorative icon keeps `null`. Adding a tag never
   replaces a content description (COMPOSE_RULES.md line 92).
5. **Write `<Screen>InstrumentedTest`** with `createComposeRule()` (v2), rendering `XxxScreenContent` inside
   `ComiquetaTheme` with a hand-built UI state, with no Hilt and no ViewModel.
   - It covers at least: the idle render; the primary action, invoking its callback with the right argument; and
     each loading and error state rendering its node.
   - Find nodes by tag. Resolve user-visible text from resources through
     `InstrumentationRegistry.getInstrumentation().targetContext`, never hard-coded English.
   - **Every assertion must be able to fail.** Prove it once per test class by breaking the asserted node or the
     callback, watching the test go red, and reverting. Say so in the task's evidence.
6. **Keep every existing test green without weakening one.**
   - A Robolectric test that built the content with a `navigationViewModel` now passes a counting `onBack`, and keeps
     asserting the same number of pops.
   - No `@Ignore`, no deleted assertion, no `@Suppress`.
7. **Verify, each command after the owner's authorisation (CORE_RULES §1):**
   - `./gradlew :feature-<name>:testDebugUnitTest`.
   - `./gradlew :feature-<name>:connectedDebugAndroidTest`. Ask which device first (GRADLE_RULES §27), and set
     `ANDROID_SERIAL` to that device explicitly: the environment's value has named a detached device. The phone
     must be **unlocked**, or every Compose test fails with "No compose hierarchies found". At a Wi-Fi `<ip>:<port>`
     serial the task ends `BUILD FAILED` even when every test passes. That is an AGP 9.4.1 defect, recorded in
     TEST_COVERAGE.md (KI-TBD #12, closed 2026-12-16); over USB the task passes. So prefer USB, or read
     `build/outputs/androidTest-results/connected/debug/TEST-*.xml`, or run over USB.
   - **Never the root `connectedDebugAndroidTest` on the owner's phone.** It uninstalls the real library app
     (TEST_COVERAGE.md, "On a phone that holds a real library").
8. **Sync, in the same task:**
   - the module's row in [TEST_COVERAGE.md](../../knowledge/TEST_COVERAGE.md) (`ki-sync`);
   - KI-09, if a guard moved layer;
   - one CHANGELOG line under Unreleased (`changelog`);
   - this plan's Task Index row: status, date and evidence.

Files stay within the 600-line target (AGENTS.md rule 22). `ViewerScreen.kt` is at 502 lines and
`CategoriesScreen.kt` at 486: a tag object that would push one past 600 goes in its own `XxxScreenTestTags.kt`
beside it.

---

## T1 - Statistics: two-layer split, test tags, instrumented test

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a specified split with an exemplar in the same
module (`HomeScreen` and `HomeScreenContent`), and the one subtle point, the shared back guard, is written below.
Fallback: `Gemini 3.2 Pro High` - same tier from another provider, on a fully specified task.
Fallback notes: run `StatisticsScreenGuardTest` before touching anything and again after. Its two cases (a double
tap on the arrow, and the arrow with the system back, pop one screen) must pass unchanged in meaning.

- **Split** `home/ui/stats/StatisticsScreen.kt`:
  - `StatisticsScreen(navigationViewModel, viewModel)` keeps the two `hilt*ViewModel()` defaults and
    `collectAsStateWithLifecycle`, and calls
    `StatisticsScreenContent(uiState, onBack = { navigationViewModel.goBack() })`.
  - `internal fun StatisticsScreenContent(uiState: StatisticsUIState, onBack: () -> Unit, modifier: Modifier = Modifier)`
    takes everything else: `rememberBounceGuard("[Comiqueta][Statistics] Back")`, the `BackHandler`, the `Scaffold`,
    the top bar, and the `Loading`, `Success` and `Error` branches. The guard and the `BackHandler` move
    **together**, so the arrow and the system back stay one action.
- **Tags** (`StatisticsScreenTestTags`): `ROOT`, `BACK_BUTTON`, `LOADING`, `ERROR_TEXT`, `CONTENT`, plus whatever
  node in `StatisticsContent` the test asserts a figure on.
- **Test** (`feature-home/src/androidTest/.../home/ui/stats/StatisticsScreenInstrumentedTest.kt`):
  - `Loading` shows `LOADING` and no `CONTENT`;
  - `Error("x")` shows `ERROR_TEXT` with text `x`;
  - `Success(stats)` shows `CONTENT` and one known figure from `stats`;
  - one click on `BACK_BUTTON` calls `onBack` once.
- **Files:** `StatisticsScreen.kt`, the new test, `TEST_COVERAGE.md`, `CHANGELOG.md`.
  `StatisticsScreenGuardTest` and `:app`'s `NavDisplay.kt` call `StatisticsScreen(navigationViewModel, viewModel)`,
  whose signature does not change, so neither is edited.
- **Done when:** the recipe's step 7 passes, and the test has been seen red once per step 5.

## T2 - Settings: navigation and dialog out of the content, tags, instrumented test

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified moves, but Settings has three guard
suites and the confirmation dialog's §19 exemption, all named below, and a careless move breaks one.
Fallback: `Gemini 3.2 Pro High` - same tier from another provider.
Fallback notes: read the comments at `SettingsScreen.kt` lines 184-197 before moving the dialog. The confirm tap
must close the dialog **before** it sends `confirmIntent`, because that ordering is the rescan's only guard.
`SettingsScreenGuardTest`, `SettingsRowGuardTest` and `SettingsScreenFolderPickTest` must pass unchanged in meaning.

- **Navigation.** `SettingsScreenContent` drops `navigationViewModel: NavigationViewModel?` and takes
  `onBack: () -> Unit`. Lines 228 and 242 call it through the existing `backGuard`.
  `SettingsEffect.NavigateToCategoriesScreen` stays collected in `SettingsScreen` (line 167): it is an effect, so it
  belongs there under §5.
- **Dialog.** `SettingsScreen` keeps collecting `ShowConfirmationDialog` into its
  `confirmationDialogState` (line 123). It passes three things to the content:
  - `confirmationDialog: SettingsEffect.ShowConfirmationDialog?`;
  - `onDismissConfirmation: () -> Unit`;
  - `onConfirm: (SettingsIntent) -> Unit`, which `SettingsScreen` implements as "clear the state, then
    `processIntent`" - the same order as today.

  The `AlertDialog` itself moves into `SettingsScreenContent`. The content stays stateless.
- **Visibility.** `SettingsScreenContent` becomes `internal`. The four previews in the file keep working.
- **Tags** (`SettingsScreenTestTags`): `ROOT`, `BACK_BUTTON`, `LOADING`, `ADD_FOLDER_BUTTON`, `FOLDER_ITEM` (a
  prefix plus an index or URI suffix only if the test needs one row out of many), `CLEAR_LIBRARY_ENTRY`,
  `CONFIRM_DIALOG`, `CONFIRM_BUTTON`, `CANCEL_BUTTON`.
- **Test** (`SettingsScreenInstrumentedTest`):
  - with folders, every folder row renders;
  - `isLoading` with no folders and no permission rows shows `LOADING` (line 296);
  - Add folder sends the add-folder intent (its name is in `SettingsIntent.kt`);
  - with a `confirmationDialog`, `CONFIRM_BUTTON` calls `onConfirm` once with the dialog's `confirmIntent`, and
    `CANCEL_BUTTON` calls `onDismissConfirmation`;
  - `isClearingLibrary` disables `CLEAR_LIBRARY_ENTRY`;
  - `BACK_BUTTON` calls `onBack` once.
- **Files:** `SettingsScreen.kt`, the new test, the three Settings guard tests (call-site changes only),
  `TEST_COVERAGE.md`, `CHANGELOG.md`.

## T3 - Viewer: navigation out of the content, tags, instrumented test

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a narrow change (one parameter, tags, a test) in the
app's most fragile screen, where the slip is touching gesture or page-curl code that this task must leave alone.
Fallback: `Gemini 3.2 Pro High` - same tier from another provider.
Fallback notes: do not edit `ui/components/ZoomablePage.kt`, `PageTransform.kt`, `WebtoonContent.kt` or anything
under `ui/anim/pageFlip/`. `ViewerZoomPanGestureTest`, `ViewerScreenGuardTest` and `ViewerScreenResumeTest` must
stay green unchanged in meaning.

- **Navigation.** `ViewerScreenContent` drops `navigationViewModel` (line 145) and takes `onBack: () -> Unit`.
  The `BackHandler` (line 153) and the arrow (line 363) call it through the existing `backGuard`.
  `ViewerScreen` passes `{ navigationViewModel.goBack() }`.
- **Visibility.** `ViewerScreenContent` becomes `internal`.
- **Tags** (`ViewerScreenTestTags`, in its own file if `ViewerScreen.kt` would pass 600 lines): `ROOT`,
  `TOP_BAR`, `BACK_BUTTON`, `MENU_BUTTON`, `SET_AS_COVER_ITEM`, `LOADING`, `ERROR_TEXT`, `NO_COMIC`.
- **Test** (`ViewerScreenInstrumentedTest`):
  - the default `ViewerUIState()` shows `NO_COMIC`;
  - `pageCount == 0` with a `comicPath` set shows `LOADING` (line 212);
  - `error = "x"` shows `ERROR_TEXT` (line 216);
  - with the UI visible, the menu opens, and `SET_AS_COVER_ITEM` sends the set-as-cover intent and is disabled
    while `isSettingCover`;
  - with `isUiVisible = false`, there is no `TOP_BAR`;
  - `BACK_BUTTON` calls `onBack` once.
- **Files:** `ViewerScreen.kt`, possibly `ViewerScreenTestTags.kt`, the new test, `TEST_COVERAGE.md`,
  `CHANGELOG.md`, and three tests that call `ViewerScreenContent`, whose call sites change (`onBack` in place of
  `navigationViewModel`) and nothing else: `ViewerScreenGuardTest.kt` and `ViewerScreenResumeTest.kt` (JVM), and
  `ViewerZoomPanGestureTest.kt` (device).

## T4 - Categories: visibility, tags, instrumented test

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the content is already stateless, so this is tags
and a test, and the slip is a test that cannot fail.
Fallback: `Gemini 3.2 Pro High` - same tier from another provider.
Fallback notes: `CategoriesScreenGuardTest` must pass unchanged in meaning.

- **Visibility.** `CategoriesContent` (line 144) becomes `internal`; `CategoriesScreenContent` is already
  `private`. If the test must render `CategoriesScreenContent` itself, make it `internal`, never public.
- **Tags** (`CategoriesScreenTestTags`): `ROOT`, `BACK_BUTTON`, `ADD_FAB`, `LOADING`, `ERROR_TEXT`, `EMPTY_TEXT`,
  `CATEGORY_ITEM`, `EDIT_BUTTON`, `DELETE_BUTTON`, `EDIT_DIALOG`, `SAVE_BUTTON`, `CANCEL_BUTTON`.
- **Test** (`CategoriesScreenInstrumentedTest`):
  - loading with no categories shows `LOADING` (line 153);
  - an error shows `ERROR_TEXT` with the formatted `error_prefix` text (line 157);
  - no categories shows `EMPTY_TEXT`;
  - a list renders one `CATEGORY_ITEM` per category;
  - `ADD_FAB` sends `CategoriesIntent.CategoryAdd`;
  - edit sends `CategoryEdit(category)` and delete sends `CategoryDelete(category)`, for the row tapped;
  - `BACK_BUTTON` sends `CategoriesIntent.NavigateBack` once.
- **Files:** `CategoriesScreen.kt` (or a `CategoriesScreenTestTags.kt` beside it), the new test,
  `TEST_COVERAGE.md`, `CHANGELOG.md`.

## T5 - Home: visibility, tags, instrumented test

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - tags and a test over paged inputs, with a known
idiom (D6), where the slip is a paging state the test thinks it set and did not.
Fallback: `Gemini 3.2 Pro High` - same tier from another provider.
Fallback notes: build each `LazyPagingItems` inside `setContent`, and wait for idle before asserting. `HomeScreenTest`,
`HomeBottomAppBarTest`, `HomeScreenGuardTest`, `HomeWidgetGuardTest` and `ComicListItemTest` must stay green
unchanged in meaning.

- **Visibility.** `HomeScreenContent` (`HomeScreenContent.kt` line 65) becomes `internal`. Its callers are
  `HomeScreen`, the previews and `HomeScreenGuardTest`, all in `:feature-home`.
- **Tags** (`HomeScreenTestTags`): `ROOT`, `STATISTICS_BUTTON`, `SETTINGS_BUTTON`, `LOADING`, `EMPTY_STATE`,
  `SCAN_BANNER`, `SCAN_PROGRESS`, `SCAN_DISMISS`. Reuse `ComicListItemTestTags` and `HomeBottomAppBarTestTags`;
  never duplicate them.
- **Test** (`HomeScreenInstrumentedTest`), with `bannerAdUnitId = null`:
  - the loading state shows `LOADING` (line 158);
  - an empty library shows `EMPTY_STATE` (line 162; read the `isEmpty` rule at line 75 and build exactly that);
  - a page of comics renders their items;
  - `STATISTICS_BUTTON` sends `HomeIntent.NavigateTo(Screen.Statistics)` and `SETTINGS_BUTTON` sends
    `NavigateTo(Screen.Settings)`;
  - a running scan shows `SCAN_PROGRESS`, and dismissing a finished scan sends `HomeIntent.DismissScanResult`
    (line 260);
  - if `HomeUIState.error` renders a node, assert it as well.
- **Files:** `HomeScreenContent.kt`, the new test, `TEST_COVERAGE.md`, `CHANGELOG.md`.

## T6 - Final build validation, then close #7

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - ordered verification against this plan's written
contract, fixing in-scope causes at the root.
Fallback: `Gemini 3.2 Pro High` - same tier from another provider.
Fallback notes: never weaken an assertion, add a suppression, or exclude a test to reach green. A failure whose cause
is not evident from this plan stops the task and goes to `Claude Opus 5.5 · Think ON · Effort Extra High`.

With the owner's authorisation, run **one Gradle command per call**, in this order. Fix every project warning and
error at its root before the next, and report pass or fail and the time taken after each:

1. `./gradlew lint`
2. `./gradlew test`
3. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest`. Only with the confirmed device attached
   and unlocked. Prefer USB; at a Wi-Fi `<ip>:<port>` serial, read the XML (the AGP defect in TEST_COVERAGE.md). `:app`'s own device test follows TEST_COVERAGE.md's
   "phone that holds a real library" procedure, if it is run at all.
4. `./gradlew assembleDebug`

**Success criteria:** every command ends `BUILD SUCCESSFUL`, or step 3 is green by its XML at a Wi-Fi serial with the AGP defect named, and no
suppression is used.

**On success:**
- set T6 to Complete with the evidence;
- remove KI-TBD #7 and archive it in `KI-TBD-HISTORY.md` (PLANNING_RULES §7.4);
- move this plan to `plannings/archived/` (a filesystem move) and update `plannings/INDEX.md`;
- confirm that every module's TEST_COVERAGE.md row names its new instrumented test.

---

## Testing Checklist

- [x] Five `XxxScreenTestTags` objects; no inline `testTag("...")` literal anywhere in `src/main`.
- [x] No `XxxScreenContent` is public; none takes a ViewModel.
- [x] Five `<Screen>InstrumentedTest` classes, each seen red once by breaking what it asserts.
- [x] Every existing Robolectric and instrumented test is green and unchanged in meaning.
- [x] Every interactive icon has a resource content description in EN, PT-BR, ES and DE.
- [x] TEST_COVERAGE.md lists each new class; KI-09 is current if a guard moved.

## Blockers And Dependencies

- **Plan approval** (Q1): given 2026-12-16.
- **A device** for each task's step 7 and for T6's step 3: the owner's Moto G100, confirmed per task, unlocked.
- **AGP's Wi-Fi serial defect** (KI-TBD #12, closed: the task reads as failed at an `<ip>:<port>` serial) does not
  block. Over USB the task passes (shown 2026-12-16); over Wi-Fi it changes only how a run is read.

## Open Questions For The Owner

All three were answered on 2026-12-16; the owner left the choice to the planner.

- **Q1.** Do you approve this plan? **Yes.** Its tasks run on the routing above, one at a time, each asking before
  its builds.
- **Q2 (D4).** Where does `modifier` go? **The first optional parameter**, as COMPOSE_RULES.md §8 and Compose's API
  guideline say. INSTRUMENTED_TEST_STANDARD.md §1 now says the same. Neither file is on CORE_RULES §15's shared list,
  so the change is this repository's alone.
- **Q3 (D2).** Correct the standard's sample paths? **Yes, done:** `core/ui`, `ui/` and `ui/components/`, and the
  test path in §6.

## Not Covered

- Moving `private` widgets out of screen files (D5).
- `:app`'s root composable and `:feature-ads`' views: neither is a `*Screen.kt`.
- Screenshot or golden-image tests: the standard does not ask for them.
