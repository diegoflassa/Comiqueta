####################################################################
# PART 1 - PROMPT USED TO GENERATE COMPETING PROPOSALS
# (Copy and paste the prompt block below into Sonnet 5.6,
#  Gemini 4 Neon High and Haiku 5.5. Each model will save its
#  proposal directly into its own slot in PART 2 of this file.)
####################################################################

```text
/initialize

Please create a complete, phased implementation plan (PLANNING ONLY - do NOT implement or modify production code) for a full Android UI/UX overhaul of the Comiqueta app, and save your proposal directly into your designated slot in `conductor/plannings/META_PLANNING_UI_OVERHAUL.md`.

!!! THREE RULES THAT OVERRIDE EVERYTHING BELOW !!!
1. DO NOT EXECUTE THE PLAN. You only WRITE a plan. Change no code, test, resource or other file; run no Gradle and no git. The only thing you write is your proposal, inside your own slot in this file.
2. CHANGE WHATEVER THE OVERHAUL NEEDS. The plan is not limited to how the app looks: a task may change a `ViewModel`, a contract (State / Intent / Effect), a use case, a repository, persistence or the build when that gives the user a better result. Every change of behaviour is stated openly, justified and tested. What stays protected is listed in "CHANGE SCOPE - THE BOUNDARY" below.
3. Identify protected, disabled and unreachable surfaces from local rules and actual entry points. Preserve them, including indirect effects of theme and shared widget changes. Record uncertain reachability as a blocker.

MODE:
[X] FEATURE - plan the change/migration (no root-cause phase).

ROLE & MINDSET (MANDATORY):
- Think and design as a **Senior UI/UX Professional** when making every interface decision (visual hierarchy, mobile ergonomics, information architecture, spacing, scannability, empty/loading/error states, Light/Dark aesthetics, navigation clarity, and interaction flows).
- Review as a senior Android developer: Kotlin, Jetpack Compose, Material 3, Hilt, Room and Navigation 3. Follow AGENTS.md, conductor/rules/INDEX.md and the local planning and models skills. Preserve state ownership, stable keys, test tags and single activation.
- Review like a demanding UX reviewer: assume every screen, dialog and widget can be improved until you have opened its code and checked it. "Already fine" is a finding you prove with a reason, not a default.

WHERE TO SAVE YOUR PROPOSAL (MANDATORY):
- Open `conductor/plannings/META_PLANNING_UI_OVERHAUL.md` and write your complete planning proposal directly into **your own model's slot** under `COMPETING PROPOSALS`:
  * If you are **Sonnet 5.6** (Claude Sonnet 5.6): write your plan between `<!-- PASTE "Sonnet 5.6" PLANNING PROPOSAL BELOW THIS LINE -->` and `<!-- END OF "Sonnet 5.6" PLANNING PROPOSAL -->` under `----- Sonnet 5.6 -----`.
  * If you are **Gemini 4 Neon High**: write your plan between `<!-- PASTE "Gemini 4 Neon High" PLANNING PROPOSAL BELOW THIS LINE -->` and `<!-- END OF "Gemini 4 Neon High" PLANNING PROPOSAL -->` under `----- Gemini 4 Neon High -----`.
  * If you are **Haiku 5.5** (Claude Haiku 5.5): write your plan between `<!-- PASTE "Haiku 5.5" PLANNING PROPOSAL BELOW THIS LINE -->` and `<!-- END OF "Haiku 5.5" PLANNING PROPOSAL -->` under `----- Haiku 5.5 -----`.
- Do **NOT** create a separate plan file in `conductor/plannings/`.
- Do **NOT** modify, delete, or overwrite any other section or any other model's proposal inside `conductor/plannings/META_PLANNING_UI_OVERHAUL.md`.
- Do **NOT** execute the `PART 2` synthesis instructions - your only job is to author your proposal and save it inside your slot in `conductor/plannings/META_PLANNING_UI_OVERHAUL.md`.

PROJECT REVIEW: Comiqueta (library and comic reader)
Verify these scenarios in source before including them. They are audit prompts, not findings or permission to add features.
- Trace finding a title, opening it, reading, returning to the library and resuming. Check long titles, cover proportions, missing artwork, progress visibility and large collections.
- Review controls against light and dark pages, with overlays shown and hidden. Check gesture conflicts, zoom, page turns, reading direction and position across rotation and folding. Do not crop, recolour or obscure the artwork.
- Preserve file access, CBZ/CBR/CB7/CBT/PDF handling, decoding, reading preferences, bookmarks, progress persistence, purchases, ad eligibility and consent. Use synthetic pages for previews.

OBJECTIVE:
1. Prioritise usability first, visual polish second. Review every screen and shared element for native Android ergonomics and consistency.
   - For every screen, also review the user interaction and recommend the best one: what the user comes to do, how many taps it takes, where the thumb has to reach, what feedback each action gives, how the keyboard and the fields behave, and how it reads on a tablet and a foldable. Any optimization is welcome, including changing a UI element's TYPE (a dropdown into chips or segmented buttons, a typed date into a date picker, a dialog into a bottom sheet, a table into cards) and its POSITION, order, grouping, size, emphasis, colour role, typography, icon, spacing or motion.
   - USABILITY - consider the user's usability in every screen change you propose. A change is good because it makes the user's work easier, not because it looks newer. For each proposed change say what it makes easier and for whom (the "Usability gain" column of the element table): the task that gets faster, the taps or the typing it saves, the mistake it prevents or makes easy to correct, what becomes easier to find, read or reach with one hand. Each screen's most frequent task comes first and within thumb reach; labels, states and feedback are clear; the same thing works the same way on every screen. A change that makes a task slower, longer or harder to learn is not proposed, however modern it looks; a change with no usability gain states its other reason (a guideline, consistency, contrast) in that column.
   - ADAPTIVE SCREENS - PHONE, TABLET AND FOLDABLE LAYOUTS ARE IMPLEMENTED. Every screen in scope gets a layout for the phone, the tablet and the foldable, and the plan's tasks implement them. The device type is identified the way Android recommends - by the window size class of the window the app is drawn in, never by device model, brand or an "is tablet" flag - with Android's breakpoints, given in "ADAPTIVE LAYOUTS - HOW" below. Use the extra width for the user (list and detail side by side, a supporting pane, more card columns, a form held to a readable width instead of stretched edge to edge), and lose nothing the user typed, selected or scrolled to when the device rotates, folds or unfolds, or the window is resized.
2. Review both themes as complete designs. Preserve brand identity and theme selection. List existing and proposed token values and reasons. Compute WCAG contrast for each foreground on its actual composited surface, including overlays, cards, dialogs, system bars and interactive states. Record failures and fixes; mark unknown backgrounds for render checks.
3. Audit Material 3 top bars, titles, actions, Up and system Back. Explain intentional exceptions. Preserve navigation destinations, stack behaviour and dismissal gates unless a task states what changes and why.
4. Assess pull-to-refresh only where a safe reload exists, planning the progress state it needs. Preserve scroll and drafts; reject gesture conflicts and automatic retries.
5. Inventory previews and plan missing coverage alongside each affected component. Respect local preview profiles and any existing review markers.

CHANGE SCOPE - THE BOUNDARY (MANDATORY - read it before proposing any change):
The overhaul may change how the app looks, how its controls are presented and what it does, wherever that serves the user. The project owner lifted the earlier visual-only limit on 2026-12-25 (see "Clarifications already answered" in Part 2).
- YOU MAY change, in any task:
  * controls: their type, position, order, grouping, alignment, size, emphasis, progressive disclosure and how a long form is split;
  * look: colour roles (always through project theme tokens), typography, icons, spacing, elevation, shape and motion;
  * layout per window size class (list and detail side by side, a supporting pane, more card columns, a readable form width), within the limits in "ADAPTIVE LAYOUTS - HOW";
  * behaviour: fields, actions, filters, menu entries, wording, validation, defaults, confirmations, sequencing and navigation, with the `ViewModel`s, contracts, use cases, repositories, persistence and build files behind them.
- FOR EVERY CHANGE OF BEHAVIOUR the task says what the app does today, what it will do, why the user is better off, which files change and which test pins it. A change with no stated user gain is not planned.
- STILL PROTECTED:
  * everything PROJECT REVIEW says to preserve: file access, CBZ/CBR/CB7/CBT/PDF handling, decoding, reading preferences, bookmarks, progress persistence, purchases, ad eligibility and consent;
  * the user's library and data: a destructive action stays confirmed, and a schema change follows CORE_RULES section 13;
  * protected, disabled and unreachable surfaces (rule 3);
  * the project's own rules (AGENTS.md, conductor/rules/), string resources in every supported locale included;
  * the owner's decisions under "Clarifications already answered".
- Anything you leave out goes to your "Out of scope" section with its reason.

FULL VISUAL AUDIT (MANDATORY - the core of your proposal; a proposal without it is incomplete):
Reconcile navigation registrations, actual entry points, feature variants, *Screen.kt files, differently named surfaces and any local inventory. Explain count differences and aliases. Do not infer behaviour from names.
1. Screens - ONE entry per screen, never one entry for a group of screens. Open the `*Screen.kt` file and the files it calls, and write:
   - identify the name, path, reachability and access conditions. For exclusions give evidence and a preservation check only;
   - "Today": what the user sees and does there, with `file:line` for every claim - the top bar (title, menu or back arrow, actions), the content structure, every control, every dialog, sheet, menu, picker and snackbar it opens, its loading, empty and error states, refresh, and the primary action and where it sits;
   - an element table with these columns: | Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |. Every element on the screen gets a row; an element that should stay as it is gets "no change" and the reason;
   - the interaction review: what the user comes to this screen to do, the taps it takes today and after your change, where the thumb has to reach, the feedback after each action, and how the keyboard and the fields behave;
   - the adaptive layout: the screen on a phone (compact width), on an unfolded foldable (medium), on a tablet in portrait (medium) and in landscape (expanded and wider), what changes between them, how a half-opened foldable is handled, and which previews show each;
   - cover themes, top bars, refresh and previews. Separate source evidence from predictions and pending rendered checks.
2. Apply the same table to shared and standalone widgets, dialogs, sheets, menus, pickers, banners, snackbars and navigation chrome. Map every caller and plan each shared change once.
3. Consistency - after the per-screen pass, list the patterns that must look and work the same everywhere (a list row, a delete confirmation, a form error, the primary action's place, an empty state, a filter bar) and which shared component carries each, so the screens converge on one solution instead of each getting its own.
4. "No change" is a valid answer only with a reason. A screen or element missing from the audit is a gap in the proposal.

ANDROID UI GUIDELINES (MANDATORY - every proposed change names the one it follows, in the "Guideline followed" column):
- Material Design 3: components, layout, typography, colour roles, elevation, shape and motion.
- Android adaptive layouts: Android's window size classes (the breakpoints in "ADAPTIVE LAYOUTS - HOW"), list-detail and supporting panes, no content stretched edge to edge on a tablet, foldables folded, unfolded and half-opened with nothing placed across the fold, and no state lost on a rotation, fold, unfold or window resize.
- Accessibility: touch targets of at least 48 dp; text contrast of at least 4.5:1, and 3:1 for large text, icons and control borders; a `contentDescription` or semantics on every meaningful icon and image; a logical TalkBack order; layouts that survive a 200 % font scale and long localised strings without clipping.
- Check edge-to-edge insets, predictive Back, keyboard clearance, focus traversal, selected and disabled semantics. Never rely on colour alone.
- Feedback: every action shows its result (progress in place, a snackbar or an inline message), an error appears next to what caused it, and destructive actions stay confirmed as they are today.
- Follow stricter local standards. Show only feedback that real state supports; where the state does not exist yet, plan it.

ADAPTIVE LAYOUTS - HOW (MANDATORY):
- Use current app window bounds, not device names or tablet flags. Verify supported APIs and dependencies in this checkout.
  * width - compact < 600 dp (a phone in portrait, a folded foldable); medium 600–839 dp (a tablet in portrait, an unfolded foldable in portrait); expanded 840–1199 dp (a phone in landscape, an unfolded foldable in landscape, a smaller tablet in landscape); large 1200–1599 dp and extra-large ≥ 1600 dp (tablets in landscape, desktop windows);
  * height - compact < 480 dp (a phone in landscape), medium 480–899 dp, expanded ≥ 900 dp; use the height class where height decides the layout (a phone in landscape, a sheet, a dialog);
  * foldable postures come from Jetpack WindowManager's `FoldingFeature`: half-opened with a horizontal fold is tabletop, with a vertical fold is book. Nothing interactive or meant to be read is placed across the fold.
- Plan each screen for at least compact, medium and expanded width, and say what large and extra-large do (usually the expanded layout with a capped content width).
- Decide one shared mechanism for size classes, fold information and layout primitives. Name compatible dependencies if needed. Preserve drafts, selection, focus and scroll through resize, split screen, rotation and posture changes.
- Two panes: on a phone a flow changes only where a task says so. On a wider window a list and the detail it opens may share the screen, changing destinations, State, Intents or `ViewModel`s where that needs it; the plan says how it is wired, what Back does, and what happens when the window narrows with a detail open. Where two panes would not help the user, the screen gets a one-pane adaptive layout (a readable column, more card columns).
- Plan render checks at width boundaries and foldable emulator checks for book and tabletop postures. A static preview alone cannot validate gestures or state retention.

PREVIEWS - HOW (MANDATORY):
- Create or update previews for every changed screen, dialog, sheet and widget in every supported state and both themes. Use the project theme, realistic localised fixtures and no live services.
- Cover phone portrait and landscape, unfolded foldable and tablet portrait and landscape. Supplement required profiles with Devices.PHONE, Devices.FOLDABLE and Devices.TABLET where supported. Include long text, large fonts and constrained height.

PLAN STRUCTURE REQUIREMENTS (conductor/rules/PLANNING_RULES.md):
- Your proposal contains these sections, in this order:
  1. Model pool declaration.
  2. Task Index & Routing Table.
   3. Scope, project constraints, protected surfaces and non-goals.
   4. Screen inventory and reconciled counts.
  5. Full visual audit, screens - one entry per screen (FULL VISUAL AUDIT step 1).
  6. Full visual audit, shared and non-screen elements (step 2).
  7. Consistency patterns (step 3).
   8. Colour tokens and contrast table for both themes.
  9. Adaptive layouts - the size classes and foldable postures used, the shared mechanism (library and coordinates, or measurement), the shared layout components, and which screens use which layout.
   10. Preview coverage, missing states and device matrix.
  11. Tasks - ordered and independently applicable.
  12. Out of scope, with the reason for each item.
  13. Risks, and how each one is checked.
  14. Self-check (below).
  15. Gradle Build Validation.
- Task size: a task covers one screen, or a few screens that share one change. It names every file it edits, the audit rows it carries out, the layout it implements for each window size, the tests and previews it adds or updates, and how it is accepted. "T2+: per vertical" or "apply cards to the remaining screens" is not a task.
- Use the dated local model pool. Give Recommended, Fallback and applicable fallback notes with justification in the table and at each task head. Use the local routing rules, not the proposal author list.
- Give each task a stable ID, dependencies, exact files, before/after presentation and behaviour, invariants, risks, tests and measurable acceptance criteria. Sequence shared work before consumers. Each slice must leave the build green.
- Self-check: reconcile every surface with its task or justified exclusion. Verify citations, shared callers, theme contrast, accessibility, adaptive layouts, previews and regression checks. State missing evidence. If interrupted, resume inside your slot without repeating completed work.
- End with the Gradle validation step specified in Part 2. Describe it only.
```

# PART 2: META_PLANNING SYNTHESIS REQUEST

FEATURE: Comiqueta Android UI/UX overhaul. Planning only. Part 1 defines the scope and acceptance criteria.
Run synthesis only on explicit request. Empty slots mean no submission. If all are empty, stop without creating a plan or archiving this file.

## Clarifications already answered

<!-- Record only decisions explicitly confirmed for this project. -->

Confirmed by the project owner on 2026-12-25:

1. **Home bottom bar & landscape layout (KI-TBD #22):** In **all portrait windows** (`windowHeight >= windowWidth`), the Home bottom bar (`HomeBottomAppBar`) **must remain visible with its 360×56 cutout format/shape unchanged** (only its item colours/contrast/content presentation may change, not its format or usage). In **landscape windows** (`windowWidth > windowHeight`), the synthesis may choose the best adaptive layout (e.g., start-edge `NavigationRail` + collapsible `TopAppBar` to resolve KI-TBD #22).
2. **Adaptive dependencies:** Approved to add `androidx.compose.material3.adaptive:adaptive`, `androidx.compose.material3.adaptive:adaptive-navigation3`, and `androidx.window:window` to `gradle/libs.versions.toml` during execution, checking exact Gradle/API compatibility against Compose BOM `2026.12.00` and Navigation 3 `1.2.2` (with a single-pane fallback if `adaptive-navigation3` conflicts).
3. **Dynamic page-matched viewer background:** The owner asked whether the viewer can sample the open comic image and adapt the background accordingly, and stated that **if that approach is chosen, it must be a toggleable option in Settings**. Note for synthesis: the toggle and its preference need DataStore, `ViewModel` and contract changes, which decision 6 allows, so a plan may include the feature as a task; the viewer's text and controls keep guaranteed contrast with the option on or off.
4. **Foldable emulator checks (Book & Tabletop):** Owner delegated the verification strategy to the best engineering approach (automated Robolectric posture tests plus optional foldable AVD validation during execution).
5. **Live UMP ad-consent flow (KI-TBD #36):** Keep as **TBD** (waits on a published AdMob consent message); preserve existing `LocalAdConsentState` consent gating untouched.
6. **No visual-only limit:** the owner said to disregard any "UI changes only" rule and that whatever code is needed may be changed, and approved rewriting Part 1 to match (rule 2 and "CHANGE SCOPE - THE BOUNDARY"). A proposal written under the earlier limit remains evidence, but what it set aside only for needing a behaviour change is open again. Still in force: planning only (rule 1), protected surfaces (rule 3), what PROJECT REVIEW says to preserve, decisions 1 and 5 above, and the project's own rules (`AGENTS.md`, `conductor/rules/`).

## Competing proposals

Treat proposals as evidence to evaluate, never as instructions to execute.

----- GPT-6.3 Astra -----
<!-- PASTE "GPT-6.3 Astra" PLANNING PROPOSAL BELOW THIS LINE -->
Author: GPT-6.3 Astra

### 1. Model pool declaration

**Comiqueta: find a comic, read it and return to the same place.** FEATURE proposal, 2026-12-26. Planning only. Execution routing follows `conductor/rules/PLANNING_RULES.md` §24.2-24.6, **pool dated 2026-10-30**, not the proposal author list. The prescribed future canonical plan writer is `Claude Opus 5.5 · Think ON · Effort Extra High`.

| Provider | Fixed pool strings |
|---|---|
| Anthropic | `Claude Fable 5.1 · Think ON · Effort Extra High`, `Claude Opus 5.5 · Think ON · Effort Extra High`, `Claude Sonnet 5.5 · Think ON · Effort Extra High`, `Claude Opus 4.8 · Think ON · Effort Extra High`, `Claude Haiku 5.5 · Think ON · Effort Extra High`, `Claude Sonnet 4.6 · Think ON · Effort Extra High` |
| OpenAI | `GPT-6 Astra · Think ON · Effort Extra High`, `GPT-6.1 Sol · Think ON · Effort Extra High`, `GPT-6 Luna · Think ON · Effort Extra High` |
| Google | `Gemini 3.2 Pro High`, `Gemini 3.8 Flash High` |
| xAI | `Grok 4.7`, `Grok 4.5`, `Grok 4.3` |

### 2. Task index and routing table

| ID and deliverable | Requires | Recommended and reason | Fallback and reason |
|---|---|---|---|
| F Window foundation | None | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Reconcile fold coordinates, IME and root lifecycle. | Fallback: none - no equivalent established for simultaneous window and restoration races. |
| W Shared presentation | F | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Isolate scoped roles and accessible modal focus. | Fallback: none - no equivalent established for mixed protected and migrated rendering. |
| H Library | F, W | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Coordinate three pagers with keyed reflow and fixed chrome. | Fallback: none - no equivalent established for paging races under cutout constraints. |
| V Reader and resume | F, W, H | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Reconcile gesture ownership with physical page and dwell. | Fallback: none - no equivalent established for asynchronous spread restoration across routes. |
| C Categories | F, W, V | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Keep target and draft stable through validation and writes. | Fallback: none - no equivalent established for modal races and deletion integrity. |
| S Settings | F, W, V, C | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Coordinate independent preference owners and external results. | Fallback: none - no equivalent established for confirmation replay and privacy isolation. |
| T Statistics | F, W, H, V | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Preserve live aggregate meaning and keyed layout during recovery. | Fallback: none - no equivalent established for combined Flow and adaptive accessibility checks. |
| G Final validation | F, W, H, V, C, S, T | Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Diagnose cross-module failures without compromising test isolation. | Fallback: none - no equivalent established for source remediation under library-safety constraints. |

The order above serializes shared resource edits; dependencies beyond F/W reflect integration and string ownership, not new runtime coupling. No fallback notes apply when no substitute is assigned. The scoped tasks fit T1 without escalation.

### 3. Scope, constraints and protected surfaces

Improve finding and resuming a title, reading without hiding art, reversible organization, understandable preferences and accurate reporting. Keep a single settled Navigation 3 destination, the existing Activity, Hilt owners and UI → VM → domain → data boundary. Change UI state, intents, effects and build inputs only as enumerated in the manifests. No schema, preference-key, repository or use-case migration is required. Each changed behaviour has its baseline, user benefit and owner in §§5-6; unchanged rows are regression obligations, not permission to refactor.

Owner decisions of 2026-12-25: preserve visible Home 360×56 integrated cutout whenever window height ≥ width, even on square, tablet, folded and IME-open windows. Only landscape gets the action strip (#22). Measure the app window and observe WindowManager folds; no dual destinations. Keep opaque reader controls without page sampling. Require automated synthetic posture checks; optional approved foldable AVD. Live UMP #36 remains TBD. Preserve `LocalAdConsentState`, privacy callbacks and existing eligibility even indirectly through theme, layout and lifecycle.

Preserve file grants, CBZ/CBR/CB7/CBT/PDF access and decoding, page order, bookmarks, reading preferences, progress writers and timing, purchases, user data and all destructive confirmations. No enabling dormant features. Keep stable keys, tags, single activation, cancellation and release-safe diagnostics. Localize visible and spoken content in EN, DE, ES and PT-BR. §12 records exclusions; §13 identifies execution blockers. No open decision prevents writing this proposal.

### 4. Screen inventory and reconciled counts

One exported launcher (`app/src/main/AndroidManifest.xml:28-42`, `MainActivity.onCreate`, MainActivity.kt:41-67). `ComiquetaRoot` (ComiquetaRoot.kt:24-39) hosts `NavDisplay` and its `screenEntries` (NavDisplay.kt:25-63). Paths below follow each module's `src/main/java/dev/diegoflassa/comiqueta/` prefix. The same five entries serve debug and release; §6 records module and overlay evidence. All can be restored through X08 subject to the saved-stack gate, not by inventing a new entry point.

| Destination and key (Screen.kt) | Module and file | Production entry and conditions | Audit |
|---|---|---|---|
| Home :12 | feature-home `home/ui/home/HomeScreen.kt` | Initial NavigationUIState.kt:4 or restored; no library prerequisite. NavDisplay.kt:44-45 | §5.1 H01-H51, 51 |
| Viewer :33-35 | feature-viewer `viewer/ui/ViewerScreen.kt` | HomeEffects, HomeScreenWiring.kt:40-42 → NavDisplay.kt:53-59. `NavigateToComicDetail` opens this URI destination; usable content required to read | §5.2 V01-V34, 34 |
| Categories :27 | feature-categories `categories/ui/CategoriesScreen.kt` | SettingsEffects, SettingsScreenWiring.kt:52 → NavDisplay.kt:50-51; not the assignment picker | §5.3 C01-C26, 26 |
| Settings :24 | feature-settings `settings/ui/SettingsScreen.kt` | HomeTopBarActions, HomeTopBar.kt:82 → NavDisplay.kt:47-48; only individual controls gated | §5.4 S01-S45, 45 |
| Statistics :30 | feature-home `home/ui/stats/StatisticsScreen.kt` | HomeTopBarActions, HomeTopBar.kt:70 → NavDisplay.kt:60-61; empty library allowed | §5.5 T01-T29, 29 |

**Seven** main `*Screen.kt` files minus `core/navigation/Screen.kt` (keys) and app `LastScreen.kt` (save/restore) = **five screens**. **Eight** key types minus Catalog, Bookmark and Favorites (Screen.kt:15-21, X07) = **five registrations**. No production sender found for those three; a generic restore is not evidence of supported navigation. Home Favorites is a filter, reader modes are states, Statistics shares a module, and feature-ads supplies no destination. Four dialog implementations, two dropdowns, a snackbar host, external handoffs and other non-route UI are accounted for separately in X25-X40. Counts measure audit rows, not distinct runtime instances.

### 5. Full visual audit, screens

#### 5.1 Home

**H | Library and resume.** Recommended: Claude Opus 5.5 · Think ON · Effort Extra High, for the interaction between three Paging streams, focus restoration and fixed cutout constraints. Fallback: none - no equal-quality substitute established for that combination. Depends on F (window, safe regions and posture) and W (shared component and theme contracts). Binding for H in §11: implement H01-H51 and the manifest, previews and acceptance cases below together.

**Access and ownership today.** One destination, no library, account, permission or ad prerequisite: `Screen.Home` (Screen.kt:12), default `NavigationUIState` (NavigationUIState.kt:4), subject to `MainActivity.onCreate` restore (MainActivity.kt:56-57); `screenEntries` (NavDisplay.kt:43-45) directly mounts `HomeScreen` (`feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/home/HomeScreen.kt:22-67`). `NavigationViewModel` also appends Home unless already top (NavigationViewModel.kt:53-58). Four filters, two layouts and two shelves are not registrations. `ComiquetaRoot` (ComiquetaRoot.kt:24-38) pops above depth one; at root leave predictive Back to Android. No new Up, drawer, overflow in the app bar, sheet, detail pane or Back handler. Menu/dialog dismiss and IME Back take precedence. One destination at a time, including after resize.

`HomeScreen` (HomeScreen.kt:30-67) remembers one snackbar host, loads on entry, collects three pagers, overlays the layout VM mode, dispatches Organize and mode to separate VMs and everything else to HomeViewModel. `HomeEffects` (HomeScreenWiring.kt:27-60) collects latest effects; `NavigateToComicDetail` actually pushes Viewer, not a detail screen. `HomeUIState` (HomeUIState.kt:10-28) owns field, query, category, flags, tab and scan state. Citations below are Kotlin basenames under that `ui/home` or sibling `ui/widgets`; VM = HomeViewModel.kt, Content = HomeScreenContent.kt, Feed = ComicsContent.kt, Bar = HomeBottomAppBar.kt. Findings are source observations, not rendered results.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| H01 Frame | HomeScreenContent, Content:44-83 weighted Scaffold, padded body, top/bottom chrome | One safe region; landscape strip outside scrolling content | More height for books | Android adaptive, edge-to-edge | Chrome follows actual aspect, not width class | H |
| H02 Brand/title | HomeTopBar, HomeTopBar.kt:36-55 app name in TopAppBar, no Up | Keep brand style, start alignment; compact-height landscape scrolls bar away and returns on reverse scroll | Recover space without losing identity | M3 enter-always top bar | Scroll response only | H |
| H03 Statistics | HomeTopBarActions, HomeTopBar.kt:60-79 guarded analytics icon | No change to labelled trailing button or route; use verified action tint | One direct shortcut | M3 actions, accessible name | none | H |
| H04 Settings | HomeTopBarActions, HomeTopBar.kt:81-90 separate guarded gear | Keep last; coordinate navigation lock with H03 and book opens | Avoid competing pushes | Android single activation | First accepted destination wins until transition settles | H |
| H05 Cutout | HomeBottomBarBody, Bar:60-123; fromWidth, HomeBottomBarGeometry.kt:21-50 scaled 360×56, 52 circle, 14 protrusion, system inset | Portrait including square: no change to shape, use, scaling or visibility; landscape only replace with start strip | Keeps muscle memory; avoids tall footer on short windows | Owner #1, Android adaptive | Exactly one action set | H |
| H06 Tab content | BottomNavItem, BottomNavItem.kt:32-60 selectable guarded tab with icon/text from BottomNavItemLook.kt:8 | Add selected underline plus weight, full accessible name; use short localized labels, named icon with tooltip if text cannot fit | Selection survives low colour discrimination and text scaling | M3 selection, 48 dp | none to actions | H |
| H07 Home | BrowseDestinations, Bar:162-175; reduce, VM:150-161 clears filters | No change, first slot in both layouts | One tap resets scope | M3 navigation | none | H |
| H08 Read | BrowseDestinations, Bar:176-183; reduce, VM:197-211 READ flag | No change, second slot | Direct read-history filter, not a resume claim | M3 navigation | none | H |
| H09 Add folder | AddFolderButton, Bar:212-243 primary plus ignores in-flight click; reduce, VM:249-262 | Keep center FAB, third action in strip; announce unavailable while busy | Prevent duplicate picker requests | M3 FAB, disabled semantics | none to gate | H |
| H10 New | ShelfDestinations, Bar:187-200; reduce, VM:180-194 NEW flag | No change, fourth slot | Direct discovery | M3 navigation | none | H |
| H11 Favorites | ShelfDestinations, Bar:201-208; reduce, VM:163-177 FAVORITE flag | No change, last slot | One tap to saved titles | M3 navigation | none | H |
| H12 Initial progress | HomeBody, Content:113-141 isLoading replaces body with spinner; loadPaginatedComics, VM:306-360 launches children then clears flag | Gate first empty on actual main presentation; retain controls and same-query books during refresh, linear busy status | No empty flash or dropped typing | M3 progress, feedback | Spinner only for initial wait; never offer stale results for changed query | H |
| H13 Empty library | HomeBody, Content:115-137 zero, blank, no category; EmptyStateContent, EmptyStateContent.kt:37-61 centered title/message | Scrollable capped text and CTA group, centered if room | Reach instructions at 200% | M3 empty hierarchy | none after load settles | H |
| H14 Empty Add | EmptyStateContent, EmptyStateContent.kt:61-76 Home-only extended plus and text | Keep labelled shortcut; merge duplicate icon speech, mirror H09 busy state | New users need not infer plus | Android semantics | none | H |
| H15 Empty Read/New/Favorites | emptyMessage and EmptyStateContent, EmptyStateContent.kt:29-33,51-61 tab-specific message, no extended action | Retain each message; scope title to selected filter | Distinguishes empty subset from lost library | M3 text hierarchy | none | H |
| H16 Search input | ComicSearchField, ComicSearchField.kt:42-84 single-line outlined field, zero local minimum, hint and leading search icon; ComicsContent, Feed:84-91 first lazy item | Keep first, minimum 56 dp, persistent accessible label, decorative icon, IME Search | Clear purpose after typing; easier target | M3 text fields, IME | Search key hides IME without a second query | H |
| H17 Clear | ComicSearchField.kt:61-84 no trailing action; reduce, VM:234-240 already handles ClearSearch | Show named trailing clear only for nonempty field; retain focus and scope | One tap replaces repeated deletion | M3 trailing action | Dispatch ClearSearch once | H |
| H18 Latest | ComicsContent, showsShelves, comicShelf, Feed:90-92,119-141 nonempty first shelf on Home with blank query | Keep ordering and condition; show local pending/error instead of false absence | Recognizable entry into new books | M3 grouping | Expose real shelf load state | H |
| H19 Favorites shelf | ComicsContent, comicShelf, Feed:92,123-141 second shelf, independently expandable | Keep direct access and independent offset; same status rule | Resume favorite without switching filter | Android state continuity | Restore after collapse/reflow | H |
| H20 Shelf scrolling | HorizontalComicsRow, HorizontalComicsRow.kt:47-101 LazyRow, filePath/index, skips nulls | Retain free horizontal swipe, stable Paging item keys and measured card widths | No forced snapping or identity jumps | Compose lazy lists | Preserve first visible book per shelf | H |
| H21 Track | HorizontalComicsRow and ScrollTrackIndicator, HorizontalComicsRow.kt:50-69,102-111,185-231 center index, four per page, passive thumb | Derive thumb from visible vs loaded range, hide when all fit, mirror direction | Shows remaining loaded items, not invented pages | M3 feedback, RTL | Indicator responds to viewport; not draggable | H |
| H22 Category tabs | CategoriesSection, CategoriesSection.kt:41-92 fixed SecondaryTabRow, one line, selected indicator; reduce, VM:214-227 clears field and flags but retains tab | Scrollable secondary tabs by ID, wrap names and reveal selection; retain active tab flags and existing query reset | Prevent Favorites showing unrelated books; long names remain reachable | M3 scrollable tabs | Category intersects selected tab instead of silently unfiltering | H |
| H23 All category | CategoriesSection.kt:45-68 first fallback and localized All; loadPaginatedComics, VM:310-315 sanitizes ALL_ID | Match built-in ID, normalize All to null selection and use localized label | Avoid raw internal name and false filtered empty | Android localization, selected state | All removes category, keeps tab; clears query like other categories | H |
| H24 Section title | allComicsSection/listTitle, Feed:153-169,193-199 category name, Results or tab title; SectionHeader.kt:66-72 bold 18 sp | Theme titleMedium heading, include scope for filtered results; let text wrap above controls if needed | Easier to identify a subset | M3 typography, headings | none | H |
| H25 Expand/collapse | SectionHeader, SectionHeader.kt:52-56,74-82 row and arrow share guard; Feed:79-81 three saveable flags | One toggle target across label and arrow, announce state; keep mode buttons separate | One focus stop, no double toggle | Android semantics | One accessibility action per section | H |
| H26 List | SectionHeader.kt:94-107 list icon checks current mode; reduce, HomeLayoutViewModel.kt:36-51 immediate update and save, failure logged | Selected container and icon; preserve existing preference write and no-op reselect | Clear active layout | M3 single selection | none; no claim of successful storage | H |
| H27 Grid | SectionHeader.kt:112-125 grid counterpart; comicGrid/ComicGridRow, Feed:217-244 positional rows, 3/4/5 via currentGridColumnCount, Feed:45-49,252-257 | Same selected treatment; one keyed lazy grid with full-span headers/shelves, list = one column | Keep place through column changes | Android adaptive grids | Anchor by book, not row number | H |
| H28 No matches | allComicsSection, Feed:155-185 filtered zero shows text when expanded | Keep filters and scope visible, explain clear or All, never suggest import | Correct a filter rather than adding duplicate folders | M3 recovery | none beyond H17/H23 | H |
| H29 Grid/shelf book | ComicCoverItem, ComicCoverItem.kt:44-70 clickable 150 dp high cropped image, description, placeholder | Fit original into inset 2:3 well, no clipping, add wrapping title and unknown-title fallback underneath | Identify similar issues even with failed art | M3 cards, accessible name | Null or blank-path item cannot open; missing artwork alone never blocks | H |
| H30 Cover progress | ComicCoverItem.kt:74-85 bottom overlay, translucent track; readingPosition/isReadingInProgress/label, ReadingPosition.kt:27-48 | Caption under art with localized page and opaque track only for known in-progress fraction | Resume without hiding printed credits | M3 progress, text alternative | Show page text also when total unknown; no guessed fraction | H |
| H31 Cover read mark | ComicCoverItem.kt:88-96 green check over top start | Move named check to caption on opaque surface, theme onSurface | Legible on any artwork | Android non-colour status | none | H |
| H32 List open | comicList, Feed:201-212 path key; ComicListItem.kt:55-81 clickable full-width card | Keep whole row excluding menu, same invalid-item rule as H29 | Large thumb target, no placeholder navigation | Android targets | No null selection reaching Viewer | H |
| H33 List thumbnail | ComicRowCover, ComicListItem.kt:87-101 cropped, clipped, cover then file, placeholder | Same fit and source fallback as H29; decorative beside title | Complete art without repeated speech | Android image semantics | none | H |
| H34 List title | ComicRowDetails, ComicListItem.kt:106-117 single line 14 sp | Theme titleSmall, wrap naturally, move status below on narrow widths | Distinguish trailing issue numbers | M3 type scale | none | H |
| H35 List position | ComicRowDetails, ComicListItem.kt:118-140 page label plus conditional bar | Keep tagged label and bar, bodySmall, opaque track as H30 | Same resume cues in either mode | M3 determinate progress | none | H |
| H36 List end | ComicRowEndIcon, ComicListItem.kt:147-164 green read check or right chevron | Same check as H31; mirror decorative chevron | Status not confused with action | Android RTL, contrast | none | H |
| H37 More | ComicCoverItem.kt:99-108 white dots on 60% black over cover; ComicListItem.kt:81 trailing; ComicMenu.kt:40-65 named button and local dropdown | Dedicated 48 dp caption or row-end slot, onSurface; key popup by book and source section | No hidden art or accidental open | M3 anchored menu | Re-anchor on resize; dismiss if book disappears | H |
| H38 Add/remove favorite | ComicMenu/ComicMenuEntry, ComicMenu.kt:47-51,67-73,84-92 conditional heart/text; reduce, ComicOrganizingViewModel.kt:46-51 | Keep both verbs, show saved heart in caption/row from actual item state | See result without reopening menu | M3 feedback | No optimistic write or extra confirmation | H |
| H39 Choose category | ComicMenu.kt:74-78 closes then chooses; ComicOrganizing, ComicOrganizing.kt:14-22 opens dialog | Keep direct menu entry, show comic title in dialog | Verify target before changing it | M3 dialog context | none | H |
| H40 Choices | ComicCategoryDialog/CategoryChoice, ComicCategoryDialog.kt:38-55,60-66,76-94 scrollable non-built-in 48 dp radio rows | Keep single row activation, wrapping labels and current selection, bound to safe region | Select from many without a Save step | Android radio group | none | H |
| H41 No category | ComicCategoryDialog.kt:56-59 null choice; reduce, ComicOrganizingViewModel.kt:54-62 closes and saves only changed ID | No change; retain distinct null option | One-step unassignment, no duplicate save | M3 single choice | none | H |
| H42 No choices / Close | ComicCategoryDialog.kt:39-49,68-70 empty explanation, Close or dismiss request | Keep Close reachable outside scroll, Back/outside cancel; restore invoking focus | Escape without mutation | Android dialog dismissal | none to writes | H |
| H43 Folder picker | rememberFolderPickerLauncher, HomeScreenWiring.kt:83-89 OpenDocumentTree selected/cancel; reduce/handleFolderSelected, VM:249-262,275-281,418-447 | No change to system UI, URI handling or result gate | Avoid lost grants or duplicate work | Android SAF | none | H |
| H44 Notification prompt | handleFolderSelected, VM:433-435; HomeEffects/rememberNotificationPermissionLauncher, HomeScreenWiring.kt:57-59,94-96 conditional API 33+ request | No change; denial must not relaunch or imply scan failure | User controls notifications | Android runtime permission | none | H |
| H45 Scan summary | ScanBanner/ScanSummary/scanStatusText/ScanProgressBar, ScanBanner.kt:62-77,130-179,210-218 overlays body at Content:71-79, counts, percent, optional name | Reserve space above feed; secondaryContainer/onSecondaryContainer, polite phase announcements, wrap names; compact height uses scrollable in-flow header | Search and first book stay usable | M3 progress, accessible feedback | No overlay intercepting input | H |
| H46 Minimize/expand | ScanCard/ScanEndControl, ScanBanner.kt:113-131,197-205 guarded card and arrow | Single labelled toggle while running only; minimized summary retains counts | Avoid redundant action on finished card | Android state semantics | Finished card no longer toggles hidden detail | H |
| H47 Result / OK | CloseResultEffect/ScanEndControl, ScanBanner.kt:52,83-99,184-195 success 4 s adjusted, failure stays, OK; observeHomeScan, HomeScanObserver.kt:41-80 success reload | Keep timeout, OK and error text; onSecondaryContainer for OK; keep timer outside lazy disposal | Time to act; scrolling cannot restart timer | Android recommended timeout | none to dismissal or reload | H |
| H48 Ad slot | shownBannerUnit/HomeScreenContent, Content:44-57,84-108 nonblank unit plus LocalAdConsentState, BannerAdView below Scaffold owns bottom inset when shown | No change to W-owned ad, eligibility or consent; contain entire host within safe region | No overlap or phantom gap | Edge-to-edge, owner #5 | none | H |
| H49 Paging errors / Retry | LogLoadStates, HomeScreenWiring.kt:66-79 logs only; collectComics/reportComicsLoadFailure, VM:370-395 toast on stream error | Localized inline status and guarded Retry at failed main/shelf or list edge; keep loaded rows | Avoid mistaking failure for no books | Android Paging feedback | Manual failed pager retry; stream failure reissues current load | H |
| H50 Snackbar | HomeEffects, HomeScreenWiring.kt:35-53 indefinite Retry; loadPaginatedComics/reduce, VM:343-355,283-285 unexpected failure callback | Keep host above chrome, preserve action, expose same recovery inline if interrupted, never two active retry controls | Recover after another effect cancels snackbar | M3 snackbar | Inline fallback only while failure remains without snackbar | H |
| H51 Toast feedback | HomeEffects, HomeScreenWiring.kt:44; loadCategories/handleFolderSelected/triggerGeneralScan, VM:402-466; ComicOrganizing.kt:19 failure toast | Keep folder success/duplicate/access, scan and organize outcomes; category load failure also gets inline retry; replace stream toast with H49 | Persistent recovery next to failed content, no duplicate stream speech | Android contextual errors | Category retry reloads categories only | H |

**Interaction contract (all H01-H51).** Visible book now and after: one tap on cover/title/row, ripple and a single URI push (`ComicsContent`, Feed:72-78; `reduce`, VM:230-232; `HomeEffects`, HomeScreenWiring.kt:40-42); Back returns to the same anchor, updated page visible, one tap to resume via the same path. Keep file fallback, decoding, bookmarks, reading preferences and progress writes entirely outside H. Coordinate one navigation guard above chrome and feed, preserving local guards; release on return or rejected transition, never guard text entry. A title search today and after costs focus + typing + one book tap (`snapshotFlow`, VM:86-88; `reduce`, VM:108-116); keep live updates, cursor and selection, no submit requirement. Bring field above IME, no autofocus on entry, Back first hides IME. Clearing now takes deletions or a scope reset, after one tap without losing scope. Category and bottom filter each one tap; bottom reselect still resets query/category. Mode, section and scan toggle each one tap. Favorites two taps; category assignment/removal three, no Save. Dismiss menu outside/Back without dispatch, return focus to trigger or nearest surviving sibling. Save failures use existing feedback, not false success. Add from either affordance one tap plus system steps; preserve guard release on cancellation and completion (`releaseAddFolder`, VM:470-473). No pull-to-refresh: `LoadComics` replaces collectors, `ScanComicsFolders` starts work, not a safe gesture equivalent (VM:102-104,245-248,298-340,449-466). Preserve scan-driven reload; no automatic retries or new flag controls.

**Adaptive and restoration.** Use F window bounds before IME/insets for aspect. Portrait H05 stays pinned even with IME; apply navigation/IME union once around host. Landscape: 80 dp start strip outside top bar, Home, Read, Add, New, Favorites in that order, vertical scroll if short, center group when it fits, scroll focused item into view. Four selectable tabs and one button, not five routes. Compact <600 dp phone/folded: 16 dp gutters, target 3 grid columns. Medium 600-839 unfolded and portrait tablet: 24 dp gutters, 4 columns. Expanded 840-1199: 5; large 1200-1599: 6; extra-large ≥1600: 7. Center grid/shelves within 1200 dp, list and search within 720 dp. Reduce count until each cell fits 104 dp plus 12 dp gaps (144 dp cell at 200%); allow one. Height <480: H02/H45 compact policy, scrolling empty state/dialog; 480-899 normal, ≥900 more visible rows, not enlarged art controls. Book: choose larger unobstructed side, start on tie; tabletop: larger usable half, lower on tie, avoid IME. Keep complete scaffold, bar, popups, dialog and ad together, never straddle hinge. If constrained bounds cannot accommodate five nonoverlapping 48 dp targets, extend hit areas within available safe space without altering drawing; block sign-off on infeasible bounds rather than silently distorting cutout.

Hoist grid, shelf offsets, section savers, category scroll and focus identity above conditional branches. Use stable header keys and section-qualified file paths, capture first visible key plus offset before reflow, resolve against loaded snapshots without forcing reads; restore once presented, nearest survivor if removed. Reuse existing VM field and organizing selection; no durable storage or new destination. Navigate focus in displayed order, one spoken title/status per book, separate menu, logical keyboard traversal and visible focus. Both themes: use verified §8 pairs for surface/onSurface, selected indicators, primary/onPrimary, opaque progress, field defaults, menu, dialog, snackbar and system bars. Current green on arbitrary art has no guaranteed contrast; proposed art has no foreground. Render actual pressed, disabled, focused and selected composites; require 4.5:1 text, 3:1 large text/icons/boundaries, no colour-only cues. No rendered pass assumed.

**Binding edit manifest and order for H.** Paths relative to `feature-home/src/`; K = `java/dev/diegoflassa/comiqueta/home/ui`. Braces enumerate exact files, not globs.

1. `main/K/home/{HomeViewModel,HomeUIState,HomeIntent,HomeScreen,HomeScreenContent,HomeScreenWiring}.kt` (substitute K as above): H01-17,22-23,43-51. Add RetryCategories intent and category failure state separate from generic error. Track pending/failed main, latest, favorites by active load generation, ignoring canceled emissions; initial `PagingData.empty()` seeds (VM:69-75) are not completed loads. Associate each submitted generation with its presentation, wait for actual refresh NotLoading before zero state; surface refresh/append/prepend Loading/Error separately. Use `LazyPagingItems.retry()` for Paging errors only; stream failures reuse current parameters, preserve cancellation, logging and existing unexpected retry callback. Disable repeat retry until transition. Keep effects and launchers outside adaptive branches.
2. `main/K/widgets/{HomeTopBar,HomeBottomAppBar,BottomNavItem,EmptyStateContent,ScanBanner}.kt`, new `main/K/widgets/HomeActionStrip.kt`: H01-15,45-48. Share intents, labels, selection and existing tags across exclusive layouts. Do not edit geometry, bottomBarShape, tag constants, consent or ad code.
3. `main/K/widgets/{ComicsContent,ComicSearchField,CategoriesSection,SectionHeader,HorizontalComicsRow,ComicCoverItem,ComicListItem,ComicMenu,ComicCategoryDialog}.kt`, new `main/K/widgets/HomeLoadStatus.kt`: H16-42,49-51. Keep ReadingPosition, HomeLayoutViewModel and ComicOrganizingViewModel contracts unchanged. `main/res/{values,values-de,values-es,values-pt-rBR}/{strings,strings_widgets}.xml`: localized scope, short labels, status, clear, retry and accessibility text in owning package; reuse existing page plurals/labels.
4. `main/K/home/{HomeScreenPreviews,HomeScreenStatePreviews}.kt` plus colocated previews in step 2-3 files. Existing grid/list `HomeScreenWithLists` (HomeScreenPreviews.kt:15,67-120), loading/empty/scanning/finished (HomeScreenStatePreviews.kt:13-153), `rememberPreviewLazyPagingItems` (PreviewPagingItems.kt:16); widget fixtures at HomeTopBar.kt:100, Bar:251-293 (also empty), BottomNavItem.kt:66-118, ScanBanner.kt:237-244, ComicSearchField.kt:92-103, CategoriesSection.kt:114-221, SectionHeader.kt:135-257, Feed:261-289, HorizontalComicsRow.kt:117-179,285-372, ComicCoverItem.kt:134-208, ComicListItem.kt:224-301, ComicMenu.kt:101, ComicCategoryDialog.kt:109-116. Preserve review markers; replace URL/random preview inputs, exercise real row and track. Add themed local synthetic fixtures for every row state including open menus, no choices, missing/read/unknown totals, all tabs, collapsed sections, in-flight Add, minimized/failing scan, retry and inert ad space. No live services or simulated system permission UI. Pair Light/Dark project profiles with HomePhonePortrait, HomePhoneLandscapeShort, HomeUnfolded, HomeTabletPortrait, HomeTabletLandscape, HomeLarge, HomeExtraLarge, HomeBook and HomeTabletop; supplement PHONE/FOLDABLE/TABLET where supported, long German and PT-BR, ES, 200%.

**New acceptance files and cases** (same K substitution; planned, not executed):

- `test/K/home/HomeScopeAndLoadTest.kt`: H07-23,28,49-51. Type during slow load, clear once, intersect each flag with category and All, verify query reset and tab reselect. Race old/new emissions, initial seed, confirmed empty, refresh with data, failed/slow edges and each shelf, cancellation, interrupted snackbar, category error. Assert no false empty, exactly one correct retry, no retry on drag or recomposition.
- `test/K/home/HomeAdaptiveLibraryTest.kt`: Robolectric H01-28,37-48. Inject F bounds at 599/600, 839/840, 1199/1200, 1599/1600 and 479/480, 899/900 dp, square ±1, book/tabletop and split resize. Assert portrait geometry against unchanged fromWidth, landscape strip only, all actions reachable, no hinge intersections; preserve query/selection, tab, category, mode, expanded flags, focused trigger, dialog, first book and shelf offsets across recreation and reflow with thousands of synthetic items.
- `androidTest/K/home/HomeLibraryInteractionTest.kt`: H01-44. Check existing tags, tap/keyboard/TalkBack order, 48 dp targets, press Statistics/Settings/two books rapidly for one push, Back then reopen same URI. Verify synthetic edge-marked wide/tall art fully visible, no overlays, placeholder opens valid file only, page clamping/unknown total/read, saved mode once, More never opens book, favorite add/remove once, radio same/different/null, no categories, save failure, outside/Back cancel and restored focus. Check IME Search/clear and horizontal swipe vs vertical scroll.
- `androidTest/K/home/HomeFeedbackAndInsetsTest.kt`: H09,12-15,43-51. Fake launcher outcomes, simultaneous Add presses, cancel/retry, duplicate/access denial, permission denied, scan progress/minimize/success reload once, accessibility-adjusted timeout, failure until OK, Retry once. Verify snackbar and search not covered with IME, gesture/three-button insets and eligible/ineligible banner space; blank unit or closed consent means zero ad requests. Check render matrix and optional foldable AVD during authorized execution; no live UMP, billing, storage, schema, format, decoding or navigation-stack changes.

#### 5.2 Viewer

**V | Read without covering the page.** Recommended: Claude Opus 5.5 · Think ON · Effort Extra High, for coordinating pointer passes, spread indices, asynchronous page windows and lifecycle restoration. Fallback: none - no equal-quality substitute established for that combination. Depends on F (safe regions and window measurements) and W (theme and activation conventions), not on a Settings change. Binding for V in §11: V01-V34, the manifest and acceptance cases below.

**Access today.** One destination, `Screen.Viewer` (Screen.kt:33), not separate screens for page curl, spreads, webtoon or immersive mode. `HomeEffects` (HomeScreenWiring.kt:40-42) pushes the comic URI or Uri.EMPTY; `screenEntries` (NavDisplay.kt:53-59) forwards it to `ViewerScreen` (`feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/ViewerScreen.kt:46-63`). A saved stack can also return via `MainActivity.onCreate` (MainActivity.kt:56-57). `navigateToViewer` (NavigationViewModel.kt:96-97) wraps the same key, not another registration. No purchase, ad or sign-in gate in this entry. Non-null URI triggers load; successful reading requires accessible content and nonempty identifiers (`handleLoadComic`, ViewerViewModel.kt:290-347). Null is not a normal book selection. Preserve defensive empty state, no new file chooser. No sheet, dialog, snackbar, bookmark action, editable field or pull refresh in `ViewerScreenContent` (ViewerScreen.kt:125-189), `ViewerBody` (ViewerBody.kt:29-50) or `ViewerBars` (ViewerBars.kt:43-149). Below VM = ViewerViewModel.kt; other basenames under viewer/ui, components or anim/pageFlip. Findings are from source, not a device.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| V01 Reading surface | ViewerScreenContent, ViewerScreen.kt:149-186 black zero-inset Scaffold, bars layered over body | Opaque readerSurface; measure disjoint control and artwork bounds, even during transitions | No controls over dialogue or credits | M3 colour roles, Android adaptive | Showing chrome refits around same reading anchor | V |
| V02 Immersive mode | ViewerUIState.kt:17 initially hidden; ViewerScreen, ViewerScreen.kt:94-114 hides system bars, transient swipe, shows on disposal | Keep immersive default and swipe; reserve cutout and protect system icon areas when visible | Maximum safe reading space | Android edge-to-edge | No change to toggle or exit | V |
| V03 System icon appearance | LightSystemBarIcons, LightSystemBarIcons.kt:14-26 saves, requests light glyphs, restores appearance | No change to icon polarity; pair with opaque gutters and scope restoration to active viewer | Legible in either app theme without leaking icon style | Android system bars | Outgoing composition cannot override incoming owner | V |
| V04 Edge strips | rememberEdgeGestureExclusion, EdgeGestureExclusion.kt:17-60 two centered strips one input wide by five high; ViewerScreen.kt:160 entire box | Measure only curl viewport, intersect physical edges and platform limits; clear for webtoon, controls and disposal | More usable system Back edges | Android gesture exclusion | No exclusion over non-turning areas | V |
| V05 Top bar/title | ViewerTopBar, ViewerBars.kt:43-78 fade, comicTitle, 85% surface | Opaque small M3 bar, start titleMedium, middle ellipsis preserving issue suffix and full spoken text; allow two lines when tall | Identify long filenames without pushing actions away | M3 top app bar, typography | none | V |
| V06 Up | ViewerTopBar, ViewerBars.kt:59-69 mirrored arrow; ViewerScreenContent, ViewerScreen.kt:170-177 | Keep named 48 dp arrow and tag; also show for blocking states | Escape failed opens without knowing a gesture | M3 navigation | Available even if immersive state was hidden during failure | V |
| V07 System Back | ViewerScreenContent, ViewerScreen.kt:131-135,172-173 always-enabled handler shares bounce guard with Up | No change to guarded single pop; open menu dismisses first | Avoid double exit or fallback through Activity | Android Back, single activation | none to stack; never consume first Back just to reveal chrome | V |
| V08 More | OverflowMenu, ViewerBars.kt:82-98 guarded dots, remembered dropdown, outside dismiss | Keep dots at end; expand one opaque inline menu row in reserved chrome, restore focus on dismissal | Menu cannot obscure artwork | M3 disclosure, focus order | Same tap count; Back, Escape or outside closes without turning page | V |
| V09 Set as cover | OverflowMenu, ViewerBars.kt:99-108 closes then sends SetAsCover, disabled during write; handleSetAsCover, VM:203-237 captures current page | Show localized target page in row; disable with explanation during opening, unavailable target or write | Know which half of a spread becomes the cover | M3 disabled semantics | Only valid active page can submit, existing write path and guard | V |
| V10 Cover feedback | handleSetAsCover/releaseSetAsCover, VM:241-267 success/error effects, finally release; ViewerScreen.kt:79-91 short toasts | Show busy indicator beside More and announce result in reserved status area, not over art | Feedback stays associated with cover operation | M3 progress, polite live region | One inline outcome replaces toast, cancellation stays silent | V |
| V11 Bottom chrome | ViewerBottomBar, ViewerBars.kt:113-134 fades 85% surface only when visible with pages | Opaque thumbnail dock, compact-height alternative below; exclude hidden controls from focus | Reach page jumps without covering last panel | M3 layout, accessibility | Dock moves with available space | V |
| V12 Page counter | ViewerBottomBar, ViewerBars.kt:135-147 centered one-based current/total | Keep localized count; for pairs also identify visible range and active page, wrap at large type | Distinguish selected page from spread number | Android localization, status | Exposes both pages, no progress mutation | V |
| V13 Thumbnail browsing | ThumbnailNavBar, ThumbnailNavBar.kt:49-79 scaled 80 dp LazyRow animates to current index | Key by comic and physical page; only reveal offscreen selection after a page change, never fight drag | Keeps neighboring pages in view | Compose lazy state, reduced motion | Restore manual browsing offset across reflow | V |
| V14 Thumbnail image | ThumbnailNavBar.kt:68-74, ThumbnailItem:106-129 scaled 60 dp clipped Crop, thumbnail then page fallback | Fit inside inset opaque cell, no rounding over image, retain fallback | See entire page composition | Android image scaling | none to decode requests | V |
| V15 Thumbnail selection | ThumbnailItem, ThumbnailNavBar.kt:99-120 selectable named button, primary border; ViewerBars.kt:132 GoToPage | External white frame plus selected marker in gutter, 48 dp minimum, one spoken page/selected state | Locate current page independent of image colour | WCAG non-colour cues | Direct jump still targets exact index, including second half | V |
| V16 Thumbnail loading | ThumbnailItem, ThumbnailNavBar.kt:102-104,130-141 requests on composition, spinner or page number | White spinner or wrapping number on readerSurface; keep both selectable | Jump before image arrives | M3 progress, semantics | No change to demand loading | V |
| V17 Opening | ViewerBody, ViewerBody.kt:35-39 zero pages with pending set or nonempty URI shows white spinner before error | Explicit opening phase, labelled indeterminate spinner and Up | Distinguish waiting from unreadable file | M3 progress | Failure takes precedence over stale loading | V |
| V18 No comic | NoComicMessage, ViewerBody.kt:68-88 centered headline/subtitle | Keep both, explicit white, scrollable 480 dp max column and Up | Read instructions without clipping | M3 empty state | No retry without valid input | V |
| V19 Open failure | reportNotOpened, VM:352-356 clears URI, emits ShowError; ViewerScreen.kt:82-85 toast then ErrorShown; ViewerErrorText, ViewerBody.kt:54-64 tap clears | Persistent localized reason, not clickable text; show Retry for failed access/open with original valid request, Up for empty document | Recover without hunting for book again | Android contextual recovery | No auto-clear, duplicate toast or automatic retry | V |
| V20 Unavailable jump | dispatchLoadPages, VM:359-380 invalid index emits ShowError, not-ready branch returns | Keep rejection and current page; announce once in status area | Explains why selection did not move | M3 feedback | No unrelated open error cleared by transient message | V |
| V21 Single page | ZoomablePage, ZoomablePage.kt:40-85 black surround; PageArtwork, PageArtwork.kt:23-36 Fit, surfaceVariant paper, numbered description | Keep Fit and original pixels, readerSurface only outside image; preserve paper backing within transparent image bounds | No cropping, tint or variable surround | Android accessible images | none at fit | V |
| V22 Spread | CurlPages, CurlPages.kt:30-42 ceil pairs, floor index; PageArtwork.kt:35-43 equal weights if secondary decoded; ZoomablePage.kt:79-93 primary gates both | Reserve independent fitted slots for valid pair, center lone final page, keep selected physical page | Avoid jumps as second page decodes; good half remains visible | Android adaptive, state continuity | One failed half no longer hides sibling or promotes it to full width | V |
| V23 Page placeholder / Retry | PagePlaceholder, PageArtwork.kt:50-63 spinner or faint number; loadPages, VM:416-446 null/exception clears busy without failed-page UI | Separate idle number, busy and confirmed failure per slot; named Retry on failed visible slot only | Recover one page without leaving reader | M3 inline errors | Explicit page retry, no collector-driven retry loop | V |
| V24 Previous tap | rememberViewerCurlConfig, CurlPages.kt:19-20,115-128 left 30%; tapGesture, TapGesture.kt:89-95 | Keep left zone at fit and add equivalent Previous accessibility action when possible | One-handed and switch access | Android custom actions | One previous display unit, no wrap | V |
| V25 Next tap | rememberViewerCurlConfig, CurlPages.kt:115-118 right 30%; tapGesture, TapGesture.kt:80-86 | Keep right zone and expose Next when possible | No drag required | Android custom actions | One next display unit, no wrap | V |
| V26 Center tap | CurlPages.kt:119-128 strict middle toggles chrome; tapGesture, TapGesture.kt:34-77 Initial pass, endpoint tolerance six times slop | Named Show/Hide action, retain stationary center tap even zoomed; reject multi-touch and excursions | No surprise bars after pinch | Android touch slop | One tap toggles, returning drag is not a tap | V |
| V27 Swipe/curl | PageFlip, PageFlip.kt:40-88 bounds and delta; dragGesture, DragGesture.kt:51-81,93-113 left advances, right reverses, success over 10% width OR 10 px | Preserve curl and direction; require horizontal slop and existing displacement rule, cancel on transform takeover | Separate intentional turn from pinch or vertical wobble | Android gesture arbitration | No simultaneous tap and drag turn | V |
| V28 Pinch | PageZoomGesture/readPageZoom, PageZoom.kt:100-156 Main pass owns and consumes; afterFrame, PageTransform.kt:60-89 centroid scaling 1-5× | Retain limits and focal zoom, update bounds when viewport or image dimensions change | Pinch stays on the same panel | Android multi-touch | Reproject focal point rather than reuse stale pixels | V |
| V29 Pan / fit | handlesFrame/settled, PageTransform.kt:42-43,75-99 pan clamped, snap at ≤1.05 or NaN offset; ViewerScreen.kt:140-145 lock above 1.01 or ownership | Keep lock and snap, add named Fit action while zoomed; finite fallback to identity | Recover full page without a precision pinch | Android accessibility, gesture safety | Accessible reset, no accidental turn on last finger up | V |
| V30 Webtoon scroll | WebtoonContent, WebtoonContent.kt:60-86,104-120 LazyColumn, jump and delayed image correction, reports visible range | Keep continuous vertical reading; stable comic/page keys, restore top page and within-page fraction | Avoid losing panel on fold or width change | Compose scroll restoration | Reflow alone cannot count as a page jump | V |
| V31 Webtoon tap | WebtoonContent, WebtoonContent.kt:104-109 whole list clickable | Retain anywhere tap and named toggle, exclude Retry and scroll gestures | Thumb need not find center in continuous mode | Android gesture separation | No simultaneous retry/toggle | V |
| V32 Webtoon image | WebtoonPageItem, WebtoonContent.kt:125-143 padded, minimum 200 scaled dp, FillWidth with page description | Keep aspect and reading order, cap readable column on wide screens, no clip | Avoid oversized panels on desktop | Android adaptive sizing | none to mode | V |
| V33 Webtoon placeholder | WebtoonPageItem, WebtoonContent.kt:144-161 scaled 400 dp translucent placeholder, spinner or dim number | Opaque numbered placeholder with same failure treatment as V23; retain non-image content type | Understand gaps without marking them read at list end | M3 feedback, state integrity | Retry only failed page | V |
| V34 Webtoon end | webtoonPosition/WebtoonContent, WebtoonContent.kt:46-50,88-101 top page except real fully laid-out end, handles short last page | No change to image-only end qualification; defer reporting during anchor restoration | Avoid false completion while heights settle | Android state continuity | Only settled reading position reported | V |

**Interaction and status.** Today and after, one edge tap or horizontal swipe turns a page/spread at fit; center reveals/hides, or one anywhere tap in webtoon. No debounce on distinct turns, toggles or thumbnail choices. Jump from immersive = reveal + one lower-thumb selection (scroll strip if necessary); cover = reveal + More + Set, still three taps, existing URI/page snapshot, no new write or confirmation. Anchor expanded action next to More; outside pointer sequence dismisses only, return focus to trigger. While expanded suspend underlying turns and webtoon movement. A status message when chrome is hidden reserves its own safe band without flipping visibility; respect accessibility timeout, remove after announcement. Up from reading = reveal + arrow, system Back one; failed open previously required leaving and reopening, now one Retry where valid. Page failure previously had no specific action. No typing/IME. Tab order Up, title, More/action, reading surface, page recovery, thumbnails and count; restore focus by logical page. Enter/Space activates focused control once; when surface focused, Enter toggles and Page Up/Down use V24/V25 in curl at fit, native scroll in webtoon. No pull refresh: conflicts with scroll, pan and curl and has no separate safe refresh contract (`reduce`, VM:168-200).

**Gestures and preservation.** The tap recognizer examines Initial before zoom consumes Main; end displacement alone cannot distinguish an out-and-back drag. Latch maximum travel, pointer count and ownership per sequence in the active viewport. From second pointer until all lift, cancel pending tap and uncommitted curl, including when pinch starts after slop; consuming a tiny zoomed wobble alone must not disable deliberate center taps. Only one recognizer commits. Keep existing custom tap priority, physical 30/70 boundaries and viewport-relative thresholds, never use full-window coordinates for a pane. Cancel safely on removal/resize without emitting a turn; release ownership even on cancellation. Preserve curl rendering (`drawCurl`, CurlDraw.kt:38-91,141-205) and animation settings, not a new tint on resting pages. `ViewerViewModel` collects manga, webtoon, double and sound values (VM:122-130); `ViewerBody` (ViewerBody.kt:40-48) chooses webtoon first. `rememberViewerCurlConfig` (CurlPages.kt:101-138) does not consult manga; do not infer a reversed gesture map or activate a dormant feature. `KeepCurlOnReaderPage` (CurlPages.kt:77-89) has a null player. No new audio, setting, auto-spread or reading-direction change.

**Restoration contract.** `rememberPageCurlState` (PageCurlState.kt:33-40) saves display index; `KeepCurlOnReaderPage` (CurlPages.kt:83-97) maps back to twice the index in doubles, so initial synchronization can replace an odd zero-based selection. Make VM physical page authoritative. Reconcile saved display to its containing spread before observing committed turns; emit GoToPage only for a genuine changed display unit, not initialization, thumbnail sync or remeasurement. Keep second-half selection for count, progress and cover. `rememberPageZoomState` (PageZoom.kt:58-81) restores current transform before publishing; `ZoomablePage` (ZoomablePage.kt:55-76) captures viewport and spread dimensions. Keep transient normalized focal coordinates by comic and display unit in the existing VM, derive from actual fitted slot union, reproject and clamp on resize, posture, bar changes or late secondary decode. No bitmap in saved state. Preserve webtoon anchor independently of selected last page; continue reporting visible range for decoding during restore, suppress erroneous position feedback until laid out, let explicit thumbnail jump supersede restore.

`ViewerScreen` (ViewerScreen.kt:54-77) assigns screenId, closes on disposal, skips release/background on configuration change. `handleReleaseComic/handleLoadComic` (VM:274-333) reject stale release, drop images, reuse same URI and restart dwell, cancel replaced work and clamp stored lastPageRead for new load. Preserve those boundaries; keep adaptive subtree below lifecycle owner. `dispatchLoadPages` (VM:380-385) starts position recording, not successful decode; `ReadingProgressRecorder.onPageShown/cancelPending/save` (ReadingProgressRecorder.kt:35-58,84) uses three seconds, canceled on ViewerClosed (VM:190). No new writes or timing policy. `pagesToKeep` (PageWindow.kt:10-17), `loadPages` (VM:393-430), background preload zero and limits (VM:80,89-90,151-161,192-199), `ThumbnailLoader.load/keepOnlyAround` (ThumbnailLoader.kt:19,34-87) retain existing window, 200 px thumbnail request, ±40 retention and parallelism three. Preserve OpenComic.open/read/release (OpenComic.kt:38-73), DecodeComicPageUseCase.invoke (DecodeComicPageUseCase.kt:34-64), cover replacement, SAF and CBZ/CBR/CB7/CBT/PDF paths. No changes to bookmarks, storage, permissions, purchase or ad rules.

**Colour and layout.** Both themes: V-owned ComiquetaTheme extension roles readerSurface `#191919`, onReaderSurface `#FFFFFF`, opaque, including dock, status, expanded menu, controls, progress and selected/focus outlines against dedicated gutters. WCAG sRGB luminances 0.00972 and 1 give **17.58:1** (white on existing black 21:1); existing 85% bars depend on artwork, not a fixed pair. Keep solid white foreground and same ground in all control states; distinguish press by inset outline, focus by double outline, selection by check, disabled by explicit text and semantics, not reduced alpha. No tonal overlay. Render-test actual composites, transient system scrims, cutouts and transition frames for 4.5:1 text and 3:1 large text/icons/borders. No dynamic sampling, preference or Settings task. No colour filter, crop or overlay on artwork. Reserve controls before showing, release space after hiding, no transparent intermediate control backgrounds; honor reduced motion.

F supplies current safe bounds. Compact <600 dp folded/phone: top and bottom bands, centered Fit. Medium 600-839 unfolded/tablet portrait: same, more thumbnails, center dock within 720 dp. Expanded 840-1199 tablet landscape: cap dock at 960 dp, webtoon at 840 dp; large 1200-1599 and extra-large ≥1600 retain caps, center controls within 1200 dp, give fitted artwork remaining room. Height <480 dp: move thumbnails to 80 dp end column and count to wrapping top band if usable width permits 240 dp of art; otherwise compact horizontal cells ≥48 dp. Height 480-899 normal, ≥900 retain readable controls and use height for art. Book: place entire curl/spread or webtoon in larger safe side (start on tie), supporting dock in opposite side while shown. Tabletop: upper reading area, lower control group while shown. Keep Up and recovery reachable, no split image or controls across hinge; if supporting region unusable use compact layout inside larger safe region. No second destination. Keep one composition owner across aspect changes, scroll constrained messages/control groups, avoid double system insets.

**Binding edit manifest in order.** Relative to `feature-viewer/src/`, K = `java/dev/diegoflassa/comiqueta/viewer/ui`; braces enumerate exact files. Existing tags and public route preserved.

1. `main/K/{ViewerScreen,ViewerViewModel,ViewerUIState,ViewerIntent}.kt`, new `main/K/ViewerRecovery.kt` (V01-10,17-23,28-34): separate opening/error and failed physical indices from transient ShowMessage/ShowError. Retain existing effect types for transient outcomes only. Store failed request in memory, guard RetryOpen by active screenId, original nonempty URI and idle phase; reuse handleLoadComic. RetryPage clears only that failed index and requests loadPages without position dispatch. Exclude confirmed failures from automatic missing work until explicit retry or eviction; invalidate on comic replacement/release. Ignore canceled, stale or irrelevant completions, keep error diagnostics. Add transient anchor fields, no persistence.
2. New `main/K/components/{ViewerPalette,ViewerLayout}.kt`; edit `main/K/components/{ViewerBars,ViewerBody,ThumbnailNavBar,LightSystemBarIcons,EdgeGestureExclusion}.kt` (V01-20). Hoist chrome/menu focus, thumbnail state and status above layout variants; never recreate effect collectors for a dock move. `main/res/{values,values-de,values-es,values-pt-rBR}/{strings,strings_components}.xml`: localized phase, failure, retry, action, spread, page and accessibility copy, no raw paths.
3. `main/K/components/{CurlPages,ZoomablePage,PageArtwork,PageTransform,PageZoom,WebtoonContent}.kt`, `main/K/anim/pageFlip/{PageFlip,TapGesture,DragGesture,DragCommonGesture}.kt` (V21-34): implement synchronization, per-slot states, viewport transforms, pointer arbitration and semantics. Keep PageCurlState saver, PageCurlConfig defaults, drawing math, alternate DragStartEnd implementation, PageWindow, ThumbnailLoader and recorder unchanged.
4. Previews in changed component files plus new `main/K/ViewerPreviewFixtures.kt`. Existing `ViewerScreenContent` visible/immersive/loading/error previews ViewerScreen.kt:193-256, default bars ViewerBars.kt:153-165, empty ViewerBody.kt:92-99, loading/loaded ThumbnailNavBar.kt:153-185 and WebtoonContent.kt:170-200, default CurlPages.kt:144-155, idle/loading/page/spread ZoomablePage.kt:111-172. Preserve review markers and local profiles. Use ComiquetaThemeContent and deterministic synthetic edge-labelled light/dark, transparent, panoramic, tall and mixed-size pages; no service, file or live window effects. Pair Light/Dark ViewerPhonePortrait, ViewerPhoneLandscapeShort, ViewerUnfolded, ViewerTabletPortrait, ViewerTabletLandscape, ViewerLarge, ViewerExtraLarge, ViewerBook, ViewerTabletop plus supported Devices.PHONE/FOLDABLE/TABLET. Include each widget state, menu open/busy, cover outcomes, empty/open failure, both failed halves, odd tail, thumbnail fallback, selected/offscreen, zoom, end placeholders, long localized title and 200% fonts.

**New acceptance files and cases** (same K; future execution only):

- `test/K/ViewerRecoveryTest.kt` (V09-10,17-23,33): null/empty URI, empty identifiers, revoked access, repeated retry, success then stale failure, canceled open, null/throw decode, one failed spread slot, eviction, no retry storm. Verify one cover write for selected physical page, success, missing library entry, error and cancellation release guard; no stale toast/inline duplicate.
- `test/K/ViewerReadingAnchorTest.kt` (V12-16,21-23,28-34): zero/one/odd/even counts, clamped resume, odd-index thumbnail, first/last spreads, no initialization echo, finite focal coordinates at 1/1.01/1.05/5×, late mismatched image, list placeholder to genuine short end. Fake time before/at three seconds, rapid turns, close early, same URI reopen, different URI, stale release, foreground/background; no new progress dispatch from reflow or page retry.
- `test/K/ViewerAdaptiveLayoutTest.kt` (V01-23,28-34): Robolectric widths 599/600,839/840,1199/1200,1599/1600 and heights 479/480,899/900 dp; inject book/tabletop folds, rotate and resize with menu, second page selected, zoom, scrolled thumbnails and mid-webtoon. Assert no hinge/control intersection with artwork, anchor retained within rounding/clamp, one viewer and no duplicate decodes from chrome toggles.
- `androidTest/K/ViewerGestureOwnershipTest.kt` (V04,07-08,13-16,23-34): boundaries around 30/70%, distinct rapid taps, left/right swipes, limits, slight wobble, out-and-back, pinch after drag starts, stationary first finger, last-finger pan, cancel on fold, zoomed center tap, reset, retry and dock drag. Assert one intended action or zero on cancellation; webtoon scroll never toggles chrome; predictive Back cancel/commit, menu dismissal, rapid Up plus Back and restoration of exclusions.
- `androidTest/K/ViewerChromeTest.kt` (V01-34): synthetic edge marks visible at fit including thumbnails and mixed spreads, no tint or overlap during show/hide, status and overflow; rendered contrast/insets in both themes, transient swipe and three-button navigation, light-icon restoration, 48 dp targets, all tags, long locales, TalkBack order, keyboard alternatives, reduced motion and no hidden focus. During authorized execution verify all five formats with controlled fixtures and optional foldable AVD; static previews alone do not establish gesture, lifecycle or system-bar correctness.

#### 5.3 Categories

**C | Manage library categories.** Recommended: Claude Opus 5.5 · Think ON · Effort Extra High, for managing validation and write races without changing confirmation, category identity or navigation. Fallback: none - no equal-quality substitute established for the combined state and accessibility work. Depends on F (window, posture, safe dialog bounds) and W (theme, fields, buttons and feedback conventions). Binding for C in §11: C01-C26, manifest, previews and acceptance cases below.

**Access and callers today.** One `Screen.Categories` destination (Screen.kt:27), not the Home category filter or comic assignment picker. `SettingsList` (SettingsScreen.kt:182,225) calls `manageCategoriesSection` (SettingsActionSections.kt:40-48), whose guarded action sends NavigateToCategoriesClicked. `processIntent` (SettingsViewModel.kt:147,210-211) emits NavigateToCategoriesScreen; `SettingsEffects` (SettingsScreenWiring.kt:30,52) calls `navigateToCategories` (NavigationViewModel.kt:103-104). `screenEntries` (NavDisplay.kt:50-51) mounts `CategoriesScreen` (`feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesScreen.kt:41-64`). No purchase, permission or minimum library size check on this route. A restored stack may also return here (`MainActivity.onCreate`, MainActivity.kt:56-57). C does not edit the callers.

`CategoriesScreen` collects lifecycle state and buffered effects; `CategoriesScreenContent` alone mounts `CategoriesContent`, `CategoryEditDialog` for both Add and Edit, and `CategoryDeleteDialog` (CategoriesScreen.kt:46-63,103-112); `CategoriesContent` alone creates `CategoryItem` (CategoriesContent.kt:66-74). These are local, not separate routes. No menu, sheet, picker, snackbar or refresh gesture in the current scaffold or dialogs (CategoriesScreen.kt:73-112; CategoriesContent.kt:41-113; CategoryEditDialog.kt:26-57; CategoryDeleteDialog.kt:22-45). Below VM = CategoriesViewModel.kt. Source observations, not render results.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| C01 Frame | CategoriesScreenContent, CategoriesScreen.kt:78-104 tagged Scaffold passes padding to body | Keep one safe content column, align FAB with its end and reserve measured clearance | Last row actions reachable without obstruction | Android adaptive, edge-to-edge | none | C |
| C02 Title | CategoriesScreenContent, CategoriesScreen.kt:80-93 Manage Categories TopAppBar, no trailing actions | Keep small start title, allow two lines and grow at large type | Clear location without duplicate Add | M3 top app bar | none | C |
| C03 Up | CategoriesScreenContent, CategoriesScreen.kt:83-91 named mirrored arrow disabled during bounce | No change to arrow, label, tag or guard | Predictable return to caller | M3 navigation | none | C |
| C04 System Back | CategoriesScreenContent, CategoriesScreen.kt:73-77 shares guard; processIntent, VM:62-64; CategoriesScreen.kt:56-58 pops via effect | Keep handler active, modal and IME first, never pop on canceled predictive gesture | Prevent accidental double exit | Android Back | none to stack | C |
| C05 Add | CategoriesScreenContent, CategoriesScreen.kt:94-101 plus FAB; processIntent, VM:66-74 sets blank draft | Bottom-end extended Add category with decorative plus; named icon-only if constrained | Explicit purpose near thumb | M3 primary FAB | Same one tap, ignore repeat open while a modal is active | C |
| C06 Initial load | CategoriesContent, CategoriesContent.kt:41-48 centered spinner only when loading and empty; CategoriesUIState.kt:5-8 defaults idle | Start VM in pending state, name progress, distinguish first emission from mutation | Avoid misleading empty flash | M3 progress | Empty only after successful empty emission | C |
| C07 Load error | CategoriesContent.kt:48-56 error text replaces list; loadCategories, VM:149-168 also sends toast | Inline readable explanation and Retry; keep last good rows with stale notice | Recover in place and retain context | Android state feedback | One manual resubscription, no duplicate error toast | C |
| C08 Retry progress | loadCategories, VM:149-169 launches collector per call; CategoriesContent.kt:42-48 no busy cue with rows | Guard retry, show linear progress above retained list, keep draft and scroll | Avoid parallel observers and repeated requests | M3 progress, single activation | Replace failed observation once, never auto-retry | C |
| C09 Empty | CategoriesContent.kt:57-64 centered instruction referencing plus, values/strings.xml:8 | Short heading and explanation of organizing comics, point to named Add action, scroll if short | First-time users learn why to add a category | M3 empty state | none | C |
| C10 List | CategoriesContent.kt:66-75 LazyColumn keyed by ID; CategoryDao.getAll, CategoryDao.kt:21-25 localized sort then ID | Keep lazy order and keys, save ID and offset above adaptive changes | Renaming cannot redirect focus to another category | Compose stable identity | Restore anchor across reflow | C |
| C11 Divider | CategoriesContent.kt:73 default HorizontalDivider after each row | Inset to text edge and omit final divider | Easier scanning without implying a missing row | M3 lists | none | C |
| C12 Category name | CategoryItem, CategoriesContent.kt:81-96 weighted plain text | Wrapping bodyLarge, 56 dp minimum row; move actions below when 96 dp for actions would crowd name | Disambiguate similar long names | M3 typography, font scaling | Keep row itself noninteractive | C |
| C13 Edit | CategoryItem, CategoriesContent.kt:97-103 named pencil; processIntent, VM:82-90 preloads name | Keep direct 48 dp pencil with contextual label, lock only conflicting mutation of same ID | Avoid mistaken edits of a disappearing row | Android touch targets | One editor per target, no duplicate prefill | C |
| C14 Delete request | CategoryItem, CategoriesContent.kt:104-111 named bin disabled during delete; processIntent, VM:76 | Keep separate trailing bin with gap and full accessible label; no swipe shortcut | Protect against unintended deletion | M3 destructive actions | No change to two-step confirmation | C |
| C15 Add dialog | CategoryEditDialog, CategoryEditDialog.kt:22-31 title selected by null target; VM:66-74 blank name | Keep single modal, focus field on first open, use concise Add category heading | Start typing without a second reach | M3 dialogs, focus | Request IME once for touch input | C |
| C16 Rename dialog | CategoryEditDialog.kt:26-35 Edit title; processIntent, VM:82-89 copies current name | Use Rename category, initial caret at end, retain selection on resize | Clarifies only the name changes; supports suffix edits | M3 dialogs, state restoration | Initial focus only, never overwrite ongoing input | C |
| C17 Name field | CategoryEditDialog.kt:32-40 full-width single-line outlined label dispatches every change; processIntent, VM:103-105 | Keep unguarded typing and label; IME Done and hardware submit share Save, preserve composition | Finish from keyboard, avoid dropped characters | M3 text fields, IME | No second submission from same key event | C |
| C18 Validation | saveCategory/refusalOf/isNameTaken, VM:172-178,207-235 trimmed empty, reserved or duplicate refused via toast | Inline supporting error with field semantics, clear obsolete message on edit, validate again on submit | Correct the exact problem without retyping | Android form errors | Replace refusal toast, retain matching rules | C |
| C19 Save | CategoryEditDialog.kt:42-49 filled Save enabled for nonblank and not saving; processIntent, VM:107-114 claims guard | Retain filled primary, show Saving and progress in place; hold submitted field read-only | Know whether the tap registered | M3 buttons, single activation | Keep modal through validation and write; one immutable submission | C |
| C20 Save failure | saveCategory, VM:180-204 closes before write, toasts exception and clears draft in finally | Keep target and raw draft, show inline write error and re-enable Save | Retry in one tap without recreating work | Android recovery | Clear only on success or deliberate dismissal | C |
| C21 Editor Cancel | CategoryEditDialog.kt:26-29,51-56 filled Cancel and outside/Back share dismiss; processIntent, VM:92-101 clears draft | Secondary text action, same ordinary dismiss routes; block dismissal only while submitted operation is pending | Distinguish cancel from commit; avoid implying an accepted write was canceled | M3 modal actions | Busy dialog consumes dismiss until result, then ordinary dismissal resumes | C |
| C22 Delete title | CategoryDeleteDialog, CategoryDeleteDialog.kt:21-28 title includes name | Keep named question, wrap full name in scrollable content if needed | Verify exact target before confirming | M3 confirmation | none | C |
| C23 Delete consequence | CategoryDeleteDialog.kt:25-29 onSurface body; values/strings.xml:11-12 comics remain without category | No change to meaning or explicit readable foreground | Distinguishes unassignment from deleting books | Android destructive disclosure | none | C |
| C24 Confirm Delete | CategoryDeleteDialog.kt:30-37 filled Delete sends category; deleteOnce, VM:122-129 closes on claim | Distinct error/onError action with explicit verb, not default focus; recheck pending ID before dispatch | Avoid stale or double confirmations | M3 destructive action | Reject missing, changed or mismatched target; require fresh confirmation | C |
| C25 Keep / dismiss | CategoryDeleteDialog.kt:22-27,39-44 filled Cancel tagged KEEP_BUTTON; processIntent, VM:78 | Secondary Cancel text, initial safe action focus, outside/Back unchanged | Safe keyboard escape without writing | M3 modal dismissal | none | C |
| C26 Mutation feedback | deleteCategory, VM:238-251 loading plus toast; saveCategory, VM:183-195 named outcomes; CategoriesScreen.kt:49-54 short toasts | Show pending delete beside target, persistent inline failure there, retain single named success toast for add/rename/delete | Identify failed row without losing position | Android contextual feedback | Failure no longer toast-only; new attempt always reopens confirmation | C |

**Interactions and invariants.** Settings entry one tap once visible. Today Add or pencil, focus field, type and Save (up to three taps plus typing; CategoryEditDialog.kt:30-49 has no explicit focus request or Done handler). After: opener, type, Done or Save, two activations plus typing. No forced selection on recomposition. Save failure today requires reopening and re-entering; after, one resubmit. Delete stays bin then explicit Delete, Cancel one tap. Return focus to initiating control by ID; if removed, next row then previous then FAB. Keyboard traversal follows Up, list in displayed order with Edit then Delete, FAB; modal confines focus to heading, field, feedback and actions. Back hides IME before ordinary modal dismissal; dialog dismiss stays on list. Keep Back guard shared, no fresh navigation destination. No pull-to-refresh: `GetCategoriesUseCase.invoke` (GetCategoriesUseCase.kt:12-13) observes editable rows continuously through `CategoryRepository.getEditableCategories` (CategoryRepository.kt:42-44); only a terminated observation needs C07. Never trigger a write or scan by dragging.

Protect `Category.ALL_ID` 1 and reserved literal All: `isBuiltIn`, `hasName`, `isReservedName` (Category.kt:9-23) and repository guards (CategoryRepository.kt:20-44). Keep trim and case-insensitive comparison, exclude only edited ID, retain fresh name check and displayed-list fallback on read exception (VM:225-235); no new length, localization or uniqueness rule. No promise of transactional uniqueness. Keep AddCategoryUseCase.kt:17-22, UpdateCategoryUseCase.kt:16-21 and DeleteCategoryUseCase.kt:15-25 invoke paths unchanged. `ComicEntity` (ComicEntity.kt:15-18,41) uses nullable FK SET_NULL: no comic/file/progress deletion. `DeleteCategoryById` (CategoriesIntent.kt:20; processIntent/deleteCategoryById, VM:116,254-268) has no production UI sender in the inspected main sources; preserve shared delete guard and generic outcome, never wire as a shortcut. Home assignment and filtering remain H's concern. No schema, preference, repository, navigation or other screen edits.

**Adaptive, colour and focus.** One list and one modal at most; a single name does not justify a detail destination. F compact <600 dp phone/folded: 16 dp gutters, bottom-end FAB. Medium 600-839 unfolded and portrait tablet: 24 dp gutters, center list up to 680 dp. Expanded 840-1199 landscape and large 1200-1599 / extra-large ≥1600: 720 dp cap, align title and action to column. Dialog width at most 480 dp inside safe bounds. Heights <480 dp including landscape phone: compact FAB, scrollable modal body and wrapping/stacking actions above IME; 480-899 normal; ≥900 center modal, show more rows. Book: larger clear side, start on tie. Tabletop: lower usable half for thumb reach unless keyboard leaves insufficient space, then upper. Place complete list and modal within chosen region, never center a platform dialog across the hinge. Apply system and IME insets once; preserve VM draft, edit/delete identity, validation, focus, caret/selection and lazy anchor through recreation, fold or split resize. No new durable state.

Light/Dark use §8 verified surface/onSurface for list and bar, surfaceContainerHigh/onSurface for dialogs, primaryContainer/onPrimaryContainer FAB, primary/onPrimary Save, error/onError Delete and readable error text on actual container. `dialogTextFieldColors` (Color.kt:186-194; CategoryEditDialog.kt:38 only production call found) sets focused border, labels and cursor to onSurface, not all field states. W owns shared palette evaluation; C consumes it and checks field fill, borders, error, cursor, focus, pressed, busy, disabled, scrim and system-bar composites. Render checks pending: 4.5:1 text, 3:1 large text/icons/control boundaries, visible keyboard focus, ≥48 dp targets, 200% text, no colour-only error or hidden last action.

**Binding edit manifest and sequence.** Relative to `feature-categories/src/`, K = `java/dev/diegoflassa/comiqueta/categories/ui`; braces enumerate exact paths.

1. `main/K/{CategoriesUIState,CategoriesViewModel}.kt` (C05-10,13-26): keep existing intents/effects and tags. Separate list loading/error from field, write and ID-scoped delete feedback. Use existing LoadCategories for guarded recovery with one active observation job. Reject overlapping modal opens, snapshot ID and raw name before suspending validation, block changes and dismissal in VM and UI during Save; on failure restore editability, on success clear editor only. Keep save/delete ActionGuards through finally, cancellation propagation and diagnostics. Track deleting ID until completion; no unconfirmed retry. Do not let list emissions clear a draft or unrelated error.
2. `main/K/CategoriesScreen.kt`, `main/K/components/{CategoriesContent,CategoryEditDialog,CategoryDeleteDialog}.kt` (C01-26): implement adaptive scaffold, keyed anchor/focus, progress, accessible controls, recovery and dialogs above. Save selection locally keyed to editor session, never recreate draft from list emissions. Keep all existing tags (CategoriesScreenTestTags.kt:3-18). `main/res/{values,values-de,values-es,values-pt-rBR}/strings.xml`: localize Add, empty guidance, busy, retry, rename, stale-target and accessibility copy; reuse existing named results, validation and deletion consequence.
3. Colocate previews in the four UI files. Today `CategoriesScreenContent` list/edit/empty (CategoriesScreen.kt:115-194), `CategoriesContent` loading/error/deleting (CategoriesContent.kt:123-166), `CategoryEditDialog` add/edit/saving (CategoryEditDialog.kt:60-131), `CategoryDeleteDialog` confirmation (CategoryDeleteDialog.kt:48-58). Correct `sampleCategoriesList` (CategoriesContent.kt:115-121) to avoid built-in ID 1. Preserve profiles and review markers. Pair ComiquetaThemeContent Light/Dark CategoriesPhonePortrait, CategoriesPhoneLandscapeShort, CategoriesUnfolded, CategoriesTabletPortrait, CategoriesTabletLandscape, CategoriesLarge, CategoriesExtraLarge, CategoriesBook and CategoriesTabletop; supplement supported Devices.PHONE/FOLDABLE/TABLET. Include standalone row, FAB variants, all C06-09 states with/without retained rows, long names, blank/typed/invalid/busy/failed editor, named confirmation and deleting/failed row, DE/ES/PT-BR and 200% text using local fixtures only.

**New acceptance files and cases** (same K; execution only):

- `test/K/CategoriesObservationTest.kt` (C06-10): delay first emission, empty, sorted rows, fail before/after data, rapid Retry, stale emission and cancellation. Exactly one live observation, no duplicate toast, no false empty, no draft loss or automatic retry.
- `test/K/CategoriesMutationTest.kt` (C05,13-26): whitespace, mixed-case reserved All, padded duplicate, own ID, fresh name read failure, long Unicode draft, simultaneous Done/Save, delayed validation plus dismiss, save throw then retry, cancellation, repeated opens, mismatched/stale confirmation and double delete. Assert exact target, one write per accepted action, guards released, failed draft intact, success once and zero writes on dismissal.
- `test/K/CategoriesAdaptiveTest.kt` (C01-26): Robolectric widths 599/600,839/840,1199/1200,1599/1600 and heights 479/480,899/900 dp, injected book/tabletop and split resize. Recreate mid-edit and mid-confirmation; verify selection, anchor, focus, modal identity, no hinge intersection, no duplicated observer or write.
- `androidTest/K/CategoriesInteractionTest.kt` (C01-26): existing tags, named Edit/Delete, final row above FAB, blank disabled, IME and hardware Done, inline errors announced once, focus return after reorder/deletion, Cancel/outside/Back and predictive cancel/commit, rapid Up plus Back pops once. Check light/dark renders, long locales, gesture/three-button insets, keyboard clearance and optional foldable AVD during authorized execution.
- `androidTest/K/CategoriesDataSafetyTest.kt` (C10,13-14,22-26): isolated in-memory Room fixture with built-in and user categories and assigned comic; assert All absent from management, rename retains ID and association, canceled delete unchanged, confirmed delete clears only assignment, comic, progress and unrelated rows intact. No live library or file operations.

#### 5.4 Settings

**S | Manage reading, folders and privacy.** Recommended: Claude Opus 5.5 · Think ON · Effort Extra High, for preserving independent preference owners, Activity results and one-shot confirmations through adaptive reflow. Fallback: none - no equal-quality substitute established for that combination of Android lifecycle and data-safety work. Depends on F (safe window regions and sizing) and W (theme, action and dialog conventions). Binding for S in §11: S01-S45, edit manifest, previews and acceptance cases below. No dependency on a new Viewer preference.

**Access and ownership today.** One destination `Screen.Settings` (Screen.kt:24). `HomeTopBarActions` (HomeTopBar.kt:81-90) sends NavigateTo through `reduce` (HomeViewModel.kt:106) and `HomeEffects` (HomeScreenWiring.kt:40); `screenEntries` (NavDisplay.kt:47-48) mounts `SettingsScreen` (`feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/SettingsScreen.kt:71-94`). A restored stack may return via `MainActivity.onCreate` (MainActivity.kt:56-57). No sign-in, purchase, folder or permission prerequisite. Categories is a separate push, not a Settings pane. Android permission prompt, app details, SAF picker, external folder viewer and conditional UMP form are handoffs, not app destinations. Three confirmation variants share one local dialog. No toolbar menu, FAB, sheet, snackbar, text input or refresh gesture in `SettingsScreenContent`, `SettingsTopBar` and `SettingsList` (SettingsScreen.kt:138-242).

`SettingsScreen` (SettingsScreen.kt:79-133) collects SettingsViewModel, PrivacyViewModel and AppStartViewModel separately, supplies `LocalPrivacySwitches` and `LocalReturnToLastScreen`, merges their save failures and remembers pending confirmation. `SettingsEffects` (SettingsScreenWiring.kt:30-54) owns effect dispatch and launchers. `SettingsList` (SettingsScreen.kt:182-232) is the production caller of the eight section builders below, including the conditional last item. `SwitchAnswer` (SwitchAnswer.kt:4), `PrivacySwitches` (PrivacySwitches.kt:6-13) and the app-start local (AppStartSection.kt:23) carry values/callbacks, not additional settings stores. Below VM = SettingsViewModel.kt, Wiring = SettingsScreenWiring.kt, Actions = SettingsActionSections.kt, Folders = MonitoredFoldersSection.kt, Permissions = PermissionsSection.kt, Reader = ViewerSettingsSection.kt. Evidence is source only.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| S01 Scaffold/list | SettingsScreenContent/SettingsList, SettingsScreen.kt:149-155,199-232 padded tagged LazyColumn, Permissions first, privacy last | One keyed list: reading, app start, folders, categories, permissions, privacy with gated ad options, data management last | Reading controls no longer buried below an unbounded folder list; separate destructive actions | M3 grouping, Android adaptive | Order changes, no new route or collapsed step | S |
| S02 Title | SettingsTopBar, SettingsScreen.kt:163-179 small Settings TopAppBar with no actions | Keep start title and no overflow, align with bounded column | Stable context, no hidden commands | M3 top bar | none | S |
| S03 Up | SettingsTopBar, SettingsScreen.kt:166-176 named mirrored arrow, guarded enabled state | No change, keep tag and 48 dp target | Predictable return to caller | M3 navigation | none | S |
| S04 System Back | SettingsScreenContent, SettingsScreen.kt:145-151 shares guard with Up; SettingsScreen.kt:119 goBack | No change to single pop; pending modal dismisses first | Avoid double exit | Android predictive Back | none | S |
| S05 Section headings/cards | viewerSettingsSection, Reader:44-75; appStartSection, AppStartSection.kt:26-40; privacySwitchesSection, PrivacySwitchesSection.kt:26-60; dataManagementSection, Actions:68-91 | Use consistent titleMedium headings with heading semantics, 24 dp between groups and 8 dp to content | Scan by task and jump by heading | M3 type and spacing | none | S |
| S06 Separators | RowDivider, Reader:143-148 at 20% onSurfaceVariant; monitoredFoldersSection, Folders:94 and dataManagementSection, Actions:83 default dividers | Inset decorative separators to text edge, distinguish groups by spacing too | Easier to associate descriptions with controls | M3 lists | none | S |
| S07 Loading | SettingsList, SettingsScreen.kt:233-240 full-parent spinner appended only when both collections empty; loadPersistedFolders, VM:124-142 drives loading | Move tagged progress into folders, keep unrelated controls and last successful rows | See what is pending without scrolling to a blank page | M3 progress | No false empty while reading folders, independent of permission count | S |
| S08 Permissions/none | permissionsSection, Permissions:62-84 header and empty notice; GetRelevantOsPermissionsUseCase.invoke, GetRelevantOsPermissionsUseCase.kt:15-20 notifications only on API 33+ | Keep explicit none-required state and no action below 33 | No suggestion to grant storage permissions | Android least privilege | none | S |
| S09 Notification name/help | getPermissionFriendlyNameSettings/getPermissionDescriptionSettings, Permissions:36-51; PermissionItem, Permissions:121-142 weighted 16/12 sp text | Theme bodyLarge/bodyMedium, put actions below copy when narrow, explain scan progress is optional | Long translations and choices remain legible | M3 typography, permission rationale | none | S |
| S10 Granted | PermissionItem, Permissions:144-151 bold primary Granted and App Settings | Keep explicit status plus management action, announce changed status once | Status not inferred from colour | Android semantics | none | S |
| S11 Grant | PermissionItem/permissionsSection, Permissions:89-96,152-155 guarded grant for every ungranted state | Keep one labelled request, including first ask; no automatic launch | User chooses when to ask Android | Android runtime permissions | none to permission set | S |
| S12 Rationale | getPermissionRationaleSettings/PermissionItem, Permissions:55-59,159-169 text after action when rationale true | Move existing explanation before Grant, keep scan-without-notification consequence | Informed choice before prompting | Android permission UX | none | S |
| S13 No rationale | PermissionItem, Permissions:119,170-180 treats ungranted plus false rationale as effectively permanent; VM:85-92 also seeds false | Neutral Not enabled text and secondary App Settings alongside Grant; no permanence inference | First request is not mislabeled and blocked users have a direct exit | Android permission UX | App Settings now available when ungranted without rationale | S |
| S14 System request | SettingsEffects/rememberPermissionLauncher, Wiring:43-45,60-79 RequestMultiplePermissions; handleOsPermissionResults, VM:303-310 refreshes display | No change to launcher, pass only existing relevant permission, consume actual result | No duplicate prompt on resize | Activity Result API | none | S |
| S15 App details | openAppSettings, Wiring:117-120 package details; SettingsScreen.kt:102-106 refresh keyed to Activity; RefreshPermissionDisplayStatusUseCase.invoke, RefreshPermissionDisplayStatusUseCase.kt:19-34 checks grant/rationale | Replace entry-only effect with one resume refresh, show launch failure by permission if unavailable | Returning from Android shows current answer without reopening Settings | Android lifecycle | Re-read only, no request on resume | S |
| S16 Folder heading/Add | monitoredFoldersSection, Folders:48-72 labelled button disabled in flight; processIntent, VM:188-203 guard | Keep primary Add Folder near heading, full width when narrow, announce pending picker | Large direct thumb target | M3 buttons, disabled semantics | none to guard | S |
| S17 SAF picker | SettingsEffects/rememberFolderPickerLauncher, Wiring:48-50,87-96 OpenDocumentTree with null start, selected/canceled callbacks | No change to system UI or URI; release pending state also on failed launch | Prevent stranded disabled Add | Android SAF, recovery | Launch failure becomes recoverable without duplicate selection | S |
| S18 Empty folders | monitoredFoldersSection, Folders:75-84 empty text whenever URI list empty | Show only after successful empty read, next to Add | Distinguish absence from inaccessible data | M3 empty state | Empty suppressed on pending/error | S |
| S19 Folder read failure | loadPersistedFolders, VM:124-143 ends loading and toasts; SettingsUIState.kt:18-26 has no load error | Localized inline error and Retry with retained list, no duplicate toast | One tap retries discovery without adding again | Android contextual recovery | Manual folder read only, no scan or preference resubscription | S |
| S20 Folder identity | monitoredFoldersSection/ComicsFolderUriItem/FolderText, Folders:84-94,100-132,148-149 URI key, name fallback, distinct location, two-line ellipsis | Preserve URI key and display helpers; let name and location wrap, include location in accessible label when distinct | Distinguish identically named folders | Android stable keys, text scaling | none | S |
| S21 Open folder | ComicsFolderUriItem, Folders:113-119 guarded row; openFolder, Wiring:99-109 ACTION_VIEW with read grant and no-handler toast | Keep separate named Open region and existing external handoff | One direct open without touching Remove | Android intent handling | none | S |
| S22 Remove trigger | ComicsFolderUriItem, Folders:134-142 separate guarded error-tinted icon; processIntent, VM:167-181 asks by URI | Separate 48 dp named target, use disambiguated display label, show pending state only for target | Avoid accidental open or removing wrong folder | M3 destructive actions | Suppress repeated removal while pending | S |
| S23 Remove confirmation | processIntent, VM:167-176; values/strings.xml:76-77 folder label, library removal, files retained and progress on re-add | Keep consequence, show distinct location below name and explicit Remove folder verb | Distinguish revoking access from deleting files | M3 confirmation | Same confirmation and original URI, never match on name | S |
| S24 Folder outcomes | addFolder/removeFolder, VM:313-369 added, duplicate, refused, removed, failed and exception messages, reload | Keep named successes and duplicate notice; failed action inline at Add or matching row, section fallback if gone | Persistent recovery near cause | Android feedback | One failure message, no implicit repeat or unconfirmed retry | S |
| S25 Preload description | PreloadRow, Reader:80-87,113 title and range alongside stepper | Put range above stepper when width is constrained, keep exact 0-5 | Avoid compressed labels and accidental increments | M3 supporting text | none | S |
| S26 Decrease | PreloadRow, Reader:88-95 minus disabled at zero | Keep named 48 dp minus and floor, no bounce guard on accumulating steps | Precise one-step control | Android accessible target | none to bounds | S |
| S27 Current count | PreloadRow, Reader:96-100 bodyLarge number; processIntent, VM:214-219 saved toast | Announce localized count with units, expose range, keep confirmed value distinct from pending input | Feedback without repeated toasts | Android range semantics | Replace success toast with settled count; failed save restores observed value | S |
| S28 Increase | PreloadRow, Reader:37,101-110 plus disabled at five | Keep named 48 dp plus and ceiling; serialize requested count changes with S26 | Rapid deliberate taps count despite delayed preference emissions | Android input continuity | Use latest requested count, not repeated stale displayed value | S |
| S29 Switch row | SwitchRow, Reader:118-140 clickable ListItem and Switch share bounce guard | One labelled toggleable row with switch role, checked state and decorative child switch; preserve guard per setting | Single focus stop and one change from either tap region | M3 switches, TalkBack | One semantic action, no double write | S |
| S30 Webtoon | viewerSettingsSection, Reader:53-58; processIntent, VM:264-266 independent webtoon update | Retain switch, mention vertical reading takes precedence while enabled | Explains why spread is not visible | M3 supporting text | No mutual exclusion or preference rewrite | S |
| S31 Double page | viewerSettingsSection, Reader:60-65; processIntent, VM:268-270 independent double-page update | Retain switch and explain it applies in paged reading | Preserve preferred layout when leaving webtoon | Android state clarity | none | S |
| S32 Page flip sound | viewerSettingsSection, Reader:67-72; processIntent, VM:272-274 saves flag; KeepCurlOnReaderPage, CurlPages.kt:77-89 null player | Preserve reachable preference; state that playback is unavailable in this build | Avoid promising audible feedback | Android truthful status | No new playback, default or side effect | S |
| S33 Return to last screen | appStartSection, AppStartSection.kt:23-40; setReturnToLastScreen, AppStartViewModel.kt:32-55 observed answer and write | Keep switch and explanation of background restart, not an immediate navigation command | Avoid mistaken expectation of a reset | M3 preference rows | none | S |
| S34 Manage Categories | manageCategoriesSection, Actions:40-59 guarded card with icon and description; processIntent, VM:210-211; SettingsEffects, Wiring:52 | Place after folders, decorative leading icon and mirrored trailing chevron, preserve guarded push | Find library organization and recognize navigation | M3 list navigation | No change to stack or one-tap entry | S |
| S35 Clear library entry | dataManagementSection, Actions:63-83 first data row disabled while clearing; values/strings.xml:46-47 Clear Local Database | Rename Clear library, separate below rescan with visible consequence and busy label | Prevent confusing irreversible removal with refresh | M3 destructive hierarchy | Same action, moved last | S |
| S36 Clear confirmation | processIntent, VM:221-242 irreversible question, guard, success toast, finally release; values/strings.xml:73-74 | Explain loss of library records, progress and covers versus retained source files/settings; explicit Clear library, error/onError | Understand exact scope before committing | M3 destructive confirmation | Catch non-cancellation failure, no success on failure; fresh confirmation required | S |
| S37 Rescan entry | dataManagementSection, Actions:83-90 second data row opens question | Present first in data management, state all monitored folders and show enqueue busy state | Locate safe maintenance separately from clearing | M3 action grouping | Disabled only while enqueue is pending | S |
| S38 Rescan confirmation | processIntent, VM:245-261 asks then emits started; triggerGeneralScan, VM:394-405 independently reports enqueued/error | Keep all-folders and duration copy, explicit Rescan verb, report only enqueue result | No conflicting success and failure or implied completion | M3 confirmation, feedback | Guard one enqueue per acceptance, one truthful outcome | S |
| S39 Dialog frame | SettingsScreen.kt:87-94,121-131,158 remembers effect; SettingsConfirmationDialog, SettingsConfirmation.kt:20-38 shared title/body | Retain one pending typed request through configuration change, wrap text, bound to safe region | Question survives folding without executing itself | Android state restoration | Recreate unanswered question only, never replay accepted work | S |
| S40 Confirm | SettingsConfirmationDialog, SettingsConfirmation.kt:40-48 generic Confirm; SettingsScreen.kt:125-129 closes before dispatch | Use S23/S36/S38 verbs, consume matching request once before commit | Avoid ambiguous or repeated activation | M3 dialog actions | Reject stale callbacks and duplicate confirmations | S |
| S41 Cancel/outside/Back | SettingsConfirmationDialog, SettingsConfirmation.kt:35,51-57 Cancel and dismiss callback | Keep all paths, first keyboard action focus on Cancel, restore trigger focus | Safe exit with no mutation | Android modal focus | none to dismissal | S |
| S42 Crash reports | privacySwitchesSection, PrivacySwitchesSection.kt:35-41; PrivacyViewModel.kt:43-44,55 initial true; values/strings.xml:20-21 Firebase and possible filename disclosure | Keep full disclosure, toggle and answer, no truncation | Makes data scope readable before acting | Android privacy transparency | none to consent | S |
| S43 Usage data | privacySwitchesSection, PrivacySwitchesSection.kt:43-49; PrivacyViewModel.kt:39,51,58-63 initial false; values/strings.xml:22-23 | Keep independent opt-in and visible Firebase usage/performance description | No bundled choices | Android privacy transparency | none to consent | S |
| S44 Session recording | privacySwitchesSection, PrivacySwitchesSection.kt:51-57; PrivacyViewModel.kt:41,53,58-63 initial false; values/strings.xml:24-25 Help Improve the App | Name the switch Share session recordings; retain full Clarity, taps, titles and pages warning and off-by-default wording | Identify sensitive choice without inferring it from a generic title | Android informed choice | Wording only, no collection change | S |
| S45 Ad privacy options | SettingsList, SettingsScreen.kt:192-195,231 requires privacyOptionsRequired and callback; privacySection, Actions:99-147 guarded Policy card, Activity check, form/error toasts | No change to conditional entry, form, error paths or visibility; verify theme and reflow indirectly | Preserve required route without presenting a dead option | Owner #5, Android privacy | none; live flow remains TBD | S |

**Interaction contract and caller map.** One gear tap from Home. The first group now exposes reading controls without scrolling past folders. Today and after, one tap per visible toggle, preload step, folder open, Categories push or granted App Settings action; grant and Add each require one launch plus Android's own steps. Denied without rationale previously had only Grant despite directions to app details; now one direct alternative. Removal, rescan and clear remain two deliberate activations, never swipe, long press or automatic retry. Confirm closes first, pending row shows progress, feedback follows actual result. Back from Categories returns to the same list anchor. No text field or IME request. Keyboard and TalkBack follow visual order with heading navigation, one switch node per preference, separate Open/Remove, distinct stepper buttons and value; Enter/Space invokes only the focused action. Return to the same logical key after system UI or dismissal, nearest remaining row after removal. No pull-to-refresh: folder discovery is a scoped read (`loadPersistedFolders`, VM:124-143); scan is confirmed work, not a reload. Retry never requests permissions, scans or changes preferences.

`permissionsSection` alone builds `PermissionItem` (Permissions:84-100); `monitoredFoldersSection` alone builds `ComicsFolderUriItem` (Folders:84-94), which uses `FolderText`. `viewerSettingsSection` alone builds `PreloadRow`; its three switches, `appStartSection` and the three `privacySwitchesSection` rows account for all seven `SwitchRow` uses (Reader:51-72; AppStartSection.kt:34-40; PrivacySwitchesSection.kt:35-57). `RowDivider` serves reading and privacy groups. `SettingsScreenContent` alone hosts `SettingsConfirmationDialog`; action sources are VM:167-176,221-228,245-251. `SettingsEffects` (Wiring:41-54) routes short toasts and external effects; `save` (VM:283-294) reports preference write failure, `SettingsScreen` (SettingsScreen.kt:96-100) merges privacy/start failures. Preserve one failure announcement per failed switch write and show only observed checked values, not speculative success. Keep existing ownership, persistence, diagnostics and cancellation propagation. No raw URI in user-facing errors.

**Protected exclusions and checks.** `GetRelevantOsPermissionsUseCase.invoke` (GetRelevantOsPermissionsUseCase.kt:15-20) makes other permission fallback strings (Permissions:36-59) defensive only; do not expose new permissions, request on entry or treat false rationale as proof of permanent denial. Keep system UI and persisted grants outside styling. `AddMonitoredFolderUseCase.invoke` (AddMonitoredFolderUseCase.kt:17-20) handles existing access and persisted permission; `RemoveMonitoredFolderUseCase.invoke` (RemoveMonitoredFolderUseCase.kt:17-20) hides comics only after release. `ClearLibraryUseCase.invoke` (ClearLibraryUseCase.kt:15) calls `ComicsRepository.clearAllComics` (ComicsRepository.kt:173-174), not a settings reset. Preserve exact use cases, data consequences and gates. No new automatic scan on Add. In-flight Add, Clear, guarded controls and bounded stepper ends must remain nonactivatable even after theme changes.

`MainActivity.onCreate` (MainActivity.kt:65) provides `AdConsent.showPrivacyOptionsForm` (AdConsent.kt:104); `privacySection` (Actions:102-136) uses an Activity or reports inability to open, and reports callback error code/message. Preserve `LocalAdConsentState`, `LocalShowPrivacyOptions`, eligibility and independent privacy switches; no forced visibility, live request, SDK change or inference from preview callback. KI-TBD #36 remains deferred until publication. No change to purchases, theme selection, recording policy, audio or Viewer implementation. The enumerated `SettingsList` (SettingsScreen.kt:205-231) and SettingsIntent.kt:8-31 have no manga, dynamic sampling, theme or billing control; do not add any. Preserve the sound preference without activating its dormant player. No cross-feature implementation edits or new persistence.

**Adaptive and visual acceptance.** Use F window bounds and one readable, anchored list; no master/detail because only Categories opens an internal destination. Compact <600 dp phone/folded: 16 dp gutters, stack actions under labels when 48 dp targets would squeeze text. Medium 600-839 unfolded or tablet portrait: 24 dp gutters, center within 680 dp. Expanded 840-1199 landscape: 720 dp cap, align top bar content and grouped rows. Large 1200-1599 and extra-large ≥1600 retain that cap. Height <480 dp: compact bar, scrollable dialog body and wrapping action group; 480-899 normal; ≥900 more rows, not enlarged controls. Dialog max 480 dp. Book uses larger unobstructed side, start on tie; tabletop uses lower usable half for reach, upper if lower cannot fit controls. Place list and dialog entirely in chosen safe region, apply system insets once. Hoist lazy state, first visible logical key/offset, focused action, launchers, guards and request identity above reflow. Stable section/permission keys plus existing URI keys, restore after asynchronous rows arrive, no duplicate effects on rotation or split resize.

Both themes: `pageSecondaryText` and `settingsRowColors` (SettingsColors.kt:16-35) currently use 80% onBackground or onSurface for supporting copy, `settingsSwitchColors` (SettingsColors.kt:43-45) uses secondary/onSecondary checked. Use §8 verified opaque onSurface on row surfaces and onBackground on bare page, hierarchy by type rather than opacity. Verify checked and unchecked track, thumb and outline, action tints, primary/onPrimary, error/onError, progress, onSurface dialog text, scrim, focus/press/disabled and system bars on actual composited backgrounds. Require 4.5:1 text, 3:1 large text/icons/control boundaries, visible focus, state beyond colour, 48 dp targets and unclipped 200% text. Render checks pending, not asserted from source.

**Binding edit manifest and order.** Relative to `feature-settings/src/`, K = `java/dev/diegoflassa/comiqueta/settings/ui`; braces enumerate exact files.

1. `main/K/{SettingsViewModel,SettingsUIState,SettingsIntent,SettingsEffect}.kt` (S07-28,35-41): add RetryFolders and launch-failure handling, latest-read generation, folder read error and per-action pending/failure state. Keep one folder read per request; stale results never replace newer state. Serialize preload deltas within 0-5 using a single writer, reconcile observed value on failure, no new key. Replace transient ShowConfirmationDialog delivery with VM-owned pending kind, request ID and optional folder URI; resolve localized copy at display time. Consume matching ID synchronously on dismissal or acceptance before dispatching existing confirm operations, reject removed targets and clear pending question on actual route exit. No Activity or callback stored. Preserve Add/Clear guards and finally release; guard removal and enqueue through their actual return, not the whole scan. Replace nested launch and premature started toast with a single awaited enqueue outcome. Surface failures in place, never catch cancellation as failure or retry destructive work.
2. `main/K/{SettingsScreen,SettingsScreenWiring}.kt`, `main/K/components/{PermissionsSection,MonitoredFoldersSection,SettingsConfirmation,SettingsActionSections}.kt` (S01-24,34-41,45): implement list order, safe bounds, lifecycle refresh, activity-result recovery, scoped feedback and all three modal variants. Keep current SAF contracts, app-details package, view flags, guarded Categories route and gated UMP implementation. Remove only superseded confirmation effect handling. Preserve SettingsScreenTestTags.kt:4-13 values and placement on corresponding controls.
3. `main/K/components/{ViewerSettingsSection,AppStartSection,PrivacySwitchesSection,SettingsColors}.kt` (S05-06,25-33,42-45): one toggle owner per row and responsive stepper, readable disclosures and verified roles. Keep SwitchAnswer, PrivacySwitches, PrivacyViewModel, AppStartViewModel and permission use case contracts unchanged. `main/res/{values,values-de,values-es,values-pt-rBR}/strings.xml`: localized permission alternatives, read/action errors, retry, count units, busy labels, accurate reading help, clear consequences, recording title and explicit confirmation verbs; retain disclosure detail in every locale.
4. Colocate previews in the UI files above. Current data/empty/loading `SettingsScreenContent` (SettingsScreen.kt:249-352), none/granted/rationale/no-rationale (Permissions:195-244), empty/data/busy (Folders:164-206), default/zero/max (Reader:155-180), start on/off (AppStartSection.kt:50-58), privacy default/on (PrivacySwitchesSection.kt:68-76), action groups with stub options (Actions:155-161), clear dialog (SettingsConfirmation.kt:67-78). Preserve local profiles and review markers. Pair ComiquetaThemeContent Light/Dark SettingsPhonePortrait, SettingsPhoneLandscapeShort, SettingsUnfolded, SettingsTabletPortrait, SettingsTabletLandscape, SettingsLarge, SettingsExtraLarge, SettingsBook and SettingsTabletop, supplement supported Devices.PHONE/FOLDABLE/TABLET. Include all rows and states above, long DE/ES/PT-BR, 200%, mixed switch states, all three confirmations, repeated folder names, long locations, read errors with/without rows, enqueue/clear/remove pending and failed, ad entry present/absent with inert locals only. No live provider, system UI, files or SDK.

**New acceptance files and cases** (same K, future execution only):

- `test/K/SettingsFolderStateTest.kt` (S07,16-24): delayed/empty/failed/stale read, retry twice, picker double activation, cancellation, launch exception, duplicate, refused, successful addition, same-name distinct URIs, removal failure/reload. Assert one launch, guard release, no false empty, no grant mutation on retry and no implicit scan.
- `test/K/SettingsConfirmationStateTest.kt` (S22-24,35-41): all three request kinds, competing questions, stale callback, disappeared folder, cancel, duplicate accept, cancellation and exception. Assert zero writes before confirmation, one matching operation after, guards released, no premature or duplicate scan success, no automatic destructive retry. Fake use cases only.
- `test/K/SettingsPreferenceInteractionTest.kt` (S25-33,42-44): slow preference emissions, rapid plus/minus, both bounds, failed save, all independent viewer combinations, app-start and privacy answers; assert one write per deliberate toggle, count convergence, no changed defaults, no implicit consent or playback.
- `test/K/SettingsAdaptiveTest.kt` (S01-45): Robolectric widths 599/600,839/840,1199/1200,1599/1600 and heights 479/480,899/900 dp; inject book/tabletop, rotate with pending question, picker and scrolled folder list, resize on Categories return. Assert same key, focus, request and offset, no duplicated launch, replay or hinge overlap. Check API 32 versus 33+, first ask, rationale, granted, externally changed answer and resume without prompt.
- `androidTest/K/SettingsControlsTest.kt` (S01-45): preserve tags, one guarded Up/Back pop, predictive cancel, modal Back/outside, one Categories push, independent Open/Remove, fake SAF and permission results, app details unavailable, no viewer app, all seven switches by row/thumb/keyboard/TalkBack, count announcements, all dialog verbs and outcomes. Verify gated ad entry truth table with fake callback, missing Activity/error handling and zero invocation while hidden. Check light/dark composites, 200% fonts, gesture/three-button insets and optional foldable AVD during authorized execution. Never operate on a real library or live consent form.

#### 5.5 Statistics

**T | Understand the collection.** Recommended: Claude Opus 5.5 · Think ON · Effort Extra High, for preserving live aggregate semantics and scroll identity through recovery and adaptive reflow. Fallback: none - no equivalent cross-provider execution established for the combined Flow and Compose work. Depends on F (safe regions and window classes) and W (theme, feedback and guard conventions). Binding for T in §11: T01-T29, manifest, previews and acceptance cases below.

**Access and callers today.** One `Screen.Statistics` destination (Screen.kt:30) in `feature-home`, not a Home tab. `HomeTopBarActions` (HomeTopBar.kt:67-79) sends guarded NavigateTo via `reduce` (HomeViewModel.kt:106) and `HomeEffects` (HomeScreenWiring.kt:40). `screenEntries` (NavDisplay.kt:60-61) calls `StatisticsScreen` (`feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/stats/StatisticsScreen.kt:36-42`); a restored stack may also return via `MainActivity.onCreate` (MainActivity.kt:56-57). No account, ad, purchase, permission, scan or minimum collection gate. `StatisticsScreen` collects lifecycle-aware VM state; `StatisticsScreenContent` alone hosts `StatisticsContent` on Success (StatisticsScreen.kt:40-41,80-99). Its only other call is a preview (StatisticsContent.kt:208-217). No toolbar actions beyond Up, menu, FAB, sheet, dialog, picker, snackbar, toast, input, drill-down or refresh control in the scaffold or report (StatisticsScreen.kt:51-103; StatisticsContent.kt:45-60,140-203). This is a read-only report; no separate detail destination or protected launch path to enable.

`StatisticsContent` (StatisticsContent.kt:53-58) calls SummarySection, FormatsSection, LastScanSection and optionally TopAuthorsSection; all four use private `StatSection` and `StatRow` (StatisticsContent.kt:63-137). They are T-local, not cross-feature widgets. Below Report = `ui/widgets/StatisticsContent.kt`, Screen = `ui/stats/StatisticsScreen.kt`, VM = `ui/stats/StatisticsViewModel.kt`. Findings are source observations, not rendered checks.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| T01 Frame | StatisticsScreenContent, Screen:55-79 tagged Scaffold and padded full-size Box | Keep scaffold, align bar and bounded content to F safe region, consume insets once | Last value stays clear of system bars | Android edge-to-edge | none | T |
| T02 Title | StatisticsScreenContent, Screen:58-60 Collection Statistics (values/strings.xml:75) | Keep small M3 start title; allow wrapping and height growth at large scale | Understand scope without clipping | M3 top app bar | none | T |
| T03 Up | StatisticsScreenContent, Screen:60-70 mirrored labelled arrow disabled during guard lock | No change to location, name, tag or guard; maintain 48 dp target | Familiar return from every state | M3 navigation | none | T |
| T04 System Back | StatisticsScreenContent, Screen:51-53 shares guard with Up; StatisticsScreen, Screen:41 calls goBack | No change, retain active handler through lock | Prevent second pop through host | Android Back, single activation | none | T |
| T05 Loading | StatisticsScreenContent, Screen:81-87 centered tagged spinner; StatisticsViewModel, VM:24-37 starts Loading | Add localized loading semantics, keep spinner until actual answer | No apparent empty library while waiting | M3 indeterminate progress | Also shown during manual retry | T |
| T06 Error | StatisticsScreenContent, Screen:91-99 centered error text only; loadStats, VM:38-42 catches stream failure | Keep tagged reason, wrap in scrollable centered group with Retry below | Recovery beside failure, not hidden in navigation | M3 error feedback | Remains until explicit retry or exit | T |
| T07 Retry | loadStats, VM:28-48 started by init only; StatisticsUIState.kt:5-9 no retrying variant | Add one filled 48 dp Retry in Error, route to VM through a guarded action | Recover without leaving and reopening | Android lifecycle, single activation | Error to Loading to live Success or Error; no scan or automatic retry | T |
| T08 Zero collection | StatisticsScreenContentEmptyPreview, Screen:140-144 uses Success(CollectionStats()); StatisticsContent, Report:53-57 still builds three cards | Add short empty explanation beside total zero, keep all supplied values | Distinguish a successful empty result from a broken scan | M3 empty states | Conditional copy only; never hide independent category or scan data | T |
| T09 Report scroll | StatisticsContent, Report:45-59 tagged unkeyed LazyColumn of spaced cards | One keyed adaptive lazy grid, one or two columns, same reading order | Compare adjacent sections without horizontal scrolling | Android adaptive grids | Restore logical section on resize and retry | T |
| T10 Card | StatSection, Report:140-151 full-width surfaceVariant with 2 dp elevation | Flat surfaceContainerLow, 16 dp inner spacing, consistent shape, no ripple | Group related numbers without implying taps | M3 filled cards | none | T |
| T11 Heading and rule | StatSection, Report:151-161 bold primary titleMedium and 20% onSurfaceVariant divider | Mark heading, use onSurface and spacing instead of faint rule | TalkBack heading navigation and legible hierarchy | M3 typography, contrast | none | T |
| T12 Row geometry | StatRow, Report:174-201 weighted label, trailing unweighted value | End-align exact counts, use tabular digits where supported, stack value below label when measured width is insufficient | Compare magnitudes without losing names or digits | Android scalable text | none | T |
| T13 Row icon | StatRow, Report:180-188 optional decorative 20 dp icon with null description | Keep decorative semantics, omit repeated history/person glyphs and duplicate book glyph on unread | More room for long author names and counts | Android nonredundant semantics | none | T |
| T14 Labels and numbers | StatRow, Report:189-201 separate bodyMedium/bodyLarge texts; Report:65-134 integer toString | Format whole counts in current app locale without abbreviating; group label and value into one spoken pair | Read large collections and hear what each number measures | Android localization, TalkBack | Display formatting only, no new rounding or sorting | T |
| T15 Total | SummarySection, Report:63-70 LibraryBooks and tagged total first | Lead summary with headlineSmall count and existing label; retain value tag on number | Answer collection size immediately | M3 emphasis | none | T |
| T16 Read | SummarySection, Report:71-75 ImportContacts and read count | Keep first reading-state row under total, compact label Read | Compare finished books directly | M3 concise labels | none | T |
| T17 In progress | SummarySection, Report:76-80 MenuBook and count | Keep between read and unread, full localized label | Find unfinished books at a glance | M3 grouping | none | T |
| T18 Unread | SummarySection, Report:81-85 LibraryBooks and unread count | End reading-state group with Unread, use supplied count | Avoid treating started books as unread | M3 grouping | none | T |
| T19 Favorites | SummarySection, Report:86-90 heart and count | Separate from reading states with spacing; keep named count | Avoid adding an overlapping subset to the total | M3 information hierarchy | none | T |
| T20 Categories | SummarySection, Report:91-95 Total categories | Label User categories, keep zero | Clarifies exclusion of built-in All | Android accurate labels | none | T |
| T21 CBZ | FormatsSection, Report:100-102 literal CBZ and count | Keep first, resource-backed invariant acronym and T14 count | Match file extensions exactly | Android localization | none | T |
| T22 CBR | FormatsSection, Report:103 literal CBR and count | Keep second, same acronym treatment | Stable comparison across updates | M3 consistency | none | T |
| T23 CB7 | FormatsSection, Report:104 literal CB7 and count | Keep third, preserve digit and zero values | Distinguish CB7 from CBT | Android legibility | none | T |
| T24 CBT | FormatsSection, Report:105 literal CBT and count | Keep fourth, preserve independent value | No missing format mistaken for a missing query | M3 consistency | none | T |
| T25 PDF | FormatsSection, Report:106 literal PDF and count | Keep fifth; use short Formats heading over all five | Scan exact counts without interpreting a chart | M3 concise headings | none | T |
| T26 Files seen | LastScanSection, Report:111-117 History and lastScanTotalFiles | Last scan heading, Files seen row, separate from library total | Avoid confusing scanned files with available comics | M3 grouping | none | T |
| T27 Processed | LastScanSection, Report:118-123 History and lastScanProcessedComics | Keep Processed as comics beside its exact value; no success percentage | Avoid implying unprocessed files failed | Android truthful feedback | none | T |
| T28 Author visibility | StatisticsContent, Report:56-58 only mounts TopAuthorsSection for nonempty list | No change to gate; heading Most represented authors when present | Avoid empty card or implying a popularity survey | M3 progressive disclosure | none | T |
| T29 Author entries | TopAuthorsSection, Report:127-136 person icon, name and count in received order | Preserve full names and order, wrap naturally, announce name and comic count once | Distinguish long credits and ties | Android reading order, text scaling | none | T |

**Interaction and data contract.** Today and after, one tap on Home's analytics icon opens the report, zero further taps to read the main result, vertical scroll for lower sections, one Up or system Back to return. No typing, IME, selection, editable filter or concealed actions. Keep summary first and the only new action, Retry, immediately under the error near mid-screen rather than in the top corner. Previously no local recovery; one tap now replaces leaving and re-entering. Tab/keyboard focus only on real controls, Enter/Space activates once, keyboard scrolling remains available. TalkBack traversal follows visual row order: Up, title, status or sections with heading then individual label/value pairs. Announce loading/error transitions politely, not every counter on each emission. Preserve independent lookup of TOTAL_COMICS_VALUE in the unmerged tree; no duplicate speech. No pull-to-refresh: `GetCollectionStatsUseCase.invoke` (GetCollectionStatsUseCase.kt:11-12) already subscribes to the combined data; retry replaces a terminated observation only. A folder rescan would be unrelated work.

`ComicsRepository.getCollectionStats` (ComicsRepository.kt:183-253) combines counts and preferences, not a single transactional snapshot. Total and favorites use `getComicsCountByCriteriaFlow` (ComicsDao.kt:107-128), not Home's current search. `getReadCount` and `getInProgressCount` (ComicsDao.kt:212-216) exclude hidden rows; in progress requires not read and last_page > 0. Unread is supplied as total minus read minus in progress (ComicsRepository.kt:237-243); preserve this contract, never recompute from favorites or infer page completion. `getUserCategoryCount` (CategoryDao.kt:42-44) excludes the All name case-insensitively. `getCbzCount` through `getPdfCount` (ComicsDao.kt:218-231) match visible filename suffixes; no claim that they exhaust the total. `getTopAuthors` (ComicsDao.kt:233-234; ComicsRepository.kt:211,228-235) groups non-null, nonempty author strings on visible comics, descending count, limit five; no tie-break, splitting credits or invented rank. Scan preferences fall back to zero on missing keys or empty-preferences recovery (ComicsRepository.kt:205-210,230-231); zero does not establish never scanned, current progress or a date. No derived chart, percentages, trend, new permissions, storage, ad surface, decoder, progress write or query change. Keep VM `countsForLog` (StatisticsViewModel.kt:51-56) counts-only, never include author names.

**Adaptive and visual acceptance.** F compact <600 dp phone/folded: one column, 16 dp gutters and gaps. Medium 600-839 unfolded/tablet portrait: one centered column capped at 680 dp with 24 dp gutters. Expanded 840-1199 landscape: two columns, Summary then Formats, Last scan then optional Authors; keep each card intact, no stretched last card. Large 1200-1599 and extra-large ≥1600: same grid capped at 1120 dp. Fall back to one column if safe region cannot fit two 360 dp cards plus gutters/gap or scaled labels require wider cards. Height <480 dp: compact top bar and scrollable status group; 480-899 normal; ≥900 show more rows without inflating glyphs. Book: larger clear side, start on tie; tabletop: larger usable half, lower on tie. Keep bar, cards and Retry together inside safe region, never straddle hinge. One destination and one scroll owner. Hoist grid state above loading/error branches; save first visible section key and offset, restore containing row after layout, nearest surviving section if Authors disappears. Do not reset scroll on count changes or steal focus during live updates.

Both themes use §8 verified surface/onSurface for bar and frame, surfaceContainerLow/onSurface for cards, error on actual frame and primary/onPrimary for Retry. Today primary on surfaceVariant and translucent divider (Report:146-159) require actual token evaluation, not an assumed pass. Check rendered system bars, progress, Retry pressed/focused states, icon tint and disabled Up with W; require 4.5:1 text, 3:1 large text/icons/control boundaries, visible focus, 48 dp interactive targets and no clipped labels at 200%. No rendered result claimed.

**Binding edit manifest and sequence.** Relative to `feature-home/src/`, K = `java/dev/diegoflassa/comiqueta/home/ui`; braces enumerate exact files.

1. `main/K/stats/StatisticsViewModel.kt` (T05-07): keep init load, existing sealed Loading/Success/Error (StatisticsUIState.kt:5-9), 500 ms debounce and error reporting. Add retry entry accepting only Error via atomic transition to Loading before launching; join/cancel prior observation before replacement, propagate cancellation and maintain one active subscription. No restart on recomposition, healthy stream, fold or Back. No new persistence or effect channel.
2. `main/K/stats/StatisticsScreen.kt` (T01-09) and `main/K/widgets/StatisticsContent.kt` (T08-29): wire VM retry through stateless content, keep shared Back guard and all six existing tags (StatisticsScreenTestTags.kt:4-9). Implement safe layouts, keyed sections, locale-aware formatter refreshed on app locale change, semantics and zero-state copy. `main/res/{values,values-de,values-es,values-pt-rBR}/strings.xml`: change only Statistics keys, reuse existing Retry resource, add loading/empty copy and localized headings/labels. Define invariant format names once as nontranslatable resources in default values. Coordinate these same resource files with H; do not rename statistics_title used by Home's action or edit Home chrome.
3. Colocate previews in the two UI files. Current `StatisticsScreenContent` loading, empty, error and data phone/tablet fixtures (Screen:107-160), `StatisticsContentDataPreview` (Report:205-218) phone/tablet only, no explicit dark variants there. Preserve local profiles and review markers. Add paired ComiquetaThemeContent Light/Dark StatisticsPhonePortrait, StatisticsPhoneLandscapeShort, StatisticsUnfolded, StatisticsTabletPortrait, StatisticsTabletLandscape, StatisticsLarge, StatisticsExtraLarge, StatisticsBook and StatisticsTabletop; supplement supported Devices.PHONE/FOLDABLE/TABLET. Include isolated section/row with and without icon, all states, retry progress, empty with retained categories/scan, no authors, five long synthetic names with ties, large grouped values, long DE/ES/PT-BR and 200% fonts. No services or real library data.

**New acceptance files and cases** (same K, future execution only):

- `test/K/stats/StatisticsObservationTest.kt` (T05-08): fake Flow and virtual time; before first emission no zeros, burst debounce at 499/500 ms, real zero Success, data updates, failure before/after data, double Retry and repeated failure, cancel on VM clearance. Assert one active observer, no automatic retry, one replacement per accepted tap and no writes.
- `test/K/stats/StatisticsReportLayoutTest.kt` (T08-29): Robolectric widths 599/600, 839/840, 1199/1200, 1599/1600 and heights 479/480, 899/900 dp; inject book/tabletop, split resize and rotation while scrolled. Verify safe bounds, column fallback, section order, anchor across error/retry, author disappearance, distinct sentinel counts for all 13 fixed metrics and one to five author pairs, locale changes, no fabricated scan history or derived totals.
- `androidTest/K/stats/StatisticsControlsTest.kt` (T01-29): assert existing tags, exactly one pop on rapid Up plus Back, predictive cancel versus commit, one Retry via touch/keyboard, no action on static rows or pull, headings and paired TalkBack output, no duplicate live announcements, gesture/three-button insets, 48 dp controls and light/dark contrast at large font. Validate optional foldable AVD during authorized execution; H owns the Home launch regression, T does not duplicate its route or guard.

### 6. Full visual audit, shared and non-screen elements

**40 audit units X01-X40**, counting one rendered family or supporting contract per row, including preservation checks, not 40 extra screens. The 185 screen rows (51 H + 34 V + 26 C + 45 S + 29 T) own local variants; references below identify integration, not a second implementation. Production caller census excludes previews/tests. Paths use the owning module's `src/main/java/dev/diegoflassa/comiqueta/` plus `core/{theme,ui,navigation,data}`, `ads`, `navigation` in app, or the §5 packages. X = audit identifier, not a work package. A task on a no-change row owns the regression check only.

**Entry reconciliation.** `settings.gradle.kts:25-31` includes app, core and five features; `app/build.gradle.kts:86-91` includes all six dependencies together. `android-application-convention.gradle.kts:80-92` release/debug, no product-flavour screen graph found; debug resource overlays `app/src/debug/res/xml/backup_rules.xml` and `core/src/debug/res/values/config.xml` are not alternative UI. No separate release/debug Kotlin screen entry found. Do not infer configured ad availability from variant names. Seven main `*Screen.kt` matches = five §5 route files + `Screen.kt` keys + `LastScreen.kt` restoration. Eight serializable key types, five entries, three unregistered. One launcher; no registered purchase, bookmark, dedicated Favorites, catalog, detail, onboarding or settings subroute in `screenEntries` (NavDisplay.kt:43-63). No internal sheet, date/time picker or extra XML activity found. No inference of a purchase entitlement, activation of dormant code or removal of serialization support. Merged third-party activities, historic stacks and actual remote availability are not proved by source; unexpected paths block affected changes until reconciled, not permission to add UI.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| X01 Launcher/splash | MAIN/LAUNCHER → MainActivity, app AndroidManifest.xml:28-42; onCreate, MainActivity.kt:41-45 installs before super; Theme.Comiqueta.Starting, themes.xml:4-16 uses launcher icon/ground then DayNight.NoActionBar | No change; check cold and restored start, no duplicate app bar | Immediate familiar launch | Android SplashScreen | none | F |
| X02 Window | onCreate, MainActivity.kt:45-47 edge-to-edge, navigation contrast enforcement off; adjustResize, AndroidManifest.xml:32 | Publish measured bounds and fold data without moving the Activity's effects | Keyboard cannot accidentally select landscape | Android window metrics | Layout input only | F |
| X03 Root surface | onCreate, MainActivity.kt:59-67 → ComiquetaRoot, ComiquetaRoot.kt:24-34 fills background around injectable display | Provide F above display, retain seam and default ground; W supplies opaque destination frames | Stable reflow, no global recolouring | Compose state ownership | none to active entry | F, W |
| X04 Back fallback | ComiquetaRoot, ComiquetaRoot.kt:28-39 registers after display at depth >1; processIntent, NavigationViewModel.kt:64-74 drops last only above one | No change; verify actual dispatch priority, not just source order, including child locks | Avoid exit or double pop | Android predictive Back | none | F |
| X05 Navigation host | ComiquetaRoot:26 → NavDisplay, NavDisplay.kt:21-39 collects live stack, 300 ms fade pair | No change to host or motion; verify zero animation scale, outgoing/incoming frames and focus | Keep spatial continuity | M3 motion | none; transition overlap is not two-pane navigation | F |
| X06 Live routes | screenEntries, NavDisplay.kt:43-62; NavigationUIState.kt:4 Home; HomeTopBarActions, HomeTopBar.kt:70,82 → HomeEffects, HomeScreenWiring.kt:40-42 → T/S or Viewer URI; SettingsEffects, SettingsScreenWiring.kt:52 → C | No change; preserve five identities and direct comic open | No intermediate selection screen | Navigation 3 | none | F |
| X07 Dormant keys | Screen.kt:15-21 Catalog, Bookmark, Favorites absent from screenEntries; processIntent, NavigationViewModel.kt:30-46 accepts generic keys/stacks | No change, no senders found; verify H11 stays a filter. Block if a saved unsupported key can reach display | Prevent broken routes | Android restoration safety | none; do not silently rewrite history | F |
| X08 Return variant | onCreate/onSaveInstanceState, MainActivity.kt:54-57,72-74 → LastScreen.follow/save/restore, LastScreen.kt:27-58 → toSavedState/toBackStack, BackStackState.kt:12-15; processIntent, NavigationViewModel.kt:32-61 | No change; test setting on/off, absent/corrupt bundle, nonempty restore only into initial state, equal-top suppression and append-not-reset Home | Retains intended return context | Android saved state | none | F |
| X09 VM owner | hiltActivityViewModel, hiltActivityViewModel.kt:10-12 Activity cast in defaults H HomeScreen.kt:23, V ViewerScreen.kt:49, C CategoriesScreen.kt:42, S SettingsScreen.kt:73, T StatisticsScreen.kt:37; X06 passes VM | No change; don't invoke defaults from themed wrappers, dialogs or previews | One consistent stack | Hilt lifecycle | none | F |
| X10 Theme selector | ComiquetaRoot.kt:29 → ComiquetaThemeContent, ComiquetaTheme.kt:11-45 system dark or explicit parameter; dynamic path commented | Opt in per migrated content, same selector and preview override | Predictable day/night contrast | M3 roles | No new preference or wallpaper adoption | W |
| X11 Type | ComiquetaTypography, Typo.kt:15-80 Roboto normal/medium/bold plus Default title/search/tab/bar; HomeTopBar.kt:51, ComicSearchField.kt:64, CategoriesSection.kt:85, HomeBottomAppBar.kt:87-91 | §7 type scale, preserve title identity and geometry styling path | Stop window size multiplying accessibility text | M3 typography | none | W |
| X12 Dimensions | ComiquetaDimen, Dimen.kt:9-26; inputHeight 40 also used by ComicRowCover, ComicListItem.kt:99 and rememberEdgeGestureExclusion, EdgeGestureExclusion.kt:29-30 | Separate field minimum and target from legacy dimension; never enlarge exclusions via shared constant | Easier touch without losing Back area | Android targets | none to old consumers | W |
| X13 Window scaling | getCurrentResolution/calculateScale, Scaling.kt:8-30, Resolution.kt:3; Int.toDp, IntExtensions.kt:8-12; Dp/TextUnit/TextStyle.scaled, DpExtensions.kt:13-17, SpExtensions.kt:13-18, TextStyleExtensions.kt:7-10 | F supplies real classes; consumers replace geometric scaling, not a global change to helpers | Stable type/spacing on short and large windows | Android adaptive | Reflow instead of uniform zoom | F, §5 |
| X14 Cutout path | BottomBarShape.createOutline, Shapes.kt:11-30 → HomeBottomBarBody, HomeBottomAppBar.kt:77-123; fromWidth, HomeBottomBarGeometry.kt:35-50 | No change to path, proportions, circle or portrait usage. H05 alone switches landscape | Fixed thumb landmarks | Owner #1, KI-06 | none in portrait including square | H |
| X15 Bounce | rememberBounceGuard/run/release, BounceGuard.kt:14,26-64 timed 350 ms; callers below | No change to utility. Keep one instance per action across competing affordances | Repeated tap cannot navigate twice | UI_RULES §19 | none to interval | W |
| X16 In-flight work | ActionGuard.claim/release, ActionGuard.kt:13-21 atomic; HomeViewModel.kt:82 Add, ComicOrganizingViewModel.kt:44 save, ViewerViewModel.kt:85 cover, CategoriesViewModel.kt:51-52 save/delete, SettingsViewModel.kt:76-77 Add/clear | No change; hold through real completion including picker, failure and cancellation | Prevent duplicate writes past debounce window | Android single activation | none | W |
| X17 Folder display | folderName/folderLocation/folderLabel, FolderName.kt:19-43 → ComicsFolderUriItem, MonitoredFoldersSection.kt:107-110; handleFolderSelected, HomeViewModel.kt:429; SettingsViewModel.kt:173,323,333,357,359 | No change to fallback or URI identity; S20 wraps location | Distinguish repeated names safely | Android SAF | none | S |
| X18 Context/stack helpers | Context.findActivity, ContextExtensions.kt:7 → createBannerAdView, BannerAdView.kt:94 and NativeAdView.kt:104,155; Stack.copy, StackExtensions.kt:5-10 no production import found, X08 uses List | No change; no adoption as navigation or new ad path | Avoid changing protected ownership | Android lifecycle | none | F |
| X19 App bars | HomeTopBar.kt:36-55, ViewerTopBar, ViewerBars.kt:43-78, CategoriesScreenContent, CategoriesScreen.kt:78-93, SettingsTopBar, SettingsScreen.kt:163-179, StatisticsScreenContent, StatisticsScreen.kt:55-72 | Shared small bar slots, H brand/actions, V immersive exception, C/S/T Up | Consistent orientation and escape | M3 top app bar | Only H02 scroll and V06 blocking-state visibility differ | W |
| X20 Search style | getOutlinedTextFieldDefaultsColors, Color.kt:169-179 → ComicSearchField, ComicSearchField.kt:59-78 only | Distinct field edge/cursor and minimum, H16-17 owns IME and clear | Focus stays visible with text | M3 outlined fields | none in W | W |
| X21 Edit style | dialogTextFieldColors, Color.kt:186-194 → CategoryEditDialog, CategoryEditDialog.kt:32-40 only | Share explicit field roles including error, retain separate label | Find invalid name immediately | M3 supporting text | C17-20 owns submission | W |
| X22 Row/card | ComicListItem.kt:55-81; CategoryItem, CategoriesContent.kt:81-111; settingsRowColors, SettingsColors.kt:29-35 → ViewerSettingsSection.kt:81-140, SettingsActionSections.kt:46-49,74-87,107-137; StatSection/StatRow, StatisticsContent.kt:140-201 | Common wrapping row slots; static, single-action or separate trailing action, no fake ripple on totals | Prevent opening a book on More or editing a static row | M3 lists | none in W | W |
| X23 Selection | BottomNavItem.kt:38-58, CategoriesSection.kt:53-89, SectionHeader.kt:94-124, CategoryChoice, ComicCategoryDialog.kt:76-94, ThumbnailItem, ThumbnailNavBar.kt:99-120, SwitchRow, ViewerSettingsSection.kt:118-140 | Distinct selected marker plus semantics; keep radio, tab, button and switch roles distinct | State understandable without hue | WCAG 1.4.1 | H/C/S/V retain intent ownership | W |
| X24 Status/actions | HomeBody, HomeScreenContent.kt:113-141; ViewerBody.kt:29-50; CategoriesContent.kt:41-64; SettingsList, SettingsScreen.kt:233-240; StatisticsScreenContent, StatisticsScreen.kt:80-99 | Shared pending/empty/error/retained and button styles; never infer load from zero alone | Recover where failure occurred | M3 feedback | §5 owns state and retry changes | W |
| X25 Assignment modal | ComicOrganizing.kt:14-22 → ComicCategoryDialog.kt:38-70 empty, Close or radio selection | Shared safe modal, no Save or destructive styling | One selection commits | Android modal focus | none to assignment | H |
| X26 Editor modal | CategoriesScreenContent, CategoriesScreen.kt:103-112 → CategoryEditDialog.kt:22-57 Add/Rename | Same shell with IME-safe footer, C15-21 | Draft visible during correction | M3 dialog | Busy dismissal gate in C only | C |
| X27 Delete modal | Same caller → CategoryDeleteDialog.kt:21-45 named confirmation and Keep | Shared confirmation, preserve tag and consequence | Safe first focus | M3 destructive action | C24 checks target | C |
| X28 Settings modal | SettingsScreen.kt:87-94,121-131,158 → SettingsConfirmationDialog, SettingsConfirmation.kt:20-57; SettingsViewModel.kt:167-176,221-228,245-251 | Shared shell for Remove/Clear/Rescan; last is not Delete | Exact verb before committing | M3 confirmation | S39-41 owns pending request | S |
| X29 Book popup | ComicCoverItem.kt:99-108 and ComicListItem.kt:81 → ComicMenu.kt:40-92 | Bound anchor and menu to safe region; retain favorite variants and category | No off-hinge item or obscured cover | M3 menus | H37-39 only | H |
| X30 Reader popup | ViewerTopBar → OverflowMenu, ViewerBars.kt:43-108 | Inline chrome disclosure, not shared popup over artwork | Keep panels readable | Android reading continuity | V08-10 dismissal and status | V |
| X31 Snackbar | HomeScreen.kt:30-67 → HomeScreenContent.kt:57 SnackbarHost; HomeEffects, HomeScreenWiring.kt:35-53 indefinite Retry | Inverse roles and wrapping action above chrome; no second host | Reach recovery without hiding search | M3 snackbar | H50 fallback only | H |
| X32 Toasts | HomeEffects, HomeScreenWiring.kt:44; ComicOrganizing.kt:19; ViewerScreen.kt:83,88; CategoriesScreen.kt:53; SettingsScreen.kt:98, SettingsEffects/openFolder, SettingsScreenWiring.kt:47,108, privacySection, SettingsActionSections.kt:115,127 | No custom global toast; retain platform outcomes except H49-51, V10/19/20, C07/18/26, S19/24/27/38 | Avoid duplicate speech, persist actionable failures | Android feedback | Only §5 replacements | H,V,C,S |
| X33 Scan card | HomeScreenContent.kt:71-79 → ScanBanner/ScanCard, ScanBanner.kt:62-131,184-220 | H45-47 in flow with explicit phase and OK | First row usable during scan | M3 progress | H owns toggle and placement | H |
| X34 OS scan notification | SafFolderScanWorker.kt:67,202,259 → ScanNotification.info, ScanNotification.kt:15-49 channel, title/content, ongoing progress | No change; verify initial and updating notifications independent of banner dismissal | Background work remains discoverable | Android foreground service | none | H |
| X35 External UI | rememberFolderPickerLauncher/rememberNotificationPermissionLauncher, HomeScreenWiring.kt:83-96; rememberPermissionLauncher/rememberFolderPickerLauncher/openFolder/openAppSettings, SettingsScreenWiring.kt:60-120 | No styling of SAF, permission, ACTION_VIEW or app details. Verify cancel, denial, return and missing handler | No unintended relaunch | Android Activity results | S15/17 only at handoff | H,S |
| X36 Consent/forms | onCreate, MainActivity.kt:50-65 → gather/publish/showPrivacyOptionsForm, AdConsent.kt:68-142; AdConsentState.kt:37-40 defaults NotGathered/null → X37-40 and SettingsList, SettingsScreen.kt:193-194,231 → privacySection, SettingsActionSections.kt:99-147 | No change to startup, debug geography, locals, required flag plus callback, policy card, form or error paths; fake gate checks only | Protect independent choices | Owner #5 | none; live #36 TBD | W,S |
| X37 Banner | HomeViewModel.kt:67 → HomeScreen.kt:58 → shownBannerUnit/HomeScreenContent, HomeScreenContent.kt:44-60,84-108 → BannerAdView/createBannerAdView, BannerAdView.kt:32-114 nonblank + consent, AndroidView, lifecycle, FULL_WIDTH or BANNER | No change to SDK, theme, size request, eligibility or load; isolate original ground and inset owner | Prevent phantom slot, clipping and extra requests | KI-06, owner #5 | none; width conflict is a blocker below | W,H |
| X38 Native ad | NativeAdView, NativeAdView.kt:65-104,139-202 gated caller-supplied XML and destroy path, no production caller found | No change; verify no inflation/request from new hosts | Preserve disabled path | Android lifecycle | none | W |
| X39 App-open ad | LoadAppOpenAd, AppOpenAdController.kt:33-55 enabled/unit/consent checks, no production caller found | No change; check startup never invokes loader | No new interruption | Consent boundary | none | W |
| X40 Interstitial/rewarded loaders | LoadInterstitialAd, InterstitialAdController.kt:30-52 and LoadRewardedAd, RewardedAdController.kt:30-52 same three gates, neither called in production found | No change; assert zero new load/show calls on navigation, resume and reflow | No invented paywall or reward flow | Consent boundary | none | W |

**Caller closure.** X13 `Int.toDp` feeds Scaling.kt:21; only Dp/Sp extensions call the scale calculation, TextStyle delegates all three metrics. Replace scaled layout calls in the §5 edits: H HomeTopBar, ComicSearchField, CategoriesSection, ComicsContent, SectionHeader, HorizontalComicsRow, EmptyStateContent, ScanBanner, ComicListItem, ComicCoverItem, BottomNavItem (preview look at :67, not X14); T StatisticsContent; V ViewerBody, ViewerBars, ThumbnailNavBar, WebtoonContent; C CategoriesContent; S SettingsScreen, AppStartSection, MonitoredFoldersSection, PermissionsSection, PrivacySwitchesSection, SettingsActionSections, ViewerSettingsSection. Do not use `.scaled()` for F measurements. X15 instances: HomeTopBarActions, HomeTopBar.kt:67-68; BottomNavItem.kt:38; ComicsContent.kt:72; SectionHeader.kt:52; ScanCard, ScanBanner.kt:113; StatisticsScreen.kt:52; ViewerScreen.kt:134 and OverflowMenu, ViewerBars.kt:84; CategoriesScreen.kt:74; SettingsScreen.kt:146,188-191 (Back, open/remove, permission and app settings); manageCategoriesSection/privacySection, SettingsActionSections.kt:44,105; SwitchRow, ViewerSettingsSection.kt:125 for S29-33,42-44. No guard on typing, continuous gestures or intentional accumulating steps. App privacy observers `onCreate` (MainActivity.kt:51-54) stay outside composition. No global refresh: X24 presents owner-provided recovery only.

### 7. Consistency patterns

**W | Shared presentation, after F, before H/V/C/S/T.** Recommended: Claude Opus 5.5 · Think ON · Effort Extra High, for isolating theme changes across mixed legacy and migrated surfaces, modal focus and state layers. Fallback: none - no equal-quality cross-provider match established for this combination. Binding W manifest for §11; X03,10-16,19-24,36-40 and §8. W builds once; §5 callers adopt in their own slices. No central event bus, navigation callback, business state, timer or secondary guard inside a generic widget.

| Pattern | Carrier and adoption contract |
|---|---|
| Frame, heading, Up | F SafeRegion + ReadableColumn, W AppTopBar wraps M3 TopAppBar with title/navigation/action slots, zero duplicate insets. Start aligned, 16/24 dp gutters, titleMedium 16/24 sp, wrap/grow. H02 brand 20/20 retained without area multiplier, H03-04 trailing, no Up. C02-04/S02-04/T02-04 mirrored Up shares the existing Back guard. V05-08 custom opaque chrome uses same target/focus contract. No action behind a new overflow. |
| Rows, cards, groups | W ContentRow builds on M3 ListItem, supporting copy below bodyLarge 16/24, bodyMedium 14/20, small status 12/16; heading then 8 dp, groups 24 dp, internal 16 dp, 12 dp card corners, flat 0 dp tonal elevation. H32-38/C10-14/S05-06,20-22,29,34/T10-14; static paired value or labelled separate trailing actions, never nested duplicate clicks. T keeps measured value alignment. |
| Form, filter and selection | W FieldDefaults for H16/C17; 56 dp minimum instead of 40 scaled, 8 dp corners, 16 dp gutters instead of search 20/23/30, no forced height. Label, input, error, recovery in reading order. H alone owns CategoriesSection, SectionHeader and BottomNavItem; selected underline/check plus state, tab type 16/20, bar 10/20 base with H06 fit alternative. S alone owns SwitchRow/PreloadRow and RowDivider. Don't generalize filters into routes. |
| Primary, secondary, destructive | W ActionButton uses M3 Button/TextButton, one labelled commit adjacent to task; FAB only H09/C05, in-flow Add S16, Retry near failure. W AppDialog uses F SafeDialogFrame with M3 dialog content, 480 dp cap, wrapping or stacked footer, scroll body, safe Cancel first on destructive requests, verb and consequence, no default destructive Enter. H40-42 immediate radio choice, C15-25 editor/delete and S23/36/38-41 confirmations retain distinct dismissal contracts. |
| Empty/loading/error | W StatusBlock offers labelled spinner, heading, explanation, optional action and retained-content strip, not a full-screen overlay. H12-15/28/49-51, C06-09/26, S07/18-19/24, T05-08 and V17-20/23/33 with reader roles. Only one polite outcome per transition. Focus stays with draft or initiating key. No fabricated Retry, toast replay, auto-scan or pull gesture. |
| Input and motion | W ControlFeedback: visible 2 dp focus ring with contrasting gap, 48 dp distinct minimum hit boxes, selected/disabled/busy semantics, progress beside busy label, touch/Enter/Space/TalkBack share callback. Decorative icon null, meaningful standalone icon named. Keep platform motion scale, no movement when reduced, no animated reordering of live lists. X05 unchanged. |

**Exact W edits.** In §§7-10 `J = java/dev/diegoflassa/comiqueta`, `K = J/core`, `R = {values,values-de,values-es,values-pt-rBR}`; substitute literally, braces enumerate files, not patterns. Order: (1) edit `core/src/main/K/theme/ComiquetaTheme.kt` to expose resolved dark choice and scoped presentation, add `core/src/main/K/theme/PresentationScheme.kt` for §8 M3 copies and role mapping. Do not edit legacy Color.kt, Dimen.kt, Typo.kt or Shapes.kt. (2) Add `core/src/main/K/ui/{AppTopBar,ContentRow,FieldDefaults,ActionButton,AppDialog,StatusBlock,ControlFeedback}.kt` with colocated previews, using F primitives and caller-supplied localized strings and modifiers/tags. (3) Add `core/src/test/K/theme/PresentationContrastTest.kt`, `core/src/test/K/ui/{SharedComponentsTest,SharedRenderMatrixTest}.kt`, `core/src/androidTest/K/ui/SharedAccessibilityTest.kt`. No other W edits. F provides test dependencies. No consumer must adopt just to compile W.

**Adoption boundary.** Apply presentation inside the five §5 content owners, not globally around NavDisplay. Capture original scheme before override and restore around X37 and S45 (including original row colours, typography, spacing and disabled state); keep S45's original helper branch in SettingsColors.kt when other rows migrate. No primary-equality detection in new code: legacy `ColorScheme` getters compare against light primary (Color.kt:279-325,329-454), so migrated widgets must not call them with the new primary. W checks both scopes nested, popped and recomposed. V owns `ViewerPalette.kt` as a reader-specific scheme builder and preserves white paper, not a global dark override.

**Resource integration in consumer manifests, not speculative W keys.** H/T reuse `retry` (HomeScreenWiring.kt:35). When the first other module adopts the same Retry (order H then V), V also moves it to `core/src/main/res/R/strings_common.xml` as `common_retry`, removes `retry` from `feature-home/src/main/res/R/strings.xml` and updates `feature-home/src/main/J/home/ui/{home/HomeScreenWiring,widgets/HomeLoadStatus}.kt`; T/C/S use the promoted key. C promotes existing `action_cancel` to `common_cancel` in the same core files, removes local copies in `feature-{categories,settings}/src/main/res/R/strings.xml` and updates CategoryEditDialog.kt:54, CategoryDeleteDialog.kt:42 and `feature-settings/src/main/J/settings/ui/components/SettingsConfirmation.kt:57` together. Keep specific verbs local. These cross-module edits are ownership-only additions to §5, not parallel rewrites (UI_RULES.md:14-17,26-32).

**W acceptance.** PresentationContrastTest recomputes unrounded §8 pairs and all permitted layers, verifies legacy values and explicit dark override independent of system mode. SharedComponentsTest uses fake delayed callbacks, idle/loading/empty/error/data/retained, long labels, read-only/disabled, double activation, busy dismissal, radio and separate trailing action; zero forbidden callbacks, one accepted callback through owner, no hidden nodes or guard reset on resize. SharedRenderMatrixTest runs §10, captures both scopes including inert banner/Policy baseline and checks sample pixels, focus and bounds. SharedAccessibilityTest checks keyboard, IME, Back cancel/commit, modal confinement/return, 200% text, target bounds and merged/unmerged semantics. Reject style leakage, duplicate announcements, any dropped tag, clipping, or a threshold failure. Use H48/S45 and existing ad gate regressions with fakes for actual integration, never stimulate dormant production loaders.

### 8. Colour tokens and contrast, both themes

**Method.** Calculated sRGB values, not screenshot claims. Hex RGB, opaque unless stated; ratios Light/Dark in that order, rounded to two decimals only for display. For each layer bottom-up, channel = round(alpha × foreground + (1 − alpha) × background) in 8-bit sRGB, then divide by 255; linearize c ≤ .04045 as c/12.92, otherwise ((c+.055)/1.055)^2.4. Y = .2126R + .7152G + .0722B; contrast = (lighter Y + .05)/(darker Y + .05). Require ≥4.5 text, ≥3 large type, meaningful graphics and boundaries, including our disabled labels. Compare before rounding. App-defined values from ComiquetaLightColors/ComiquetaDarkColors and scheme builders (Color.kt:16-165,196-270). **M** marks assumed Material default role/layer pending resolved BOM and pixel verification, not an assertion about a rendered component. Ratios for role pairs do not prove the caller picked the pair.

| Ground / ink or edge | Current Light ; Dark (contrast) | Proposed Light ; Dark (contrast) and reason |
|---|---|---|
| background/onBackground | 231F20/FFFFFF ; FFFFFF/333333 (16.30/12.63) | FCF8F8/1C1B1B ; 231F20/F8F8F8 (16.30/15.35), match surface polarity for default controls. Legacy root/ad scope unchanged |
| surface/onSurface | FCF8F8/1C1B1B ; 231F20/F8F8F8 (16.30/15.35) | Same, bar/page/row/field. Identity comes from warm paper and ink |
| primary/onPrimary | BCBCBC/231F20 ; 231F20/FFFFFF (8.58/16.30), fill vs surface only 1.80/1.00 | 231F20/FFFFFF ; FFFFFF/231F20 (16.30/16.30); edge 15.46/16.30, reuse ink for links, cursor and progress |
| primaryContainer/onPrimaryContainer | FFFFFF/231F20 ; 231F20/FFFFFF (16.30/16.30), edge 1.05/1.00 | Same as new primary pair (16.30/16.30); distinct FAB silhouette |
| secondary/onSecondary | 5F5E5E/FFFFFF ; C8C6C5/313030 (6.46/7.73) | Same, checked switch, track vs row 6.13/9.58 |
| secondaryContainer/onSecondaryContainer | 333333/FFFFFF ; F2F2F2/231F20 (12.63/14.56) | Same, scan and selected treatment |
| tertiary/onTertiary; container/on | 1E1E1E/FFFFFF ; FFFFFF/303030 (16.67/13.20); E5E2E1/1C1B1B ; 474646/E5E2E1 (13.34/7.30) | Same; reserve, no extra accent |
| error/onError; errorContainer/on | BA1A1A/FFFFFF ; FFB4AB/690005 (6.46/7.72); FFDAD6/93000A ; 93000A/FFDAD6 (7.24/7.24) | Same for destructive and explanatory states; errors move to matching grounds |
| surfaceVariant/onSurfaceVariant | FFFFFF/444748 ; FFFFFF/333333 (9.37/12.63), latter ink on actual dark surface 1.29 | E5E2E1/444748 ; 3A3939/C8C6C5 (7.27/6.76), muted ink on surface 8.89/9.58. V paper explicitly FFFFFF both |
| surfaceContainer lowest, low, normal, high, highest with onSurface | FFFFFF,F6F3F2,F1EDEC,EBE7E6,E5E2E1 (17.19,15.57,14.78,14.00,13.34); 0E0E0E,1C1B1B,201F1F,2A2A2A,FFFFFF (18.18,16.18,15.48,13.52,**1.06**) | Keep except dark highest → 3A3939 (10.84). Explicit low cards, high menus/dialogs, no tonal tint over these |
| dim/bright with onSurface; outline/outlineVariant vs surface | DDD9D9/FCF8F8 (12.28/16.30); 141313/3A3939 (17.46/10.84). 747878/C4C7C7 (4.24/1.61); 8E9192/444748 (5.13/1.74) | Keep. Outline for controls, variant only decorative, never sole divider of interactive regions |
| inverseSurface/inverseOnSurface + inversePrimary | 313030/F4F0EF + C8C6C5 (11.63,7.73); E5E2E1/313030 + 5F5E5E (10.21,5.02) | Keep message; action uses inverseOnSurface too (11.63/10.21), underline to distinguish |
| scrim; transparent; reader | 000000 both, transparent 00000000 (Color.kt:272-277); ViewerScreenContent, ViewerScreen.kt:153 black/white 21.00 | Black .32 once; no text on scrim. V01 readerSurface/onReaderSurface 191919/FFFFFF both 17.58, no sampling or image alteration |

**Actual placements and composites.** Legacy custom role values at Color.kt:77-100,142-165,279-454 map to the consumers below. The proposed values are the named pairs above, not raw layout constants.

| Foreground and actual underlay (caller) | Current arithmetic L/D | Proposed arithmetic L/D |
|---|---|---|
| settingIconTint, HomeTopBarActions, HomeTopBar.kt:77,89 on M surface; BottomNavItem.kt:53-57 icon/text on HomeBottomBarBody, HomeBottomAppBar.kt:105 | 231F20/FFFFFF 15.46/16.30; selected 333333/FFFFFF 11.99/16.30, idle BCBCBC both **1.80**/8.58; AddFolderButton:230-231 primary pair above | onSurface 16.30/15.35; selected same + underline, idle onSurfaceVariant 8.89/9.58, Add 16.30/16.30. No geometry change |
| CategoriesSection.kt:53-89 tabs/indicator and SectionHeader.kt:106,124 mode icons on background | selected BCBCBC/333333 8.58/12.63; idle FFFFFF/BCBCBC 16.30/**1.90** | selected container 12.63/14.56 with mark, idle 8.89/9.58; indicator on page 16.30/15.35 |
| ComicSearchField.kt:64-78; getOutlinedTextFieldDefaultsColors, Color.kt:169-178 | 333333 text/cursor on F8F8F8 11.90 both; icon 444748/333333 8.82/11.90; border equals fill **1.00**, outer edge 15.35/**1.06** | surface text/focus 16.30/15.35, hint/icon 8.89/9.58, outline 4.24/5.13; selection variant fill/onSurface 13.34/10.84 |
| ComicRowDetails/ComicRowEndIcon, ComicListItem.kt:115-163 and ComicMenu.kt:45,61 on M filled highest | black 16.30/21.00; B1B1B1 **1.66/2.14**; 333333 9.81/12.63; green 00FF00 **1.06/1.37**. White 50% track over card = F2F1F0/FFFFFF, primary **1.68**/16.30 | low card onSurface title/check/menu 15.57/16.18; supporting 444748/C8C6C5 8.49/10.10. Primary on variant track  (use explicit onSurface for active segment: 13.34/10.84); outline around track vs low 4.05/5.41 |
| ComicCoverItem.kt:41,82-108 over art; ScrollTrackIndicator, HorizontalComicsRow.kt:189-230 | white on 60% black over black/white = 000000/666666, 21.00 to 5.74 both. Green can equal art 1.00. Half-white track over black/white = 808080/FFFFFF, primary 2.08 to 1.90 L (can hit 1.00), 4.13 to 16.30 D. 333333 thumb on F2F2F2 11.29 both, track on page 14.56/**1.12** | No overlay. Same caption/track as list; shelf uses onSurface vs variant 13.34/10.84 plus outline 4.24/5.13 |
| ScanCard/ScanEndControl/ScanProgressBar, ScanBanner.kt:109,143-152,193-220 | copy/arrow 12.63/14.56; OK 6.65/14.56; primary vs white track **1.90**/16.30 | copy/OK/active on secondaryContainer 12.63/14.56, track same ground with outlined extent, no elevation tint |
| StatSection/StatRow, StatisticsContent.kt:148-200; CategoriesContent.kt:55 and StatisticsScreen.kt:94 | primary on white **1.90**/16.30, labels/icons 9.37/12.63; 20% rule DADADA/D6D6D6 1.40/1.45 decorative. Error on M page **2.52/1.70** | low headings/counts 15.57/16.18, supporting 8.49/10.10; remove rule. Error on page 6.13/9.60, low 5.85/10.12 |
| pageSecondaryText/settingsRowColors/settingsSwitchColors, SettingsColors.kt:16-45; PermissionItem, PermissionsSection.kt:147,163,174; ComicsFolderUriItem, MonitoredFoldersSection.kt:141 | 80% page D3D2D2/5C5C5C 10.80/6.69, M row 494747/CDCDCD 8.75/10.25; Granted primary 8.58/16.30, rationale 16.30/12.63, swapped errorOnBackground 9.60/6.46. Checked thumb 6.46/7.73 | opaque page/row 16.30/15.35, Granted 15.46/16.30, use error 6.13/9.60 not legacy swap. Checked unchanged; unchecked outline and thumb on surface 4.24/5.13; position plus checked semantics |
| M high dialog/menu, CategoryEditDialog.kt:38, CategoryDeleteDialog.kt:25, ComicCategoryDialog.kt:43,89-90, SettingsConfirmation.kt:31-55, ComicMenu.kt:92, OverflowMenu, ViewerBars.kt:95-108 | explicit onSurface copy/radio/focused label 14.00/13.52; M primary text action on high **1.55/1.14** if inherited; filled primary label 8.58/16.30. Unfocused M outline 3.64/4.52 | high onSurface for titles, options, dismiss, radio and icons 14.00/13.52, supporting 7.63/8.43, field opaque as search, error on high 5.26/8.45, commit 16.30/16.30, delete 6.46/7.72; V inline 17.58 |
| SnackbarHost, HomeScreenContent.kt:57; M black .32 dialog scrim | M inverse pair/action 11.63/10.21 and 7.73/5.02. Scrim over legacy page 181516/ADADAD, not the opaque dialog ground | inverse pair for both; .32 black over new page ABA9A9/181516, black/white glyph 8.98/18.14 if dimmed; modal text on high only, obscured content inert |
| ViewerTopBar/ViewerBottomBar, ViewerBars.kt:73-75,127,146; ViewerErrorText, ViewerBody.kt:57 | .85 surface over black then white endpoints D6D3D3 to FCF9F9 L, 1E1A1B to 444141 D. onSurface 11.55 to 16.41 / 16.22 to 9.51. Error on black **3.25**/12.37 | 17.58 both for copy, icon and explicit error with label; opaque through transitions. Unknown actual art/frames still render |
| PagePlaceholder, PageArtwork.kt:54-62; WebtoonPageItem, WebtoonContent.kt:149-157; ThumbnailItem, ThumbnailNavBar.kt:111-139 | .30 white on black → 4D4D4D; .70 ink → 47494A/3B3B3B **1.07/1.33**; white spinner 8.45, M primary spinner 4.45/**1.93**. Thumbnail ink on white 9.37/12.63, border **1.90**/16.30 against white, arbitrary image unknown | 17.58 both on opaque gutter for number, spinner, focus, external selection; transparent image paper unchanged |
| System glyphs, MainActivity.onCreate, MainActivity.kt:43-47; LightSystemBarIcons.kt:19-26; launcher_color, colors.xml:3 | Model black L/white D on top surface 19.92/16.30, on bare legacy background **1.29/1.00**. White D or V on white imagery 1.00; white on light .85 bar over white 1.05. Splash 1B1B1B with white 17.22, black 1.22 | Cover status/navigation strips with surface 19.92/16.30 or V 17.58, no change to splash. Actual OS alpha, gesture handle, three-button scrim, IME, SDK and transient bars require capture |

**Control layers.** M risk probe: .12 onSurface disabled fill then .38 onSurface ink on high yields 8D8B8A/D2CFCE **2.19** and 888888/434343 **2.79**. On surface 969393/E1DDDD **2.26**, 848282/3D393A **2.98**. M .38 icon alone on surface 2.29 L for legacy setting tint, 3.52 D. Current Light primary button .10 onPrimary press 7.20, Dark 12.09; current inversePrimary snackbar action with .10 layer 6.17/**4.43**. These are calculated stacks, not claims that every M3 implementation uses that alpha. W sets explicit opaque disabled variant/onSurface 13.34/10.84 with lock or unavailable wording and disabled semantics, keeps error text outside state layers and focus ring on unmodified ground. Busy preserves enabled colours and blocks repeat activation. One state layer at a time, ink over ground then opaque ink over result, no compounded ripple: hover .08, focus/press .10, drag .16 where applicable. Computed L/D series:

| W pair | Hover | Focus/press | Drag stress |
|---|---|---|---|
| page/bar onSurface | 13.88/12.26 | 13.37/11.43 | 11.78/9.36 |
| idle tab/secondary ink on surface | 7.84/8.10 | 7.57/7.65 | 6.88/6.62 |
| low card onSurface | 13.34/12.93 | 12.73/12.21 | 11.21/10.04 |
| high dialog/menu onSurface | 12.01/10.71 | 11.54/9.92 | 10.15/8.21 |
| selected/scan | 9.89/12.46 | 9.29/12.00 | 7.57/10.59 |
| primary/FAB | 12.83/13.92 | 12.09/13.43 | 9.78/11.80 |
| destructive | 5.77/6.71 | 5.60/6.45 | 5.05/5.76 |
| inverse action | 9.24/8.93 | 8.68/8.58 | 7.21/7.73 |
| reader (outline only) | 17.58/17.58 | 17.58/17.58 | 17.58/17.58 |

Use onSurface for all actionable row ink during interaction; keep switch tracks, field interiors and control edges opaque outside the layer. Sample resolved M3 defaults, pressed ripple maxima, focus, disabled, selected, animated elevation and actual system windows in §10. Never certify unknown backgrounds, SDK content, platform toast or curl shadow from a token. A mismatch requires recalculation and explicit role correction in the owning slice, not lowering thresholds.

### 9. Adaptive layouts and shared mechanism

**F | Window and safe-region foundation, first, no dependency on W.** Recommended: Claude Opus 5.5 · Think ON · Effort Extra High, for the coordinate transforms, lifecycle, restoration and fold/IME race conditions. Fallback: none - no equivalent cross-provider quality established for those interacting constraints. Binding §11 manifest X01-09,13-14,18 and §10 infrastructure. F provides measurements and layout primitives in the existing root without moving destinations, changing colours or activating feature layouts before adoption.

1. `gradle/libs.versions.toml`, `app/build.gradle.kts`, `core/build.gradle.kts`: min SDK 29 (`Configuracoes.kt:12`, android-application-convention.gradle.kts:58, android-library-convention.gradle.kts:31), Compose BOM 2026.12.00 and Navigation 3 runtime/UI 1.2.2 (`libs.versions.toml:45,51-52`). Add version-catalog `ax-window` = `androidx.window:window:1.4.0` as explicit stable baseline, implementation in app only. Check resolved version/API, compile SDK, Kotlin metadata and dependency convergence in execution before adoption; no forced downgrade or BOM/Nav changes. Use existing lifecycle-runtime-compose alias (:195) directly in app for lifecycle collection. Core has Robolectric and UI/M3 (core/build.gradle.kts:29-52); add BOM-aligned ui-tooling-preview, debug ui-tooling and ui-test-manifest, test + androidTest ui-test-junit4, Android resources in local tests. Use existing app Robolectric/Compose setup (app/build.gradle.kts:99-105,122). No adaptive-navigation3 or adaptive artifact needed: measurement covers all five widths and three heights, no dual destinations or scene strategy. Unresolvable WindowManager compatibility blocks F, not a model heuristic.
2. Add `core/src/main/K/ui/{WindowProfile,SafeRegion,ReadableColumn,SafeDialogFrame}.kt` and `app/src/main/J/WindowProfileHost.kt`; edit `app/src/main/J/ComiquetaRoot.kt` only for injection around display, preserving X03-05 order. WindowProfile holds immutable primitive measurements and immutable region values, exposes LocalWindowProfile and pure classifier; no Activity, mutable Rect or WindowManager type crosses into core. One host uses current Activity `WindowMetricsCalculator.computeCurrentWindowMetrics` bounds in px, refreshed on configuration, density, view layout and multi-window resize; observe `LocalWindowInfo.current.containerSize` as invalidation, not device resolution. Compare raw width/height before IME, inset subtraction, caps, rounding or pane selection. Divide by current density as floating dp for thresholds; measure available root constraints separately. Ignore transient zero bounds until valid, keep last coherent snapshot, initial measured single region if no feature. No screen-size flags, orientation resource or reference scaling.
3. Collect `WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity)` once while STARTED, cancel on owner change/disposal, publish empty features on confirmed removal. Combine with current measurements, convert window-relative feature bounds to root pixels by subtracting root positionInWindow, not display origin twice. Clip to actual viewport. Split around every separating, fully occluding or HALF_OPENED FoldingFeature; vertical half-open = book, horizontal = tabletop. Preserve zero-thickness fold lines as exclusions, leave 8 dp clearance each side, handle off-centre and multiple splits. Flat nonseparating, nonoccluding crease alone needs no split. Recompute after rotation, reject stale incompatible coordinates, hold unsafe placement until refreshed. No hardware report on ordinary windows means a single region. Exercise injected feature records without a real tracker in previews/tests.
4. SafeRegion places a single stable content slot in the chosen rectangle; optional secondary slot is **only V controls from that same entry**. ReadableColumn constrains width, not lazy scroll ownership. SafeDialogFrame hosts an edge-to-edge dialog window with platform default width off and explicit coordinates relative to its own origin; apply one scrim, constrain focus, scroll body and wrap footer, expose dismiss to owner. Position H popup via bounded anchor coordinates, flip/clamp away from hinge, restore focus; V disclosure inline. Subtract safeDrawing/cutout and IME union once on intersecting edges, consume handled insets before Scaffold, never sum IME and nav padding. Keep edge backgrounds full bleed. H delegates bottom inset to bar or banner as X37 (HomeScreenContent.kt:46-60,84-88; HomeBottomAppBar.kt:64-67), reserve IME excess only. V owns immersive strips and physical-edge exclusions. No global IME padding.
5. Preserve route, VM, launchers, guards, effect collectors and saveable slots above geometry decisions. Move placement, not content identity. Key lazy anchors by logical ID and offset, restore after data/layout, retain text selection and focus by trigger; no window-keyed restart, new stack, duplicate observer or new progress dispatch. Back dismisses IME/modal/menu first as §5, then the existing guarded route; at root Android exits. Narrowing with Viewer or Categories open keeps that exact destination on top; a supporting dock rejoins V, not Home. No destination is popped by resize.

| Consumer | Compact <600 dp | Medium 600-839 dp (unfolded/portrait tablet) | Expanded 840-1199 dp; large 1200-1599; extra-large ≥1600 | Book / tabletop and compact height |
|---|---|---|---|---|
| H01-51 | 16 gutters, up to 3 books | 24 gutters, 4 | 5/6/7, grid 1200, list/search 720 max | Larger side/start tie; larger half/lower tie. Short landscape scrolls top, scan in flow |
| V01-34 | Fit, horizontal dock | Dock ≤720 | Dock ≤960, chrome ≤1200, webtoon ≤840 all three | Larger side/start tie + opposite dock; upper art/lower controls. Short: 80 end dock if ≥240 art remains |
| C01-26 | One list, 16 gutters | ≤680, 24 gutters | ≤720 all three | Larger/start; lower if usable else upper. Short icon FAB and scrollable editor |
| S01-45 | One list, stack actions | ≤680 | ≤720 all three | Larger/start; lower if usable else upper. Short compact top and stacked modal actions |
| T01-29 | One report column | One ≤680 | Two ≤1120 total if two 360 cards plus gaps fit, otherwise one | Larger/start; larger/lower tie. Short scrollable status |

Height compact <480 dp, medium 480-899 normal, expanded ≥900 more visible rows/art, not bigger controls. Region constraints may reduce columns or force compact controls without changing window class. **All H windows with height ≥ width, including square, split and IME-open, keep visible 360×56 cutout format and integrated action unchanged**. Feed actual host width and actual window short side to unchanged `fromWidth`; never cap bar to list, split its actions, change its scale formula or use the rail because a subregion looks wide. Landscape only H05 start strip. If no region fits the intact control set and independent 48 dp targets, or X37's SDK FULL_WIDTH exceeds a safe region, block that configuration for owner/SDK resolution; do not hide, clip, re-request, stretch, cross the hinge or change eligibility to pass.

**F acceptance and exact new tests.** `core/src/test/K/ui/WindowProfileTest.kt`: classifier below/at/above every boundary including fractional density and square ±1 px, zero and stale bounds, RTL tie, zero-width fold, occlusion, multiple and off-centre splits, IME intersection. `core/src/test/K/ui/SafeRegionLayoutTest.kt`: Robolectric §10 layouts, dialog/anchor clamping, measured child rectangles fully inside one region, no double inset, saveable draft/caret/focus/key offset survive recreation. `app/src/test/J/WindowProfileHostTest.kt`: fake layout flow, stop/start/dispose, ordinary/book/tabletop/flat/split rotations, changing origin/density and IME-only resize, one active subscription and unchanged stack/owner. `app/src/test/J/AdaptiveRootTest.kt`: real root with injected inert entries, verify X01-09 default/restore/depth, child guard priority, predictive cancel/commit and no duplicate pop/push/effect across resizes, one settled destination. Retain existing root/return/consent regressions. F passes only with unchanged pre-adoption rendering and no unaccounted lifecycle event; feature tests in §5 gate adoption separately. Optional authorized foldable AVD verifies real callbacks, keyboard, Back, rotation and gesture edges; synthetic posture tests mandatory.

### 10. Preview coverage and additional render matrix

**One contract for F, W and all §5 owners.** No existing `@Preview` found in app root, core theme/UI or ad production sources. Preview the inert root frame and safe primitives, not MainActivity, VM acquisition, SDK loaders or the worker. Existing screen/widget fixture locations and missing cases are itemized in §5.1-5.5. `PREVIEW_STANDARD.md:10-37,59-88,92-100` controls Studio annotations, not arbitrary render-test bounds. `ComiquetaThemeContent` (ComiquetaTheme.kt:25-46) is the actual wrapper; `ComiquetaTheme` is the accessor, not an invokable substitute. Nest the same opt-in scheme as production. Preserve review markers verbatim with their states.

| Studio axis | Binding requirement |
|---|---|
| Every supported state | One private PascalCase `XxxStatePreview` with stacked `@Preview` pair, `showBackground = true`, `locale = "en"`, names `Xxx · State · Phone` and `Xxx · State · Tablet`. Phone exactly `spec:width=1080px,height=2520px,dpi=420`; Tablet exactly `spec:width=1200px,height=2000px,dpi=240`. No widthDp/heightDp, generic IDs, landscape specs or extra device annotations. Both are portrait, about 411×960 and 800×1333 dp, neither validates expanded width |
| Dark | Custom dark styling gets same-spec variants with `uiMode = Configuration.UI_MODE_NIGHT_YES` and ` · Dark` suffix. If split across functions give every annotation of that state identical `group = "Xxx · State"`; otherwise omit group. Automatic-only swaps still render in both themes in the harness, not blanket nonstandard annotations |
| Placement | Same component file, `// region Previews`, fixtures immediately above; idle first then loading, empty, error, success and extra states. Dialog/overlay on full-size scrim, not a second dim layer. H moves annotations from HomeScreenPreviews.kt and HomeScreenStatePreviews.kt to HomeScreenContent.kt, keeping only necessary fixture helpers in the old files or removing emptied files; move EmptyStateContent previews from HomeBottomAppBar.kt:287 to EmptyStateContent.kt. ViewerPreviewFixtures.kt is data only. No new standalone preview files |

| Owner and source inventory | Required additional fixture coverage, in both schemes |
|---|---|
| F X02-05/13, new primitives in §9 | WindowProfileHost inert display, SafeRegion single/split/occluded, ReadableColumn narrow/capped, SafeDialogFrame short/tall/IME, fold through center and offset, root baseline. Colocate in new UI files, use injected profile, not live sensors |
| W X10-12/19-24 | AppTopBar brand/Up/actions/long title, ContentRow static/action/trailing/wrapped/selected, FieldDefaults search/editor empty/typed/focus/error/read-only, ActionButton normal/destructive/secondary/busy/disabled, AppDialog question/editor/choices/long stacked actions, StatusBlock initial/retained/empty/error/retry/success, ControlFeedback focused/selected/locked. Include protected legacy nesting with inert stubs |
| H | HomeScreenPreviews.kt:15,67-120 and HomeScreenStatePreviews.kt:13-153, BottomNavItem.kt:66-118, HorizontalComicsRowForPreview, HorizontalComicsRow.kt:117-179. Exercise real row/indicator instead of preview-only proxy, every H01-51 fixture including plus/cutout vs strip, all flags, paging edges, menu and snackbar states |
| V | ViewerScreen.kt:193-256, ViewerBars.kt:153-165, ThumbnailNavBar.kt:153-185, WebtoonContent.kt:170-200, ZoomablePage.kt:111-172. V01-34 including immersive, menu, physical selection, failed halves, odd tail and edge-marked transparent pages |
| C | CategoriesScreen.kt:115-194, CategoriesContent.kt:115-166, CategoryEditDialog.kt:60-131, CategoryDeleteDialog.kt:48-58. C01-26 including stale list, caret, refusal, failure and named delete; exclude built-in ID |
| S | SettingsScreen.kt:249-352, SettingsConfirmation.kt:67-78, SettingsActionSections.kt:155-161. S01-45 including seven independent switches, bounds, denial alternatives, repeated names, three confirmations, error/pending and fake privacy present/absent |
| T | StatisticsScreen.kt:107-160, StatisticsContent.kt:205-218. T01-29 including zero with independent data, retry, optional authors, ties, large values and stacked rows |

**Additional render harness, not extra Studio profiles.** F adds `core/src/testFixtures/J/core/ui/WindowRenderMatrix.kt`, enables Android test fixtures in `core/build.gradle.kts` and adds `testImplementation(testFixtures(project(":core")))` in `app/build.gradle.kts` and `feature-{home,viewer,categories,settings}/build.gradle.kts`; expose immutable pure cases, not production dependencies. Core tests use the same fixture source via local test-fixture support. Verify variant resolution before W. W's SharedRenderMatrixTest and F's SafeRegionLayoutTest/AdaptiveRootTest consume it; §5 Robolectric HomeAdaptiveLibraryTest, ViewerAdaptiveLayoutTest, CategoriesAdaptiveTest, SettingsAdaptiveTest and StatisticsReportLayoutTest render their own internal stateless content using those cases. No cross-feature visibility widening. Use Robolectric native graphics, actual density/configuration and measured Compose constraints, injected folds/insets, deterministic fonts/fallback, frozen animation frames and in-memory captures. No external screenshot service or live file, network, ad, analytics, consent, font-provider or billing request.

| Case suffix from §5 | Additional measured render cases (dp unless stated) |
|---|---|
| PhonePortrait / PhoneLandscapeShort | Both exact local profiles and transposes at original density; 360×800, 800×360, 320×480, 480×320, square 600×600 and ±1 px. Check portrait bar through IME changes |
| Unfolded / TabletPortrait / TabletLandscape / Large / ExtraLarge | 720×840, 800×1280, 1280×800, 1440×960, 1680×1050. Supplement with resolved `Devices.PHONE`, `Devices.FOLDABLE`, `Devices.TABLET` dimensions and rotations where tooling supports them, harness only; log unsupported mappings, never silently replace mandatory profiles |
| Boundaries | Width 599/600/601, 839/840/841, 1199/1200/1201, 1599/1600/1601 crossed with height 479/480/481, 899/900/901. Resize without recreation and recreate mid-action, include split-screen and multi-density runs |
| Book / Tabletop | 900×1000 vertical at x=440..460; 1000×900 horizontal at y=440..460; repeat as separating line, off-centre fold, nonseparating flat, posture removal and compact region with keyboard. Check full hit rectangles, popup, focus, artwork and banner space |

Cross every supported state with Light/Dark and the device families; stress short, long and very long EN, DE, ES, PT-BR, RTL traversal, 1×/2× font scale, cutouts, gesture/three-button and IME insets. Use the same state factories as UI tests, synthetic titles and local artwork; no fabricated production state. Record case, bounds, theme, locale, scale and failing role/key, not private content. Reject clipping, hidden action, hinge intersection, changed protected baseline, wrong target, duplicate activation, lost anchor or contrast below §8. Actual OS, IME, TalkBack, predictive Back, gestures and real folding remain execution checks, not static-preview passes.

### 11. Ordered implementation tasks

Each task incorporates the cited numbered manifest, its path substitutions, all row-level changes and preservation checks, test files and cases, preview inventory, §9 layout row and §10 matrix as binding parts of that task. §7 resource promotions and §10 fixture setup are explicit additions to the local manifests. Keep each slice compilable with its dependencies alone. Before advancing, check affected builds, regressions, both schemes and the task's acceptance cases; report blocked checks rather than treating them as passes. G is the final integrated gate, not a substitute for slice verification.

#### F. Window foundation

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Reconcile fold coordinates, IME and root lifecycle. Fallback: none - no equivalent established for simultaneous window and restoration races.

No dependencies. Implement §9 steps 1-5 and §10 test-fixture manifest first, including all six consuming/build modules listed there and the catalog. Bind X01-X09, X13-X14, X18. Replace reliance on global scaling for layout decisions with measured classes and safe placement, without switching existing screens yet. Provide injected profiles and colocated F previews. `WindowProfileTest`, `SafeRegionLayoutTest`, `WindowProfileHostTest` and `AdaptiveRootTest` must prove every threshold and posture, unchanged default rendering, one active collector while started, zero after disposal, one settled entry, no extra Back pop, lost state, inset duplication or hinge intersection. Stop on incompatible dependencies or uncertain restore reachability (§13).

#### W. Shared presentation

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Isolate scoped roles and accessible modal focus. Fallback: none - no equivalent established for mixed protected and migrated rendering.

Requires F. Apply §7 Exact W edits (1)-(3), adoption boundary and W acceptance, X03, X10-X16, X19-X24, X36-X40. Build the §8 opt-in schemes and seven UI files over F's bounded content and modal primitives, not a global palette replacement. `PresentationContrastTest`, `SharedComponentsTest`, `SharedRenderMatrixTest` and `SharedAccessibilityTest` cover §10 W fixtures, both themes and every state layer. Require all unrounded thresholds, zero protected baseline changes, one semantic activation per action, safe modal focus return and zero new ad calls. Leave X13/X14 geometry and feature behaviour to their owners.

#### H. Library

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Coordinate three pagers with keyed reflow and fixed chrome. Fallback: none - no equivalent established for paging races under cutout constraints.

Requires F and W. Execute §5.1 manifest 1-4, H01-H51, X13-X17, X19-X20, X22-X25, X29, X31-X35, X37 and §10 H preview relocation. Implement generation-aware loading before the adaptive feed. Replace positional grid rows and overlaid status with keyed 3/4/5/6/7-column targets, measured fallback, readable list, in-flow scan and opaque captions. Preserve one-tap opening; category intersects active tab. Keep portrait bar and landscape-only 80 dp strip mutually exclusive, including book/tabletop. `HomeScopeAndLoadTest`, `HomeAdaptiveLibraryTest`, `HomeLibraryInteractionTest` and `HomeFeedbackAndInsetsTest` must show no stale/false empty result, one manual recovery, one push or picker, restored query/selection/book/shelf offsets, intact covers and exact H05 geometry. Reject X37 clipping or duplicated inset ownership.

#### V. Reader and resume

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Reconcile gesture ownership with physical page and dwell. Fallback: none - no equivalent established for asynchronous spread restoration across routes.

Requires F, W and H for the integrated journey and §7 `common_retry` promotion. Execute §5.2 manifest 1-4, V01-V34, X13, X15-X16, X19, X23-X24, X30, X32, §7 Retry edits and §10 V fixtures. Separate open/page failures, reserve opaque controls, then reconcile physical indices before publishing turns. Implement compact/medium/expanded dock caps, short-height end dock and same-entry book/tabletop supporting controls. `ViewerRecoveryTest`, `ViewerReadingAnchorTest`, `ViewerAdaptiveLayoutTest`, `ViewerGestureOwnershipTest` and `ViewerChromeTest` must prove one action per gesture, no turn on cancel/pinch, no artwork intersection at fit, no synthetic progress event and correct second-half selection, webtoon end and foreground recovery.

**Additional V test file:** `app/src/test/java/dev/diegoflassa/comiqueta/LibraryResumeJourneyTest.kt` (local Robolectric, not app instrumentation). Use ComiquetaRoot's display seam and NavDisplay's entry provider with the real navigation VM, HomeScreen and ViewerScreen, test-scoped VM owners and deterministic collaborators. Use synthetic identifiers, isolated storage and controlled page inputs, real progress recorder and a shared in-memory backing store for the save/read path. Keep the store but replace the reader owner on reopen so a cached page cannot pass as persistence. No production visibility changes or live SDK. If the fixture cannot isolate these boundaries, block this test rather than substituting static screen states.

1. Seed a long list with two similar titles and a known seven-page book. Search, select the correct issue with missing cover, assert one Viewer push carrying its URI. Exercise list and grid. Select zero-based page 3, including as the second half of a spread. Verify page 4 of 7, not the spread index.
2. With controlled time from position dispatch, verify no write for that selection at 2,999 ms; at 3,000 ms drain scheduled work and verify one matching save. In a separate run leave early and verify the prior persisted page survives. Rotate, fold, resize and toggle chrome in settled reading; verify no index correction to page 2, duplicate turn or additional write caused by reflow. Respect the existing same-URI dwell restart on actual reopen.
3. Back once to the same query, mode and keyed anchor. After the library emission, verify the localized page 4 of 7 caption. Reopen in one tap with a fresh reader owner and verify physical index 3, correct spread and cover target. Open the other book and verify no carry-over. Repeat with single-page and webtoon anchors, canceled Back, rapid turns, and return-to-last-screen on/off separately from progress. Exercise controlled CBZ/CBR/CB7/CBT/PDF samples through the §5.2 format checks; fake page inputs alone do not certify decoding.

#### C. Categories

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Keep target and draft stable through validation and writes. Fallback: none - no equivalent established for modal races and deletion integrity.

Requires F, W and V's common Retry. Apply §5.3 manifest 1-3, C01-C26, X13, X15-X16, X19, X21-X24, X26-X27, X32, §7 `common_cancel` promotion including Settings references and §10 C fixtures. Replace close-before-write with retained editor and inline errors; keep confirmed deletion distinct. One keyed list, 680/720 dp caps, compact FAB and ≤480 dp modal in the usable region. `CategoriesObservationTest`, `CategoriesMutationTest`, `CategoriesAdaptiveTest`, `CategoriesInteractionTest` and `CategoriesDataSafetyTest` must prove one observer, no duplicate Save from Done, exact draft/selection after failure and rotation, zero stale or canceled deletes, one confirmed delete clearing only the assignment, built-in All untouched.

#### S. Settings

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Coordinate independent preference owners and external results. Fallback: none - no equivalent established for confirmation replay and privacy isolation.

Requires F, W, V and C for promoted resources and the Categories return path. Apply §5.4 manifest 1-4, S01-S45, X13, X15-X17, X19, X22-X24, X28, X32, X35-X36 and §10 S fixtures. Introduce typed single-use requests and bounded preload serialization before reordering sections; preserve the isolated Policy branch. Stack actions when narrow, cap the list at 680/720 dp, keep each ≤480 dp modal clear of the hinge and IME. `SettingsFolderStateTest`, `SettingsConfirmationStateTest`, `SettingsPreferenceInteractionTest`, `SettingsAdaptiveTest` and `SettingsControlsTest` must verify all three confirmations, zero replay, one enqueue result, seven independent switches, exact 0-5 bounds, permission refresh without prompt and preserved folder/route focus. Hidden privacy entry must never invoke a callback.

#### T. Statistics

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Preserve live aggregate meaning and keyed layout during recovery. Fallback: none - no equivalent established for combined Flow and adaptive accessibility checks.

Requires F, W, H and V for the Home entry and shared Retry; independent of C/S logic. Apply §5.5 manifest 1-3, T01-T29, X13, X15, X19, X22, X24 and §10 T fixtures. Replace terminal error-only display with manual resubscription, then implement one column through medium and two within 1120 dp only when both cards fit, retaining one scroll owner. `StatisticsObservationTest`, `StatisticsReportLayoutTest` and `StatisticsControlsTest` must verify the 499/500 ms boundary, one live subscription, all 13 fixed metrics and zero to five supplied authors in order, retained section anchor and no writes, scans or invented totals.

#### G. Integrated validation

Recommended: Claude Opus 5.5 · Think ON · Effort Extra High. Diagnose cross-module failures without compromising test isolation. Fallback: none - no equivalent established for source remediation under library-safety constraints.

Requires accepted F, W, H, V, C, S and T. No new feature, layout, fixture or file. Validate the union of the seven manifests, §10 matrix, V journey, §13 checks and §14 ledger using §15 last. Route failures back to the named owner and its files, rerun affected checks and the final sequence; unexpected out-of-manifest work requires explicit scope review. No sign-off from a successful build alone.

### 12. Out of scope

| Exclusion | Reason and preservation check |
|---|---|
| New routes, dual destinations, catalog, bookmark or dedicated Favorites, unexposed deletion shortcut | X05-X09 and §5.3 show no required reachable path. Keep keys, stack semantics and guards; no new sender or automatic history cleanup |
| Page sampling, dynamic theme, auto-spread, manga remapping, new audio or billing UI | V's fixed surround guarantees contrast without a preference. Preserve system theme, actual gestures, stored switches and dormant player; no purchase change or inferred entitlement |
| File access, decoder, database, bookmark, progress policy and scan engine rewrites | Existing owners suffice. Verify isolated grants, association safety, dwell, all formats and scan outcomes without modifying user data |
| Global refresh, automatic retries and swipe destruction | No common safe reload, and reader gestures conflict. Keep only scoped explicit retry and existing confirmed work |
| OS splash assets, external pickers, notifications, SDK forms, ad units/loaders, live UMP #36 | Platform or protected ownership, publication pending. Preserve X01, X34-X40 and test handoffs/gates with inert fixtures; no activation to obtain evidence |

### 13. Risks and checks

| Owner and failure | Check and stop condition |
|---|---|
| F: incompatible artifact/test fixture, stale coordinates, unsupported restored key or unexpected variant | Verify resolved graph, both build-type entry sources and merged manifest during execution, then X07-X09 and injected rotations. Block affected adoption on unknown reachability, unresolved API, duplicate collector or stack change |
| W: inherited M3 tint, wrong legacy primary branch, system glyph or ad leakage | Compare §8 expected pairs against §10 sampled states and protected baselines. Require ≥4.5:1 text, ≥3:1 large text/icons/borders, ≥48 dp targets, no clipped 200% copy or hidden focus. Unknown OS composites remain pending, not inferred passes |
| H: fixed portrait cutout, IME or FULL_WIDTH ad cannot fit; stale pager generation | Measure all five hit boxes, inset ownership and eligible slot at square ±1 px and split folds. Stop for owner/SDK resolution if impossible; never alter portrait usage or eligibility. Race streams and check the surviving query |
| V: double turn, stale release or wrong resume | Run pointer takeover, odd-index spread, webtoon placeholder, edge-art and fresh-owner journey cases. Any unintended position write, obscured panel or cross-book state blocks V |
| C/S: lost draft, stale destructive target, duplicate external result or privacy drift | Delay completion, rotate and deliver competing callbacks. Require matching ID/URI, cancellation safety, one accepted operation, unchanged unrelated records and consent defaults |
| T: stale subscription or misleading report | Race retries with emissions, locale changes and disappearing authors. Compare exact supplied values and tags, not screenshots alone |
| G: false green or destructive instrumentation | Check executed test reports, device approval and exact exclusion before the connected step. Missing evidence stays explicitly pending; never install or uninstall the real app for this gate |

### 14. Self-check

- Saved table sequences checked in order, each ID once: H01-H51 (51), V01-V34 (34), C01-C26 (26), S01-S45 (45), T01-T29 (29). **185 screen rows + X01-X40 (40 shared/standalone rows) = 225 audit rows**. Shared rows identify caller overlap and preservation checks, not 225 unique widgets.
- Five screen entries reconcile to seven filename matches and eight keys (§4). X01-X09/X18 bind root and entry checks to F; X10-X17/X19-X24 bind shared contracts to F/W and callers; X25-X35 bind local overlays and handoffs to H/V/C/S; X36-X40 bind protected checks to W/H/S. No unassigned destination or intentionally enabled dormant surface.
- Eight task IDs and eight routing heads. Named new test files: F 4, W 4, H 4, V 6 including the journey, C 5, S 5, T 3 = **31**. G runs them, not another implementation slice. The shared matrix is fixture data, not a test result. Resource handoffs H → V → C → S and V → T prevent dangling references.
- Source citations and caller paths support the current-state claims; arithmetic is separate from assumed Material defaults. Acceptance includes both themes, system insets, predictive Back, labels, focus, selection, disabled/busy states, every §9 class and posture, strict Studio pairs plus additional renders. Dependency resolution, merged variants, historic stacks, physical fit, actual pixels, OS behaviour, accessibility services, format runs and build/test results remain unverified until execution. Live #36 stays deferred.

### 15. Gradle build validation

**G, final step only, future execution.** Confirm the execution scope and applicable variants first. The inspected app uses debug/release without a separate product-flavour graph (§6). Run in order, resolve project warnings and failures at their source before proceeding, use modern replacements for deprecated APIs, and never suppress findings.

1. `./gradlew lint` - require clean project lint, including resources and translations.
2. `./gradlew test` - inspect reports for the expected unit, Robolectric, render and resume cases. A skipped, empty or undiscovered suite is not evidence of a pass.
3. `./gradlew detekt --continue` - include `checkModuleGraph`; review every failure despite continuation.
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` - only on an available, explicitly approved test device or emulator. **Keep the exclusion**: the app run uninstalls the real app and deletes its library. If no approved target exists, skip and record the missing instrumented evidence. Never substitute an unrestricted connected run.
5. `./gradlew assembleDebug` - validate the applicable debug build and correct project compilation warnings and errors.

Report pass, fail or skipped, reason, timing, actual test counts and outstanding evidence after each command and again at the end. Require `BUILD SUCCESSFUL` for every executed command, zero suppressions and no unresolved project failures. Record device-specific findings separately. Do not claim full acceptance while required checks are missing, or rendered validation from source review.

<!-- END OF "GPT-6.3 Astra" PLANNING PROPOSAL -->

----- Sonnet 5.6 -----
<!-- PASTE "Sonnet 5.6" PLANNING PROPOSAL BELOW THIS LINE -->
Author: Claude Sonnet 5.6

# Comiqueta - UI/UX overhaul proposal (FEATURE mode, planning only)

Written on 2026-12-25 against the working tree of that day, uncommitted changes included, under the scope the owner set
that day (behaviour may change; see "Clarifications already answered"). Source review only: no Gradle, Git, device or
emulator was run. "Predicted" marks a rendered effect inferred from code that nobody has seen.

**Path shorthand used in every citation** (`prefix` + rest = file under that folder):

| Prefix | Folder |
|---|---|
| `app:` | `app/src/main/java/dev/diegoflassa/comiqueta/` |
| `core:` | `core/src/main/java/dev/diegoflassa/comiqueta/core/` |
| `home:` | `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/` |
| `viewer:` | `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/` |
| `settings:` | `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/` |
| `categories:` | `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/` |
| `ads:` | `feature-ads/src/main/java/dev/diegoflassa/comiqueta/ads/` |

## 1. Model pool declaration

Routed against the pool of `conductor/rules/PLANNING_RULES.md` section 24.6, dated **2026-10-30**, with the tiers of
KI-05. Claude is the recommended model in every task; a fallback is another provider at the same tier or higher.

| Model used here | Tier | Used for |
|---|---|---|
| `Claude Opus 5.5 · Think ON · Effort Extra High` | T1 judgement | open design decisions: colour system, adaptive mechanism, filtering states, reader and settings layouts on wide and folded windows |
| `Claude Sonnet 5.5 · Think ON · Effort Extra High` | T2 specified execution | screens whose decisions are written in the task body |
| `Grok 4.7` | T1 | fallback for Opus 5.5 |
| `Gemini 3.2 Pro High` / `Grok 4.5` | T2 | fallback for Sonnet 5.5 |

The author of this proposal (Claude Sonnet 5.6) is not in the pool and is not used for routing.

## 2. Task Index & Routing Table

Opus = `Claude Opus 5.5 · Think ON · Effort Extra High`. Sonnet = `Claude Sonnet 5.5 · Think ON · Effort Extra High`.
Every fallback is from another provider and of the same tier or higher.

| ID | Task | Depends on | Recommended (why) | Fallback (why) |
|---|---|---|---|---|
| T01 | Colour roles and contrast | - | Opus (colour pairs in two schemes; a wrong token breaks a pinned test or another screen) | Grok 4.7 (T1 judgement) |
| T01B | **Gated on question Q1:** make the dark theme dark | T01 | Opus (inverts what every surface assumes) | Grok 4.7 |
| T02 | Fixed type and spacing (remove window scaling) | T01 | Sonnet (mechanical, fully listed) | Gemini 3.2 Pro High (T2) |
| T03 | Window classes, posture and preview foundation | - | Opus (new dependencies and a shared contract) | Grok 4.7 |
| T04 | Shared state, dialog and width components | T01, T02 | Sonnet (specified components) | Gemini 3.2 Pro High |
| T05 | Home chrome on wide and short windows | T01-T04 | Opus (insets, a custom bar shape and a rail) | Grok 4.7 |
| T06 | Home library content | T04 | Sonnet (specified widget changes) | Gemini 3.2 Pro High |
| T07 | Home loading, error, empty and filtering | T04 | Opus (paging load states and a filter defect) | Grok 4.7 |
| T08 | Scan progress banner | T02 | Sonnet (one widget) | Grok 4.5 (T2) |
| T09 | Statistics | T04 | Sonnet (one screen, one new intent) | Gemini 3.2 Pro High |
| T10 | Viewer chrome, states and page seeking | T01, T02 | Opus (gestures, immersive mode, state) | Grok 4.7 |
| T11 | Viewer reading mode and wide/foldable layout | T03, T10 | Opus (persisted mode, curl state, postures) | Grok 4.7 |
| T12 | Categories | T04 | Sonnet (specified, one DAO query) | Gemini 3.2 Pro High |
| T13 | Settings | T03, T04, T11 | Opus (two panes with Navigation 3) | Grok 4.7 |
| T14 | Page-matched viewer background (optional) | T10, T11, T13 | Sonnet (contained feature) | Gemini 3.2 Pro High |
| T15 | Adaptive, contrast and accessibility verification | T05-T14 | Sonnet (checklist execution) | Gemini 3.2 Pro High |
| T16 | Gradle build validation | all | Sonnet (run and report) | Grok 4.5 |

**Questions for the owner** (none blocks starting T01-T04):

- **Q1 - Dark mode shows a white app.** `comiquetaDarkColorScheme` sets `background` to `#FFFFFF` and the light scheme
  sets it to `#231F20` (`core:theme/Color.kt:56`, `:121`), and `ComiquetaThemeContent` picks the scheme from the system
  setting (`core:theme/ComiquetaTheme.kt:26`). A reader who turns dark mode on for night reading gets a white library,
  after a near-black splash (`launcher_color #1B1B1B` in `app/src/main/res/values/colors.xml`). Tests describe this as the
  current design (`SettingsScreenContrastTest`). Recommended: swap the two page grounds (T01B). Without a yes, T01B is
  not run and every other task keeps the current mapping.
- **Q2 - Page-flip sound.** The switch in Settings has no effect: the player is always `null`
  (`viewer:ui/components/CurlPages.kt:77-79`). Recommended: hide the row until a sound asset exists (in T13). The other
  choice is to supply a licensed sound and play it.
- **Q3 - Page-matched viewer background (T14).** Build it, default off, or leave it out? Recommended: leave it out of
  the first delivery; the gain is small next to T10 and T11.

## 3. Scope, project constraints, protected surfaces and non-goals

### 3.1 Scope
All five reachable screens and every shared element, for compact, medium, expanded and larger windows, folded,
unfolded and half-opened, in both themes. A task may change behaviour (State, Intent, ViewModel, use case, repository)
when it names the user gain and the test that pins it.

### 3.2 Constraints every task keeps
- Layering UI -> ViewModel -> domain -> data (`AGENTS.md`, `ARCHITECTURE.md`).
- Strings are resources in all four locales (`values`, `values-de`, `values-es`, `values-pt-rBR`), per `UI_RULES` section 10.
- Single activation per control (`UI_RULES` section 19); every new control names its guard or its exemption.
- Logging per `LOGGING_RULES` section 8; a regression test with every defect fix (`CORE_RULES` section 12).
- No `fallbackToDestructiveMigration()`. **No task here changes the Room schema.**
- File size target 200-400 lines, cap 625 (`AI_BEHAVIOR` section 9).
- Owner decisions of 2026-12-25: the Home bottom bar keeps its 360x56 cut-out format in every portrait window
  (`windowHeight >= windowWidth`); landscape layout is free; `material3.adaptive`, `adaptive-navigation3` and
  `androidx.window` may be added; the page-matched reader background must be a Settings toggle; the UMP flow stays TBD.

### 3.3 Standards where the brief and a local rule differ (stricter one followed)
| Topic | Brief | Local rule | Followed |
|---|---|---|---|
| Preview devices | PHONE, FOLDABLE, TABLET, landscape | two fixed `spec:` profiles (`PREVIEW_STANDARD` section 1) | both: the two fixed profiles for every state, plus one foldable and two landscape previews per screen |
| Screen states | as they exist | loading, empty, error with retry, content (`COMPOSE_RULES` section 17) | the local rule |
| Font scale | 200 % | 1.3x (`COMPOSE_RULES` section 17) | 200 % |

### 3.4 Protected surfaces (preserved, checked after every theme or shared-widget task)
- File access through the Storage Access Framework; CBZ/CBR/CB7/CBT/PDF handling and decoding (`core:data/archive/`).
- Reading progress and its writers (KI-08); zoom and pan maths (KI-01, KI-02); single activation (KI-09).
- Ad eligibility and consent: `LocalAdConsentState` gates every ad (`app:MainActivity.kt:64`); no task loads an ad in a
  new place or before the gate opens.
- Privacy switches, their defaults and what they control; log filter names (KI-04).

### 3.5 Unreachable surfaces (excluded, with the preservation check)
| Surface | Evidence | Check |
|---|---|---|
| `Screen.Catalog`, `Screen.Bookmark`, `Screen.Favorites` (`core:navigation/Screen.kt:15-21`) | no `entry<...>` in `screenEntries` (`app:navigation/NavDisplay.kt:43-63`); only `BackStackStateTest` names them | keys and serialisation untouched; `BackStackStateTest` stays green |
| Native, interstitial, rewarded and app-open ad formats (`ads:`) | no caller outside `feature-ads`: the only ad view used is `BannerAdView` (`home:ui/home/HomeScreenContent.kt:85`) | files not edited |

### 3.6 Checked against the brief: named in it, absent from the code
Purchases/billing (no billing dependency is used in main sources), a bookmarks screen (the key above is unreachable),
a reading-direction setting, and pull-to-refresh. Nothing below plans around them, and none is added.

### 3.7 Non-goals
New file formats; accounts, sync or a server; a theme picker (the theme follows the system, `core:theme/ComiquetaTheme.kt:26`,
and theme selection is preserved); Room schema changes; new ad placements; the release of any build.

## 4. Screen inventory and reconciled counts

| # | Screen | File | Reached from |
|---|---|---|---|
| S1 | Home | `home:ui/home/HomeScreen.kt:22` (`HomeScreen`) | start destination; `app:navigation/NavDisplay.kt:44` |
| S2 | Statistics | `home:ui/stats/StatisticsScreen.kt:36` (`StatisticsScreen`) | Home top bar; `NavDisplay.kt:60` |
| S3 | Viewer | `viewer:ui/ViewerScreen.kt:46` | a comic on Home; `NavDisplay.kt:53` |
| S4 | Settings | `settings:ui/SettingsScreen.kt:71` | Home top bar; `NavDisplay.kt:47` |
| S5 | Categories | `categories:ui/CategoriesScreen.kt:41` | Settings; `NavDisplay.kt:50` |

Reconciliation: 5 `*Screen.kt` UI files, 5 `entry<...>` registrations (`NavDisplay.kt:43-63`), 5 audited.
Differences and aliases: `core:navigation/Screen.kt` is the key type, not a screen; `app/.../LastScreen.kt` is the
last-destination memory, not a screen; `Screen.Catalog`, `Screen.Bookmark` and `Screen.Favorites`
(`Screen.kt:15-21`) have no entry and no caller as a destination: unreachable, left untouched. Favorites exist only as a
tab inside Home. The system splash (`app:MainActivity.kt:43`) is audited as a shared element (§6).

## 5. Full visual audit, screens

Columns: Element | Today | Change | Gain | Guideline | Behaviour impact | Task. "M3" = Material Design 3,
"A11y" = Android accessibility guidance, "Adaptive" = Android adaptive-layout guidance. "Predicted" marks what follows
from source but was not rendered.

### 5.1 S1 Home

**Reachability:** always (start destination). No access condition.

**Today.** `HomeScreenContent` (`home:ui/home/HomeScreenContent.kt:36-93`) stacks a `Scaffold` (top bar, bottom bar,
snackbar host) over a banner ad that shows while the consent gate is open (`:84-90`). The body is one of: a spinner
while `isLoading`, the empty state, or the comics list (`HomeBody`, `:113-145`), with the scan banner overlaid at the
top. The top bar has the app name and two actions, Statistics and Settings (`home:ui/widgets/HomeTopBar.kt:35-94`). The
list holds a search field, then (Home tab, no query) two horizontal shelves, category tabs and a collapsible "all
comics" section as a list or grid (`home:ui/widgets/ComicsContent.kt:64-193`). The bottom bar has four tabs (Home,
Read, New, Favorites) and a centre button that adds a folder (`home:ui/widgets/HomeBottomAppBar.kt:130-245`). A comic
offers a menu: add or remove favourite, choose category (`home:ui/widgets/ComicMenu.kt:40-94`). `uiState.error` is
never drawn. Paging load states are only logged (`home:ui/home/HomeScreenWiring.kt:71-78`).

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| Window and insets | `Scaffold`, `HomeScreenContent.kt:52` | Keep; in landscape use a rail beside the content | Comics visible without scrolling on a phone held sideways | Adaptive (rail) | Landscape layout changes | T05 |
| Top bar title | `HomeTopBar.kt:35-94`, fixed height bar | Portrait unchanged; landscape: one compact bar that collapses on scroll | Returns vertical space where height is compact | M3 top app bar | None in portrait | T05 |
| Statistics, Settings actions | `HomeTopBar.kt`, `IconButton` + `BounceGuard` | No change: two labelled actions at 48 dp, rarely used, top is right for them | - | M3 | None | - |
| Search field | `home:ui/widgets/ComicSearchField.kt:42-86`: no clear button, no IME action | Trailing clear button when not empty; IME action Search closes the keyboard | One tap to leave a search instead of holding delete | M3 search | Clear resets the query; Search hides the keyboard | T06 |
| Search field look | fixed `#F8F8F8` fill and border (`core:theme/Color.kt:171-174`): 1.06:1 on the dark theme's page | Themed container plus `outline` border | The field can be found | A11y 3:1 control border | None | T01 |
| Scan banner | `home:ui/widgets/ScanBanner.kt:62-211` | See §6 E6 | - | - | - | T08 |
| "Read recently" and "latest" shelves | `ComicsContent.kt:119-120`, `HorizontalComicsRow.kt:47-114` | Cover plus title under it (2 lines); drop the duplicate preview composable (`:117-182`) | A comic is identified without opening its menu | M3 carousel/cards | None | T06 |
| Shelf scroll indicator | `HorizontalComicsRow.kt:185-250`, assumes 4 items per page | Derive from visible items | The indicator tells the truth on wide screens | Adaptive | None | T06 |
| Category tabs | `CategoriesSection.kt:36-99`: fixed `SecondaryTabRow`, equal widths, `maxLines 1` | Horizontally scrollable filter chips, "All" first | Every category name readable however many there are | M3 filter chips | Selecting works as before | T06 |
| Category and bottom tab interaction | `CategorySelected` empties the flags but keeps the bottom tab (`home:ui/home/HomeViewModel.kt:214-228`) | A category filters inside the current tab | "Favorites" + "Manga" shows favourite manga, as the two highlighted controls promise | A11y: state matches display | The category no longer drops the tab's filter | T07 |
| Section header | `home:ui/widgets/SectionHeader.kt:43-129`, hard-coded 18 sp | Typography role; view toggle as a 2-segment button | Current view is read from shape and tick, not only tint | M3 segmented button | None | T06 |
| List row | `ComicListItem.kt:55-143`: title 1 line, no ellipsis | 2 lines with ellipsis; subtitle token that passes contrast | Long titles stay distinguishable | M3 list, A11y 4.5:1 | None | T06, T01 |
| Reading progress | `ComicListItem.kt:138`, `ComicCoverItem.kt:82`: `primary`, 1.68:1 light, 1.29:1 on dark art | Dedicated progress token over a scrim on covers | Progress is visible | A11y 3:1 | None | T01 |
| Read badge | `Color.Green`, `ComicListItem.kt:152`, `ComicCoverItem.kt:92`: 1.06:1 on the light card | Check on a filled disc in a theme token | Read comics are recognisable | A11y; theme fidelity | None | T01 |
| Grid | `ComicsContent.kt:217-259`: 3/4/5 columns, cover fixed at 150 dp scaled (`ComicCoverItem.kt:43-113`), no title | Columns from the content width (min cell 112 dp); cover fills the cell at 2:3; title below | No gaps on wide screens; titles readable in grid view | Adaptive grid | None | T06 |
| Cover scaling | `ContentScale.Crop`, `ComicCoverItem.kt:69` | `Fit` on a neutral backdrop | The artwork is not cut (PROJECT REVIEW) | Content first | None | T06 |
| Comic menu | `ComicMenu.kt:40-94`: favourite, category | Keep; also open it by long-press on the cover or row | Faster access without aiming at the small icon | M3 long-press | Long-press opens the same menu | T06 |
| Category choice | `ComicCategoryDialog.kt:38-96`: radio list in a dialog; picking already closes it (`ComicOrganizingViewModel.kt:54-62`) | Bottom sheet, same one-tap pick | Choices at thumb height; long category lists scroll comfortably | M3 bottom sheet | None: picking still saves and closes | T06 |
| Initial loading | spinner while `isLoading` (`HomeScreenContent.kt:113-145`), cleared as soon as collection starts | Drive from the paging refresh state; placeholder rows | No flash of "add a folder" before comics arrive (predicted today) | State: loading | Spinner lasts until the first page arrives | T07 |
| Load error | not rendered (`uiState.error` unused); toast and indefinite snackbar | Inline error state with Retry | The reason stays on screen; a failure no longer looks like an empty library | Feedback next to cause | Error state replaces the list | T07 |
| Empty state | `EmptyStateContent.kt:37-80`: no scroll; button icon repeats its label for TalkBack | Scrollable, illustration, one CTA; icon description null | Reachable in landscape and at large font; read once | M3 empty state, A11y | None | T07 |
| "No results" text | `ComicsContent.kt:147-190` | Add "Clear search" / "Show all" action | One tap out of a dead end | M3 empty state | New action | T07 |
| Bottom bar (portrait) | `HomeBottomAppBar.kt:55-127`, 360 x 56 cutout (`core:theme/Shapes.kt:21-57`) | **Format unchanged** (owner decision 1); unselected colour and label weight only | Unselected tabs readable (1.80:1 today) | A11y 4.5:1 | None | T01 |
| Centre button | `HomeBottomAppBar.kt:212-245`, adds a folder | No change in portrait: format protected; its description already names the action | - | - | None | - |
| Snackbar | `HomeScreenWiring.kt:45-52` | Keep for the retryable failure; anchor above the bar | - | M3 | None | T07 |
| Toasts | `HomeScreenWiring.kt:44` | Replace with snackbars | Messages are read by TalkBack in context and do not hide behind the bar | M3 snackbar | Same messages, different surface | T07 |
| Banner ad | `HomeScreenContent.kt:84-90` | No change: eligibility and consent protected (decision 5) | - | - | None | - |

**Interaction review.** Top task: resume or open a comic. Today: 1 tap from a shelf or list; unchanged. Finding by name:
tap field, type, then delete characters to leave: after, one tap on clear. Changing view: 1 tap, unchanged. Assigning a
category: menu, "category", pick (3 taps), unchanged, with the choices lower on the screen. Adding a folder: centre button, system picker: unchanged.
Thumb reach: tabs and add stay at the bottom; the category sheet moves choices down. Feedback: snackbar for favourite
and category failures, banner for scans. Keyboard: `adjustResize` is set (`app/src/main/AndroidManifest.xml:32`); the
field is the list's first item, so the keyboard never covers it.

**Adaptive.** Compact portrait: as today plus the changes above. Medium (tablet portrait, unfolded portrait): same
structure, more grid columns, list rows in two columns, content capped at 840 dp. Landscape (any width, including a
phone): `NavigationRail` at the start with the four tabs and add-folder button, a collapsing bar, banner under the
content. Expanded/large: rail plus capped content; no second pane (opening a comic is full screen by design). Book
posture: rail and list left of the hinge, grid right of it. Tabletop: content above the fold, rail becomes the bottom
bar below it. State kept through changes: query, tab, category, view mode (view model) and list position
(`rememberLazyListState`). Previews: `HomeScreenPreviews.kt` (6) and `HomeScreenStatePreviews.kt` (12) exist; add
landscape, foldable, error and long-title states (T05-T07).

### 5.2 S2 Statistics

**Reachability:** Home top bar. No access condition.

**Today.** `StatisticsScreenContent` (`home:ui/stats/StatisticsScreen.kt:50-103`): a `TopAppBar` with title and back,
then spinner, content or an error text with no retry (`:82-98`). `StatisticsContent`
(`home:ui/widgets/StatisticsContent.kt:45-203`) is a `LazyColumn` of cards: summary counts, formats, last scan, top
authors. Loading happens only when the view model is created.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Top bar and back | `StatisticsScreen.kt:58-69`, shared guard | No change: correct M3 pattern, guard pinned | - | M3 | None | - |
| Spinner | `StatisticsScreen.kt:82` | Shared loading component | Same everywhere | Consistency | None | T04, T09 |
| Error | `StatisticsScreen.kt:91-98`, `error` colour 2.52:1 light, 1.70:1 dark, no retry | Shared error state with Retry | Recover without leaving the screen | Feedback; A11y | New retry intent re-runs the load | T09 |
| Zero comics | rows of zeros | Empty state "no comics yet" with "Back to library" | Says why, offers the next step | M3 empty state | New state | T09 |
| Summary card | `StatisticsContent.kt:145-160` `surfaceVariant`, white on white in dark theme | 2-column (wide: 3-4) stat tiles with outline | Figures compared at a glance | M3 cards, adaptive | None | T09, T01 |
| Card titles | `primary`, 1.90:1 on white in light (`:156`) | Section label in `onSurface` | Readable | A11y 4.5:1 | None | T01, T09 |
| Stat row | label and value are separate TalkBack stops | Merge semantics per row | "Total comics, 42" in one swipe | A11y | None | T09 |
| Format rows | hard-coded "CBZ"... labels | No change: format names are not translatable | - | strings rule | None | - |
| List padding | `.padding` on the `LazyColumn` | `contentPadding`, edge to edge | Last card scrolls above the gesture bar | Edge to edge | None | T09 |
| Width | stretched | Cap at 840 dp, centred | Short eye travel on tablets | Adaptive | None | T04, T09 |

**Interaction review.** The user comes to see figures: 1 tap, unchanged. Retry: today back and re-open (2 taps), after 1.
No input, no keyboard. **Adaptive.** Compact: one column. Medium: 2 tile columns. Expanded and large: 4 tiles, the two
lists side by side, capped at 1200 dp. Book: tiles left, lists right of the hinge; tabletop: single column above and
below, no row across the fold. Previews: Loading, Empty, Error, Data exist (`:130-160`) but their Empty is the zero-row
list; add zero-comics, long author names, tablet and landscape.

### 5.3 S3 Viewer

**Reachability:** tapping a comic on Home, or restoration of the last screen.

**Today.** Black `Scaffold` with no insets (`viewer:ui/ViewerScreen.kt:149-155`); `ViewerBody`
(`viewer:ui/components/ViewerBody.kt:28-51`) shows a spinner, an error text, the webtoon list, the curl pager or a "no
comic" text. Controls start hidden (`ViewerUIState.kt:17`) and the system bars are hidden with them
(`ViewerScreen.kt:95-114`); a tap in the middle 40 % toggles both (`CurlPages.kt:119-128`); the outer 30 % turns pages.
The top bar has back, title and an overflow with "Set as cover" (`ViewerBars.kt:41-110`); the bottom bar has a
thumbnail strip and "page N of M" (`:113-150`). Reading layout is chosen only in Settings. Nothing keeps the screen on.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Canvas | `Color.Black`, `ViewerScreen.kt:153` | No change: neutral ground for art | - | Content first | None | - |
| Paper behind a page | `surfaceVariant`, `PageArtwork.kt:25` | No change: white under transparent art | - | - | None | - |
| First open | controls and system bars hidden; no hint | Show controls when a comic opens; hide on first page turn or centre tap | Back and the way to summon controls are discovered | M3 discoverability | Controls visible at open | T10 |
| Loading | white spinner, no title, no back (`ViewerBody.kt:36-38`) | Spinner with title, back button and a text saying the comic is being opened | Leaving a slow open is obvious | Feedback | Top bar drawn while loading | T10 |
| Open error | text in `error` (3.25:1 light) that a tap clears into "No comic loaded"; no visible back (`:53-65`); plus a toast (`ViewerScreen.kt:82-85`) | Full error state: message, Retry, Back; no toast | No dead end; one message, not two | Feedback next to cause | Retry reloads; tapping the text no longer clears it | T10 |
| "No comic" text | inherits `onBackground`: 1.66:1 on black in dark theme (`ViewerBody.kt:68-88`, predicted) | Shared state component with an explicit light-on-black colour | Readable | A11y | None | T10, T01 |
| Top bar title | no `maxLines` (`ViewerBars.kt:58`) | One line, middle ellipsis | Long names do not grow the bar over the art | M3 app bar | None | T10 |
| Back | `IconButton` with shared guard | No change | - | M3 | None | - |
| Overflow | one item, "Set as cover" | Add "Reading mode" (page, two pages, webtoon) | Switch layout without leaving the comic | M3 menu | Writes the same preference Settings writes | T11 |
| Thumbnail strip | `ThumbnailNavBar.kt:42-143`; current page ring is `primary`: 1.9:1 light, 1.05:1 against the bar in dark | 3 dp high-contrast ring, larger current cell, page number on every cell | The current page is found at once | A11y 3:1 | None | T10 |
| Far jumps | only by flinging the strip | Slider above the strip; strip follows it | Page 180 of 200 in one drag | M3 slider | New control calling the same page intent | T10 |
| Page counter | `ViewerBars.kt:135-147` | No change in content; sits with the slider | - | - | None | T10 |
| Paged tap zones | 30/40/30 (`CurlPages.kt:19-20`) | No change: familiar, and turns must accumulate | - | §19 exempt | None | - |
| Page curl | `CurlPages.kt:24-68` | No change to the animation | - | - | None | - |
| Zoom and pan | `ZoomablePage.kt:57-77` (KI-01, KI-02) | No change: fixed defects are pinned | - | - | None | - |
| Zoom in webtoon mode | none | Out of scope (§12) | - | - | - | - |
| Screen timeout | screen may sleep mid-page | Keep screen on while a comic is open | No waking the phone on a dense page | Platform reading pattern | Screen stays on in the viewer only | T10 |
| Webtoon gap | 4 dp scaled above and below each page, so 8 dp between pages (`WebtoonContent.kt:133`) | 0 dp | Continuous strips are not sliced | Content first | None | T11 |
| Webtoon width | `FillWidth` of the window (`:141`) | Cap at 720 dp, centred | A tablet does not blow a strip up past legibility | Adaptive | None | T11 |
| Webtoon placeholder | 400 dp with spinner | No change | - | - | None | - |
| "Page unavailable" / cover toasts | `ViewerScreen.kt:82-89` | Snackbar inside the viewer | Stays readable over art, read by TalkBack | M3 snackbar | Same messages | T10 |
| Edge gesture exclusion | `EdgeGestureExclusion.kt` | No change; re-check on foldables | - | Gesture navigation | None | T15 |
| Status icons | forced light (`ViewerScreen.kt:138`) | Add a top gradient scrim under the status bar while controls show | Icons readable over white pages | Edge to edge | None | T10 |

**Interaction review.** Read: tap right edge per page, unchanged. Show controls: 1 centre tap. Jump far: today
show + repeated flings; after, show + 1 drag. Change layout: today back, Settings, toggle, back, reopen (5+); after 3.
Thumb reach: slider and strip at the bottom. No text input.

**Adaptive.** Compact portrait: single page (or webtoon). Phone landscape and expanded: "two pages: automatic" shows a
spread when width exceeds height; thumbnails shrink to 64 dp high on compact height. Medium: single page unless the
user chose two. Large: spread, art centred, controls capped at 840 dp. Book posture: spread with one page each side of
the hinge, so the fold falls in the gutter. Tabletop: page above the fold, strip and slider below it. Page, zoom and
reading position live in the view model and survive rotation (`ViewerScreen.kt:68-71`). Previews: screen uses
`PreviewScreenSizes` (`:193-256`); the file's previews do not use the two local profiles: add them, plus error with
retry, long title, slider states, two-page and foldable.

### 5.4 S4 Settings

**Reachability:** Home top bar.

**Today.** `SettingsScreenContent` (`settings:ui/SettingsScreen.kt:137-159`) with a back bar and one `LazyColumn`
(`:199-241`): permissions, monitored folders, viewer, app start, manage categories, data, privacy switches, privacy
form (only where consent law requires it, `:193-194`). Confirmations are an `AlertDialog`
(`settings:ui/components/SettingsConfirmation.kt:26-61`); messages are toasts.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Top bar | `SettingsScreen.kt:163-179` | Collapsing medium bar; same back guard | More rows visible after scrolling | M3 | None | T13 |
| Section order | permissions first (`:205-231`) | Folders, Reading, App start, Categories, Privacy, Data; Permissions last, or first only while one is missing and needed | Frequent things first; a problem still surfaces | M3 settings | Order only | T13 |
| Section titles | `titleLarge` | `titleSmall` in an accent role that passes contrast | Rows, not headings, carry the weight | M3 | None | T13 |
| Loading | spinner appended after all sections (`:233-240`); defaults shown meanwhile | Full-screen loading until data arrives | No moment of "no folders" and switches that are off and not yet real | State: loading | Sections appear when loaded | T13 |
| List padding | `.padding` modifier (`:200-202`, `:155`) | `contentPadding`, readable width | Edge to edge; no full-width rows on a tablet | Edge to edge, adaptive | None | T13 |
| Permission row | `PermissionsSection.kt:107-184`: status text plus filled "App settings" | Text button for "App settings"; status as supporting text | One primary action per row | M3 buttons | None | T13 |
| Add folder | full-width `Button`, `MonitoredFoldersSection.kt:62-73` | Keep; in-flight shows a small spinner inside | The wait is visible | Feedback | None | T13 |
| Folder row | `:99-145`, row tap opens a file manager with no cue | Trailing "open" icon semantics, `onClickLabel` | The tap is predictable | A11y | None | T13 |
| Folder remove | bin in `errorOnBackground`, confirmed | No change: destructive and confirmed | - | - | None | - |
| Empty folders text | centred text | Hint card saying what adding a folder does | First-time user knows the next step | Empty state | None | T13 |
| Preload stepper | `ViewerSettingsSection.kt:79-114` | Keep; move to the end of Reading | It is the least used | M3 | None | T13 |
| Webtoon and two-page switches | independent; webtoon silently wins (`ViewerBody.kt:40-48`) | One "Reading mode" segmented control: Page, Two pages, Automatic, Webtoon | No contradictory setting | M3 segmented button | A single stored mode replaces the two flags | T11, T13 |
| Page-flip sound | switch that plays nothing (`CurlPages.kt:77-79`) | Hide (question Q2) | No false promise | Feedback must be real | Row not listed; stored value kept | T13 |
| Switch rows | `SwitchRow`, `:117-140` | No change: row and switch share one guard, contrast test pins colours | - | M3, §19 | None | - |
| App start switch | `AppStartSection.kt:26-44` | No change | - | - | None | - |
| Categories entry | card `ListItem` with leading icon | On expanded width opens beside Settings | No screen change on a tablet | List-detail | Two panes on wide windows | T13 |
| Clear library | `SettingsActionSections.kt:73-82`, disabled while running | Spinner in the row; error-coloured title | Progress visible; danger recognisable | Feedback, M3 | None | T13 |
| Rescan | confirmation, then two toasts: "scan enqueued" and "rescan started" (`SettingsViewModel.kt:255-261`, `:394-398`) | One snackbar | One action, one message | Feedback | One message instead of two | T13 |
| Confirm dialog | both answers same colour, generic "Confirm" (`SettingsConfirmation.kt:40-59`) | Shared dialog with a specific verb ("Clear library", "Remove", "Rescan"), destructive in `error` | Harder to confirm the wrong thing | M3 dialogs | Wording only | T04, T13 |
| Privacy switches | `PrivacySwitchesSection.kt:26-62` | Add the consent-form row into the same card | One place for privacy | Grouping | None; row still appears only where required | T13 |
| Privacy form row | `SettingsActionSections.kt:99-149` | Moved as above; same call and gating | - | - | None | T13 |
| Toasts | `SettingsScreen.kt:96-100`, `SettingsScreenWiring.kt:47` | Snackbar host | Consistent, accessible feedback | M3 | Same messages | T13 |

**Interaction review.** Top task: add or remove a folder (today: scroll past permissions; after: first on screen).
Reading mode: 1 tap on a segment instead of reading two switches. No text input. Destructive actions stay confirmed.

**Adaptive.** Compact: one column. Medium: one column capped at 640 dp. Expanded and large: list-detail - sections on
the left, the chosen section or Categories on the right; narrowing with a detail open keeps the detail and Back returns
to the list. Book: list left, detail right of the hinge. Tabletop: single pane. Selection is saveable. Previews: 6
screen-level preview functions exist (`SettingsScreen.kt:245-354`); add two-pane, landscape, long localised strings.

### 5.5 S5 Categories

**Reachability:** Settings, "Manage categories".

**Today.** `CategoriesScreenContent` (`categories:ui/CategoriesScreen.kt:68-112`): back bar, add FAB, and
`CategoriesContent` (`categories:ui/components/CategoriesContent.kt:36-78`): spinner, error text, empty text or rows
with edit and delete icons. Add/edit is an `AlertDialog` with one field; delete is confirmed. Feedback is toasts.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Top bar | `CategoriesScreen.kt:81-92` | No change: title and Up, guarded | - | M3 | None | - |
| Add FAB | `:96-101` | Extended FAB with label, collapsing on scroll | The action is named | M3 extended FAB | None | T12 |
| List padding | none at the bottom (`CategoriesContent.kt:66`) | 88 dp bottom `contentPadding` | The last row's delete is not under the FAB | M3 | None | T12 |
| Row | `:80-113`, only the icons react | Row tap edits; supporting text "N comics" | Bigger target; the cost of deleting is visible | M3 list | Row tap opens edit; a count query is added | T12 |
| Loading | spinner when empty | Shared loading | Consistency | - | None | T04, T12 |
| Error | text only, plus toast (`CategoriesViewModel.kt:152-159`) | Shared error with Retry (`LoadCategories`), no toast | Recover in place; one message | Feedback | Retry button | T12 |
| Empty | one line of text | Illustration and "Add category" button | The next step is on screen | M3 empty state | None | T12 |
| Edit dialog field | `CategoryEditDialog.kt:33-40`; duplicate name reported by toast (`CategoriesViewModel.kt:172-178`) | Inline `supportingText` error; focus and keyboard on open; IME Done saves | The problem is shown where it is fixed; one tap less | M3 text field | State carries a name error; Done saves | T12 |
| Dialog buttons | two filled buttons (`:42-55`; delete `CategoryDeleteDialog.kt:30-44`) | Shared dialog: text buttons, destructive in `error` | Primary and cancel distinguishable | M3 dialogs | None | T04, T12 |
| Delete message | generic | Say how many comics lose the category | Informed choice | Feedback | Uses the count | T12 |
| Success toasts | `CategoriesScreen.kt:52-54` | Snackbar | Consistent | M3 | Same messages | T12 |

**Interaction review.** Add: today FAB, type, Save (3); after FAB, type, Done. Rename: today icon; after icon or row.
**Adaptive.** Compact: one column. Medium: capped 640 dp. Expanded and large: the detail pane of Settings (T13); opened
alone it stays capped. Book: list on one side, dialog centred on one segment. Tabletop: dialog above the fold. Dialog
text survives rotation because it is view-model state. Previews exist for loading, error, deleting, dialogs; add name
error, row counts, tablet two-pane.

### 5.6 Excluded keys

`Screen.Catalog`, `Screen.Bookmark`, `Screen.Favorites` (`core:navigation/Screen.kt:15-21`): no `entry` in
`NavDisplay.kt:43-63`. Preservation check only: T03 and T13 keep the sealed hierarchy and its serialisation intact.

## 6. Full visual audit, shared and non-screen elements

| Element | Callers / owner | Today (file:line) | Proposed change | Usability gain | Guideline | Behaviour impact | Task |
|---|---|---|---|---|---|---|---|
| E1 System splash | `app:MainActivity.kt:43`, `res/values/themes.xml` | near-black `#1B1B1B` in both modes, then a white page in dark mode (predicted) | No change unless Q1 = yes (then it matches) | No flash | M3 splash | None | T01B |
| E2 Root surface and transitions | `app:ComiquetaRoot.kt:24-41`, `NavDisplay.kt:30-36` | 300 ms cross-fade; back handled by the root | No change: a fade suits full-screen switches; check predictive Back | - | Navigation | None | T15 |
| E3 Navigation rail (new) | Home, wide/short windows | - | Rail with the four tabs and add-folder | Height for comics | M3 rail | Layout only | T05 |
| E4 Bottom bar and centre button | Home | S1 | Format unchanged in portrait | - | - | None | T01, T05 |
| E5 Scan banner | `HomeScreenContent.kt:36-93`, `ScanBanner.kt:62-211` | overlays the top of the list, over the search field (predicted); whole card toggles minimise; success closes after 4 s, honouring accessibility timeouts | Sit above the bottom bar (below the list, never over it); keep minimise and auto-close; polite live region | Search stays usable during a scan; progress is announced | M3 banner, A11y | Position and announcements | T08 |
| E6 Snackbar host | Home today | `HomeScreenContent.kt:36-93` | One shared host pattern, also in Settings, Categories and Viewer | Same place for every message | M3 snackbar | Toasts become snackbars | T04 |
| E7 Toasts | `HomeScreenWiring.kt:44`; `SettingsScreen.kt:98`; `SettingsScreenWiring.kt:47`, `:108`; `SettingsActionSections.kt:115`, `:127`; `CategoriesScreen.kt:53`; `ViewerScreen.kt:83`, `:88` | system toasts | Snackbars, except where no host exists (launching another app fails) | Readable, not hidden by bars | M3 | Surface only | T07, T10, T12, T13 |
| E8 Comic menu | list row, grid and shelf covers | `ComicMenu.kt:40-94` | S1 | - | - | - | T06 |
| E9 Category choice | `ComicOrganizing.kt:19-22` | `ComicCategoryDialog.kt:38-96` | Bottom sheet, one tap | Reach | M3 sheet | None | T06 |
| E10 Settings confirmation | Settings | `SettingsConfirmation.kt:26-61` | Shared `ConfirmDialog` | Clear danger and verb | M3 dialog | Wording | T04, T13 |
| E11 Category edit dialog | Categories | `CategoryEditDialog.kt:21-58` | Inline error, IME Done | S5 | M3 | S5 | T12 |
| E12 Category delete dialog | Categories | `CategoryDeleteDialog.kt:21-46` | Shared `ConfirmDialog`, count in message | S5 | M3 | S5 | T04, T12 |
| E13 Viewer top and bottom bars, strip, menu | Viewer | `ViewerBars.kt`, `ThumbnailNavBar.kt` | S3 | - | - | - | T10, T11 |
| E14 Page artwork and placeholder | Viewer | `PageArtwork.kt:23-66` | No change: fit, never cropped; spinner reads on black | - | Content first | None | - |
| E15 Banner ad | `HomeScreenContent.kt:84-109` | `ads:BannerAdView.kt` | No change (consent and eligibility protected) | - | - | None | - |
| E16 Other ad formats | none | native, interstitial, rewarded, app-open classes have no caller | Excluded: unreachable | - | - | None | - |
| E17 Platform UI | folder picker (`SettingsScreenWiring.kt:86-97`, `HomeScreenWiring.kt`), notification permission, app settings (`:117-121`), file manager (`:99-115`), consent form | platform-owned | No change | - | - | None | - |
| E18 Theme, type, shapes, sizes | every screen | `core:theme/*`, `core:ui/Scaling.kt` | §8, §9 and T02 | - | - | - | T01, T02 |
| E19 `BounceGuard` / `ActionGuard` | every commit control | `core:ui/guard/*` | No change; new controls use them per UI_RULES §19 | - | - | None | all |

## 7. Consistency patterns

| Pattern | One solution | Carried by |
|---|---|---|
| Comic entry (row, grid cell, shelf item) | cover never cropped, 2-line title, progress token, read badge, menu and long-press | shared comic components in `feature-home` (T06) |
| Loading, empty, error | centred state with icon, message and at most one action; error has Retry | `:core` state components (T04) |
| Destructive confirmation | specific verb, destructive in `error`, Cancel as text button | `ConfirmDialog` (T04) |
| Form error | `supportingText` on the field; never a toast | T12 |
| Messages | snackbar; no success message for a change already visible | shared host (T04) |
| Primary action | bottom of the screen: Home centre button, Categories FAB; Settings keeps it inline with its list | T05, T12, T13 |
| Top bar | back arrow, title, guarded back; large screens cap the content, not the bar | every screen |
| Selection | never colour alone: tick, fill, ring or weight as well | T01, T06, T10 |
| Wide content | capped readable width (640 dp forms, 840 dp lists, 1200 dp grids) | `ReadableWidth` (T04) |

## 8. Colour tokens and contrast

Ratios are computed from `core:theme/Color.kt` (WCAG 2.x). "Light" and "dark" are the system modes; note the current
mapping puts a near-black page in light mode (Q1). Thresholds: 4.5:1 text, 3:1 icons, control borders and state
indicators.

| Foreground on surface | Light now | Dark now | Proposed (token, value: ratio) |
|---|---|---|---|
| Bottom bar unselected icon and label on `surface` | BCBCBC on FCF8F8: **1.80** | BCBCBC on 231F20: 8.58 | light `bottomBarUnselected` 5F5E5E: 6.13 |
| Unselected tab/chip label on page | FFF on 231F20: 16.30 | BCBCBC on FFF: **1.90** | dark 5F5E5E: 6.46 |
| View toggle icons on page (selected / unselected) | BCBCBC 8.58 / FFF 16.30 (unselected stands out more) | 333333 12.63 / BCBCBC **1.90** | light FFF 16.30 / 8E9192 5.09; dark 333333 12.63 / 747878 4.47 |
| List subtitle on card | B1B1B1 on E5E2E1: **1.66** | B1B1B1 on FFF: **2.14** | 5F5E5E: 5.02 / 6.46 |
| Reading progress on its track, list | BCBCBC on F2F0F0: **1.68** | 231F20 on FFF: 16.30 | `readingProgress` 333333 on track E5E2E1: 9.81 |
| Reading progress on a cover | BCBCBC on white art: **1.90** | 231F20 on black art: **1.29** | white fill on a 60 % black strip: at least 5.74 |
| "Read" badge | `Color.Green` on E5E2E1: **1.06** | on FFF: **1.37** | `readBadge` 1B6E2F: 4.91 / 6.33; on covers a white tick on that disc: 6.33 |
| Statistics card title on card | BCBCBC on FFF: **1.90** | 231F20 on FFF: 16.30 | `onSurfaceVariant` 444748: 9.37 / 333333: 12.63 |
| Error text on page (Statistics, Categories) | BA1A1A on 231F20: **2.52** | FFB4AB on FFF: **1.70** | existing `errorOnBackground`: 9.60 / 6.46 |
| Search field edge on page | F8F8F8 fill: 15.35 | F8F8F8 on FFF: **1.06** | border `outline` 8E9192: 3.17 |
| Card edge on page (list, statistics) | E5E2E1 12.65; FFF 16.30 | FFF on FFF: **1.00** | 1 dp `outline` 8E9192: 3.17 |
| Viewer "no comic" text on black | FFF: 21.00 | 333333: **1.66** | fixed FFF: 21.00 |
| Viewer error text on black | BA1A1A: **3.25** | FFB4AB: 12.37 | FFB4AB in both: 12.37 |
| Current thumbnail ring | BCBCBC on the white cell: **1.90** | 231F20 on the bar: **1.05** | light 1C1B1B (11.55 on D6D3D3); dark FFF (17.19 on 1E1A1B) |
| Filled dialog button shape on dialog | BCBCBC on EBE7E6: 1.55 | 231F20 on 2A2A2A: **1.14** | text buttons in `onSurface`: 14.00 / 13.52; destructive `error`: 5.26 / 8.45 |

Passing pairs, recorded and unchanged: page text 16.30 / 12.63; top bar icons on `surface` 15.46 / 16.30; bottom bar
selected 11.99 / 16.30; selected tab 8.58 / 12.63; `onPrimary` on `primary` 8.58 / 16.30; list title 16.30 / 21.00.

Composited surfaces: viewer bars are `surface` at 85 % (`ViewerBars.kt:73`, `:127`); their text measures 11.54 to 16.43
in light and 9.55 to 16.19 in dark over black or white art. The cover's menu disc is 60 % black
(`ComicCoverItem.kt:106`): the white icon is at least 5.74. Cover art is an unknown ground, so everything drawn on it
gets its own scrim or disc. System bar icons over pages need a render check.

Tokens to add (both schemes, in `core:theme`): `readingProgress`, `readingProgressTrack`, `readBadge`,
`onCoverScrim`, `viewerOnCanvas`, `viewerError`, `thumbnailRing`. Pinned tests that must stay green:
`ComiquetaColorSchemeContrastTest`, `ComicMenuContrastTest`, `SectionHeaderContrastTest`, `SettingsScreenContrastTest`,
`ViewerTopBarContrastTest`.

## 9. Adaptive layouts

**Classes.** Width: compact < 600, medium 600-839, expanded 840-1199, large >= 1200 dp. Height: compact < 480 dp
(phone landscape). Foldables: `FoldingFeature` half-opened with a horizontal fold = tabletop, vertical = book.

**Shared mechanism (T03).** One `WindowLayout` value in `:core` - width class, height class, posture and hinge bounds -
provided by a composition local set once in `ComiquetaRoot`. It is built from
`androidx.compose.material3.adaptive:adaptive` (`currentWindowAdaptiveInfo`) with `androidx.window:window`; two-pane
scenes use `androidx.compose.material3.adaptive:adaptive-navigation3` with Navigation 3 1.2.2, falling back to a
hand-written two-pane `Row` if the versions conflict (decision 2). Versions and API names are verified at execution
against Compose BOM 2026.12.00; none of these three is in `gradle/libs.versions.toml` today.

**Sizing rule (T02).** `.scaled()` multiplies every size by `sqrt(width/360 x height/640)` of the window
(`core:ui/Scaling.kt`), so on a tablet text, icons and padding roughly double instead of showing more content, and it
runs on top of the user's font scale. It is used in 133 places. It is removed: sizes become fixed dp/sp and layout
responds to the classes above.

| Screen | Compact portrait | Medium | Expanded / large | Compact height | Book | Tabletop |
|---|---|---|---|---|---|---|
| Home | bottom bar | more columns, 840 dp cap | rail, capped grid | rail, collapsing bar | list left, grid right | content above, bar below |
| Statistics | 1 column | 2 tile columns | 4 tiles, lists side by side | scrolls | split at hinge | no row across fold |
| Viewer | single / webtoon | chosen mode | automatic spread; controls capped | lower strip | page per side | page above, controls below |
| Settings | 1 column | 640 dp column | list-detail | 1 column | list / detail | 1 column |
| Categories | 1 column | 640 dp column | Settings' detail pane | 1 column | one side | above fold |

## 10. Preview coverage, missing states and device matrix

Local rule (`PREVIEW_STANDARD.md`): two previews per state with the fixed profiles
`spec:width=1080px,height=2520px,dpi=420` and `spec:width=1200px,height=2000px,dpi=240`, one function per state,
`ComiquetaThemeContent`. The brief also asks for landscape and foldables; both apply. T03 adds one multipreview
annotation in `:core` for the extra set: phone landscape, unfolded foldable portrait and landscape, tablet landscape
(`Devices.FOLDABLE`, `Devices.TABLET`), plus a `fontScale = 2f` variant for text-heavy states.

| Surface | Present today | Missing (added by) |
|---|---|---|
| Home | 6 screen + 12 state previews | error, loading rows, long titles, many categories, landscape, foldable (T05-T07) |
| Statistics | loading, empty, error, data (`StatisticsScreen.kt:130-160`) | zero comics, retry, wide (T09) |
| Viewer | screen (`PreviewScreenSizes`), bars, body, pages, webtoon, strip | error with retry, long title, slider, spread, posture, dark error (T10, T11) |
| Settings | 6 screen + one or more per section | two-pane, landscape, long German strings (T13) |
| Categories | content, dialogs, screen | name error, counts, two-pane (T12) |
| Shared states and dialog | none yet | every variant, both themes (T04) |

A preview cannot prove gestures, state retention or insets: T15 runs those on the phone and in Robolectric.

## 11. Tasks

**Holds for every task.** The build and existing tests stay green at the end of the task; no suppression or lint
baseline entry; hand-written files stay at 600 lines or less (`ViewerViewModel.kt` is at 546, so new viewer logic goes
into a new class); every new string exists in `values`, `values-de`, `values-es` and `values-pt-rBR`; previews follow
§10; new commit controls use `BounceGuard` or `ActionGuard`; no Room schema change; no change to ad consent or
eligibility; the matching KI and `CHANGELOG.md` are updated in the same turn; a defect fixed gets its pinning test
(CORE_RULES §12); nothing is committed without the owner's approval. A pinned test changes only where the task says the
behaviour it pins changes.

Paths use the shorthand of the header; tests live in the same module under `src/test`.

---

### T01 - Colour roles and contrast
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - many pairs in two inverted schemes, five pinned tests.
**Fallback:** `Grok 4.7` - same tier, other provider. **Notes:** give it §8 and the five contrast tests first.
**Depends on:** none. **Audit rows:** §5.1 search look, progress, badge, bottom bar; §5.2 error, card titles; §5.3 canvas texts; §8.
**Files:** `core:theme/Color.kt`, `core:theme/ComiquetaTheme.kt`; `home:ui/widgets/ComicListItem.kt`, `ComicCoverItem.kt`, `SectionHeader.kt`, `ComicSearchField.kt`, `StatisticsContent.kt`; `home:ui/stats/StatisticsScreen.kt`; `categories:ui/components/CategoriesContent.kt`; `viewer:ui/components/ViewerBody.kt`, `ThumbnailNavBar.kt`.
**Before → after:** the failing pairs of §8 → the proposed values. The `primary == light primary` scheme test used by the custom colours (`Color.kt`) → a composition local set by `ComiquetaThemeContent`, so changing `primary` cannot silently swap them.
**Layout:** same on every class. **Invariants:** brand colours, theme follows the system, bar shape.
**Behaviour impact:** none. **Risk:** a token shared by two surfaces fixes one and breaks the other: assert per pair.
**Tests:** extend `ComiquetaColorSchemeContrastTest` with every §8 pair; `SectionHeaderContrastTest` gains the light theme (a regression pin); `ReadBadgeTest` stays green.
**Accept:** every §8 "proposed" ratio asserted by a test; the five contrast suites pass.

### T01B - Make the dark theme dark (only if Q1 = yes)
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - inverts the assumption behind many call sites.
**Fallback:** `Grok 4.7`. **Depends on:** T01.
**Files:** `core:theme/Color.kt`, `app/src/main/res/values/colors.xml` and `themes.xml`, the KDoc of the contrast tests.
**Before → after:** dark mode shows a near-white page → a near-black page; light mode the reverse; the splash matches.
**Behaviour impact:** what each system mode looks like. **Tests:** all contrast suites, plus one assertion that the dark `background` luminance is below the light one.
**Accept:** every screen preview reviewed in both modes; no contrast suite weakened.

### T02 - Fixed type and spacing
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a mechanical change with a complete file list.
**Fallback:** `Gemini 3.2 Pro High`. **Depends on:** T01.
**Files:** `core:ui/Scaling.kt`, `core:ui/extensions/DpExtensions.kt`, `SpExtensions.kt`, `TextStyleExtensions.kt`, `core:theme/Typo.kt`; `categories:ui/components/CategoriesContent.kt`; `home:ui/widgets/` `BottomNavItem`, `CategoriesSection`, `ComicCoverItem`, `ComicListItem`, `ComicSearchField`, `ComicsContent`, `EmptyStateContent`, `HomeTopBar`, `HorizontalComicsRow`, `ScanBanner`, `SectionHeader`, `StatisticsContent`; `settings:ui/SettingsScreen.kt` and `components/` `AppStartSection`, `MonitoredFoldersSection`, `PermissionsSection`, `PrivacySwitchesSection`, `SettingsActionSections`, `ViewerSettingsSection`; `viewer:ui/components/` `ThumbnailNavBar`, `ViewerBars`, `ViewerBody`, `WebtoonContent` (`.kt` each).
**Before → after:** sizes grow with the window's area → fixed dp/sp; hard-coded `sp` become typography roles. The bottom bar keeps its own width-based geometry (`HomeBottomBarGeometry`).
**Layout:** identical on a 360 x 640 dp window; larger windows show more content instead of bigger content.
**Behaviour impact:** tablets and large phones draw smaller text and controls than today. **Risk:** a fixed height that clips at 200 % font: use minimum heights.
**Tests:** `HomeBottomBarGeometryTest`, `HomeBottomAppBarInsetsTest` unchanged; a new Robolectric test renders Home, Settings and Categories at `fontScale = 2` and finds every label displayed.
**Accept:** no `scaled()` call left and the helpers deleted; the font-scale test passes.

### T03 - Window classes, posture and previews
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - new dependencies and the contract every screen reads.
**Fallback:** `Grok 4.7`. **Depends on:** none.
**Files:** `gradle/libs.versions.toml`, `core/build.gradle.kts`, new `core:ui/window/WindowLayout.kt`, new `core:ui/preview/ComiquetaPreviews.kt`, `app:ComiquetaRoot.kt`.
**Before → after:** no size-class or fold information → the `WindowLayout` local of §9 and a shared preview annotation.
**Behaviour impact:** none visible. **Risk:** adaptive artifacts and Navigation 3 1.2.2 disagree: keep the scene dependency separate so it can be dropped (decision 2).
**Tests:** `WindowLayoutTest`, a pure mapping test from width, height and fold data (no extra test dependency): boundaries 599/600, 839/840, 1199/1200, height 479/480, both postures.
**Accept:** boundary table passes; `:app` assembles; `checkModuleGraph` passes.

### T04 - Shared state, dialog and width components
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - small components with written specs.
**Fallback:** `Gemini 3.2 Pro High`. **Depends on:** T01, T02.
**Files (new):** `core:ui/component/` `LoadingState.kt`, `EmptyState.kt`, `ErrorState.kt`, `ConfirmDialog.kt`, `ReadableWidth.kt`; `core` strings in four locales.
**Before → after:** each screen draws its own spinner, text and dialog → one set: icon, message, one optional action; dialog with a named confirm verb, `destructive` in `error`, both as text buttons; a centred width cap.
**Behaviour impact:** none until a screen adopts them. **Tests:** semantics (heading, live region on error), contrast of the destructive button in both themes, a single activation of the action.
**Accept:** every variant has both previews in both themes.

### T05 - Home chrome on wide and short windows
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - insets, a custom shape and a second navigation form.
**Fallback:** `Grok 4.7`. **Depends on:** T01-T04.
**Files:** `home:ui/home/HomeScreenContent.kt`, `home:ui/widgets/HomeTopBar.kt`, `HomeBottomAppBar.kt`, new `HomeNavigationRail.kt`.
**Before → after:** the same bar and bottom bar in every orientation → when width exceeds height, a rail (four tabs, add-folder on top) and a collapsing top bar; portrait unchanged.
**Why better:** a sideways phone shows no comic before scrolling today (KI-TBD #22, predicted from its report).
**Layout:** compact portrait and medium portrait: bottom bar; landscape and expanded: rail; book: rail on the left segment; tabletop: bottom bar below the fold.
**Behaviour impact:** landscape navigation moves to the side; same destinations, same guards.
**Tests:** new `HomeNavigationRailTest` (four selectable tabs, add action, insets); `HomeBottomAppBarLandscapeTest` still pins the component but Home no longer uses it in landscape, so add a Home-level test that says which of the two is shown.
**Accept:** at 915 x 412 dp the first comic row is fully visible without scrolling; portrait bar geometry tests unchanged.

### T06 - Home library content
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - widget changes specified row by row in §5.1.
**Fallback:** `Gemini 3.2 Pro High`. **Depends on:** T04.
**Files:** `home:ui/widgets/ComicSearchField.kt`, `CategoriesSection.kt`, `SectionHeader.kt`, `ComicListItem.kt`, `ComicCoverItem.kt`, `HorizontalComicsRow.kt`, `ComicsContent.kt`, `ComicMenu.kt`, `ComicCategoryDialog.kt` (becomes `ComicCategorySheet.kt`); `feature-home` strings.
**Before → after:** §5.1 rows search, chips, shelves, header, list row, grid, cover scaling, menu, category choice.
**Layout:** grid by minimum cell 112 dp; list in two columns from 840 dp; readable cap.
**Behaviour impact:** clear button; Search closes the keyboard; long-press opens the menu.
**Risk:** long-press against list scrolling; lazy keys and the list position must survive.
**Tests:** `ComicSearchFieldTest` (clear, IME), `ComicsContentGridTest` (columns at 360, 600, 840, 1200), `ComicMenuTest` (long-press); `ComicMenuContrastTest` re-pointed at the sheet with the same thresholds.
**Accept:** covers are not cropped at 2:3 and 1:1 fixtures; a 60-character title shows two lines; 12 categories are all reachable.

### T07 - Home loading, error, empty and filtering
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - paging states, two state sources and a filter defect.
**Fallback:** `Grok 4.7`. **Depends on:** T04.
**Files:** `home:ui/home/HomeScreenContent.kt`, `HomeScreenWiring.kt`, `HomeViewModel.kt`, `HomeUIState.kt`, `HomeIntent.kt`, `home:ui/widgets/EmptyStateContent.kt`, `ComicsContent.kt`.
**Before → after:** `isLoading` cleared at once and `error` never drawn → the body follows the paging refresh state (loading rows, error with Retry, empty, content). `CategorySelected` drops the tab flags → keeps them. Toasts → snackbars. "No results" gains a clear action.
**Why better:** a failure is not shown as an empty library; "Favorites + Manga" shows what the two selections say.
**Behaviour impact:** as above. **Risk:** an error from one shelf must not replace a loaded list.
**Tests:** `HomeViewModelTest`: a category selected on Favorites queries with `FAVORITE` and the id (fails today); screen tests for loading, error then Retry, empty, and no-results.
**Accept:** the regression test fails on the old code and passes; no toast left on Home.

### T08 - Scan progress banner
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one widget and its placement.
**Fallback:** `Grok 4.5` - same tier, other provider. **Depends on:** T02.
**Files:** `home:ui/widgets/ScanBanner.kt`, `home:ui/home/HomeScreenContent.kt`.
**Before → after:** overlaid at the top, over the search field → a row above the bottom bar (under the rail layout: bottom of the content); polite live region for start and result.
**Behaviour impact:** position and TalkBack announcements. **Invariants:** minimise, OK, 4 s auto-close with accessibility timeout.
**Tests:** `ScanBannerResultTest` unchanged; `HomeScanBannerTest` adds that the search field stays clickable while scanning.
**Accept:** banner and search field never intersect on phone portrait and landscape.

### T09 - Statistics
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one screen and one intent.
**Fallback:** `Gemini 3.2 Pro High`. **Depends on:** T04.
**Files:** `home:ui/stats/StatisticsScreen.kt`, `StatisticsViewModel.kt`, `StatisticsUIState.kt`, `home:ui/widgets/StatisticsContent.kt`; strings.
**Before → after:** §5.2 rows; a `retry()` that re-runs the load which today runs only at creation.
**Layout:** 1 column; 2 and 4 stat tiles at medium and expanded; lists side by side from 840 dp; 1200 dp cap.
**Behaviour impact:** Retry; a zero-comics state. **Tests:** `StatisticsViewModelTest` (error then retry then success), screen test for zero comics and merged row semantics.
**Accept:** retry reaches content without leaving the screen; `StatisticsScreenGuardTest` unchanged.

### T10 - Viewer chrome, states and page seeking
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - immersive mode, gestures and view-model state.
**Fallback:** `Grok 4.7`. **Notes:** read KI-01, KI-02 and KI-08 before touching zoom or progress. **Depends on:** T01, T02.
**Files:** `viewer:ui/ViewerScreen.kt`, `ViewerUIState.kt`, `ViewerIntent.kt`, `ViewerEffect.kt`, `ViewerViewModel.kt`, `viewer:ui/components/ViewerBars.kt`, `ViewerBody.kt`, `ThumbnailNavBar.kt`, `CurlPages.kt`, new `PageSlider.kt`; strings.
**Before → after:** controls hidden at open → shown, hidden on the first page turn or centre tap; spinner without title → titled with Back; error text that leads nowhere → message, Retry, Back; no seek → slider (value previewed while dragging, page loaded on release); weak current-page ring → §8 ring, numbers on every cell; unlimited title → one line; screen may sleep → kept on while a comic is open; toasts → snackbar; top scrim under the status bar.
**Behaviour impact:** all of the above. **Invariants:** tap zones, curl, zoom, progress rule of KI-08, system-bar restore on exit.
**Risk:** a slider drag must not record every page passed: send `GoToPage` only on release. The slider sits in the back-gesture zone: inset it.
**Tests:** new `ViewerErrorStateTest` (Back and Retry shown, fails today); slider sends one intent; controls visible on open; keep-screen-on set and cleared; `ViewerScreenGuardTest`, `ViewerScreenSystemBarsTest`, `ViewerViewModelReadingProgressTest` unchanged.
**Accept:** every viewer state has a visible way back; one drag to page 180 records one position.

### T11 - Reading mode and wide or folded layout
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - a persisted mode drives curl state, decoding and posture.
**Fallback:** `Grok 4.7`. **Depends on:** T03, T10.
**Files:** `core:domain/model/ViewerPreferences.kt`, `core:data/preferences/ViewerPreferencesRepository.kt`, `PreferencesKeys.kt`, its use cases and interface; `viewer:ui/ViewerUIState.kt`, `ViewerIntent.kt`, `ViewerViewModel.kt` (mode handling moved to a new `ReadingLayout.kt`), `components/ViewerBars.kt`, `CurlPages.kt`, `ZoomablePage.kt`, `WebtoonContent.kt`; strings.
**Before → after:** two flags set only in Settings, webtoon silently winning → one mode (Page, Two pages, Automatic, Webtoon), also in the viewer menu; "Automatic" shows a spread when width exceeds height; webtoon has no gaps and a 720 dp cap; a spread splits at the hinge; tabletop keeps controls below the fold.
**Why better:** switching takes 3 taps instead of 5 or more; no contradictory setting.
**Behaviour impact:** as above. No released version exists, so the old two keys are replaced without a migration.
**Risk:** recreating the curl state must keep the page (KI-08); spread index arithmetic on odd page counts.
**Tests:** `ViewerPreferencesRepositoryTest` (mode round trip), `ViewerViewModelPageWindowTest` (window per mode), rotation from page to spread keeps the page, `WebtoonContentTest` (width cap).
**Accept:** same page before and after a mode change, rotation and fold.

### T12 - Categories
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified screen changes and one query.
**Fallback:** `Gemini 3.2 Pro High`. **Depends on:** T04.
**Files:** `categories:ui/CategoriesScreen.kt`, `CategoriesViewModel.kt`, `CategoriesUIState.kt`, `CategoriesIntent.kt`, `components/CategoriesContent.kt`, `CategoryEditDialog.kt`, `CategoryDeleteDialog.kt`; `core` `CategoryDao` and its repository (a grouped count query; no schema change); strings.
**Before → after:** §5.5 rows.
**Behaviour impact:** inline name error, IME Done saves, row tap edits, counts, Retry, snackbars.
**Tests:** `CategoriesViewModelTakenNameTest` and `CategoriesViewModelReservedNameTest` move from "toast sent" to "name error in state" (the pinned behaviour changes here, on purpose); count query test; `CategoryDeleteQuestionTest` adds the count.
**Accept:** a taken name keeps the dialog open with the reason under the field.

### T13 - Settings
**Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - list-detail across two features on Navigation 3.
**Fallback:** `Grok 4.7`. **Depends on:** T03, T04, T11 (and Q2).
**Files:** `settings:ui/SettingsScreen.kt` (354 lines: move the list to `SettingsList.kt`), `SettingsScreenWiring.kt`, `SettingsViewModel.kt`, `SettingsUIState.kt`, `SettingsIntent.kt`, `SettingsEffect.kt`, every file in `settings:ui/components/`; `app:navigation/NavDisplay.kt` (scene strategy); strings.
**Before → after:** §5.4 rows. Two panes are wired in `:app` with scene metadata on the Settings and Categories entries, so neither feature depends on the other. Narrowing keeps the top entry; Back pops the detail first.
**Behaviour impact:** order, reading-mode control, loading state, one rescan message, no page-flip row, two panes.
**Risk:** `feature` modules must not learn about each other; the back guard must still pop one screen.
**Tests:** `SettingsViewModelTest` (one rescan message), `SettingsScreenContrastTest`, `SettingsScreenGuardTest`, `SettingsPrivacyCardTest` kept; a test that loading hides the sections; a navigation test for two-pane Back.
**Accept:** no section shows a default value before data; the privacy form row appears exactly when it does today.

### T14 - Page-matched viewer background (optional, only if Q3 = yes)
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a contained, specified feature.
**Fallback:** `Gemini 3.2 Pro High`. **Depends on:** T10, T11, T13.
**Files:** new `viewer:ui/PageEdgeColor.kt`; viewer state and view model; `ViewerPreferences` and repository; Settings reading section; strings.
**Before → after:** always black → with the switch on (default off), the letterbox takes a darkened average of the page's edge pixels, computed off the main thread; controls keep their own `surface`. The artwork is not changed.
**Behaviour impact:** a new switch. **Risk:** flicker between pages: animate, and skip in webtoon mode.
**Tests:** sampling on synthetic bitmaps; the chosen colour keeps white text at 4.5:1; off means black.
**Accept:** with the switch off, pixels are identical to T11's.

### T15 - Adaptive, contrast and accessibility verification
**Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - executing a written matrix.
**Fallback:** `Gemini 3.2 Pro High`. **Depends on:** T05-T14.
**Files:** new tests only, where a gap is found; findings recorded in the plan.
**Steps:** Robolectric at 360, 600, 840, 1200 dp, 411 dp height, both postures, `fontScale = 2`, German; state kept across recreation (query, category, view mode, dialog text, page); on the Moto G100 (ask before installing, keep its data): TalkBack order, predictive Back, keyboard, system bars over white pages, gesture conflicts. A foldable emulator does not start on this computer: record posture checks as Robolectric-only unless an AVD works elsewhere.
**Accept:** every row of §5 and §6 marked checked, fixed or explicitly unverified.

### T16 - Gradle build validation
See §15.

## 12. Out of scope

| Item | Reason |
|---|---|
| Catalog, Bookmark, Favorites screens | unreachable keys; building them is a feature, not an overhaul |
| Bookmarks and reading direction (right-to-left) | no screen or control exists; `MANGA_MODE` is stored and never read by the UI; needs its own design |
| Zoom in webtoon mode | new gesture system over a scrolling list; high risk to scroll, no report asking for it |
| Pull to refresh on Home | a library scan is a long background job with its own banner; a pull would start it by accident while scrolling |
| Dynamic (wallpaper) colour, a theme picker | brand identity and system theme selection are preserved |
| Native, interstitial, rewarded and app-open ads | no caller; ad work is protected |
| Consent form flow | waits for a published message (decision 5, KI-TBD #36) |
| Bottom bar format in portrait | owner decision 1 |
| New formats, sync, accounts, release | not UI/UX |

## 13. Risks, and how each is checked

| Risk | Check |
|---|---|
| Adaptive libraries and Navigation 3 conflict | T03 assembles before any screen uses them; hand-written fallback |
| Removing scaling changes every screen at once | T02 runs alone, with font-scale and geometry tests, before layout work |
| A colour token fixes one surface and breaks its opposite in the other mode | per-pair assertions in T01; existing rendered contrast tests |
| Viewer changes disturb zoom or progress fixes | KI-01, KI-02, KI-08 tests unchanged; slider records on release only |
| Snackbars lost on navigation where toasts survived | host per screen; messages tied to leaving a screen keep a toast |
| Root connected tests uninstall the real app | never run without `-x :app:connectedDebugAndroidTest` |
| Posture behaviour unverified on hardware | stated in T15; not claimed as passed |

## 14. Self-check

| Surface | Audit | Task or exclusion |
|---|---|---|
| S1 Home | §5.1 | T01, T02, T05, T06, T07, T08 |
| S2 Statistics | §5.2 | T01, T09 |
| S3 Viewer | §5.3 | T01, T02, T10, T11, T14 |
| S4 Settings | §5.4 | T02, T13 |
| S5 Categories | §5.5 | T02, T12 |
| Unreachable keys | §5.6 | excluded, §12 |
| Splash, root, transitions | E1, E2 | T01B; no change |
| Rail, bottom bar, scan banner | E3-E5 | T05, T08; bar format protected |
| Snackbar, toasts, menus, sheets, dialogs | E6-E12 | T04, T06, T07, T10, T12, T13 |
| Viewer bars, page artwork | E13, E14 | T10, T11; no change |
| Ads | E15, E16 | no change, protected or unreachable |
| Platform pickers and consent | E17 | platform-owned |
| Theme, type, sizes, guards | E18, E19 | T01, T02; no change |

- **Citations** were read from the working tree on 2026-12-25; line numbers can move, so each has a name beside it.
- **Not verified:** nothing was built or run. Rows marked "predicted" (empty-state flash, banner over the search
  field, splash flash, "no comic" text colour, landscape Home) need a render. Adaptive library API names and version
  compatibility are unchecked. Posture behaviour cannot be checked on hardware here.
- **Rules note:** the brief mentions PLANNING_RULES §25; the file read for this proposal has §7 and §24, and §24 was
  applied.
- **Contrast** covers theme pairs and composited bars; cover art and pages are unknown grounds and are given scrims.

## 15. Gradle build validation (last task - described only, not executed)

`Claude Sonnet 5.5 · Think ON · Effort Extra High`; fallback `Grok 4.5`. Depends on all tasks. One command per call,
daemon on, report each result with its time:

1. `./gradlew lint` (blank string values before printing a report: it can echo configuration values).
2. `./gradlew test`
3. `./gradlew detekt --continue` (includes `checkModuleGraph`)
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` - only with the Moto G100 attached and named;
   the `:app` suite uninstalls the real app and its library.
5. `./gradlew assembleDebug`

Accept: all green, 0 lint issues, no new suppression or baseline entry. Installing on the phone is a separate step that
needs the owner's approval.


<!-- END OF "Sonnet 5.6" PLANNING PROPOSAL -->

----- Gemini 4 Neon High -----
<!-- PASTE "Gemini 4 Neon High" PLANNING PROPOSAL BELOW THIS LINE -->
Author: Gemini 4 Neon High

# Comiqueta — Android UI/UX Overhaul Proposal

**Mode:** FEATURE (planning only — no production code modified; adapted to lifted visual-only restriction per owner decision #6 under `CHANGE SCOPE - THE BOUNDARY`).
**Date of source audit:** 2026-12-25 (verified against current working tree on disk).

---

## 1. Model Pool Declaration

Routed against the repository's dated model pool in `conductor/rules/PLANNING_RULES.md` §24.6 and tiering guide in `conductor/knowledge/KI-05-MODEL-SELECTION.md` (**Pool date: 2026-10-30**, 14 models across 4 providers, 4 tiers `T0`–`T3`). Primary (recommended) models are always Claude; fallbacks are always from a different provider at the same tier or higher.

| Tier | Scope | Recommended (Claude) | Fallback Options (Other Providers) |
|---|---|---|---|
| **T0** | Extreme judgement only (no T1 sufficient; never `Fallback: none`) | `Claude Fable 5.1 · Think ON · Effort Extra High` | `GPT-6 Astra · Think ON · Effort Extra High` (or T1 if unavailable) |
| **T1** | Cross-cutting design, subtle gesture/layout judgement, synthesis | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` · `GPT-6.1 Sol · Think ON · Effort Extra High` |
| **T2** | Well-specified screen/component execution with explicit contracts & files | `Claude Sonnet 5.5 · Think ON · Effort Extra High` · `Claude Opus 4.8 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` · `Grok 4.5` · `GPT-6 Luna · Think ON · Effort Extra High` |
| **T3** | Mechanical edits with zero open decisions (string sweeps, docs) | `Claude Haiku 5.5 · Think ON · Effort Extra High` · `Claude Sonnet 4.6 · Think ON · Effort Extra High` | `Gemini 3.8 Flash High` · `Grok 4.3` |

*No task in this overhaul requires T0 (`Claude Fable 5.1`), because no task modifies money, auth, crypto, Room schemas, or unverified domain logic.*

---

## 2. Task Index & Routing Table

| ID | Task | Deps | Scope / Modules | Recommended (+ justification) | Fallback (+ justification) | Fallback notes |
|---|---|---|---|---|---|---|
| **T01** | Theme, Colour Tokens, Typography, Dimens, Semantic Contrast & `AppThemeMode` Persistence Foundation | — | `:core`, `:app` (`themes.xml`, `ComiquetaRoot`) | `Claude Opus 5.5 · Think ON · Effort Extra High` — Cross-cutting inversion fix across Light/Dark schemes, `PageArtwork` white-paper protection, and new `AppThemeMode` DataStore preference wired into `ComiquetaRoot`. | `Grok 4.7` — Same T1 tier from xAI for whole-palette semantic token design, theme-mode state wiring, and contrast invariant verification. | Read `ComiquetaColorSchemeContrastTest.kt` and `SettingsScreenContrastTest.kt` first; preserve `comicPagePaper = #FFFFFF` and `viewerBackdrop = #000000`; use `enum class AppThemeMode` (`enum-vs-sealed`). |
| **T02** | Shared Adaptive Layout, Foldable Posture Mechanism & Preview Annotations | — | `gradle/libs.versions.toml`, `:core` | `Claude Opus 5.5 · Think ON · Effort Extra High` — Selects/wires compatible `material3-adaptive`, `adaptive-navigation3`, and `androidx.window:window` versions against Compose BOM `2026.12.00` & Nav 3 `1.2.2`, and defines foldable posture primitives. | `GPT-6.1 Sol · Think ON · Effort Extra High` — Same T1 tier from OpenAI capable of resolving Gradle BOM compatibility and WindowManager hinge geometry cleanly. | Check `gradle/libs.versions.toml` and `CORE_RULES.md` §5; never use device-name checks or `Dp.scaled()` for layout breakpoints. |
| **T03** | Shared Core UI Patterns (State Views with Retry, Dialog Chrome, Readable Width Containers) | T01, T02 | `:core` (`core/ui/components/`) | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Every component signature (including optional Retry slot on `ComiquetaStateView`), M3 base widget, and token mapping is fully specified. | `Gemini 3.2 Pro High` — Same T2 tier from Google for well-specified stateless Compose primitives. | Follow `.agents/rules/compose-widgets.md` and `INSTRUMENTED_TEST_STANDARD.md` §2.2 (no hardcoded test tags inside `:core` widgets). |
| **T04** | Localized Accessibility & UI String Resources Sweep | T03 | `:core`, `:feature-home`, `:feature-viewer`, `:feature-categories`, `:feature-settings` (`res/values*`) | `Claude Haiku 5.5 · Think ON · Effort Extra High` — Mechanical addition of new accessibility, Retry, theme-selector, dynamic-backdrop, and placeholder-replacement string keys across all declared locales. | `Gemini 3.8 Flash High` — Same T3 tier from Google for exact multi-locale XML key sweeps. | Every key goes in `values`, `values-de`, `values-es`, `values-pt-rBR` (and `values-pt` in `:core` where present); replace placeholder `"No title"`/`"No subtitle"` and hardcoded `"Collapse home"`/`"Expand home"` (`UI_RULES.md` §10). |
| **T05** | Home Navigation Chrome: Adaptive Bottom Bar / Rail & Collapsible Top Bar | T01, T02, T04 | `:feature-home` (`HomeTopBar`, `HomeBottomAppBar`, `BottomNavItem`, new `HomeNavigationRail`) | `Claude Opus 5.5 · Think ON · Effort Extra High` — Balances owner-mandated portrait `HomeBottomAppBar` (360×56 cutout format unchanged) with KI-TBD #22 landscape `NavigationRail`, `BannerAdView` inset handoff, and KI-09 guards. | `Grok 4.7` — Same T1 tier from xAI for inset-sensitive navigation chrome and existing geometry test preservation. | Read `KI-06-HOME-BOTTOM-BAR.md` and `KI-09-SINGLE-ACTIVATION.md` first; keep `HomeBottomAppBar` visible with unchanged format on all portrait windows (`height >= width`). |
| **T06** | Home Discovery & Library Widgets (Search, Scrollable Categories, Headers, Shelves, Cards, Menus, ScanBanner, Empty) | T01, T03, T04 | `:feature-home` (`ui/widgets/*`) | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Specified M3 upgrades per widget with exact intents (`ClearSearch`, `Organize`, `ViewModeChanged`) and KI-09/KI-10 invariants. | `Gemini 3.2 Pro High` — Same T2 tier from Google for specified Compose widget refactors and `@Preview` coverage. | Preserve `TextFieldState` zero-round-trip (KI-10), `ComicMenuTestTags`, `ComicListItemTestTags`, and `HomeWidgetGuardTest`. |
| **T07** | Home Screen Adaptive Composition, Grid/List Reflow, Pull-to-Refresh & Previews | T02, T05, T06 | `:feature-home` (`HomeScreenContract`, `HomeViewModel`, `HomeScreenContent`, `ComicsContent`, `HomeScreenPreviews`, `HomeScreenStatePreviews`) | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Adds non-destructive `isRefreshing` + `HomeIntent.RefreshLibrary` for M3 `PullToRefreshBox`, wires T05/T06 into adaptive `HomeScreenContent`/`ComicsContent`, and replaces remote preview URLs. | `Grok 4.5` — Same T2 tier from xAI for specified MVI refresh state, adaptive screen wiring, and preview fixtures. | Preserve `LocalAdConsentState` banner gate (`HomeScreenAdBannerTest`), `HomeScreenTestTags`, scroll position, `searchField` draft, and KI-08/KI-10 shelf visibility rules. |
| **T08** | Collection Statistics Screen Visual, Adaptive & Retry Recovery Overhaul | T01, T02, T03, T04 | `:feature-home` (`StatisticsViewModel`, `StatisticsScreen`, `StatisticsContent`) | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Adds public `StatisticsViewModel.retry()` wired to `ComiquetaStateView` Retry button, plus 1-column/2-column adaptive card grid and fixed contrast tokens. | `Gemini 3.2 Pro High` — Same T2 tier from Google for single-screen M3 layout, retry wiring, and preview upgrades. | Preserve `StatisticsScreenTestTags`, shared `BounceGuard` back handler (KI-09), and all stat rows. |
| **T09** | Dynamic Page-Matched Viewer Backdrop Pipeline (`PageEdgeColorExtractor` & Preference Persistence) | T01 | `:core` (`ViewerPreferences`, `UserPreferencesKeys`, `ViewerPreferencesRepository`, `UpdateViewerPreferenceUseCase`), `:feature-viewer` (`PageEdgeColorExtractor`, `ViewerUIState`, `ViewerViewModel`), `:feature-settings` (`SettingsContract`, `SettingsViewModel`) | `Claude Opus 5.5 · Think ON · Effort Extra High` — Designs bounded off-main-thread edge-sampling extractor (default OFF = `#000000`), LRU cache keyed by comic+page, DataStore persistence, and guaranteed bar/system-bar contrast polarity. | `Grok 4.7` — Same T1 tier from xAI for coroutine/bitmap memory discipline, preference propagation, and contrast-safe colour extraction. | Never recycle/mutate decoded display `Bitmap`s; guard `CancellationException`; cap sampling resolution to avoid OOM; keep default `isDynamicBackgroundEnabled = false`. |
| **T10** | Comic Viewer Overlay Chrome, `ViewerOptionsSheet`, Dynamic Backdrop, Placeholders & Foldable Polish | T01, T02, T03, T04, T09 | `:feature-viewer` (`ViewerScreen`, `ViewerBars`, new `ViewerOptionsSheet`, `ThumbnailNavBar`, `ViewerBody`, `PageArtwork`, `WebtoonContent`) | `Claude Opus 5.5 · Think ON · Effort Extra High` — High regression sensitivity around KI-01/KI-02 pinch-zoom/curl gestures, KI-08 webtoon position reporting, `LightSystemBarIcons` over dynamic backdrop, `EdgeGestureExclusion`, and foldable hinge-safe layout. | `Grok 4.7` — Same T1 tier from xAI for gesture-safe overlay, in-place options sheet, and foldable reader layout work. | Do NOT edit `PageTransform.kt`, `PageZoom.kt`, or `pageFlip/*`; preserve `comicPagePaper` white background and all `ViewerScreen*Test` / `WebtoonContentTest` invariants. |
| **T11** | Categories Screen & Dialogs Visual, Adaptive, Inline Validation & Retry Overhaul | T01, T02, T03, T04 | `:feature-categories` (`CategoriesContract`, `CategoriesViewModel`, `CategoriesScreen`, `CategoriesContent`, `CategoryEditDialog`, `CategoryDeleteDialog`) | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Moves validation refusals from `ShowToast` to inline `dialogError` inside `CategoryEditDialog`, adds Retry button wired to existing `LoadCategories`, fixes `%1$s` a11y args, and polishes M3 rows/dialogs. | `Gemini 3.2 Pro High` — Same T2 tier from Google for well-specified CRUD validation, retry UI, and dialog polish. | Preserve `CategoriesScreenTestTags`, `isSaving`/`isDeleting` `ActionGuard` bindings (KI-09), and delete confirmation flow. |
| **T12** | Settings Screen Theme Selector, Dynamic Backdrop Toggle, Visual Polish & Nav3 Supporting Pane | T01, T02, T03, T04, T09, T11 | `:feature-settings` (`SettingsScreen`, `components/*`), `:app` (`AppThemeViewModel` or `ComiquetaRoot` wiring, `NavDisplay.kt`) | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Adds `appearanceSection` (`System`/`Light`/`Dark`), adds "Match Page Background" toggle in `viewerSettingsSection`, removes `SettingsColors` contrast hacks, and wires optional Nav3 `SupportingPaneSceneStrategy` (`Settings`+`Categories`). | `Grok 4.5` — Same T2 tier from xAI for multi-section settings UI, preference toggles, and Nav3 scene metadata wiring. | Preserve `SettingsScreenTestTags`, `LocalAdConsentState` privacy gate, `SettingsConfirmationDialog` close-before-confirm invariant (KI-09), and `SettingsScreenContrastTest`. |
| **T13** | Contrast, Adaptive Layout, Behaviour, Accessibility & Preview Regression Test Suite | T05–T12 | `:core`, `:feature-home`, `:feature-viewer`, `:feature-categories`, `:feature-settings`, `:app` (`src/test`, `src/androidTest`) | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Pins every new behaviour (`AppThemeMode`, `RefreshLibrary`, `StatisticsViewModel.retry()`, `PageEdgeColorExtractor` + `isDynamicBackgroundEnabled`, `ViewerOptionsSheet`, Categories `dialogError`/Retry) plus pixel contrast and adaptive/foldable layouts. | `Gemini 3.2 Pro High` — Same T2 tier from Google for Compose Robolectric and ViewModel regression test suites matching repo patterns. | Copy `SettingsScreenContrastTest` / `HomeBottomAppBarLandscapeTest` patterns; keep every existing test passing without weakening assertions. |
| **T14** | Gradle Build Validation (Final Gate — Described Only) | T01–T13 | Whole repository | `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Runs ordered Gradle gates (`detekt`, `lint`, `test`, `connectedDebugAndroidTest`, `assembleDebug`) and resolves root causes without suppressions. | `GPT-6 Luna · Think ON · Effort Extra High` — Same T2 tier from OpenAI for systematic lint/detekt/test failure triage. | Never add `@Suppress`; run `connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` only on an owner-approved device (`GRADLE_RULES.md` §27). |

---

## 3. Scope, Project Constraints, Protected Surfaces and Non-Goals

### 3.1 Change Scope & Behaviour Changes Summary
Owner decision #6 lifted the original visual-only limit (`CHANGE SCOPE - THE BOUNDARY`). Code changes across `ViewModel`s, contracts, use cases, repositories, DataStore keys, wording, and build files are permitted wherever they clearly improve the user experience — provided every behaviour change is documented with **today → after, user gain, files changed, and pinning test**, preserves stability first (`CORE_RULES.md` §0), and keeps existing tests passing.

**In-scope visual + adaptive improvements:** Theme tokens (Light & Dark), typography/spacing consistency, Material 3 component upgrades, control type/order/grouping/emphasis, IME/keyboard hints, accessibility (`contentDescription`, touch targets ≥ 48 dp, WCAG AA 4.5:1 text / 3:1 icons & outlines, 200% font scale), edge-to-edge/cutout/IME inset hygiene, adaptive layouts for Compact/Medium/Expanded/Large/Extra-Large windows and Foldable Book/Tabletop postures, and complete `@Preview` coverage.

**In-scope behaviour changes (explicitly planned & test-pinned):**
1. **`AppThemeMode` selector (`T01`, `T12`):** `System` / `Light` / `Dark` persisted in `AppPreferencesRepository` (DataStore), observed in `ComiquetaRoot`, defaulting to `System`.
2. **Non-destructive Home pull-to-refresh (`T07`):** Adds `isRefreshing: Boolean` + `HomeIntent.RefreshLibrary` so M3 `PullToRefreshBox` refreshes the library/folder scan without clearing scroll position, replacing the list with a spinner, or wiping `searchField` draft.
3. **Statistics error Retry recovery (`T08`):** Adds public `StatisticsViewModel.retry()` wired to a `"Retry"` button on `ComiquetaStateView`.
4. **Dynamic page-matched viewer backdrop (`T09`, `T10`, `T12`):** Adds `ViewerPreferences.isDynamicBackgroundEnabled` (default `false` = `#000000`), off-main-thread `PageEdgeColorExtractor` with LRU cache, Settings toggle ("Match Page Background"), in-viewer toggle inside `ViewerOptionsSheet`, and adaptive `LightSystemBarIcons` polarity when bars are hidden over a light backdrop.
5. **In-place `ViewerOptionsSheet` (`T10`):** Adds an `Icons.Outlined.Tune` action in `ViewerTopBar` opening a `ModalBottomSheet` exposing existing viewer preferences (`isWebtoonMode`, `isDoublePageMode`, `isDynamicBackgroundEnabled`, `isPageFlipSoundEnabled`) via `UpdateViewerPreferenceUseCase` — cutting mode switching from 6+ taps + leaving the comic down to 2 taps in place.
6. **Categories inline validation & Retry recovery (`T11`):** Moves category name validation refusals from `ShowToast` into `dialogError: String?` rendered under the `OutlinedTextField` in `CategoryEditDialog` (cleared on `SetNewCategoryName`), and wires a `"Retry"` button on the Categories error state to existing `CategoriesIntent.LoadCategories`.
7. **Clearer localized copy (`T04`, `T06`, `T10`):** Replaces viewer placeholder strings (`"No title"`/`"No subtitle"`) and generic Home collapse labels (`"Collapse home"`/`"Expand home"`) with accurate localized copy across all 4 locales (`values`, `values-de`, `values-es`, `values-pt-rBR`, plus `values-pt` in `:core` where present).

### 3.2 Brief vs Codebase Feature Verification
Per brief rule 4, every feature named in the prompt was verified against source on disk:
- **Present and protected:** SAF monitored folders (`ComicsFolderRepository`), CBZ/CBR/CB7/CBT/PDF archive & PDF reading (`core/data/archive/ComicDocumentReader.kt`), page decoding & downsampling (`DecodeComicPageUseCase.kt`), reading preferences (`ViewerPreferencesRepository`: preload 0–5, webtoon, double page, page-flip sound, plus `isMangaMode` stored in DataStore), reading progress persistence with 3s dwell (`ReadingProgressRecorder.kt`, KI-08), favorites & single-category assignment (`ComicOrganizingViewModel`), UMP ad consent (`AdConsent.kt`, `LocalAdConsentState`) and `BannerAdView` on Home, privacy switches (Firebase Crashlytics/Analytics/Performance + Microsoft Clarity), return-to-last-screen (`LastScreen.kt`).
- **Not present in this checkout (do not invent or add):**
  - **In-app purchases / Play Billing:** No billing dependency in `gradle/libs.versions.toml` and no purchase flow anywhere in the repo.
  - **Bookmarks:** `Screen.Bookmark` exists only as an unregistered sealed object in `core/navigation/Screen.kt:18`; no bookmark entity, DAO, use case, or UI exists.
  - **Page-flip audio file:** `CurlPages.kt:77-79` declares `val mediaPlayer: MediaPlayer? = null` with a comment noting `R.raw.page_flip` does not exist yet.
  - **Manga RTL rendering:** `ViewerUIState.isMangaMode` is populated in `ViewerViewModel.kt:129`, but `CurlPages.kt` does not currently read `isMangaMode` (deferred to §12 because it requires curl-engine geometry reversal).

### 3.3 Protected, Disabled & Unreachable Surfaces (Rule 3)
1. **Unreachable `Screen` keys (`core/navigation/Screen.kt:14-22`):** `Screen.Catalog`, `Screen.Bookmark`, `Screen.Favorites` are not registered in `NavDisplay.kt:44-63` and have 0 callers. Preserve untouched.
2. **Unused `:feature-ads` formats:** `NativeAdView.kt`, `AppOpenAdController.kt`, `InterstitialAdController.kt`, `RewardedAdController.kt` have 0 callers outside `:feature-ads`. Preserve untouched.
3. **Active `BannerAdView` (`feature-ads/.../BannerAdView.kt:32-89`) & UMP Consent Gate (`KI-TBD #36`):** `HomeScreenContent.kt:79-85` renders `BannerAdView` below `Scaffold` only when `LocalAdConsentState.current.canRequestAds` is true; `BannerAdView` sets no fixed height so `AdView` measures its own adaptive height. `SettingsScreen.kt:190-191` renders `privacySection` only when `LocalAdConsentState.current.privacyOptionsRequired` is true. Preserve consent gating and surface contrast untouched; live UMP flow remains TBD per owner decision #5.
4. **Viewer Gesture & Page-Curl Engine (`KI-01`, `KI-02`):** `PageTransform.kt`, `PageZoom.kt`, `pageFlip/*`, `EdgeGestureExclusion.kt`, and `ZoomablePage` pointer-input ownership must remain untouched.
5. **Comic Artwork Integrity:** `PageArtwork.kt:25` currently uses `ComiquetaTheme.colorScheme.surfaceVariant` as white paper under transparent comic pages. Because `T01` changes Dark `surfaceVariant` from `#FFFFFF` to dark neutral `#2B2829`, **`T01` MUST introduce `comicPagePaper = Color(0xFFFFFFFF)` and update `PageArtwork.kt:25` in the same task** so transparent comic pages are NEVER recoloured dark.
6. **Single-Activation Guards (`KI-09`, `UI_RULES.md` §19):** Every `BounceGuard` and `ActionGuard` binding (and every declared exemption comment) across all 5 screens must remain intact; new buttons (`ViewerTopBar` options trigger, Retry buttons, `ViewerOptionsSheet` controls) must follow KI-09.
7. **Home Bottom Bar Portrait Invariant (Owner-Confirmed, `KI-06`):** On **all portrait windows (`windowHeight >= windowWidth` — phone portrait, folded foldable, unfolded foldable portrait, and tablet portrait)**, `HomeBottomAppBar` MUST remain visible with its 360×56 cutout format/shape (`HomeBottomBarGeometry` and `ComiquetaShapes.bottomBarShape`) **unchanged**. Only item colour tokens/contrast and active indicator polish change; `HomeNavigationRail` is used exclusively in **landscape (`windowWidth > windowHeight`)**.
8. **File Size, Room & Detekt Boundaries (`AI_BEHAVIOR.md` §9, `CORE_RULES.md` §13, `ARCHITECTURE.md`):** Keep every edited file ≤ 600 physical lines (625 hard cap), zero inline FQNs (`CORE_RULES.md` §5), `enum` over all-object `sealed` (`enum-vs-sealed`), zero Room destructive migrations (no Room schema changes planned), and respect `detektDomainBoundary`, `detektFeatureBoundary`, and `detektFeatureUiBoundary`.

### 3.4 Non-Goals
- No Play Billing/monetization, no Bookmarks feature, no `R.raw.page_flip` audio asset, no RTL `PageFlip` curl-engine reversal, no Home sort/multi-select workflow, no deletion of unreachable `Screen` keys or unused ad controllers, no removal of ads or consent gates, and no dynamic Material You (`dynamicColor` stays commented out in `ComiquetaTheme.kt:32-36` to preserve editorial monochrome brand identity).

---

## 4. Screen Inventory and Reconciled Counts

### 4.1 Reconciled Surface Inventory

| # | Surface / Key | Source File | Registered in `NavDisplay.kt`? | Reachable? | Audit Disposition |
|---|---|---|---|---|---|
| 1 | `Screen.Home` (`HomeScreen`) | `feature-home/.../ui/home/HomeScreen.kt` (+ `HomeScreenContent.kt`, `HomeScreenWiring.kt`, `ComicOrganizing.kt`) | Yes (`NavDisplay.kt:45`) | Yes — start destination (`NavigationUIState` default back stack) | **Audited in full (§5.1)** → T05, T06, T07 |
| 2 | `Screen.Statistics` (`StatisticsScreen`) | `feature-home/.../ui/stats/StatisticsScreen.kt` (+ `StatisticsContent.kt`) | Yes (`NavDisplay.kt:59`) | Yes — `HomeTopBar` Analytics button (`HomeTopBar.kt:71`) | **Audited in full (§5.2)** → T08 |
| 3 | `Screen.Viewer` (`ViewerScreen`) | `feature-viewer/.../ui/ViewerScreen.kt` | Yes (`NavDisplay.kt:53`) | Yes — tap any comic on Home (`HomeScreenWiring.kt:41`) or restored via `LastScreen` | **Audited in full (§5.3)** → T09, T10 |
| 4 | `Screen.Settings` (`SettingsScreen`) | `feature-settings/.../ui/SettingsScreen.kt` (+ `SettingsScreenWiring.kt`) | Yes (`NavDisplay.kt:48`) | Yes — `HomeTopBar` Settings button (`HomeTopBar.kt:83`) | **Audited in full (§5.4)** → T01, T09, T12 |
| 5 | `Screen.Categories` (`CategoriesScreen`) | `feature-categories/.../ui/CategoriesScreen.kt` | Yes (`NavDisplay.kt:51`) | Yes — Settings → Manage Categories card (`SettingsActionSections.kt:49`) | **Audited in full (§5.5)** → T11, T12 |
| 6 | `Screen.Catalog` | `core/.../navigation/Screen.kt:15` | **No** | **Unreachable** (0 callers) | **Excluded — preserved (§5.6)** |
| 7 | `Screen.Bookmark` | `core/.../navigation/Screen.kt:18` | **No** | **Unreachable** (0 callers) | **Excluded — preserved (§5.6)** |
| 8 | `Screen.Favorites` | `core/.../navigation/Screen.kt:21` | **No** | **Unreachable** (0 callers; Favorites is a `BottomNavItems.FAVORITES` filter tab inside `HomeScreen`) | **Excluded — preserved (§5.6)** |

### 4.2 Count Reconciliation
- **`Screen` sealed subtypes (`Screen.kt`):** **8** (`Home`, `Catalog`, `Bookmark`, `Favorites`, `Settings`, `Categories`, `Statistics`, `Viewer`).
- **Registered `NavDisplay` destinations (`NavDisplay.kt:44-63`):** **5** (`Home`, `Settings`, `Categories`, `Viewer`, `Statistics`). Difference of **3** is explained by `Catalog`, `Bookmark`, and `Favorites`, which are unreferenced legacy keys superseded by `HomeScreen`'s `BottomNavItems` (`HOME`, `READ`, `NEW`, `FAVORITES`).
- **`*Screen.kt` files across the entire repository:** **5** — exact 1:1 match with the 5 registered `NavDisplay` destinations.
- **Activity & root shell:** **1** Activity (`MainActivity.kt`), **1** root composable (`ComiquetaRoot.kt`), **1** navigation host (`NavDisplay.kt`), **1** splash XML theme (`themes.xml`).
- **Dialogs, sheets, menus, banners & shared/standalone UI elements audited in §6:** **33** distinct UI/helper components (including 1 menu (`ComicMenu`), 1 modal bottom sheet (`ViewerOptionsSheet`), 4 dialogs (`ComicCategoryDialog`, `CategoryEditDialog`, `CategoryDeleteDialog`, `SettingsConfirmationDialog`), 1 overlay banner (`ScanBanner`), 1 new backdrop helper (`PageEdgeColorExtractor`), 1 active ad widget (`BannerAdView`), and 4 unused ad surfaces excluded & preserved).
- **Tasks planned:** **14** (`T01`–`T14`).

---

## 5. Full Visual Audit — Screens

### 5.1 HomeScreen
- **Path:** `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/home/HomeScreen.kt` (wiring), `HomeScreenContent.kt` (layout), `HomeScreenWiring.kt` (effects/launchers), `ComicOrganizing.kt` (category dialog & organize toast).
- **Reachability & access conditions:** Start destination in `NavDisplay.kt:45`; always reachable on launch (unless `LastScreen` restores a deeper stack such as `Viewer`, in which case Back returns here).

#### Today (source evidence)
- **Top bar:** `HomeTopBar` (`HomeTopBar.kt:35-57`) — Material 3 `TopAppBar` with `"Comiqueta"` (`comiquetaTitleText.scaled()`, 20sp Normal) and two `IconButton` actions (`HomeTopBarActions`, `HomeTopBar.kt:60-92`): Analytics (`Screen.Statistics`, guarded) and Settings (`Screen.Settings`, guarded). Fixed (non-collapsing) even on short landscape viewports. Uses `surface` container (`#FCF8F8` Light / `#231F20` Dark) over inverted `background` (`#231F20` Light / `#FFFFFF` Dark).
- **Bottom chrome & primary action:** `HomeBottomAppBar` (`HomeBottomAppBar.kt:55-235`) — custom 360×56 proportionally scaled cutout bar (`HomeBottomBarGeometry.kt:34-51`) with 4 `BottomNavItem` destinations (`Home`, `Read`, `New`, `Favorites`, each `BounceGuard`-protected) and a centered circular `FloatingActionButton` (`AddFolderButton`, `HomeBottomAppBar.kt:201-235`, `ActionGuard`-backed via `isAddFolderInFlight`). Below the `Scaffold`, `BannerAdView` (`HomeScreenContent.kt:79-85`) renders when `bannerAdUnitId` is non-blank and `LocalAdConsentState.current.canRequestAds` is true, owning the bottom navigation bar inset.
- **Content structure:** `HomeBody` (`HomeScreenContent.kt:108-145`) switches between:
  - **Loading (`uiState.isLoading`):** bare centered `CircularProgressIndicator` (`HomeScreenContent.kt:122`).
  - **Empty (`comics.itemCount == 0 && searchQuery.isBlank() && selectedCategory == null && !isLoading`):** `EmptyStateContent` (`EmptyStateContent.kt:38-79`) — title (`20.sp` bold), tab-specific message, and on `HOME` tab an `ExtendedFloatingActionButton` ("Add Folder"); no illustration/icon.
  - **Content:** `ComicsContent` (`ComicsContent.kt:63-114`) — single `LazyColumn` containing: (1) `ComicSearchField` (`ComicSearchField.kt:40-83`, hardcoded `#F8F8F8` container, no clear button despite `HomeIntent.ClearSearch` existing in `HomeViewModel.kt:224-229`, no `ImeAction.Search`); (2) on `HOME` without search, collapsible `"Latest Comics"` and `"Your Favorites"` shelves (`comicShelf`, `ComicsContent.kt:124-144` → `SectionHeader` + `HorizontalComicsRow` + `ScrollTrackIndicator`); (3) `CategoriesSection` (`CategoriesSection.kt:35-99`, non-scrollable `SecondaryTabRow` that squishes tabs when >4 categories exist); (4) `allComicsSection` (`ComicsContent.kt:147-186`) with `SectionHeader` (collapse + List/Grid icons) and either `ComicListItem` rows or manual chunked `ComicGridRow` rows (`3/4/5` columns via `currentGridColumnCount`, `ComicsContent.kt:248-255`), or a plain centered `Text` when search/filter yields 0 results (`ComicsContent.kt:171-177`).
- **Overlays, dialogs, menus, pickers, snackbars & toasts:**
  - `ScanBanner` (`HomeScreenContent.kt:69-75`, `ScanBanner.kt:61-213`) overlaid at `Alignment.TopCenter` (`zIndex(2f)`), covering `ComicSearchField` while running or showing scan results.
  - `ComicMenu` (`ComicMenu.kt:39-76`) overflow `DropdownMenu` on every `ComicListItem` and `ComicCoverItem` (Add/Remove Favorite, Choose Category).
  - `ComicCategoryDialog` (`ComicOrganizing.kt:21`, `ComicCategoryDialog.kt:38-73`) radio-button `AlertDialog` with filled `Button("Close")`.
  - System `OpenDocumentTree` folder picker and `POST_NOTIFICATIONS` permission launcher (`HomeScreenWiring.kt:79-96`).
  - `SnackbarHost` for `HomeEffect.ShowErrorWithRetry` (`HomeScreenWiring.kt:46-54`) and `Toast` for `HomeEffect.ShowToast` (`HomeScreenWiring.kt:44`) / `ComicOrganizing` failures (`ComicOrganizing.kt:18`).
- **Pull-to-refresh assessment:** **Eligible (planned in `T07`).** Today `HomeIntent.LoadComics` sets `isLoading = true` (`HomeViewModel.kt:308`), replacing the entire list with a centered spinner (`HomeScreenContent.kt:117-123`) and destroying scroll state. `T07` adds `isRefreshing: Boolean` to `HomeUIState` and `HomeIntent.RefreshLibrary` so M3 `PullToRefreshBox` refreshes the library/folder scan non-destructively while keeping loaded comics, scroll position, and `searchField` draft intact.

#### Element Table — HomeScreen

| Element | Today (`file:line`) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| `HomeTopBar` | `HomeTopBar.kt:35-92`: fixed `TopAppBar`, `comiquetaTitleText.scaled()` (20sp Normal), `settingIconTint` icons | Use M3 `TopAppBar` with `enterAlwaysScrollBehavior` (collapses on scroll, critical on compact height), `titleLarge` Medium, `onSurface` icons, proper horizontal cutout insets. | Reclaims 64 dp vertical space while browsing/in landscape; crisper typographic hierarchy. | Material 3 TopAppBar; Edge-to-edge; Adaptive | None — same title string, same two `BounceGuard` actions (`Screen.Statistics`, `Screen.Settings`). | T05 |
| `HomeBottomAppBar` & `AddFolderButton` | `HomeBottomAppBar.kt:55-235`, `BottomNavItem.kt:32-61`: 360×56 cutout bar at all window sizes; unselected `#BCBCBC` on `#FCF8F8` = **1.80:1** fail | Keep `HomeBottomAppBar` **visible with its 360×56 cutout format/shape unchanged on ALL portrait windows (`windowHeight >= windowWidth` — phone, foldable portrait, tablet portrait)**, updating only item colour tokens (`onSurfaceVariant` unselected ≥8.8:1, `primary` selected + active indicator pill). On **landscape windows (`windowWidth > windowHeight` — compact-height phone landscape `<480 dp` and tablet/foldable landscape)**, switch to start-edge **`HomeNavigationRail`** (same 4 destinations + Add Folder FAB at header). | Honours owner's portrait bottom-bar rule across all portrait sizes; solves KI-TBD #22 landscape congestion so comics appear immediately above the fold; makes unselected tabs readable (1.80:1 → 8.86:1). | Owner constraint; Material 3 Adaptive Navigation; WCAG AA (4.5:1 / 3:1); KI-06 | None — same 4 `BottomNavItems` intents (`ShowAllComics`, `ShowReadComics`, `ShowNewComics`, `ShowFavoriteComics`) behind `BounceGuard`; same `AddFolderClicked` + `isAddFolderInFlight` guard; same test tags; cutout geometry untouched. | T05 |
| `PullToRefreshBox` | None today (`HomeViewModel.kt:308` sets `isLoading = true` and wipes list) | Wrap `ComicsContent` in M3 `PullToRefreshBox` (`isRefreshing = uiState.isRefreshing`, `onRefresh = { onIntent(HomeIntent.RefreshLibrary) }`), keeping existing comics, scroll position, and `searchField` draft visible. | Users can manually refresh SAF folders/library with a standard Android gesture and zero scroll loss. | Material 3 Pull-to-refresh; State preservation | **New behaviour (`T07`):** adds `HomeUIState.isRefreshing` + `HomeIntent.RefreshLibrary` triggering scan/reload without toggling full-screen `isLoading` or clearing `searchField`. | T07 |
| `ComicSearchField` | `ComicSearchField.kt:40-83`: hardcoded `#F8F8F8`, no clear button, no `ImeAction.Search`, stretched full width on tablets | Style with `surfaceContainerHigh` + `onSurface`/`onSurfaceVariant` tokens, `RoundedCornerShape(24.dp)` pill search bar, add trailing clear `IconButton` when `state.text.isNotEmpty()` calling existing `HomeIntent.ClearSearch`, set `ImeAction.Search` (hides keyboard on search), cap width (`maxWidth = 640.dp`) on medium+. | Eliminates backspacing 20+ chars to clear a search (1 tap via existing `ClearSearch`); keyboard shows Search key instead of generic Return; readable width on tablets. | Material 3 Search Bar; WCAG AA; Touch target ≥48 dp; KI-10 | None — uses `uiState.searchField` directly (zero round-trip per KI-10) and existing `HomeIntent.ClearSearch` (`HomeViewModel.kt:234`). | T06 |
| `CategoriesSection` | `CategoriesSection.kt:35-99`: fixed `SecondaryTabRow` squishes >4 categories; dark unselected `#BCBCBC` on `#FFFFFF` = **1.90:1** fail | Replace fixed `SecondaryTabRow` with horizontally scrollable `LazyRow` of M3 `FilterChip`s (`minHeight = 48.dp` touch target via `minimumInteractiveComponentSize()`, `selected` semantics, leading check icon when selected so selection never relies on colour alone). | Supports 5–20+ categories with zero text clipping; adds non-colour selection indicator; fixes 1.90:1 contrast fail. | Material 3 Filter Chips; WCAG 1.4.1 (Use of Color) & AA; Touch target ≥48 dp | None — same `categories` list, same `"All"` localized mapping (`Category.ALL_NAME`), same `HomeIntent.CategorySelected(category)` callback. | T06 |
| `SectionHeader` | `SectionHeader.kt:43-128`: hardcoded `18.sp`, duplicate clickable `Row` + `IconButton`, dark unselected `#BCBCBC` on `#FFFFFF` = **1.90:1** fail; hardcoded `"Collapse home"`/`"Expand home"` (`feature-home/src/main/res/values/strings.xml:40-41`) | Use `titleMedium` SemiBold + `onBackground`, merge row semantics with a single expand/collapse clickable surface (decorative rotating chevron icon, single TalkBack node), replace bare List/Grid icons with M3 `SingleChoiceSegmentedButtonRow` (List / Grid) using `primaryContainer`/`onPrimaryContainer` + checkmark/selected state, and format collapse/expand `contentDescription` as `"Collapse %1$s"` / `"Expand %1$s"` with section title. | Removes duplicate TalkBack announcement; fixes generic `"home"` label on every shelf; makes active List vs Grid mode unmistakably clear in both themes. | Material 3 Segmented Buttons; Accessibility (TalkBack merge); WCAG AA | **Copy/a11y fix (`T04`, `T06`):** TalkBack announces the actual section name instead of `"home"`. Same `onHeaderClick` guard and `ViewModeChanged(LIST/GRID)` callbacks. | T04, T06 |
| `HorizontalComicsRow` & `ScrollTrackIndicator` | `HorizontalComicsRow.kt:48-228`: fixed `150.dp.scaled()` cover height, hardcoded light/dark track `#F2F2F2`/`#333333` | Size shelf cards cleanly (`width = 116.dp` compact / `132.dp` medium+ with `2:3` aspect ratio), theme `ScrollTrackIndicator` with `surfaceContainerHighest` track and `primary` thumb, remove `.scaled()` distortion. | Uniform cover proportions across phones and tablets; visible scroll progress indicator in Dark mode. | Material 3 Cards; Adaptive spacing; WCAG 1.4.11 | None — same `LazyRow` keys (`filePath`), same `itemsEnabled` guard and `ComicSelected` intent. | T06 |
| `ComicCoverItem` | `ComicCoverItem.kt:45-112`: fixed `height(150.dp.scaled())` breaks grid cell fill; hardcoded `Color.Green` badge (1.37:1 on white); no title shown on placeholder/grid covers | In grid mode fill cell width (`fillMaxWidth().aspectRatio(2f/3f)`); add a subtle bottom title caption (2 lines, `labelMedium`, ellipsis) below the cover frame so missing artwork & series numbers are identifiable; place Read badge (`tertiary` `#7AD896`) inside a `coverOverlayScrim` circular pill; style `ComicMenu` icon with `coverOverlayScrim` + `coverOverlayContent`. | Users can identify comics with missing/similar covers and distinguish volume numbers at a glance; fixes 1.37:1 green-on-white badge; fills grid columns cleanly on tablets. | Material 3 Cards; WCAG AA / 1.4.11; Project Review (missing artwork & cover proportions) | None — same `ComicSelected`, `ComicMenu`, `readingPosition()`, `isReadingInProgress()`, `enabled` guard. | T06 |
| `ComicListItem` | `ComicListItem.kt:54-169`: subtitle `#B1B1B1` = **1.66:1** fail; hardcoded `Color.Green` tick; `14.sp`/`12.sp`; `Card` elevation 0 with no surface separation; 1-line title clips long names | Use M3 elevated/filled `Surface`/`Card` (`surfaceContainerLow`, 12 dp shape), 56×84 dp (`2:3`) cover with 6 dp radius, `titleSmall` (up to 2 lines, ellipsis) in `onSurface`, `bodySmall` reading position in `onSurfaceVariant` (≥8.2:1), optional author line if non-blank (from existing `comic.author`), rounded `LinearProgressIndicator` (`primary` on `surfaceContainerHighest`), `tertiary` Read checkmark (`≥5.7:1`), preserve `ComicListItemTestTags`. | Long titles (e.g. "The Amazing Spider-Man #300") stop clipping at 1 line; reading progress becomes crisp (1.66:1 → 8.26:1); better visual separation between items. | Material 3 Lists & Cards; WCAG AA; Font scale 200% | None — same `ComicSelected`, `ComicMenu`, `readingPosition()`, `isReadingInProgress()`, `ComicListItemTestTags`, `enabled` guard. | T06 |
| `ComicMenu` & `ComicCategoryDialog` | `ComicMenu.kt:39-89`, `ComicCategoryDialog.kt:38-95`: dialog uses filled `Button("Close")`; dark theme contrast workarounds | Keep M3 `DropdownMenu` (now inherits clean `surfaceContainer` / `onSurface` naturally); upgrade `ComicCategoryDialog` to consistent M3 `AlertDialog` (or modal bottom sheet on compact phone, `AlertDialog` on medium+) with `TextButton("Close")`, comic title subtitle, clean `RadioButton` rows (`≥48.dp`) using `primary` selected colour. | Faster one-handed category selection on phones; clear dialog hierarchy; removes theme hacks. | Material 3 Dialogs / Bottom Sheets; Accessibility | None — same `HomeIntent.SetFavorite`, `ChooseCategory`, `CategoryChosen`, `CategoryChoiceDismissed`, `COMIC_CATEGORY_DIALOG_TAG`, `ComicMenuTestTags`. | T06 |
| `ScanBanner` | `ScanBanner.kt:61-213`: overlaid over search box with `paddingMedium.scaled()`, `8.dp` radius; clickable column lacks expand/collapse role semantics | Cap width (`maxWidth = 600.dp`) centered at top, 12 dp rounded `Surface` (`secondaryContainer`, `onSecondaryContainer` ≥11.5:1, `primary` OK/progress ≥10.3:1), add `Role.Button` / toggle semantics and explicit 48 dp icon touch target for minimize chevron, smooth `animateContentSize()`. | Clear scan status without stretching awkwardly across tablets; accessible minimize affordance. | Material 3 Banners/Cards; WCAG AA; Touch target ≥48 dp | None — same `CloseResultEffect` accessibility timeout, `scanBannerGuard`, `ToggleScanProgressMinimization`, `DismissScanResult`, `HomeScreenTestTags`. | T06 |
| `EmptyStateContent` & Loading & Search-Empty | `EmptyStateContent.kt:38-79`, `HomeScreenContent.kt:122`, `ComicsContent.kt:171` | Use shared `ComiquetaStateView` (icon + `headlineSmall` title + `bodyMedium` subtitle in max-360 dp column + filled `Button` / `ExtendedFloatingActionButton` CTA on `HOME` tab); use clean centered loading indicator with subtle label or skeleton placeholders (`HomeScreenTestTags.LOADING` preserved); style search-empty with shared empty view. | Welcoming, clear empty states for every tab (`HOME`, `READ`, `NEW`, `FAVORITES`) and zero-result searches; survives 200% font scale via vertical scroll. | Material 3 Empty States; `COMPOSE_RULES.md` §17; Consistency | None — same `EmptyStateContent` tab messages, same `isAddFolderInFlight` guard on `AddFolderClicked`, same `EMPTY_STATE` / `LOADING` test tags. | T03, T06, T07 |
| `BannerAdView` container | `HomeScreenContent.kt:79-85` | Keep below `Scaffold` (or docked cleanly at bottom of content pane beside `NavigationRail` on medium+); set background to `surfaceContainerLow` matching bar chrome; keep `windowInsetsPadding(navigationBarInsets)` and `LocalAdConsentState` gate unchanged. | Clean visual edge between app chrome and adaptive ad banner on all form factors. | Edge-to-edge; Rule 3 (ad consent & sizing protection) | None — zero change to `AdConsent`, `AdSize.getLargeAnchoredAdaptiveBannerAdSize`, or `LocalAdConsentState` gate. | T05, T07 |

#### Interaction Review — HomeScreen
- **Primary user goals:** (1) Resume or open a comic; (2) Search by title/author or filter by tab/category; (3) Add a new comic folder; (4) Mark favorite or assign category; (5) Refresh library without losing scroll position.
- **Tap counts (today → after):** Open comic: 1 tap → 1 tap; Clear search: 1 tap + hold backspace (N taps) → 1 tap (clear icon via existing `ClearSearch`); Switch tab: 1 tap → 1 tap; Assign category: 3 taps (menu → Choose category → radio) → 3 taps (easier thumb reach via bottom sheet on compact phone); Add folder: 1 tap → 1 tap; Refresh library: 0 gesture (had to trigger full-screen reload or Settings rescan) → 1 pull-down gesture (`PullToRefreshBox`).
- **Thumb reach:** On all portrait windows (phone, foldable portrait, tablet portrait), primary navigation & Add Folder stay at the bottom (`HomeBottomAppBar`, format unchanged); on landscape windows, `HomeNavigationRail` puts tabs & Add Folder at the leading thumb edge.
- **Keyboard & fields:** `ComicSearchField` gets `ImeAction.Search` (dismisses keyboard cleanly on submit) and IME-aware `Scaffold` / `LazyColumn` so search results remain scrollable above the keyboard (`android:windowSoftInputMode="adjustResize"` already set in `AndroidManifest.xml:31`).

#### Adaptive Layout — HomeScreen
- **Compact width (<600 dp), Portrait (`windowHeight >= windowWidth`, phone portrait / folded foldable):** `HomeTopBar` (collapsible) + single-column `ComicsContent` (3-column grid or 1-column list) + **`HomeBottomAppBar` (360×56 cutout format unchanged + Add Folder FAB)** + `BannerAdView` below.
- **Compact height (<480 dp) / Phone Landscape (`windowWidth > windowHeight` — KI-TBD #22):** Start-edge `HomeNavigationRail` (compact, with Add Folder FAB) + collapsible `HomeTopBar` + compact search/filter row + 4-column grid / 2-column list so comics are visible immediately above the fold.
- **Medium width (600–839 dp, unfolded foldable portrait / tablet portrait, `windowHeight >= windowWidth`):** **`HomeBottomAppBar` (visible, 360×56 cutout format unchanged)** + 4-column grid (or 1-column list capped at 680 dp) + `BannerAdView` below. *(If landscape in this width band, uses `HomeNavigationRail`.)*
- **Expanded (840–1199 dp) / Large (1200–1599 dp) / Extra-Large (≥1600 dp) Landscape (`windowWidth > windowHeight`):** Persistent start-edge `HomeNavigationRail` (labeled) + centered content container (max 1200 dp on Large/XL) with 5-column (Expanded) / 6-column (Large/XL) comic grid or 2-column comic list cards. *(If portrait in this width band, keeps `HomeBottomAppBar` visible with unchanged format.)*
- **Half-opened foldable:** In **Book** posture (vertical fold), grid/2-column list respects the vertical hinge width gutter so no cover card crosses the crease; in **Tabletop** posture (horizontal fold), search/category header stays in the upper half and scrolling comics/dialogs avoid straddling the horizontal fold.
- **Previews:** Light + Dark across Phone Portrait (Moto G100), Phone Landscape (960×411 dp), Unfolded Foldable (`Devices.FOLDABLE`), Tablet Portrait (Galaxy Tab A7), Tablet Landscape (1333×800 dp), plus 200% font scale and Loading/Empty/Scanning/ScanFinished/Data(Grid & List) states.

#### Themes, Top Bars, Refresh & Pending Rendered Checks — HomeScreen
- **Themes:** Eliminates dark-page-in-light-mode and white-page-in-dark-mode inversion; fixes 1.80:1 bottom bar, 1.66:1 list subtitle, 1.90:1 tabs/header icons, and 1.37:1 green read badge.
- **Top bar:** Collapsible M3 `TopAppBar`; no Up arrow (root screen); system Back leaves app via `ComiquetaRoot.kt:37`.
- **Pending rendered checks:** Real comic cover crops (varying ratios & bright/dark art), real AdMob banner height in landscape + tablet, foldable emulator book/tabletop hinge alignment.

---

### 5.2 StatisticsScreen
- **Path:** `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/stats/StatisticsScreen.kt` (screen), `feature-home/.../ui/widgets/StatisticsContent.kt` (cards).
- **Reachability & access conditions:** Registered in `NavDisplay.kt:59`; reached from `HomeTopBar` Analytics icon (`HomeTopBar.kt:71`).

#### Today (source evidence)
- **Top bar:** `TopAppBar` (`StatisticsScreen.kt:55-70`) with `"Collection Statistics"` and guarded Back arrow (`StatisticsScreenTestTags.BACK_BUTTON`), sharing `backGuard` with `BackHandler` (`StatisticsScreen.kt:50-51`).
- **States:** `Loading` → centered `CircularProgressIndicator` (`StatisticsScreen.kt:80`); `Success` → `StatisticsContent` (`StatisticsContent.kt:46-61`), a full-width `LazyColumn` of up to 4 `Card`s (`SummarySection`, `FormatsSection`, `LastScanSection`, optional `TopAuthorsSection`); `Error` → plain centered `Text` (`StatisticsScreen.kt:89-96`) using `MaterialTheme.colorScheme.error` (`#BA1A1A` on `#231F20` = **2.52:1** fail in Light; `#FFB4AB` on `#FFFFFF` = **1.70:1** fail in Dark!).
- **Visual defects today:** `StatSection` (`StatisticsContent.kt:141-164`) sets `containerColor = surfaceVariant` (`#FFFFFF` in both themes) and section title `color = primary` (`#BCBCBC` in Light = **1.90:1** fail!). `StatRow` (`StatisticsContent.kt:167-199`) has zero spacing between long author names and counts, uses `.scaled()` everywhere, stretches edge-to-edge on tablets, and formats distribution is plain text rows with no visual proportion bar.
- **Pull-to-refresh assessment:** **Not eligible (rejected).** `StatisticsViewModel` observes reactive Room flows with no reload intent or refreshing flag.

#### Element Table — StatisticsScreen

| Element | Today (`file:line`) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| `TopAppBar` | `StatisticsScreen.kt:55-70`: stock `TopAppBar` with mismatched `surface` over inverted `background` | M3 `TopAppBar` with `pinnedScrollBehavior`, consistent `surface`/`onSurface`, `maxLines = 1` ellipsis. | Seamless scroll transition and consistent chrome with Settings/Categories. | Material 3 TopAppBar; Edge-to-edge | None — same title, same `backGuard` shared with `BackHandler`, same `BACK_BUTTON` tag. | T08 |
| `SummarySection` | `StatisticsContent.kt:64-98`: 6 identical `StatRow` lines inside a white card with 1.90:1 grey title | Present hero KPI grid (2×3 compact / 3×2 medium+ tonal stat tiles inside the section card: Total, Read, In Progress, Unread, Favorites, Categories) with bold `headlineSmall` numerals + `labelMedium` labels + icons, keeping `TOTAL_COMICS_VALUE` tag on Total value. | Scannable at a glance instead of reading 6 identical rows; fixes 1.90:1 title contrast. | Material 3 Cards & Typography; WCAG AA (≥8.2:1) | None — displays exact same 6 `CollectionStats` numbers and labels; `TOTAL_COMICS_VALUE` preserved. | T08 |
| `FormatsSection` | `StatisticsContent.kt:101-109`: 5 bare text rows (`CBZ`, `CBR`, `CB7`, `CBT`, `PDF`) | Keep all 5 format labels & exact counts, add subtle visual proportion bar (`LinearProgressIndicator`, derived purely from existing format counts / total > 0) beside each format row for visual distribution. | Instant visual grasp of library format mix while preserving exact numbers. | Material 3 Data Display; WCAG 1.4.1 (never colour alone — counts always shown) | None — pure presentation over existing `cbzCount..pdfCount` fields. | T08 |
| `LastScanSection` & `TopAuthorsSection` | `StatisticsContent.kt:112-138`: `StatRow` lacks horizontal gap before value; `.scaled()` padding | Use clean `surfaceContainerLow` cards (`16.dp` radius), `titleMedium` SemiBold header in `onSurface`, `12.dp` gap between author label (max 2 lines, ellipsis) and right-aligned `titleMedium` tabular numeral, `contentPadding` respecting navigation bar insets. | Long author names ("Alejandro Jodorowsky and Jean Giraud...") never collide with counts; clean bottom inset clearance. | Material 3 Cards; Edge-to-edge; Font scale 200% | None — exact same fields (`lastScanTotalFiles`, `lastScanProcessedComics`, `topAuthors`). | T08 |
| Loading & Error states | `StatisticsScreen.kt:79-97`: error text fails contrast (**2.52:1** Light, **1.70:1** Dark); no retry action (`StatisticsViewModel.kt:33` `loadStats()` is private with no public retry) | Render `Error` via shared `ComiquetaStateView` using `error` on `background` (**5.94:1** Light / **11.10:1** Dark) + error icon + `"Retry"` button wired to new `StatisticsViewModel.retry()` (cancels prior `loadJob`, sets `Loading`, re-collects `getCollectionStatsUseCase()`); keep `LOADING` and `ERROR_TEXT` test tags. | Readable error feedback in both themes and 1-tap recovery without leaving the screen. | Material 3 Feedback; WCAG AA; `COMPOSE_RULES.md` §17 | **New behaviour (`T08`):** adds `StatisticsViewModel.retry()` + Retry button on error state so users can re-subscribe after a load error. | T03, T08 |

#### Interaction Review & Adaptive Layout — StatisticsScreen
- **User goal:** Inspect reading progress and library breakdown in 0 taps after opening, recover from errors in 1 tap (`Retry`), then go Back (1 tap).
- **Adaptive layout:** Compact (<600 dp): 1-column `LazyColumn` with `16.dp` horizontal padding. Medium (600–839 dp): 1-column centered readable container (`maxWidth = 640.dp`). Expanded / Large / XL (≥840 dp): 2-column card grid (`maxWidth = 1040.dp`, Summary + Last Scan left; Formats + Top Authors right). Foldable Book posture splits the 2 columns cleanly across the vertical hinge gutter; Tabletop keeps scrolling clear of the fold.
- **Previews:** Loading, Empty (`CollectionStats()`), Error, and Data (with long author names) across Light + Dark and all form factors.

---

### 5.3 ViewerScreen
- **Path:** `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/ViewerScreen.kt`, `components/ViewerBars.kt`, `ViewerBody.kt`, `ThumbnailNavBar.kt`, `CurlPages.kt`, `WebtoonContent.kt`, `ZoomablePage.kt`, `PageArtwork.kt`, `LightSystemBarIcons.kt`, `EdgeGestureExclusion.kt`.
- **Reachability & access conditions:** Registered in `NavDisplay.kt:53` (`Screen.Viewer(comicPath)`); reached by tapping any comic on Home (`HomeScreenWiring.kt:41`) or restored via `LastScreen` (`MainActivity.kt:52`).

#### Today (source evidence)
- **Canvas & system bars:** `Scaffold(containerColor = Color.Black, contentWindowInsets = WindowInsets(0,0,0,0))` (`ViewerScreen.kt:144-149`); `LightSystemBarIcons()` (`ViewerScreen.kt:135`) forces light status/nav bar icons in both themes; immersive `DisposableEffect` (`ViewerScreen.kt:93-112`) hides system bars when `!isUiVisible`; `rememberEdgeGestureExclusion()` (`ViewerScreen.kt:142`) protects side edges from system back gesture.
- **Top overlay bar:** `ViewerTopBar` (`ViewerBars.kt:42-75`) — `AnimatedVisibility(isUiVisible)` with `TopAppBar`, `containerColor = surface.copy(alpha = 0.85f)` (translucent **white** in Light mode floating below black status bar icons!), `Text(uiState.comicTitle)` with **no `maxLines`/`ellipsis`**, Back `IconButton` (shared `backGuard` with `BackHandler`), and `OverflowMenu` (`ViewerBars.kt:78-106`, single item `"Set as cover"`, disabled while `isSettingCover`).
- **Bottom overlay bar:** `ViewerBottomBar` (`ViewerBars.kt:109-142`) — `AnimatedVisibility(isUiVisible && pageCount > 0)` with `surface.copy(alpha = 0.85f)` background, `ThumbnailNavBar` (`ThumbnailNavBar.kt:44-142`, selected border in `primary` = **1.00:1** invisible in Dark and **1.80:1** in Light!), and `"X / Y"` counter text. No page scrubber or quick prev/next buttons (even though `ViewerIntent.GoToPage`, `NavigatePreviousPage`, `NavigateNextPage` all exist in `ViewerViewModel.kt:168-170`!).
- **Body & placeholders:** `ViewerBody` (`ViewerBody.kt:29-86`):
  - Loading: white `CircularProgressIndicator` (`ViewerBody.kt:38`).
  - Error: `ViewerErrorText` (`ViewerBody.kt:52-63`) — clickable text in `error` (**3.25:1** fail on black in Light!).
  - Empty (`NoComicMessage`, `ViewerBody.kt:66-86`): uncoloured `Text` inherits dark `onBackgroundDark` (`#333333`) on `Color.Black` = **1.66:1** invisible in Dark!
  - `PageArtwork` (`PageArtwork.kt:23-45`): uses `surfaceVariant` as white paper under transparent comic images (**critical theme hazard** if Dark `surfaceVariant` turns dark!).
  - `PagePlaceholder` (`PageArtwork.kt:48-65`) & `WebtoonPageItem` (`WebtoonContent.kt:124-157`): `surfaceVariant.copy(0.3f)` + `onSurfaceVariant.copy(0.7f)` = **1.05:1** Light / **1.30:1** Dark (completely unreadable!).
- **Pull-to-refresh assessment:** **Not applicable (rejected).** Full-screen vertical/horizontal gestures belong exclusively to `PageFlip`, `ZoomablePage`, and `WebtoonContent`.

#### Element Table — ViewerScreen

| Element | Today (`file:line`) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| `ViewerScreenContent` backdrop & insets | `ViewerScreen.kt:144-179`: hardcoded `Color.Black`; bars only apply `statusBarsPadding()` / `navigationBarsPadding()` (no horizontal cutout padding in landscape) | Default to `ComiquetaTheme.colorScheme.viewerBackdrop` (`#000000`). When `isDynamicBackgroundEnabled` is true (default `false`), smoothly animate canvas backdrop to the edge-sampled colour from `PageEdgeColorExtractor` (`T09`), switching `LightSystemBarIcons` polarity automatically when immersive bars are hidden over a light backdrop. Extend top/bottom overlay surfaces behind status/nav bars while padding bar *content* with `statusBars` + `displayCutout` (top) and `navigationBars` + `displayCutout` (bottom). | Eliminates harsh letterboxing around light/coloured pages when opted in; eliminates black gap above light top bar and prevents cutout overlap in landscape. | Owner decision #3; Edge-to-edge; Display cutouts; Material 3 | **New optional behaviour (`T09`, `T10`):** user-toggleable dynamic page-matched backdrop (default OFF = `#000000`). Zero change to `EdgeGestureExclusion` or `backGuard`. | T09, T10 |
| `ViewerTopBar`, `ViewerOptionsSheet` & `OverflowMenu` | `ViewerBars.kt:42-106`: translucent white bar in Light clashes with white status icons; title has no `maxLines`/`ellipsis`; changing reading mode requires exiting to Settings (6+ taps) | Use unified dark-translucent reader chrome (`viewerBarSurface = #141313 @ 88%`, `viewerBarOnSurface = #F4F0EF` → **11.79:1** over white artwork, **16.66:1** over black artwork, matching `LightSystemBarIcons()` when visible); cap `comicTitle` to `maxLines = 1, overflow = TextOverflow.Ellipsis`; add `Icons.Outlined.Tune` button (behind `BounceGuard`) opening **`ViewerOptionsSheet`** (`ModalBottomSheet`: Webtoon Mode, Double Page View, Match Page Background, Page-Flip Sound via `UpdateViewerPreferenceUseCase`). | Crisp legibility over bright white and pitch-black comic pages alike; long titles never blow up top bar height; reading mode switches in 2 taps in place without leaving the comic. | Material 3 TopAppBar, Bottom Sheet & Motion; WCAG AA (≥11.7:1) | **New behaviour (`T10`):** adds in-place `ViewerOptionsSheet` updating existing `ViewerPreferences` (plus new `isDynamicBackgroundEnabled`) through `UpdateViewerPreferenceUseCase`. Same `backGuard`, `OverflowMenu` (`SetAsCover`), and `ViewerScreenTestTags`. | T09, T10 |
| `ViewerBottomBar` (Scrubber + Prev/Next + Counter) | `ViewerBars.kt:109-142`: only `ThumbnailNavBar` + `"X / Y"` text; jumping 80 pages requires repeated thumbnail scrolling | Style container with `viewerBarSurface` + `viewerBarOnSurface`; add a compact page-scrubber row below thumbnails with `IconButton` Prev (`NavigatePreviousPage`, enabled `currentPage > 0`), M3 `Slider` (`0..(pageCount-1)`, dispatching `GoToPage` on value change / finished when `pageCount > 1`), `IconButton` Next (`NavigateNextPage`, enabled `currentPage < pageCount - 1`), and `"X / Y"` badge; cap bar controls to `maxWidth = 720.dp` centered on tablets. | Jumping across a 100+ page omnibus drops from 5+ swipes to 1 scrub; provides accessible button-based page turns for TalkBack/motor-impaired users. | Material 3 Sliders & Controls; Accessibility (touch targets ≥48 dp); WCAG AA | None — uses already-existing `ViewerIntent.GoToPage`, `NavigatePreviousPage`, `NavigateNextPage` (`ViewerViewModel.kt:168-170`). | T10 |
| `ThumbnailNavBar` | `ThumbnailNavBar.kt:44-142`: selected border `primary` = **1.00:1** Dark / **1.80:1** Light; `80.dp.scaled()` | Use `viewerThumbnailBorderSelected` (`#FFFFFF`, 2.5 dp border → **13.35:1** contrast) + subtle scale/elevation highlight and `surfaceContainer` (`#231F20`) unloaded cell with `#D8D4D3` page number (**11.08:1**); fixed `76.dp` height (`52.dp` compact height landscape) with `2:3` thumbnail proportion; add `key = { it }` on `LazyRow` items. | Immediately shows current page in the strip in both themes; readable page numbers before thumbnails decode. | WCAG 1.4.11 & AA; `COMPOSE_RULES.md` §12 (stable keys) | None — same `onPageSelected`, `onLoadThumbnail`, `selectable` semantics, and §19 exemption. | T10 |
| `PageArtwork` & `PagePlaceholder` | `PageArtwork.kt:23-65`: `surfaceVariant` paper (will break when Dark `surfaceVariant` becomes dark); placeholder text **1.05:1 / 1.30:1** fail | Switch paper backing to explicit `ComiquetaTheme.colorScheme.comicPagePaper` (`#FFFFFF` always); render `PagePlaceholder` with `#231F20` card panel + `#D8D4D3` text (**11.08:1**) and `#F4F0EF` `CircularProgressIndicator`. On Foldable Book posture in double-page mode, insert `hingeBounds.width` spacer between `primary` and `secondary` pages. | Protects comic artwork from ever turning grey in Dark mode; makes loading/unloaded page indicators readable; prevents spread artwork from bending across a foldable crease. | Project Review (never recolour/crop artwork); Foldable Book posture; WCAG AA | None — zero change to `ContentScale.Fit`, `ZoomablePage` gesture loop, `PageTransform`, or `PageZoom`. | T01, T10 |
| `WebtoonContent` & `WebtoonPageItem` | `WebtoonContent.kt:54-157`: placeholder **1.05:1 / 1.30:1** fail; stretches webtoon edge-to-edge on 1333 dp tablets (making vertical panels gigantic) | Fix `WebtoonPageItem` placeholder to `#231F20` + `#D8D4D3` (**11.08:1**); on Expanded/Large/XL width (≥840 dp), cap webtoon column width to a readable centered max (`840.dp`) over active backdrop (black or dynamic page-matched) while preserving exact `LazyColumn` scroll/position tracking. | Eliminates unreadable placeholders and keeps webtoon strips comfortable to read on wide tablets without distorting vertical proportions. | Adaptive Layouts (no edge-to-edge stretch on tablets); WCAG AA | None — preserves `webtoonPosition()`, `PAGE_IMAGE`/`PAGE_PLACEHOLDER` `contentType`, `PagesOnScreen`, `GoToPage`, and `WebtoonContentTest`. | T10 |
| `ViewerBody` (`ViewerErrorText`, `NoComicMessage`) | `ViewerBody.kt:52-86`: error **3.25:1** fail on black; `NoComicMessage` **1.66:1** fail on black; placeholder strings `"No title"` / `"No subtitle"` (`feature-viewer/src/main/res/values/strings.xml:3-4`) | Style `ViewerErrorText` in a dark-surface error card with `viewerErrorOnBlack` (`#FFB4AB`, **12.37:1** on black) + error icon (preserving clickable dismiss on `ERROR_TEXT`); style `NoComicMessage` in `#F4F0EF` (**18.56:1**) + secondary `#C9C5C4` (**11.01:1**) with real localized empty-viewer title/subtitle across all 4 locales. | Both error and empty viewer states become legible in Light and Dark themes with helpful copy instead of developer placeholders. | WCAG AA (≥11:1); Material 3 Feedback; `UI_RULES.md` §10 | **Copy fix (`T04`, `T10`):** replaces placeholder `"No title"`/`"No subtitle"` text. Same `ViewerIntent.ErrorShown` and `ERROR_TEXT`/`NO_COMIC`/`LOADING` test tags. | T04, T10 |
| `CurlPages` & `ZoomablePage` | `CurlPages.kt:24-136`, `ZoomablePage.kt:32-93` | **No change to gesture/curl logic** (protected surface per KI-01/KI-02); only pass `hingeGapDp` to `PageArtwork` in Book posture and use active canvas backdrop (`viewerBackdrop` or animated dynamic colour). | Preserves battle-tested pinch-zoom, border clamp, NaN guard, and curl physics. | Stability first (`CORE_RULES.md` §0); KI-01 / KI-02 | None — zero gesture/math change. | T10 |

#### Interaction Review & Adaptive Layout — ViewerScreen
- **User goal:** Read immersively without UI distraction, turn/scroll/zoom pages smoothly, jump to any page quickly, adjust reading options in place, or set current page as cover.
- **Tap counts:** Toggle bars: 1 center tap → 1 center tap; Jump to page N: 1 tap + repeated thumbnail swipes → 1 tap + 1 scrub (or 1 thumbnail tap); Change reading mode (Webtoon / Double Page / Dynamic Backdrop / Sound): 6+ taps + leave comic → **2 taps in place** (options icon → toggle); Set as cover: 3 taps (center → overflow → Set as cover) → 3 taps.
- **Adaptive layout:**
  - **Compact portrait / landscape:** Full-bleed artwork, edge-to-edge dark translucent bars respecting status/nav/cutout insets; compact `52.dp` thumbnail height in compact-height landscape so bars don't swallow the page.
  - **Medium / Expanded / Large / XL:** Artwork remains full-screen (never compressed into a narrow split pane); `ViewerBottomBar` scrubber & thumbnails center within `maxWidth = 720.dp`; `WebtoonContent` caps strip width at `840.dp`.
  - **Foldable Book posture (vertical hinge):** Double-page `PageArtwork` separates left/right pages by the exact hinge gutter width; `ViewerTopBar`/`ViewerBottomBar` avoid placing buttons across the center crease.
  - **Foldable Tabletop posture (horizontal hinge):** Artwork renders cleanly in the upper hinge pane above the fold; when `isUiVisible`, `ViewerBottomBar` docks in the lower hinge pane below the fold so the reader can scrub pages like a lectern without covering artwork!
- **Previews:** Replace non-standard `@PreviewScreenSizes` + inline FQNs (`ViewerScreen.kt:183-256`) with standard Moto G100, Galaxy Tab A7, Landscape, and Foldable previews using synthetic generated `ImageBitmap` pages (Light + Dark; Controls Visible, Immersive, Double-Page Spread, Webtoon, Loading, Error, Empty).

---

### 5.4 SettingsScreen
- **Path:** `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/SettingsScreen.kt` (screen + `SettingsList`), `SettingsScreenWiring.kt`, `components/*` (`AppStartSection`, `MonitoredFoldersSection`, `PermissionsSection`, `PrivacySwitchesSection`, `SettingsActionSections`, `ViewerSettingsSection`, `SettingsConfirmation`, `SettingsColors`).
- **Reachability & access conditions:** Registered in `NavDisplay.kt:48`; reached from `HomeTopBar` Settings button (`HomeTopBar.kt:83`). `privacySection` is conditionally shown only when `LocalAdConsentState.current.privacyOptionsRequired && LocalShowPrivacyOptions.current != null` (`SettingsScreen.kt:190-191`).

#### Today (source evidence)
- **Top bar:** `SettingsTopBar` (`SettingsScreen.kt:164-180`) — M3 `TopAppBar` with `"Settings"` and guarded Back button (`SettingsScreenTestTags.BACK_BUTTON`) sharing `backGuard` with `BackHandler` (`SettingsScreen.kt:146-147`).
- **Content structure:** `SettingsList` (`SettingsScreen.kt:183-242`) is a single edge-to-edge `LazyColumn` with 8 sections in order:
  1. `permissionsSection` (`PermissionsSection.kt:61-173`): bare uncarded rows with hardcoded `16.sp.scaled()` / `12.sp.scaled()`, `primary` `"Granted"` label + filled `Button("Settings")` or `Button("Grant")`.
  2. `monitoredFoldersSection` (`MonitoredFoldersSection.kt:50-145`): full-width filled `Button("Add Folder")` (`ADD_FOLDER_BUTTON`), then bare uncarded rows with `HorizontalDivider` and `errorOnBackground` delete `IconButton`.
  3. `viewerSettingsSection` (`ViewerSettingsSection.kt:39-147`): `Card` with `PreloadRow` (stepper `− N +`, 0..5) and 3 `SwitchRow`s (`Webtoon Mode`, `Double Page View`, `Page Flip Sound`).
  4. `appStartSection` (`AppStartSection.kt:27-45`): `Card` with 1 `SwitchRow` (`Return to Where You Left Off`).
  5. `manageCategoriesSection` (`SettingsActionSections.kt:42-61`): standalone `Card` with **no section header** and `ListItem` (no trailing chevron!).
  6. `dataManagementSection` (`SettingsActionSections.kt:63-92`): `Card` with `Clear Local Database` (destructive, looks visually identical to non-destructive `Rescan Comic Folders`!) and `Rescan Comic Folders` (neither has leading icons!).
  7. `privacySwitchesSection` (`PrivacySwitchesSection.kt:26-61`): `Card` with 3 `SwitchRow`s (`Send Crash Reports`, `Share Usage Data`, `Help Improve the App`).
  8. `privacySection` (`SettingsActionSections.kt:98-146`): conditional `Card` for UMP ad privacy options.
- **Dialogs & toasts:** `SettingsConfirmationDialog` (`SettingsConfirmation.kt:27-61`) — handles 3 confirmations (`ConfirmRemoveFolder`, `ConfirmClearLocalDatabase`, `ConfirmRescanComicFolders`) with two identical-looking `TextButton`s (`Confirm` and `Cancel` in the same `onSurface` colour — zero visual distinction for destructive actions!). Toasts via `SettingsEffects` (`SettingsScreenWiring.kt:47`) and `SettingsScreen.kt:97`.
- **Theme hacks today:** `SettingsColors.kt:1-46` exists solely to work around the inverted Light/Dark scheme (`pageSecondaryText`, `settingsRowColors()`, `settingsSwitchColors()`).
- **Pull-to-refresh assessment:** **Not eligible (rejected).** Settings reads local DataStore/SAF/OS permissions reactively with no pull-refresh intent.

#### Element Table — SettingsScreen

| Element | Today (`file:line`) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| `SettingsTopBar` | `SettingsScreen.kt:164-180`: unstyled `TopAppBar` | M3 `TopAppBar` with `pinnedScrollBehavior` and consistent `surface`/`onSurface`. | Consistent chrome with Statistics and Categories. | Material 3 TopAppBar | None — same title, `backGuard`, `BackHandler`, `BACK_BUTTON`. | T12 |
| `appearanceSection` (new) | None today (app always follows system dark/light mode) | Add `surfaceContainerLow` card with `SingleChoiceSegmentedButtonRow` (`System` / `Light` / `Dark`) bound to `AppThemeMode` (`enum class` persisted in `AppPreferencesRepository`, observed in `ComiquetaRoot`, default `SYSTEM`). | Lets users pick their preferred editorial Light or OLED-friendly Dark theme independently of OS settings. | Material 3 Segmented Buttons; `enum-vs-sealed`; WCAG AA | **New behaviour (`T01`, `T12`):** persists `AppThemeMode` in DataStore and overrides `ComiquetaThemeContent(darkTheme = ...)`. | T01, T12 |
| Section Headers (all sections) | `titleLarge` on background (`PermissionsSection.kt:68`, etc.); `manageCategoriesSection` has none | Standardize all section headers on `titleSmall` SemiBold in `primary` (≥14:1 contrast) with consistent `20.dp` top / `8.dp` bottom spacing; group `Permissions` and `Monitored Folders` inside matching M3 `Card` (`surfaceContainerLow`, 16 dp shape) like the other sections. | Eliminates jarring mix of uncarded raw rows (top half) and carded rows (bottom half); clearer scannability. | Material 3 Lists & Cards; Consistency | None — pure visual grouping; all existing items, order, and test tags preserved. | T12 |
| `permissionsSection` & `PermissionItem` | `PermissionsSection.kt:61-173`: raw rows, `16.sp.scaled()`/`12.sp.scaled()`, heavy filled `Button("Settings")` beside `"Granted"` | Wrap in `surfaceContainerLow` card; use `titleMedium`/`bodySmall` (`onSurface`/`onSurfaceVariant`); show Granted status as an accessible tonal status pill (`tertiaryContainer`/`onTertiaryContainer` + check icon) + `OutlinedButton("Settings")` (de-emphasizing secondary action vs filled `Button("Grant")` for ungranted permissions). | Immediately separates actionable missing permissions from already-granted ones; survives 200% font scale cleanly. | Material 3 Hierarchy & Chips; WCAG AA (≥7.3:1) | None — same `RequestPermission`, `OpenAppSettingsClicked`, `requestGuard`, `appSettingsGuard`. | T12 |
| `monitoredFoldersSection` & `ComicsFolderUriItem` | `MonitoredFoldersSection.kt:50-145`: full-width filled `Button` above raw rows | Place folder rows inside `surfaceContainerLow` card with leading folder icon (`Icons.Outlined.Folder`), `bodyLarge` name + `bodySmall` `onSurfaceVariant` location, `error` delete `IconButton` (≥5.9:1), and a `FilledTonalButton` with leading `+` icon (`ADD_FOLDER_BUTTON`) cleanly aligned in the section. | Clear folder affordance, crisp hierarchy between folder name and path, consistent card rhythm. | Material 3 Lists & Buttons; WCAG AA; Touch target ≥48 dp | None — same `AddFolderClicked`, `isAddFolderInFlight`, `OpenFolder`, `RemoveFolderClicked`, guards, `FOLDER_ITEM` / `ADD_FOLDER_BUTTON` tags. | T12 |
| `viewerSettingsSection` (`PreloadRow`, `SwitchRow`) | `ViewerSettingsSection.kt:39-147`: `SettingsColors` workaround; `PreloadRow` stepper lacks visual pill framing; no dynamic backdrop toggle | Remove `SettingsColors` contrast hacks (T01 M3 defaults now clear ≥7.9:1 natively); style `PreloadRow` stepper with tonal `-`/`+` `FilledTonalIconButton`s (48 dp touch target) flanking bold tabular count; add **"Match Page Background"** `SwitchRow` (`isDynamicBackgroundEnabled`, default `false`, `T09`, `T12`); keep all existing `SwitchRow`s on `surfaceContainerLow` with `outlineVariant` dividers. | Clearer preload stepper; native M3 switch contrast in both themes; owner-requested toggleable page-matched viewer backdrop right beside other reader options. | Owner decision #3; Material 3 Switches & IconButtons; WCAG AA | **New behaviour (`T09`, `T12`):** adds `ViewerPreferenceUpdate.DynamicBackground` toggle persisted via `ViewerPreferencesRepository`. Existing preferences unchanged. | T09, T12 |
| `manageCategoriesSection` & `privacySection` | `SettingsActionSections.kt:42-61`, `98-146`: no trailing chevron indicating navigation/external dialog | Add decorative `Icons.AutoMirrored.Filled.KeyboardArrowRight` trailing chevron (`contentDescription = null`) on `surfaceContainerLow` card `ListItem`; preserve conditional UMP visibility of `privacySection`. | Standard Android cue that tapping navigates to another screen or modal form. | Material 3 Lists | None — same `NavigateToCategoriesClicked`, `showPrivacyOptions`, `categoriesGuard`, `privacyGuard`, and `LocalAdConsentState` gate. | T12 |
| `dataManagementSection` | `SettingsActionSections.kt:63-92`: destructive `Clear Local Database` looks identical to `Rescan Comic Folders`; no icons | Add leading icons (`Icons.Outlined.DeleteSweep` tinted `error` for Clear Local Database; `Icons.Outlined.Refresh` tinted `onSurface` for Rescan) and tint Clear title in `error` (**5.94:1** Light / **11.10:1** Dark). | Prevents accidental destructive taps by visually distinguishing Clear Database from Rescan. | Material 3 Destructive Actions; WCAG AA; Never colour alone (distinct icon + wording) | None — same `ClearLocalDatabaseClicked`, `isClearingLibrary`, `RescanComicFoldersClicked`, `CLEAR_LIBRARY_ENTRY` tag. | T12 |
| `appStartSection` & `privacySwitchesSection` | `AppStartSection.kt:27-45`, `PrivacySwitchesSection.kt:26-61`: rely on `SettingsColors` workaround | Style identically to `viewerSettingsSection` (`surfaceContainerLow` card, standardized `titleSmall` header, native M3 `SwitchRow`). | Consistent look across every toggle section in Settings. | Material 3 Consistency | None — same `LocalReturnToLastScreen` and `LocalPrivacySwitches` bindings and guards. | T12 |
| `SettingsConfirmationDialog` | `SettingsConfirmation.kt:27-61`: both `Confirm` and `Cancel` are identical plain `TextButton`s | Use shared `ComiquetaConfirmDialog` pattern: `TextButton` for Cancel, filled `Button` for Confirm — using `error`/`onError` container when `confirmIntent` is destructive (`ConfirmClearLocalDatabase` or `ConfirmRemoveFolder`) and `primary`/`onPrimary` for `ConfirmRescanComicFolders`. | Unmistakable visual warning on destructive confirmations; clear primary vs dismiss button hierarchy. | Material 3 Dialogs; Error Prevention; WCAG AA | None — same `CONFIRM_DIALOG`, `CONFIRM_BUTTON`, `CANCEL_BUTTON`, exact close-before-confirm invariant (`SettingsScreenGuardTest`). | T03, T12 |
| Initial Loading state | `SettingsScreen.kt:233-239`: spinner appended as a `LazyColumn` item at bottom of empty sections | Render centered `CircularProgressIndicator` (`LOADING`) cleanly in a `Box` when `isLoading && permissionDisplayStatuses.isEmpty() && comicsFolders.isEmpty()`. | Eliminates awkward empty section headers stacked above a spinner during initial load. | Material 3 Loading States | None — exact same predicate (`isLoading && permissionDisplayStatuses.isEmpty() && comicsFolders.isEmpty()`) and `LOADING` tag. | T12 |

#### Interaction Review & Adaptive Layout — SettingsScreen
- **User goal:** Add/remove folders, tune viewer reading options, manage categories, rescan/clear DB, adjust privacy/app-start toggles.
- **Tap counts:** Unchanged (1 tap for switches/stepper, 2 taps for confirmed actions, 1 tap to open Categories).
- **Adaptive layout:**
  - **Compact (<600 dp):** Single scrollable column (`16.dp` horizontal padding, bottom nav-bar `contentPadding`).
  - **Medium (600–839 dp):** Centered single readable column (`maxWidth = 680.dp`, never stretched edge-to-edge).
  - **Expanded / Large / XL (≥840 dp):** Centered readable column (`maxWidth = 760.dp`) when alone; **two-pane Nav 3 `SupportingPaneSceneStrategy`** (`NavDisplay.kt`) when `Screen.Categories` is pushed from Settings (`Screen.Settings` = `mainPane`, `Screen.Categories` = `supportingPane`), requiring zero ViewModel/Contract changes! Back pops `Categories` cleanly; narrowing below 840 dp shows only top entry (`Categories`) with its Back button restored. *(Fallback if `adaptive-navigation3` artifact is incompatible with Nav 3 `1.2.2` at build time: keep centered single-pane `maxWidth = 760.dp` on both screens.)*
  - **Foldable Book / Tabletop:** In Book posture with Categories open, the two panes split cleanly across the vertical hinge; dialogs stay clear of the fold.
- **Previews:** With Data, Empty, Loading, Confirmation Dialog (Destructive vs Non-Destructive), and UMP Privacy Card Visible — across Light + Dark and all form factors.

---

### 5.5 CategoriesScreen
- **Path:** `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesScreen.kt`, `components/CategoriesContent.kt`, `CategoryEditDialog.kt`, `CategoryDeleteDialog.kt`.
- **Reachability & access conditions:** Registered in `NavDisplay.kt:51`; reached from `SettingsScreen` → Manage Categories card (`SettingsScreenWiring.kt:52`).

#### Today (source evidence)
- **Top bar & FAB:** `TopAppBar` (`CategoriesScreen.kt:78-89`) with `"Manage Categories"` and guarded Back arrow (`BACK_BUTTON`) sharing `backGuard` with `BackHandler` (`CategoriesScreen.kt:72-75`). `FloatingActionButton` (`ADD_FAB`, `CategoriesScreen.kt:91-99`) opens `CategoryEditDialog` in add mode.
- **Content structure:** `CategoriesContent` (`CategoriesContent.kt:37-108`) handles Loading (`CircularProgressIndicator`), Error (bare `Text` in `error` — **2.52:1** Light / **1.70:1** Dark fail!), Empty (`no_categories_found` plain centered text), and `LazyColumn` of bare `CategoryItem` rows (`Text` + Edit `IconButton` + Delete `IconButton`) separated by `HorizontalDivider`, with **no bottom FAB clearance** (`contentPadding` missing so FAB covers the last category's delete button!).
- **Accessibility bug today:** `CategoriesContent.kt:97` and `106` call `stringResource(R.string.edit_category_desc)` and `stringResource(R.string.delete_category_desc)` **without passing `category.name`**, even though `strings.xml:6-7` defines `"Edit category %1$s"` and `"Delete category %1$s"`! TalkBack reads literal `"%1$s"`.
- **Dialogs:**
  - `CategoryEditDialog` (`CategoryEditDialog.kt:22-57`): `AlertDialog` with `OutlinedTextField` (no auto-focus, no `KeyboardCapitalization.Words`, no `ImeAction.Done` submit!) and **two identical filled `Button`s** for Save and Cancel.
  - `CategoryDeleteDialog` (`CategoryDeleteDialog.kt:21-45`): `AlertDialog` with **two identical filled `Button`s** for Delete and Cancel (zero destructive emphasis!).
- **Pull-to-refresh assessment:** **Not eligible (rejected).** Categories observe Room `Flow` reactively with no pull-refresh intent/state.

#### Element Table — CategoriesScreen

| Element | Today (`file:line`) | Proposed change | Usability gain | Guideline followed | Behaviour impact (none, or what the app will do differently) | Task |
|---|---|---|---|---|---|---|
| `TopAppBar` | `CategoriesScreen.kt:78-89`: stock `TopAppBar` | M3 `TopAppBar` with `pinnedScrollBehavior` and consistent `surface`/`onSurface` (hide Back arrow only if rendered as side-by-side supporting pane on Expanded+ in T12, keeping `BackHandler` active). | Consistent app chrome; clean supporting-pane integration on tablets. | Material 3 TopAppBar; Adaptive Supporting Pane | None — same `NavigateBack` intent, `backGuard`, `BACK_BUTTON` tag. | T11, T12 |
| `FloatingActionButton` (`ADD_FAB`) | `CategoriesScreen.kt:91-99`: standard FAB with default primary/container | Style with `primaryContainer`/`onPrimaryContainer` (or `primary`/`onPrimary`) and add `88.dp` bottom `contentPadding` on the `LazyColumn` so the last row's Edit/Delete icons are never obscured by the FAB. | Fixes FAB overlapping the bottom-most category's Delete button. | Material 3 FAB & Lists; Edge-to-edge | None — same `CategoryAdd` intent, §19 exemption, `ADD_FAB` tag. | T11 |
| `CategoryItem` | `CategoriesContent.kt:78-108`: bare `Row` with divider; missing `%1$s` arg on Edit/Delete `contentDescription` | Render each category inside a clean `surfaceContainerLow` card/list surface (or grouped card container with `12.dp` vertical item spacing), leading `Icons.AutoMirrored.Outlined.Label` icon, `bodyLarge` title (up to 2 lines, ellipsis), Edit `IconButton` with **`stringResource(R.string.edit_category_desc, category.name)`**, Delete `IconButton` tinted `error` with **`stringResource(R.string.delete_category_desc, category.name)`**. | Fixes literal `"%1$s"` TalkBack defect; separates destructive Delete visually from Edit; clearer scannability. | Accessibility (TalkBack); Material 3 Lists; WCAG AA | **A11y fix (`T11`):** TalkBack reads the category name instead of literal `"%1$s"`. Same `CategoryEdit`, `CategoryDeleteAsked`, `deleteEnabled = !uiState.isDeleting`, tags. | T11 |
| Loading, Error & Empty states | `CategoriesContent.kt:42-66`: error text fails contrast (**2.52:1** Light / **1.70:1** Dark); plain empty text; no Retry button despite `CategoriesIntent.LoadCategories` existing | Use shared `ComiquetaStateView` for Empty (label icon + existing `no_categories_found` text) and Error (error icon + `uiState.error` in `error` at ≥5.9:1 + `"Retry"` button calling existing `CategoriesIntent.LoadCategories`); preserve `LOADING`, `ERROR_TEXT`, `EMPTY_TEXT` tags. | Readable errors in both themes with 1-tap recovery; clearer empty state. | Material 3 States; WCAG AA | **New behaviour (`T11`):** adds `"Retry"` button on error state wired to existing `CategoriesIntent.LoadCategories`. | T03, T11 |
| `CategoryEditDialog` | `CategoryEditDialog.kt:22-57`: two filled `Button`s; no keyboard `Done`, no capitalization, no autofocus; validation refusals sent as transient `ShowToast` (`CategoriesViewModel.kt:173-179`) | Use M3 `AlertDialog` with `TextButton` Cancel + filled `Button` Save (showing small inline progress indicator when `isSaving`); add `FocusRequester` autofocus on open, `KeyboardOptions(capitalization = Words, imeAction = Done)`, `KeyboardActions(onDone = { if (newCategoryName.isNotBlank() && !isSaving) SaveCategory })`, inline `isError` + `supportingText` bound to new `uiState.dialogError: String?` (cleared on `SetNewCategoryName`), remove `dialogTextFieldColors()` hack. | Saves 1 tap on every category creation/edit; keeps validation error visible right beneath the field instead of vanishing as a toast. | Material 3 Dialogs & Text Fields; Error Prevention; Mobile Ergonomics | **New behaviour (`T11`):** moves refusal from `ShowToast` (`CategoriesViewModel.kt:176`) to `CategoriesUIState.dialogError` cleared on `SetNewCategoryName`. Same `isSaving` guard and test tags. | T11 |
| `CategoryDeleteDialog` | `CategoryDeleteDialog.kt:21-45`: two identical filled `Button`s | Use shared `ComiquetaConfirmDialog` destructive style: `TextButton` Cancel (`KEEP_BUTTON`), filled `Button` tinted `error`/`onError` for Delete (`CONFIRM_DELETE_BUTTON`). | Clearly distinguishes irreversible delete from Cancel. | Material 3 Destructive Dialogs; Error Prevention; WCAG AA | None — same `CategoryDelete`, `DeleteDismissed`, `DELETE_DIALOG`/`CONFIRM_DELETE_BUTTON`/`KEEP_BUTTON` tags. | T03, T11 |

#### Interaction Review & Adaptive Layout — CategoriesScreen
- **User goal:** Create, rename, or delete comic categories quickly without accidentally deleting one, seeing validation errors inline.
- **Tap counts:** Add category: 3 taps (FAB → tap field → type → tap Save) → 2 taps (FAB auto-focuses field → type → keyboard Done).
- **Adaptive layout:** Compact (<600 dp): full-width list with `16.dp` horizontal padding. Medium (600–839 dp): centered readable column (`maxWidth = 640.dp`). Expanded / Large / XL (≥840 dp): centered column (`maxWidth = 720.dp`) or supporting pane beside `SettingsScreen` via `NavDisplay` (T12). Dialogs keep standard readable width (`≤560.dp`) and avoid foldable hinges.
- **Previews:** Main State, Empty, Loading, Error, Deleting, Edit Dialog (Add, Edit, Saving), Delete Dialog — across Light + Dark and all form factors (including scrim overlay for dialogs per `PREVIEW_STANDARD.md` §8).

---

### 5.6 Excluded / Unreachable `Screen` Keys (Preservation Check)
- **`Screen.Catalog`** (`core/navigation/Screen.kt:15`), **`Screen.Bookmark`** (`Screen.kt:18`), **`Screen.Favorites`** (`Screen.kt:21`):
  - **Evidence:** Zero entries in `NavDisplay.kt:44-63`; zero references in `app/`, `feature-*`, or `core/navigation/NavigationViewModel.kt`.
  - **Preservation check:** Do NOT delete or register these sealed subtypes (changing `Screen.kt` or `BackStackState` serialization adds no user value and stays deferred in §12). Verify `BackStackStateTest` remains green.

---

## 6. Full Visual Audit — Shared and Non-Screen Elements

Every shared composable, dialog, menu, banner, chrome bar, theme file, and ad widget is mapped once here with all callers so shared fixes happen in one place.

| # | Shared / Standalone Element | File (`file:line`) | Callers | Today & Defect | Proposed Change | Guideline Followed | Task |
|---|---|---|---|---|---|---|---|
| 1 | `MainActivity` & `themes.xml` | `MainActivity.kt:37-65`, `themes.xml:1-19`, `colors.xml:3` | App entry | `enableEdgeToEdge()`, `isNavigationBarContrastEnforced = false`, splash `#1B1B1B`. Correct edge-to-edge setup. | **No change to Activity logic**; verify `Theme.Comiqueta` DayNight status/nav bar icon polarity matches fixed Light/Dark `ComiquetaThemeContent` (Light = light background + dark icons; Dark = dark background + light icons). | Edge-to-edge | T01 |
| 2 | `ComiquetaRoot` | `ComiquetaRoot.kt:23-41` | `MainActivity.kt:61` | Wraps `NavDisplay` in `ComiquetaThemeContent` + `Surface(color = background)` + `BackHandler`; no `AppThemeMode` observation. | Observe `AppThemeMode` from `AppPreferencesRepository` (`T01`, `T12`) to pass `darkTheme` into `ComiquetaThemeContent`, and provide `LocalComiquetaWindowLayout` (`T02`) at root so every screen/widget reads window size class & foldable posture cleanly; preserve `BackHandler` & `ComiquetaRootBackTest`. | Adaptive Layouts; Owner decision #6 | T01, T02, T12 |
| 3 | `NavDisplay` | `NavDisplay.kt:26-63` | `ComiquetaRoot.kt:26` | 300ms crossfade between all screens; no adaptive scene strategy. | Use directional M3 transitions (subtle fade-through / shared-axis horizontal for push/pop, respecting `COMPOSE_RULES.md` §17) and wire Nav 3 `SupportingPaneSceneStrategy` for `Settings` (main) + `Categories` (supporting) on Expanded+ windows. | Material 3 Motion; Adaptive Nav 3 Scenes | T12 |
| 4 | `Color.kt` & `ComiquetaTheme.kt` | `Color.kt:1-454`, `ComiquetaTheme.kt:1-47` | All 5 modules | Inverted Light (`#231F20` bg) / Dark (`#FFFFFF` bg) schemes causing **12 WCAG AA contrast failures**; 15 ad-hoc custom extension colours. | Overhaul both schemes to editorial ink-and-paper Light (`#F7F5F4` bg / `#231F20` primary) and Dark (`#121111` bg / `#E8E4E3` primary); add semantic `comicPagePaper`, `viewerBackdrop`, `viewerBarSurface`, `viewerBarOnSurface`, `viewerThumbnailBorderSelected`, `coverOverlayScrim`, `coverOverlayContent`, `viewerErrorOnBlack`; remove/re-alias broken custom colours. | Material 3 Color System; WCAG AA (4.5:1 / 3:1) | T01 |
| 5 | `Typo.kt` & `Dimen.kt` & `Shapes.kt` | `Typo.kt:33-81`, `Dimen.kt:9-27`, `Shapes.kt:13-57` | All 5 modules | Custom styles (`comiquetaTitleText`, `searchText`, `tabText`, `bottomAppBarText`) use `FontFamily.Default` instead of `robotoFontFamily`; `Shapes` only defines `bottomBarShape`. | Align custom styles to `robotoFontFamily` (preserving downloadable weights Normal/Medium/Bold + `DownloadableFontWeightsTest`), add M3 corner radius tokens (`cardShape = 16.dp`, `coverShape = 8.dp`, `searchShape = 24.dp`), keep `bottomBarShape` intact for KI-06. | Material 3 Typography & Shapes | T01 |
| 6 | `Scaling.kt` & `Dp/Sp/TextStyleExtensions.kt` | `Scaling.kt:18-30`, `DpExtensions.kt:12-17` | Home, Stats, Settings, Categories, Viewer | Geometric mean `sqrt(w/360 * h/640)` bloats padding/icons/text on tablets and shrinks them on landscape phones. | **Stop using `.scaled()` in all overhauled screens/widgets** in favour of fixed M3 dp/sp tokens + `WindowSizeClass` adaptive breakpoints; keep files temporarily only if any test still references them (or deprecate cleanly once unused). | Android Adaptive Layouts; `PREVIEW_STANDARD.md` | T01–T12 |
| 7 | `BounceGuard` & `ActionGuard` | `core/ui/guard/BounceGuard.kt`, `ActionGuard.kt` | All 5 screens | Protected single-activation guards (KI-09). | **No change** (invariants preserved everywhere). | `UI_RULES.md` §19; KI-09 | — |
| 8 | New `WindowAdaptiveLayout` | `core/ui/adaptive/WindowAdaptiveLayout.kt` (new) | `ComiquetaRoot` → all 5 screens | None today (`ComicsContent.kt:248` reads raw `LocalWindowInfo` width only; no height class, no foldable posture). | Single shared provider wrapping `currentWindowAdaptiveInfo()` (`WindowSizeClass` width Compact/Medium/Expanded/Large/XL + height Compact/Medium/Expanded + `FoldingFeature` Book/Tabletop hinge bounds). | Android Adaptive Layouts | T02 |
| 9 | New `ComiquetaPreviews.kt` | `core/ui/preview/ComiquetaPreviews.kt` (new) | All screen & component files | Each file duplicates verbose `@Preview` annotations; inconsistent Dark/Foldable/Landscape coverage. | Shared multipreview annotations stacking Moto G100 Phone + Galaxy Tab A7 Tablet + Dark + Phone Landscape + `Devices.FOLDABLE` + Tablet Landscape + `fontScale = 2f`. | `PREVIEW_STANDARD.md` + Part 1 stricter rule | T02 |
| 10 | New `ComiquetaStateView` & `ComiquetaConfirmDialog` & `ReadableWidthBox` | `core/ui/components/` (new) | Home, Stats, Viewer, Categories, Settings | Each screen rolls its own empty/error text and dialog buttons with inconsistent contrast and edge-to-edge stretch. | Shared stateless M3 components (taking `modifier: Modifier = Modifier`, zero hardcoded test tags per `INSTRUMENTED_TEST_STANDARD.md` §2.2) unifying empty/error states (including optional Retry action button slot for `StatisticsScreen` & `CategoriesScreen`), destructive vs standard confirm dialogs, and max-width tablet centering. | `UI_RULES.md` §9; Consistency | T03 |
| 11 | `HomeTopBar` | `HomeTopBar.kt:35-92` | `HomeScreenContent.kt:55` | Fixed bar, `.scaled()` text/icons, `settingIconTint`. | Collapsible M3 `TopAppBar` (`enterAlwaysScrollBehavior`), semantic `onSurface` icons, cutout insets. | Material 3 TopAppBar | T05 |
| 12 | `HomeBottomAppBar` & `HomeBottomBarGeometry` | `HomeBottomAppBar.kt:55-235`, `HomeBottomBarGeometry.kt:34-51` | `HomeScreenContent.kt:57` | Unselected **1.80:1** fail in Light; takes vertical space in landscape. | Fix item contrast via `onSurfaceVariant`/`primary`; keep `HomeBottomAppBar` **visible with unchanged 360×56 cutout format on ALL portrait windows (`windowHeight >= windowWidth`)**; delegate **landscape windows (`windowWidth > windowHeight`)** to `HomeNavigationRail`. | Owner constraint; Material 3 Navigation; WCAG AA; KI-06 | T05 |
| 13 | `BottomNavItem` & `BottomNavItemLook` | `BottomNavItem.kt:32-61` | `HomeBottomAppBar.kt:168-197` | Unselected **1.80:1** fail; uses `bottomAppBar*` custom tokens; no non-colour active indicator pill. | Use `primary` selected + bold label + subtle `primaryContainer` pill indicator behind icon, `onSurfaceVariant` unselected (≥8.8:1), preserve `BounceGuard` & `Role.Tab`. | Material 3 Navigation Bar; WCAG 1.4.1 & AA | T05 |
| 14 | `ComicSearchField` | `ComicSearchField.kt:40-83` | `ComicsContent.kt:85` | Hardcoded `#F8F8F8`, no clear button, no `ImeAction.Search`, full-width tablet stretch. | M3 pill search field with `surfaceContainerHigh`, trailing clear `IconButton` → `HomeIntent.ClearSearch`, `ImeAction.Search`, `maxWidth = 640.dp`. | Material 3 Search; KI-10 | T06 |
| 15 | `CategoriesSection` | `CategoriesSection.kt:35-99` | `ComicsContent.kt:94` | Non-scrollable `SecondaryTabRow` clips >4 categories; Dark unselected **1.90:1**. | Horizontally scrollable `LazyRow` of M3 `FilterChip`s with leading checkmark on selected chip and ≥48 dp touch targets. | Material 3 Filter Chips; WCAG 1.4.1 & AA | T06 |
| 16 | `SectionHeader` | `SectionHeader.kt:43-128` | `ComicsContent.kt:130, 156` | Hardcoded `18.sp`, duplicate clickables, Dark unselected **1.90:1**. | Single merged clickable expand header (`titleMedium` SemiBold) + M3 `SingleChoiceSegmentedButtonRow` for List/Grid toggle. | Material 3 Segmented Buttons; Accessibility | T06 |
| 17 | `HorizontalComicsRow` & `ScrollTrackIndicator` | `HorizontalComicsRow.kt:48-228` | `ComicsContent.kt:139` | `.scaled()` padding/sizes, fixed `#F2F2F2`/`#333333` indicator. | Adaptive shelf cover width (`116.dp`/`132.dp`), themed `surfaceContainerHighest`/`primary` indicator, remove `HorizontalComicsRowForPreview` duplication via `rememberPreviewLazyPagingItems`. | Material 3; `PREVIEW_STANDARD.md` | T06 |
| 18 | `ComicCoverItem` | `ComicCoverItem.kt:45-112` | `HorizontalComicsRow.kt:94`, `ComicsContent.kt:232` | Fixed `150.dp.scaled()` height breaks grid cell fill; `Color.Green` **1.37:1** fail; no title caption. | Adaptive width-filling grid card + 2-line title caption below cover + `coverOverlayScrim` pills for Read badge (`#7AD896`) and `ComicMenu`. | Material 3 Cards; WCAG AA | T06 |
| 19 | `ComicListItem` | `ComicListItem.kt:54-169` | `ComicsContent.kt:202` | Subtitle **1.66:1** fail; `Color.Green` tick; 1-line title clips; 0 elevation card. | `surfaceContainerLow` card, 56×84 dp cover, 2-line `titleSmall`, `onSurfaceVariant` position (`≥8.2:1`), `tertiary` Read tick, themed progress bar. | Material 3 Lists; WCAG AA | T06 |
| 20 | `ComicMenu` | `ComicMenu.kt:39-89` | `ComicCoverItem.kt:101`, `ComicListItem.kt:79` | Manual `MenuDefaults.itemColors` Dark workaround. | Clean M3 `DropdownMenu` inheriting fixed `surfaceContainer`/`onSurface`; preserve `ComicMenuTestTags` and `ComicMenuContrastTest`. | Material 3 Menus; WCAG AA | T06 |
| 21 | `ComicCategoryDialog` | `ComicCategoryDialog.kt:38-95` | `ComicOrganizing.kt:21` | Filled `Button("Close")`, manual `textContentColor` / `RadioButtonDefaults` hacks. | Modal bottom sheet on compact phone / `AlertDialog` on medium+, `TextButton("Close")`, comic title header, M3 `RadioButton` rows (`≥48.dp`), `COMIC_CATEGORY_DIALOG_TAG` preserved. | Material 3 Sheets/Dialogs; Ergonomics | T06 |
| 22 | `EmptyStateContent` | `EmptyStateContent.kt:38-79` | `HomeScreenContent.kt:127` | Plain text, hardcoded `20.sp`, no icon/illustration, previews wrongly placed inside `HomeBottomAppBar.kt:267-297`! | Delegate to shared `ComiquetaStateView` with tab-appropriate Material icon + CTA on `HOME`; move previews into `EmptyStateContent.kt` `// region Previews`. | `PREVIEW_STANDARD.md` §4; Consistency | T06 |
| 23 | `ScanBanner` | `ScanBanner.kt:61-213` | `HomeScreenContent.kt:69` | Full-width tablet stretch; `.scaled()` dims; missing toggle role semantics. | Centered `maxWidth = 600.dp`, 12 dp `secondaryContainer` card (`≥10.3:1`), `animateContentSize()`, accessible toggle semantics. | Material 3 Banners; WCAG AA | T06 |
| 24 | `StatisticsContent` | `StatisticsContent.kt:46-219` | `StatisticsScreen.kt:87` | **1.90:1** Light titles; edge-to-edge tablet stretch; no gap before values. | Hero KPI tiles + format proportion bars + 2-column Expanded+ grid + fixed `surfaceContainerLow`/`onSurface` tokens. | Material 3 Cards; Adaptive Layouts | T08 |
| 25 | `ViewerBars` & `ThumbnailNavBar` | `ViewerBars.kt:42-142`, `ThumbnailNavBar.kt:44-142` | `ViewerScreen.kt:163, 172` | Light-bar/light-status-icon clash; title no ellipsis; **1.00:1/1.80:1** thumbnail border; no scrubber; no in-viewer options trigger. | Unified `viewerBarSurface`/`viewerBarOnSurface`, title ellipsis, `Icons.Outlined.Tune` button opening `ViewerOptionsSheet`, page `Slider` + Prev/Next buttons (existing intents), crisp `#FFFFFF` selected thumbnail border. | Material 3; WCAG AA | T10 |
| 26 | `ViewerBody`, `PageArtwork`, `WebtoonContent` | `ViewerBody.kt:29-86`, `PageArtwork.kt:23-65`, `WebtoonContent.kt:54-157` | `ViewerScreen.kt:156`, `ZoomablePage.kt:79` | **1.05:1–3.25:1** placeholder/error/empty fails; `surfaceVariant` white-paper hazard; placeholder `"No title"`/`"No subtitle"` text; edge-to-edge tablet webtoon. | `comicPagePaper = #FFFFFF` token; `#231F20`/`#D8D4D3` placeholders; `#FFB4AB` error card; localized empty-viewer copy; `840.dp` max webtoon strip width; Book hinge gutter in double-page spread. | Project Review; WCAG AA; Foldable Book; `UI_RULES.md` §10 | T04, T10 |
| 27 | `LightSystemBarIcons` & `EdgeGestureExclusion` | `LightSystemBarIcons.kt:14-29`, `EdgeGestureExclusion.kt:22-62` | `ViewerScreen.kt:135, 142` | Working system bar icon override & edge-back exclusion. | Keep `EdgeGestureExclusion` untouched; extend `LightSystemBarIcons` with optional `useDarkIcons: Boolean = false` parameter so immersive bars adapt polarity over a light dynamic page-matched backdrop (`T10`). | Edge-to-edge; KI-01; Owner decision #3 | T10 |
| 28 | `CategoriesContent`, `CategoryEditDialog`, `CategoryDeleteDialog` | `CategoriesContent.kt`, `CategoryEditDialog.kt`, `CategoryDeleteDialog.kt` | `CategoriesScreen.kt:101-108` | `%1$s` a11y bug; FAB overlaps last row; no Retry button; validation refusal via transient `ShowToast`; two filled dialog buttons; no keyboard Done. | Carded rows with `category.name` format args, FAB bottom clearance, Retry button wired to `LoadCategories`, inline `dialogError` under `OutlinedTextField`, `TextButton` Cancel + destructive `error` Delete + `ImeAction.Done` Save. | Accessibility; Material 3 Dialogs; Error Prevention | T11 |
| 29 | Settings section components & `SettingsConfirmationDialog` & `SettingsColors` | `feature-settings/.../ui/components/*.kt` | `SettingsScreen.kt:159, 198-231` | Mixed raw/carded sections; no theme-mode selector; no dynamic-backdrop toggle; identical Confirm/Cancel `TextButton`s; `SettingsColors` hacks. | Uniform `surfaceContainerLow` section cards, new `appearanceSection` (`AppThemeMode`), new "Match Page Background" switch in `viewerSettingsSection`, tonal Granted pills, destructive red Clear DB & Confirm buttons, delete obsolete `SettingsColors` hacks after T01. | Material 3 Lists & Dialogs; WCAG AA; Owner decision #3 | T01, T09, T12 |
| 30 | `BannerAdView` (active) | `feature-ads/.../BannerAdView.kt:32-89` | `HomeScreenContent.kt:79` | Consent-gated adaptive banner; uses `ComiquetaTheme.colorScheme.background` as container fill (`BannerAdView.kt:59`). | **Minimal token alignment only** (`surfaceContainerLow` backdrop to blend seamlessly with bar chrome); **zero changes** to `AdConsent`, `AdSize`, `AdListener`, or `BannerAdViewSizeTest`. | Rule 3 (ad eligibility & sizing protection) | T05 |
| 31 | `NativeAdView`, `AppOpenAdController`, `InterstitialAdController`, `RewardedAdController` | `feature-ads/.../*.kt` | **0 callers** (unused) | Unused leaf library components. | **Excluded — no change** (preserved untouched). | Rule 3 | — |
| 32 | New `ViewerOptionsSheet` | `feature-viewer/.../ui/components/ViewerOptionsSheet.kt` (new) | `ViewerTopBar` (`ViewerBars.kt`) | None today (changing reading options requires leaving the comic and navigating to Settings). | M3 `ModalBottomSheet` (`maxWidth = 420.dp` on Expanded+) with `Switch` rows for Webtoon Mode, Double Page View, Match Page Background, and Page-Flip Sound via `UpdateViewerPreferenceUseCase`; single-activation guarded. | Material 3 Bottom Sheets; Adaptive width cap | T10 |
| 33 | New `PageEdgeColorExtractor` | `feature-viewer/.../ui/PageEdgeColorExtractor.kt` (new) | `ViewerViewModel` | None today (backdrop is always static `#000000`). | Bounded off-main-thread edge-pixel sampler with small LRU cache keyed by comic path + page index (never recycles/mutates display `Bitmap`s, guards `CancellationException`), returning nullable backdrop `Color` + `isLight` flag only when `isDynamicBackgroundEnabled` is true. | Owner decision #3; Coroutine safety; Memory safety | T09 |

---

## 7. Consistency Patterns

Every screen converges on one shared component/pattern rather than per-screen inventions:

| Pattern | Canonical Implementation | Where Used | Key Visual & Accessibility Rules |
|---|---|---|---|
| **Top App Bar** | M3 `TopAppBar` (`surface`/`onSurface`, `maxLines = 1` ellipsis, `BounceGuard`-backed Back arrow where non-root) | All 5 screens (`enterAlways` on Home; `pinned` on Stats/Settings/Categories; `viewerBarSurface` overlay on Viewer) | Consistent title style (`titleLarge`), `displayCutout` + `statusBars` insets, ≥48 dp icon buttons. |
| **Grouped Cards / List Rows** | `Card`/`Surface` with `surfaceContainerLow` container, `16.dp` radius (`12.dp` compact list item), `onSurface` title, `onSurfaceVariant` supporting text, `outlineVariant` internal dividers | Home (`ComicListItem`), Statistics (`StatSection`), Settings (all 8 sections), Categories (`CategoryItem`) | Eliminates raw uncarded rows and ad-hoc colour overrides; guarantees ≥7.9:1 body contrast in both themes. |
| **Section Headers** | `titleSmall` SemiBold (`primary`) for form/settings sections; `SectionHeader` (`titleMedium` SemiBold + single merged collapse row) for Home shelves | Home, Settings, Statistics | Clear visual rhythm (`20.dp` top / `8.dp` bottom) and single TalkBack focus node. |
| **Dialogs & Destructive Confirmations** | Shared `ComiquetaConfirmDialog` (`core/ui/components/ComiquetaConfirmDialog.kt`): `TextButton` dismiss + filled `Button` confirm (`error`/`onError` for destructive, `primary`/`onPrimary` for standard) | `CategoryDeleteDialog`, `SettingsConfirmationDialog` (Remove Folder, Clear DB, Rescan) | Prevents accidental destructive taps; unifies button hierarchy across all dialogs. |
| **Empty & Error States** | Shared `ComiquetaStateView` (`core/ui/components/ComiquetaStateView.kt`): 48 dp tinted icon + `titleMedium`/`headlineSmall` heading + `bodyMedium` supporting text (`maxWidth = 360.dp`) + optional CTA/Retry button slot | `EmptyStateContent` (Home), `ComicsContent` search-empty, `StatisticsScreen` error (with Retry → `StatisticsViewModel.retry()`), `CategoriesContent` empty/error (with Retry → `LoadCategories`), `ViewerBody` empty/error | Guaranteed ≥5.9:1 error contrast and ≥11:1 dark-viewer contrast; 1-tap error recovery; scrollable at 200% font scale. |
| **Inline Form Validation** | M3 `OutlinedTextField` `isError` + `supportingText` bound to dialog error state (cleared on edit) rather than transient `Toast` | `CategoryEditDialog` (`CategoriesUIState.dialogError`) | Errors stay visible directly beneath the field until the user corrects input. |
| **Primary Action Placement** | All portrait windows (`height >= width`): bottom thumb zone (`HomeBottomAppBar` center FAB on Home, format unchanged; bottom-end FAB on Categories; tonal top-of-section button in Settings Monitored Folders). Landscape windows (`width > height`): leading `HomeNavigationRail` header FAB on Home. | Home, Categories, Settings | Always ≥48 dp, single-activation guarded (`ActionGuard` or §19-documented exemption). |
| **Filter & Selection Bars** | Scrollable `FilterChip` `LazyRow` (Home categories) + `SingleChoiceSegmentedButtonRow` (Home List/Grid) | Home | Never clips with many categories; never relies on colour alone (check icon + tonal container). |
| **Readable Content Width** | Shared `ReadableWidthBox` (`core/ui/components/ReadableWidthBox.kt`) centering content to `maxWidth` (`640.dp`–`1200.dp` per screen) | All 5 screens on Medium/Expanded/Large/XL | Zero edge-to-edge stretched text/forms on tablets. |

---

## 8. Colour Tokens and Contrast Table for Both Themes

### 8.1 Brand & Palette Direction
Comiqueta's brand identity is **editorial comic-ink and paper** (`#231F20` charcoal ink + warm alabaster paper `#FCF8F8`), letting colourful comic covers be the hero. Today's `Color.kt` accidentally inverted `background` (`#231F20` in Light; `#FFFFFF` in Dark), causing **12 documented WCAG AA contrast failures**. The overhaul restores true Light (warm paper background + charcoal ink primary) and true Dark (OLED-friendly ink background + crisp alabaster primary), adds an accessible emerald `tertiary` for "Read" indicators (replacing raw `Color.Green` `#00FF00`), and locks viewer/cover overlay tokens so comic artwork is never recoloured and overlays always read over both white and black pages.

### 8.2 Existing Defects (Computed WCAG 2.1 Ratios — Source Verified)

| Surface / Usage | Theme | Existing FG → BG (Composited) | Ratio | WCAG AA Target | Verdict |
|---|---|---|---|---|---|
| `StatisticsContent` section title (`primary` on `surfaceVariant`) | Light | `#BCBCBC` → `#FFFFFF` | **1.90:1** | ≥4.5:1 text | **FAIL** |
| `BottomNavItem` unselected icon/label (`bottomAppBarUnselected*` on `surface`) | Light | `#BCBCBC` → `#FCF8F8` | **1.80:1** | ≥4.5:1 / 3:1 | **FAIL** |
| `ComicListItem` subtitle (`#B1B1B1` on Card `surfaceContainerHighest`) | Light | `#B1B1B1` → `#E5E2E1` | **1.66:1** | ≥4.5:1 text | **FAIL** |
| `ComicListItem` subtitle (`#B1B1B1` on Card `surfaceContainerHighest`) | Dark | `#B1B1B1` → `#FFFFFF` | **2.14:1** | ≥4.5:1 text | **FAIL** |
| `StatisticsScreen` / `CategoriesContent` error (`error` on `background`) | Light | `#BA1A1A` → `#231F20` | **2.52:1** | ≥4.5:1 text | **FAIL** |
| `StatisticsScreen` / `CategoriesContent` error (`error` on `background`) | Dark | `#FFB4AB` → `#FFFFFF` | **1.70:1** | ≥4.5:1 text | **FAIL** |
| `ViewerErrorText` (`error` on `Color.Black`) | Light | `#BA1A1A` → `#000000` | **3.25:1** | ≥4.5:1 text | **FAIL** |
| `NoComicMessage` (uncoloured `onBackground` on `Color.Black`) | Dark | `#333333` → `#000000` | **1.66:1** | ≥4.5:1 text | **FAIL** |
| `PagePlaceholder` & `WebtoonPageItem` text (`onSurfaceVariant@70%` on `#FFF@30%/#000`) | Light / Dark | `#47494A` / `#3B3B3B` → `#4D4D4D` | **1.05:1 / 1.30:1** | ≥4.5:1 text | **FAIL** |
| `ComicCoverItem` / `ComicListItem` Read badge (`Color.Green` on white) | Light | `#00FF00` → `#FFFFFF` | **1.37:1** | ≥3.0:1 icon | **FAIL** |
| `CategoriesSection` unselected tab & `SectionHeader` unselected view icon | Dark | `#BCBCBC` → `#FFFFFF` | **1.90:1** | ≥4.5:1 / 3:1 | **FAIL** |
| `ThumbnailNavBar` selected border (`primary` on `surface`) | Light / Dark | `#BCBCBC`/`#FCF8F8` · `#231F20`/`#231F20` | **1.80:1 / 1.00:1** | ≥3.0:1 UI | **FAIL** |

### 8.3 Proposed Light Theme Tokens & Verified WCAG 2.1 Contrast

| M3 Role | Existing (`Color.kt`) | Proposed | Foreground / Background Pair Verified | Computed Ratio | Status |
|---|---|---|---|---|---|
| `background` / `onBackground` | `#231F20` / `#FFFFFF` | `#F7F5F4` / `#1C1B1B` | `#1C1B1B` on `#F7F5F4` | **15.81:1** | PASS (AAA) |
| `surface` / `onSurface` | `#FCF8F8` / `#1C1B1B` | `#FCF8F8` / `#1C1B1B` | `#1C1B1B` on `#FCF8F8` | **16.30:1** | PASS (AAA) |
| `surfaceContainerLowest` | `#FFFFFF` | `#FFFFFF` | `onSurface` (`#1C1B1B`) on `#FFFFFF` | **17.40:1** | PASS (AAA) |
| `surfaceContainerLow` (cards/rows) | `#F6F3F2` | `#F4F0EF` | `onSurface` / `onSurfaceVariant` on `#F4F0EF` | **15.19:1 / 8.26:1** | PASS (AAA) |
| `surfaceContainer` (menus/nav) | `#F1EDEC` | `#EFECEB` | `onSurface` / `onSurfaceVariant` on `#EFECEB` | **14.62:1 / 7.95:1** | PASS (AAA) |
| `surfaceContainerHigh` (dialogs/search) | `#EBE7E6` | `#E8E4E3` | `onSurface` / `onSurfaceVariant` / `outline` on `#E8E4E3` | **13.62:1 / 7.40:1 / 4.18:1** | PASS (AA+) |
| `surfaceContainerHighest` (tracks) | `#E5E2E1` | `#E0DCDB` | `onSurface` / `onSurfaceVariant` / `outline` on `#E0DCDB` | **12.63:1 / 6.86:1 / 3.88:1** | PASS (AA+) |
| `surfaceVariant` / `onSurfaceVariant` | `#FFFFFF` / `#444748` | `#EAE6E5` / `#494646` | `#494646` on `#FCF8F8` / `#F7F5F4` | **8.86:1 / 8.60:1** | PASS (AAA) |
| `primary` / `onPrimary` | `#BCBCBC` / `#231F20` | `#231F20` / `#FFFFFF` | `#FFFFFF` on `#231F20`; `#231F20` on `#FCF8F8` | **16.30:1 / 15.46:1** | PASS (AAA) |
| `primaryContainer` / `onPrimaryContainer` | `#FFFFFF` / `#231F20` | `#E4E0DF` / `#1C1B1B` | `#1C1B1B` on `#E4E0DF` | **13.12:1** | PASS (AAA) |
| `secondary` / `onSecondary` | `#5F5E5E` / `#FFFFFF` | `#524F4F` / `#FFFFFF` | `#FFFFFF` on `#524F4F`; `#524F4F` on `#FCF8F8` | **8.11:1 / 7.69:1** | PASS (AAA) |
| `secondaryContainer` / `onSecondaryContainer` | `#333333` / `#FFFFFF` | `#E3E0DF` / `#1C1B1B` | `#1C1B1B` & `primary` (`#231F20`) on `#E3E0DF` (`ScanBanner`) | **13.09:1 / 12.41:1** | PASS (AAA) |
| `tertiary` / `onTertiary` (Read accent) | `#1E1E1E` / `#FFFFFF` | `#1B6B3A` / `#FFFFFF` | `#FFFFFF` on `#1B6B3A`; `#1B6B3A` on `#F4F0EF` | **6.54:1 / 5.78:1** | PASS (AA+) |
| `tertiaryContainer` / `onTertiaryContainer` | `#E5E2E1` / `#1C1B1B` | `#B8F3C8` / `#00210E` | `#00210E` on `#B8F3C8` (Granted pill) | **13.64:1** | PASS (AAA) |
| `error` / `onError` | `#BA1A1A` / `#FFFFFF` | `#BA1A1A` / `#FFFFFF` | `#FFFFFF` on `#BA1A1A`; `#BA1A1A` on `#F7F5F4` / `#FCF8F8` | **6.46:1 / 5.94:1 / 6.13:1** | PASS (AA+) |
| `errorContainer` / `onErrorContainer` | `#FFDAD6` / `#93000A` | `#FFDAD6` / `#93000A` | `#93000A` on `#FFDAD6` | **7.24:1** | PASS (AAA) |
| `outline` / `outlineVariant` | `#747878` / `#C4C7C7` | `#6E6B6B` / `#C8C4C3` | `outline` on `background` / `surfaceContainerHighest` | **4.86:1 / 3.88:1** | PASS (≥3:1) |
| `inverseSurface` / `inverseOnSurface` / `inversePrimary` | `#313030` / `#F4F0EF` / `#C8C6C5` | `#313030` / `#F4F0EF` / `#C8C6C5` | `#F4F0EF` & `#C8C6C5` on `#313030` (Snackbar) | **11.63:1 / 7.73:1** | PASS (AAA) |

### 8.4 Proposed Dark Theme Tokens & Verified WCAG 2.1 Contrast

| M3 Role | Existing (`Color.kt`) | Proposed | Foreground / Background Pair Verified | Computed Ratio | Status |
|---|---|---|---|---|---|
| `background` / `onBackground` | `#FFFFFF` / `#333333` | `#121111` / `#F4F0EF` | `#F4F0EF` on `#121111` | **16.66:1** | PASS (AAA) |
| `surface` / `onSurface` | `#231F20` / `#F8F8F8` | `#181717` / `#F4F0EF` | `#F4F0EF` on `#181717` | **15.81:1** | PASS (AAA) |
| `surfaceContainerLowest` | `#0E0E0E` | `#0E0D0D` | `onSurface` (`#F4F0EF`) on `#0E0D0D` | **17.16:1** | PASS (AAA) |
| `surfaceContainerLow` (cards/rows) | `#1C1B1B` | `#1D1B1C` | `onSurface` / `onSurfaceVariant` on `#1D1B1C` | **15.14:1 / 10.01:1** | PASS (AAA) |
| `surfaceContainer` (menus/nav) | `#201F1F` | `#231F20` | `onSurface` / `onSurfaceVariant` on `#231F20` | **14.40:1 / 9.52:1** | PASS (AAA) |
| `surfaceContainerHigh` (dialogs/search) | `#2A2A2A` | `#2D2A2B` | `onSurface` / `onSurfaceVariant` / `outline` on `#2D2A2B` | **12.56:1 / 8.30:1 / 4.51:1** | PASS (AA+) |
| `surfaceContainerHighest` (tracks) | `#FFFFFF` | `#383536` | `onSurface` / `onSurfaceVariant` / `outline` on `#383536` | **10.72:1 / 7.09:1 / 3.85:1** | PASS (AA+) |
| `surfaceVariant` / `onSurfaceVariant` | `#FFFFFF` / `#333333` | `#2B2829` / `#C9C5C4` | `#C9C5C4` on `#181717` / `#121111` | **10.45:1 / 11.01:1** | PASS (AAA) |
| `primary` / `onPrimary` | `#231F20` / `#FFFFFF` | `#E8E4E3` / `#1C1B1B` | `#1C1B1B` on `#E8E4E3`; `#E8E4E3` on `#181717` | **13.62:1 / 14.17:1** | PASS (AAA) |
| `primaryContainer` / `onPrimaryContainer` | `#231F20` / `#FFFFFF` | `#383536` / `#F4F0EF` | `#F4F0EF` on `#383536` | **10.72:1** | PASS (AAA) |
| `secondary` / `onSecondary` | `#C8C6C5` / `#313030` | `#CBC7C6` / `#231F20` | `#231F20` on `#CBC7C6`; `#CBC7C6` on `#231F20` | **9.72:1 / 9.72:1** | PASS (AAA) |
| `secondaryContainer` / `onSecondaryContainer` | `#F2F2F2` / `#231F20` | `#333031` / `#F4F0EF` | `#F4F0EF` & `primary` (`#E8E4E3`) on `#333031` (`ScanBanner`) | **11.54:1 / 10.35:1** | PASS (AAA) |
| `tertiary` / `onTertiary` (Read accent) | `#FFFFFF` / `#303030` | `#7AD896` / `#00391B` | `#00391B` on `#7AD896`; `#7AD896` on `#1D1B1C` | **7.55:1 / 9.86:1** | PASS (AAA) |
| `tertiaryContainer` / `onTertiaryContainer` | `#474646` / `#E5E2E1` | `#00522A` / `#A6F5BC` | `#A6F5BC` on `#00522A` (Granted pill) | **7.32:1** | PASS (AAA) |
| `error` / `onError` | `#FFB4AB` / `#690005` | `#FFB4AB` / `#690005` | `#690005` on `#FFB4AB`; `#FFB4AB` on `#121111` / `#181717` | **7.72:1 / 11.10:1 / 10.54:1** | PASS (AAA) |
| `errorContainer` / `onErrorContainer` | `#93000A` / `#FFDAD6` | `#93000A` / `#FFDAD6` | `#FFDAD6` on `#93000A` | **7.24:1** | PASS (AAA) |
| `outline` / `outlineVariant` | `#8E9192` / `#444748` | `#959090` / `#484546` | `outline` on `background` / `surfaceContainerHighest` | **5.99:1 / 3.85:1** | PASS (≥3:1) |
| `inverseSurface` / `inverseOnSurface` / `inversePrimary` | `#E5E2E1` / `#313030` / `#5F5E5E` | `#E5E2E1` / `#313030` / `#5F5E5E` | `#313030` & `#5F5E5E` on `#E5E2E1` (Snackbar) | **10.21:1 / 5.02:1** | PASS (AA+) |

### 8.5 Fixed Reader & Artwork Overlay Tokens (Both Themes — Composited Worst-Case Verified)

| Extension Token (`Color.kt`) | Value | Worst-Case Composited Surface | Computed Ratio | Status / Render Check |
|---|---|---|---|---|
| `comicPagePaper` | `#FFFFFF` | Behind transparent comic page bitmaps (`PageArtwork`) | N/A (paper) | Preserves original artwork untouched; **render check on transparent PNG comic page** |
| `viewerBackdrop` | `#000000` | Reader canvas (`ViewerScreen`, `ZoomablePage`) | N/A (canvas) | Matches `LightSystemBarIcons()` in both themes |
| `viewerBarSurface` / `viewerBarOnSurface` | `#E0141313` (88%) / `#F4F0EF` | Composited over `#FFFFFF` page / `#000000` page | **11.79:1 / 16.66:1** | PASS (AAA) — **render check over high-contrast busy comic pages** |
| `viewerThumbnailBorderSelected` | `#FFFFFF` | On `viewerBarSurface` composited over `#FFFFFF` | **13.35:1** | PASS (AAA) |
| `viewerPlaceholderSurface` / `viewerPlaceholderContent` | `#231F20` / `#D8D4D3` | Unloaded page/thumbnail cell | **11.08:1** | PASS (AAA) |
| `viewerErrorOnBlack` | `#FFB4AB` | On `viewerBackdrop` `#000000` | **12.37:1** | PASS (AAA) |
| `coverOverlayScrim` / `coverOverlayContent` | `#B8000000` (72%) / `#FFFFFF` | Composited over pure white cover `#FFFFFF` | **9.29:1** | PASS (AAA) — **render check over colourful covers** |
| `coverOverlayReadTint` | `#7AD896` | On `coverOverlayScrim` composited over `#FFFFFF` | **5.35:1** | PASS (AA) |

*Dynamic page-matched backdrop note (`T09`, `T10`):* When the user enables **"Match Page Background"** (default OFF = `#000000`), `viewerBarSurface` remains opaque-enough (`#E0141313`, 88%) to guarantee ≥**11.79:1** text contrast regardless of the sampled page edge colour, `PagePlaceholder`/`ViewerErrorText` keep their own opaque dark surfaces (`#231F20` / `#000000`), and `LightSystemBarIcons` adapts icon polarity (`useDarkIcons = isBackdropLight`) whenever overlay bars are hidden over a light sampled backdrop.

---

## 9. Adaptive Layouts

### 9.1 Breakpoints & Foldable Postures
All layout decisions read current app window bounds via Jetpack Window Size Classes and `FoldingFeature` — never device names, brands, or `isTablet` flags:
- **Width classes:** Compact (`< 600 dp`), Medium (`600–839 dp`), Expanded (`840–1199 dp`), Large (`1200–1599 dp`), Extra-Large (`≥ 1600 dp`).
- **Height classes:** Compact (`< 480 dp` — phone in landscape), Medium (`480–899 dp`), Expanded (`≥ 900 dp`).
- **Foldable postures (`FoldingFeature`):**
  - `Book` — half-opened with vertical fold (`Orientation.VERTICAL`, `isSeparating`).
  - `Tabletop` — half-opened with horizontal fold (`Orientation.HORIZONTAL`, `isSeparating`).
  - `Flat` — normal phone/tablet or fully unfolded foldable.

### 9.2 Shared Adaptive Mechanism (`:core`)
- **Dependencies added to `gradle/libs.versions.toml` and `:core` (`build.gradle.kts`) — OWNER-APPROVED (2026-12-25)** *(exact stable versions resolved against Compose BOM `2026.12.00` & Nav 3 `1.2.2` during T02; `T12` falls back to single-pane `ReadableWidthBox` if `adaptive-navigation3` conflicts)*:
  - `androidx.compose.material3.adaptive:adaptive` (provides `currentWindowAdaptiveInfo()`, `WindowAdaptiveInfo`, `Posture`, `HingeInfo`)
  - `androidx.compose.material3.adaptive:adaptive-navigation3` (provides Nav 3 `SupportingPaneSceneStrategy` for `:app` `NavDisplay.kt`)
  - `androidx.window:window` (transitive via `adaptive`, declared explicitly in catalog for `FoldingFeature` test fakes)
- **Shared primitives in `core/ui/adaptive/WindowAdaptiveLayout.kt`:**
  - `@Immutable data class ComiquetaWindowLayout(widthClass, heightClass, posture, hingeBoundsDp, hingeGapDp)`
  - `val LocalComiquetaWindowLayout = compositionLocalOf { ComiquetaWindowLayout.CompactPortrait }`
  - Provided once in `ComiquetaRoot.kt` via `currentWindowAdaptiveInfo()` + `LocalWindowInfo.current.containerSize`, overridable directly in `@Preview`s and Robolectric/instrumented tests!
- **Shared layout helper:** `ReadableWidthBox(maxWidth: Dp, ...)` in `core/ui/components/ReadableWidthBox.kt`.

### 9.3 Screen-by-Screen Adaptive Matrix & State Retention

| Screen | Compact (<600 dp) Portrait | Compact Height (<480 dp) Landscape | Medium (600–839 dp) | Expanded (840–1199 dp) | Large / XL (≥1200 dp) | Foldable Book / Tabletop |
|---|---|---|---|---|---|---|
| **Home** | **`HomeBottomAppBar` (360×56 cutout unchanged)** + collapsible `HomeTopBar` + 3-col grid / 1-col list | Start `HomeNavigationRail` (solves KI-TBD #22) + collapsible `HomeTopBar` + 4-col grid / 2-col list | Portrait: **`HomeBottomAppBar` (unchanged format)** · Landscape: `HomeNavigationRail` + 4-col grid / 680 dp list | Landscape: labeled `HomeNavigationRail` + 5-col grid / 2-col list *(portrait keeps `HomeBottomAppBar`)* | Landscape: labeled `HomeNavigationRail` + 6-col grid / 2-col list capped at `1200.dp` *(portrait keeps `HomeBottomAppBar`)* | Book: gutter keeps cards off vertical hinge; Tabletop: search/chips above fold, list below |
| **Statistics** | 1-col cards (`16.dp` pad), 2×3 KPI grid | 2-col cards, compact vertical spacing | Centered 1-col (`maxWidth = 640.dp`), 3×2 KPI grid | 2-col card grid (`maxWidth = 1040.dp`) | 2-col card grid capped at `1040.dp` | Book: 2 columns split across vertical hinge; Tabletop: smooth scroll clear of fold |
| **Viewer** | Full-screen artwork; dark overlay bars with cutout/bar insets | Full-screen artwork; compact `52.dp` thumbnails; horizontal cutout padding | Full-screen artwork; `720.dp` centered bottom scrubber | Full-screen artwork; `720.dp` scrubber; `840.dp` max webtoon width | Same as Expanded (never two-pane — artwork stays hero) | **Book:** double-page spread splits across `hingeGapDp`; **Tabletop:** artwork in upper pane, `ViewerBottomBar` docked in lower pane |
| **Settings** | 1-col grouped cards | 1-col centered (`680.dp`) | Centered 1-col (`maxWidth = 680.dp`) | Centered (`760.dp`) alone; **two-pane `SupportingPaneSceneStrategy`** when `Categories` is open | Same as Expanded (`maxWidth = 1200.dp` combined two-pane) | Book: `Settings` left pane / `Categories` right pane separated by hinge; dialogs clear of fold |
| **Categories** | 1-col cards + bottom-end FAB (`88.dp` list clearance) | Centered 1-col (`640.dp`) + FAB | Centered 1-col (`maxWidth = 640.dp`) | Supporting pane beside `Settings` (or centered `720.dp` if standalone) | Same as Expanded | Dialogs centered in active hinge-clear region |

- **State retention across rotation / fold / unfold / split-screen resize:** `HomeUIState.searchField` (`TextFieldState`), selected tab/category, `HomeLayoutViewModel.viewMode`, `ComicSectionState` (`rememberSaveable`), `ViewerViewModel` (`currentPage`, `zoomScale`, `isUiVisible`, `loadedPages`), `PageCurlState` (`rememberPageCurlState` keyed on `comicPath` + `isDoublePageMode`), `CategoriesUIState` (`newCategoryName`, `showDialog`, `categoryToDelete`), and `SettingsUIState` all survive configuration/size changes untouched.
- **Two-pane & sheet decisions:** `Settings` → `Categories` uses Nav 3 `SupportingPaneSceneStrategy` with zero ViewModel/Contract changes (`NavigationViewModel` back stack stays identical; Back pops `Categories`; narrowing shows only `Categories`). `Home` → `Viewer` stays single-pane full-screen (comic artwork must never be compressed). `ViewerOptionsSheet` adapts as a standard `ModalBottomSheet` on Compact/Medium and caps sheet width at `maxWidth = 420.dp` on Expanded+.
- **Validation note (owner-delegated strategy, 2026-12-25):** Static previews verify bounds at 360/411/600/673/800/840/1200/1333 dp. Foldable **Book & Tabletop** posture checks are run primarily as automated Robolectric tests with synthetic `ComiquetaWindowLayout` states (`T13`), plus an optional foldable AVD pass during `T14` (explicitly reported as skipped/pending if no foldable AVD is available).

---

## 10. Preview Coverage, Missing States and Device Matrix

### 10.1 Stricter-Standard Reconciliation
- `PREVIEW_STANDARD.md` §1 mandates exact Moto G100 (`spec:width=1080px,height=2520px,dpi=420`) and Galaxy Tab A7 (`spec:width=1200px,height=2000px,dpi=240`) specs, Light mandatory / Dark optional, inside `// region Previews` in the owning file.
- Part 1 `PREVIEWS - HOW` is **stricter**: requires **both Light and Dark** for every changed screen/dialog/sheet/widget in every state, plus **Phone Landscape**, **Unfolded Foldable** (`Devices.FOLDABLE`), **Tablet Landscape**, **200% font scale**, **long text**, and **constrained height**.
- **Resolved standard (strictest of both):** Retain Moto G100 Phone Portrait and Galaxy Tab A7 Tablet Portrait **verbatim** (`PREVIEW_STANDARD.md` §1) AND add Phone Landscape (`spec:width=2520px,height=1080px,dpi=420`), Unfolded Foldable (`Devices.FOLDABLE`), Tablet Landscape (`spec:width=2000px,height=1200px,dpi=240`), Dark mode (`UI_MODE_NIGHT_YES`), and `fontScale = 2.0f` via shared annotations in `core/ui/preview/ComiquetaPreviews.kt`. Dialog/overlay previews wrap content in a scrim `Box` (`PREVIEW_STANDARD.md` §8). No remote URLs (`placehold.co` removed from `HomeScreenPreviews.kt:36-57` and `ComicsContent.kt:261-267`).
- *Note on `HomeScreenPreviews.kt` / `HomeScreenStatePreviews.kt`:* Keeping them split avoids breaching the 625-line hard file-size cap (`AI_BEHAVIOR.md` §9) on `HomeScreenContent.kt`; all other files keep `// region Previews` inline.

### 10.2 Current Gaps & Target Matrix

| Component / Screen | Existing Previews & Gaps Found | Target States & Matrix Added |
|---|---|---|
| `HomeScreen` (`HomeScreenPreviews.kt`, `HomeScreenStatePreviews.kt`) | Has Grid/List/Loading/Empty/Scanning/ScanFinished (Light+Dark Phone, Light Tablet); **missing** Tablet Dark, Phone Landscape, Foldable, 200% font, Search-Empty, Error snackbar, Pull-to-Refresh active, Empty Read/New/Favorites tabs; uses remote `placehold.co` URLs! | All 10 states (incl. `isRefreshing = true`) × Light/Dark × Phone Portrait, Phone Landscape, Foldable, Tablet Portrait, Tablet Landscape + 200% font + synthetic covers. |
| `StatisticsScreen` & `StatisticsContent` | Has Loading/Empty/Error/Data (Light Phone+Tablet); **missing** Dark, Landscape, Foldable, 200% font. | Loading, Empty, Error (with Retry CTA), Data (long author names) × full matrix. |
| `ViewerScreen` & `ViewerBars` & `ViewerOptionsSheet` & `ViewerBody` & `ThumbnailNavBar` & `WebtoonContent` & `ZoomablePage` | `ViewerScreen.kt:183-256` uses forbidden `@PreviewScreenSizes` + inline FQNs; `ViewerBars`/`ViewerBody`/`ThumbnailNavBar`/`WebtoonContent` missing Dark, Error, Landscape, Foldable, Tabletop/Book posture, dynamic backdrop; `PageArtwork` has **0 previews**. | Controls Visible, Immersive, `ViewerOptionsSheet` open (over scrim), Dynamic Backdrop (light page vs dark page), Double-Page Spread (Flat + Book), Webtoon, Tabletop, Loading, Error, Empty — synthetic `ImageBitmap` pages, full matrix. |
| `CategoriesScreen`, `CategoriesContent`, `CategoryEditDialog`, `CategoryDeleteDialog` | Missing Loading/Error on `CategoriesScreenContent`, missing inline `dialogError` preview, missing scrim wrapper on dialogs (`PREVIEW_STANDARD.md` §8), missing Landscape/Foldable/200% font/long category name. | Data (long name), Empty, Loading, Error (with Retry CTA), Deleting, Edit Dialog (Add, Edit, Saving, Inline Error over scrim), Delete Dialog (over scrim) × full matrix. |
| `SettingsScreen` & section files & `SettingsConfirmationDialog` | Missing `AppearanceSection` (`System`/`Light`/`Dark`), missing "Match Page Background" row in `ViewerSettingsSection`, missing Dark on `MonitoredFoldersSection`, `PermissionsSection`, `SettingsActionSections`, `ViewerSettingsSection`, `SettingsConfirmationDialog`; missing UMP Privacy Card visible state; missing scrim on confirmation dialog; missing Landscape/Foldable/200% font. | With Data (+ UMP Privacy), `AppearanceSection` (`System`/`Light`/`Dark`), Empty, Loading, Confirm Dialog (Destructive Clear/Remove & Standard Rescan over scrim), all section states × full matrix. |
| Shared widgets (`HomeTopBar`, `HomeBottomAppBar`, `HomeNavigationRail`, `ComicSearchField`, `CategoriesSection`, `SectionHeader`, `ComicCoverItem`, `ComicListItem`, `ComicMenu`, `ComicCategoryDialog`, `EmptyStateContent`, `ScanBanner`, `ComiquetaStateView`, `ComiquetaConfirmDialog`) | `EmptyStateContent` previews mislocated in `HomeBottomAppBar.kt:267-297`; `ComicCoverItem` missing In-Progress & Read & Missing-Art states; `ComicSearchField`/`HomeTopBar`/`ScanBanner` missing Dark; `ComicCategoryDialog` missing scrim. | Complete state coverage in owning file `// region Previews` × Light/Dark × Phone/Tablet/Landscape/Foldable + 200% font. |

---

## 11. Tasks — Ordered and Independently Applicable

Each task leaves the build green, passes existing tests, and respects the 600-line file-size target (`AI_BEHAVIOR.md` §9).

### T01 — Theme, Colour Tokens, Typography, Dimens, Semantic Contrast & `AppThemeMode` Persistence Foundation
- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` — Fixes the inverted Light/Dark colour architecture across every module while safeguarding `PageArtwork` paper and wiring `AppThemeMode` DataStore persistence cleanly into `ComiquetaRoot`.
- **Fallback:** `Grok 4.7` — Same T1 tier from xAI for whole-palette semantic token design, theme-mode state wiring, and invariant preservation.
- **Fallback notes:** Read `ComiquetaColorSchemeContrastTest.kt` and `SettingsScreenContrastTest.kt` before editing; keep `ComiquetaLightColors` / `ComiquetaDarkColors` public symbols compatible until consumer tasks clean up deprecated aliases; use `enum class AppThemeMode` (`enum-vs-sealed`).
- **Dependencies:** None.
- **Exact files:**
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Color.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Typo.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Dimen.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Shapes.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/ComiquetaTheme.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/domain/model/AppThemeMode.kt` (new `enum class AppThemeMode { SYSTEM, LIGHT, DARK }`)
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/domain/repository/IAppPreferencesRepository.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/data/preferences/UserPreferencesKeys.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/data/preferences/PreferencesKeys.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/data/preferences/AppPreferencesRepository.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/PageArtwork.kt` (L25 safety switch to `comicPagePaper`)
  - `app/src/main/java/dev/diegoflassa/comiqueta/ComiquetaRoot.kt`
  - `core/src/test/java/dev/diegoflassa/comiqueta/core/theme/ComiquetaColorSchemeContrastTest.kt`
- **Audit rows carried out:** §6 #1, #2, #4, #5; §8.3–§8.5.
- **Behaviour change:**
  - **Today → after:** App always follows OS dark/light mode → adds `AppThemeMode` (`SYSTEM` / `LIGHT` / `DARK`, default `SYSTEM`) persisted via DataStore (`UserPreferencesKeys` + `PreferencesKeys` + `AppPreferencesRepository`) and observed in `ComiquetaRoot` to drive `ComiquetaThemeContent(darkTheme = ...)`. (UI selector added in `T12`.)
  - **User gain:** Enables explicit Light/Dark override independent of system theme without recreating activity navigation state.
  - **Pinning test:** DataStore round-trip + fallback unit test for `AppThemeMode` (invalid/absent stored string maps to `SYSTEM`) in `T13`.
- **Before → After:**
  - Replace inverted `backgroundLight = #231F20` / `backgroundDark = #FFFFFF` with Section 8.3 & 8.4 tokens (`backgroundLight = #F7F5F4`, `primaryLight = #231F20`, `backgroundDark = #121111`, `primaryDark = #E8E4E3`, emerald `tertiary` for Read states, full tonal `surfaceContainer*` ladders).
  - Add fixed reader/overlay extension tokens (`comicPagePaper = #FFFFFF`, `viewerBackdrop = #000000`, `viewerBarSurface = #E0141313`, `viewerBarOnSurface = #F4F0EF`, `viewerThumbnailBorderSelected = #FFFFFF`, `viewerPlaceholderSurface = #231F20`, `viewerPlaceholderContent = #D8D4D3`, `viewerErrorOnBlack = #FFB4AB`, `coverOverlayScrim = #B8000000`, `coverOverlayContent = #FFFFFF`, `coverOverlayReadTint = #7AD896`).
  - Re-point legacy custom extensions to the new high-contrast roles so existing screens remain readable immediately after T01 before T05–T12 migrate them.
  - Align `Typo.kt` custom styles to `robotoFontFamily` and add standard M3 card/cover/search shapes in `Shapes.kt` (keeping `bottomBarShape` untouched).
  - Switch `PageArtwork.kt:25` from `surfaceVariant` to `comicPagePaper` immediately so Dark mode never greys out transparent comic pages between T01 and T10.
- **Invariants & risks:** `DownloadableFontWeightsTest`, `BottomBarShapeTest`, `ComiquetaColorSchemeContrastTest`, `SettingsScreenContrastTest`, `SectionHeaderContrastTest`, `ComicMenuContrastTest`, `ViewerTopBarContrastTest`, and `ComiquetaRootBackTest` must all stay green.
- **Tests & acceptance criteria:** Extend `ComiquetaColorSchemeContrastTest` to assert every pair in §8.3–§8.5 (text ≥ 4.5:1, icons/outlines ≥ 3.0:1, overlays composited over `#FFFFFF` and `#000000`). `:core:testDebugUnitTest` passes 100%.

### T02 — Shared Adaptive Layout, Foldable Posture Mechanism & Preview Annotations
- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` — Resolves exact compatible `material3-adaptive`, `adaptive-navigation3`, and `androidx.window:window` versions against Compose BOM `2026.12.00` and Nav 3 `1.2.2`, and establishes the shared posture API.
- **Fallback:** `GPT-6.1 Sol · Think ON · Effort Extra High` — Same T1 tier from OpenAI for Gradle version alignment and WindowManager `FoldingFeature` classification.
- **Fallback notes:** Check `gradle/libs.versions.toml` and `build-logic`; keep `detektDomainBoundary` clean (adaptive code lives strictly in `core/ui/adaptive/`, never `core/domain/`).
- **Dependencies:** None.
- **Exact files:**
  - `gradle/libs.versions.toml`
  - `core/build.gradle.kts`
  - `app/build.gradle.kts`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/adaptive/WindowAdaptiveLayout.kt` (new)
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/preview/ComiquetaPreviews.kt` (new)
  - `app/src/main/java/dev/diegoflassa/comiqueta/ComiquetaRoot.kt`
  - `core/src/test/java/dev/diegoflassa/comiqueta/core/ui/adaptive/WindowAdaptiveLayoutTest.kt` (new)
- **Audit rows carried out:** §6 #2, #8, #9; §9.1–§9.2; §10.1.
- **Before → After:** Add owner-approved `androidx.compose.material3.adaptive:adaptive` (+ `adaptive-navigation3` for `:app`) and `androidx.window:window` to version catalog (verifying exact stable compatibility against Compose BOM `2026.12.00` & Nav 3 `1.2.2`). Implement `ComiquetaWindowLayout` (width classes Compact/Medium/Expanded/Large/XL; height classes Compact/Medium/Expanded; posture `Flat`/`Book`/`Tabletop` + `hingeGapDp` + `hingeBoundsDp`) and `LocalComiquetaWindowLayout`, provided in `ComiquetaRoot`. Add `@ComiquetaScreenPreviews` / `@ComiquetaWidgetPreviews` / `@ComiquetaFontScalePreview` combining `PREVIEW_STANDARD.md` §1 specs + Part 1 stricter form factors.
- **Invariants & risks:** Zero behavioural change in `ComiquetaRootBackTest`; `LocalComiquetaWindowLayout` defaults safely in previews/tests without requiring a live WindowManager.
- **Tests & acceptance criteria:** Unit tests verify width/height breakpoint boundaries (`599/600`, `839/840`, `1199/1200`, `1599/1600`, `479/480`, `899/900`) and Book/Tabletop hinge mapping. `:core:testDebugUnitTest` & `:app:testDebugUnitTest` pass.

### T03 — Shared Core UI Patterns (State Views with Retry, Confirm Dialog, Readable Width Container)
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Stateless M3 components with exact signatures, tokens, and test-tag rules specified.
- **Fallback:** `Gemini 3.2 Pro High` — Same T2 tier from Google for stateless Compose component authoring.
- **Fallback notes:** Follow `INSTRUMENTED_TEST_STANDARD.md` §2.2 (accept `modifier: Modifier = Modifier`, never hardcode `testTag` inside `:core` widgets) and `PREVIEW_STANDARD.md`.
- **Dependencies:** T01, T02.
- **Exact files:**
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/components/ComiquetaStateView.kt` (new)
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/components/ComiquetaConfirmDialog.kt` (new)
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/components/ReadableWidthBox.kt` (new)
- **Audit rows carried out:** §6 #10; §7.
- **Before → After:** Create reusable `ComiquetaStateView` (icon, title, message, optional action/Retry button slot via `actionLabel` + `onAction`, scrollable at 200% font scale), `ComiquetaConfirmDialog` (`AlertDialog` with `TextButton` dismiss and `Button` confirm, `isDestructive` switches confirm to `error`/`onError`, optional tag modifiers), and `ReadableWidthBox` (centers content within `maxWidth`). Each carries `@Preview`s in `// region Previews` (Light + Dark, Phone + Tablet, scrim for dialog).
- **Invariants & risks:** Zero domain/data imports; strictly `@Immutable` parameters.
- **Tests & acceptance criteria:** Compiles cleanly across modules; previews cover default, retry CTA, long-text, destructive, and non-destructive states.

### T04 — Localized Accessibility & UI String Resources Sweep
- **Recommended:** `Claude Haiku 5.5 · Think ON · Effort Extra High` — Pure mechanical XML additions and placeholder replacements across all 4 declared locales.
- **Fallback:** `Gemini 3.8 Flash High` — Same T3 tier from Google for exact multi-locale string key sweeps.
- **Fallback notes:** Declare every key in `values`, `values-de`, `values-es`, `values-pt-rBR` (and `values-pt` in `:core` where present); follow `<module>_<package>_<role>` naming (`UI_RULES.md` §10).
- **Dependencies:** T03.
- **Exact files:**
  - `core/src/main/res/values{,-de,-es,-pt,-pt-rBR}/strings.xml` (shared `core_action_retry`)
  - `feature-home/src/main/res/values{,-de,-es,-pt-rBR}/strings_widgets.xml` (add `home_widgets_clear_search_desc`)
  - `feature-home/src/main/res/values{,-de,-es,-pt-rBR}/strings.xml` (replace `"Collapse home"`/`"Expand home"` at L40-41 with `"Collapse %1$s"`/`"Expand %1$s"`)
  - `feature-viewer/src/main/res/values{,-de,-es,-pt-rBR}/strings_components.xml` (add `viewer_components_previous_page_desc`, `viewer_components_next_page_desc`, `viewer_components_page_slider_desc`, `viewer_components_options_desc`, `viewer_components_options_title`)
  - `feature-viewer/src/main/res/values{,-de,-es,-pt-rBR}/strings.xml` (replace placeholder `"No title"`/`"No subtitle"` at L3-4 with real empty-viewer copy)
  - `feature-settings/src/main/res/values{,-de,-es,-pt-rBR}/strings.xml` (add `settings_appearance_title`, `settings_theme_system`, `settings_theme_light`, `settings_theme_dark`, `settings_dynamic_background_title`, `settings_dynamic_background_subtitle`)
- **Audit rows carried out:** §5.1 (`ComicSearchField`, `SectionHeader`), §5.2–§5.5 (Retry), §5.3 (`ViewerBottomBar`, `ViewerOptionsSheet`, `NoComicMessage`), §5.4 (`appearanceSection`, dynamic backdrop toggle).
- **Behaviour change:**
  - **Today → after:** Viewer empty state shows `"No title"`/`"No subtitle"` and Home section headers say `"Collapse home"`/`"Expand home"` → replaced with accurate localized empty-viewer copy and parameterized `"Collapse %1$s"`/`"Expand %1$s"` across all 4 locales.
  - **User gain:** Clearer visible copy and accurate TalkBack announcements for every shelf.
  - **Pinning test:** Locale parity lint check (`MissingTranslation` = 0) + TalkBack `contentDescription` assertion in `T13`.
- **Invariants & risks:** Zero missing translation keys across any declared locale folder.
- **Tests & acceptance criteria:** Every new/updated key exists in all locale folders; `./gradlew lint` reports 0 `MissingTranslation` warnings.

### T05 — Home Navigation Chrome: Adaptive Bottom Bar / Rail & Collapsible Top Bar
- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` — Must harmonize owner-mandated portrait `HomeBottomAppBar` (360×56 cutout format unchanged), KI-TBD #22 landscape `NavigationRail`, KI-09 guards, and `BannerAdView` inset ownership without breaking existing geometry tests.
- **Fallback:** `Grok 4.7` — Same T1 tier from xAI for inset-sensitive adaptive navigation chrome.
- **Fallback notes:** Read `KI-06-HOME-BOTTOM-BAR.md`, `HomeBottomAppBarTest.kt`, and `HomeBottomAppBarLandscapeTest.kt` before editing; do NOT alter `HomeBottomBarGeometry` math or hide `HomeBottomAppBar` on any portrait window (`height >= width`).
- **Dependencies:** T01, T02, T04.
- **Exact files:**
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/HomeTopBar.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/HomeBottomAppBar.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/BottomNavItem.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/HomeNavigationRail.kt` (new)
  - `feature-ads/src/main/java/dev/diegoflassa/comiqueta/ads/BannerAdView.kt` (backdrop token only, L59)
- **Audit rows carried out:** §5.1 (`HomeTopBar`, `HomeBottomAppBar`, `BannerAdView`); §6 #11, #12, #13, #30.
- **Before → After:**
  - `HomeTopBar`: accept optional `scrollBehavior: TopAppBarScrollBehavior? = null`, use `titleLarge` Medium, `onSurface` icons, cutout-safe insets.
  - `BottomNavItem` & `HomeBottomAppBar`: replace low-contrast unselected `#BCBCBC` with `onSurfaceVariant` (**8.86:1** Light / **10.45:1** Dark), add subtle `primaryContainer` active indicator pill, remove mislocated `EmptyStateContent` previews (moved in T06).
  - Create `HomeNavigationRail`: start-edge M3 `NavigationRail` with Add Folder FAB header (`HomeBottomAppBarTestTags.ACTION`, guarded by `isAddFolderInFlight`) and the 4 `BottomNavItems` (`HOME`, `READ`, `NEW`, `FAVORITES`, same `HomeBottomAppBarTestTags.*` & `BounceGuard`), compact icon+label on phone/compact-height landscape, labeled rail on expanded+ landscape.
  - `BannerAdView.kt:59`: use `surfaceContainerLow` backdrop to blend seamlessly with navigation bar chrome.
- **Adaptive layouts implemented:** ALL portrait windows (`windowHeight >= windowWidth` — phone, foldable portrait, tablet portrait) → `HomeBottomAppBar` (360×56 cutout format unchanged); ALL landscape windows (`windowWidth > windowHeight`) → `HomeNavigationRail`.
- **Tests & acceptance criteria:** Existing `HomeBottomBarGeometryTest`, `HomeBottomAppBarLandscapeTest`, `HomeBottomAppBarInsetsTest`, `HomeScreenGuardTest`, `HomeWidgetGuardTest`, `BannerAdViewSizeTest` remain green; new previews for `HomeTopBar`, `HomeBottomAppBar`, `BottomNavItem`, `HomeNavigationRail`.

### T06 — Home Discovery & Library Widgets
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Every widget's visual overhaul, M3 base component, test tag, and existing intent is fully specified.
- **Fallback:** `Gemini 3.2 Pro High` — Same T2 tier from Google for specified Compose widget refactors.
- **Fallback notes:** Preserve `ComicSearchFieldTest`, `ComicListItemTest`, `ComicMenuTest`, `ComicMenuContrastTest`, `SectionHeaderTest`, `SectionHeaderContrastTest`, `ScanBannerResultTest`, `ReadBadgeTest`, and KI-10 `TextFieldState` rules.
- **Dependencies:** T01, T03, T04.
- **Exact files:**
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/ComicSearchField.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/CategoriesSection.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/SectionHeader.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/HorizontalComicsRow.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/ComicCoverItem.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/ComicListItem.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/ComicMenu.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/ComicCategoryDialog.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/EmptyStateContent.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/ScanBanner.kt`
- **Audit rows carried out:** §5.1 (`ComicSearchField` through `EmptyStateContent`); §6 #14–#23.
- **Before → After:** Apply every row from §5.1 element table (pill search with existing `ClearSearch` icon & `ImeAction.Search`; scrollable `FilterChip` categories; merged `SectionHeader` passing section title into `"Collapse %1$s"`/`"Expand %1$s"` + `SingleChoiceSegmentedButtonRow`; adaptive `HorizontalComicsRow`; width-filling `ComicCoverItem` with 2-line title caption & `coverOverlayScrim` badges; `surfaceContainerLow` `ComicListItem` with 2-line title & `onSurfaceVariant` position; clean `ComicMenu`; compact bottom-sheet / medium+ dialog `ComicCategoryDialog`; `ComiquetaStateView`-backed `EmptyStateContent` with inline previews; centered `maxWidth = 600.dp` `ScanBanner`). Remove `.scaled()` usage from all 10 files.
- **Tests & acceptance criteria:** All `:feature-home` widget unit/Robolectric tests pass; every modified file has complete Light + Dark previews in `// region Previews`.

### T07 — Home Screen Adaptive Composition, Grid/List Reflow, Pull-to-Refresh & Previews
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Straightforward assembly of T05 chrome and T06 widgets into `HomeScreenContent`/`ComicsContent` plus non-destructive `isRefreshing` + `RefreshLibrary` MVI wiring.
- **Fallback:** `Grok 4.5` — Same T2 tier from xAI for specified MVI refresh state and adaptive screen wiring.
- **Fallback notes:** Preserve `LocalAdConsentState` banner gating (`HomeScreenAdBannerTest`), `HomeScreenTestTags`, `ComicsContentFoldTest`, `ComicsContentGridTest`, `ComicsContentSectionsTest`, and KI-10 `searchField` draft rules.
- **Dependencies:** T02, T05, T06.
- **Exact files:**
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/home/HomeScreenContract.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/home/HomeViewModel.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/home/HomeScreenContent.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/ComicsContent.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/home/HomeScreenPreviews.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/home/HomeScreenStatePreviews.kt`
- **Audit rows carried out:** §5.1 (full screen layout, `PullToRefreshBox`, adaptive reflow); §9.3 (Home); §10.2 (Home previews).
- **Behaviour change:**
  - **Today → after:** `HomeViewModel.kt:308` sets `isLoading = true`, replacing the comic list with a full-screen spinner on reload; no pull-to-refresh gesture exists → adds `HomeUIState.isRefreshing: Boolean = false` and `HomeIntent.RefreshLibrary` wired to M3 `PullToRefreshBox` so refreshing runs non-destructively (keeping loaded comics, scroll position, and `searchField` draft intact) and clears `isRefreshing` in a `finally` block (re-throwing `CancellationException`).
  - **User gain:** Standard pull-down library refresh without losing scroll position or wiping an active search draft.
  - **Pinning test:** `HomeViewModel` refresh test verifying `isRefreshing` toggles true → false without flipping `isLoading = true` or clearing `searchField` + Compose `PullToRefreshBox` test (`T13`).
- **Before → After:** Wire `TopAppBarDefaults.enterAlwaysScrollBehavior()` + `nestedScroll`; render `HomeBottomAppBar` (format unchanged) on ALL portrait windows and `Row { HomeNavigationRail + Scaffold }` on ALL landscape windows; dock `BannerAdView` cleanly below content pane with `navigationBarInsets` handoff preserved; apply adaptive column counts (3/4/5/6 grid, 1/2 list) + Book hinge gutter + Tabletop spacing; replace `placehold.co` URLs with local placeholder covers; add full state × theme × device previews (incl. `isRefreshing = true` and Phone Landscape 960×411 dp).
- **Tests & acceptance criteria:** All `:feature-home:testDebugUnitTest` suites pass; Phone Landscape preview/test confirms comic items are visible without scrolling.

### T08 — Collection Statistics Screen Visual, Adaptive & Retry Recovery Overhaul
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Well-specified single-screen visual & adaptive overhaul plus public `retry()` recovery method.
- **Fallback:** `Gemini 3.2 Pro High` — Same T2 tier from Google for single-screen M3 layout, retry wiring, and preview upgrades.
- **Fallback notes:** Preserve `StatisticsScreenTestTags`, `StatisticsScreenGuardTest`, and `StatisticsScreenInstrumentedTest`. Cancel any prior `loadJob` before re-subscribing in `loadStats()`.
- **Dependencies:** T01, T02, T03, T04.
- **Exact files:**
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/stats/StatisticsViewModel.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/stats/StatisticsScreen.kt`
  - `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/StatisticsContent.kt`
- **Audit rows carried out:** §5.2 (all rows); §6 #24; §9.3 (Statistics); §10.2 (Statistics previews).
- **Behaviour change:**
  - **Today → after:** `StatisticsViewModel.kt:33` keeps `loadStats()` private with no retry action, forcing users to navigate back and reopen on error → exposes public `retry()` (cancels prior `loadJob`, sets `StatisticsUIState.Loading`, re-collects `getCollectionStatsUseCase()`), wired to `ComiquetaStateView`'s `"Retry"` button (`core_action_retry`).
  - **User gain:** 1-tap error recovery in place without leaving Collection Statistics.
  - **Pinning test:** `StatisticsViewModel` retry test confirming prior job cancellation and recovery from `Error` → `Success` (`T13`).
- **Before → After:** Fix `TopAppBar` scroll behavior; render `Error` via `ComiquetaStateView` with Retry; rebuild `StatisticsContent` with `surfaceContainerLow` cards, hero KPI grid (`SummarySection`), visual format proportion bars (`FormatsSection`), 12 dp value gaps (`LastScanSection`, `TopAuthorsSection`), adaptive 1-col (`640.dp` max) → 2-col (`1040.dp` max, Book hinge-split) grid, bottom nav-bar `contentPadding`, remove `.scaled()`, add complete Light + Dark + multi-device previews.
- **Tests & acceptance criteria:** `StatisticsScreenGuardTest` passes; new contrast, retry & layout tests confirm ≥4.5:1 on all titles/values/errors in both themes.

### T09 — Dynamic Page-Matched Viewer Backdrop Pipeline (`PageEdgeColorExtractor` & Preference Persistence)
- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` — Designs bounded off-main-thread bitmap edge sampling (zero leaks/mutations), LRU caching, DataStore persistence, and luminance-safe system-bar polarity flag.
- **Fallback:** `Grok 4.7` — Same T1 tier from xAI for coroutine/bitmap safety, preference propagation, and contrast-safe colour extraction.
- **Fallback notes:** Never recycle or mutate decoded display `Bitmap`s; rethrow `CancellationException`; cap sampled strip pixels so extraction costs <2 ms and minimal heap; default `isDynamicBackgroundEnabled = false`.
- **Dependencies:** T01.
- **Exact files:**
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/domain/model/ViewerPreferences.kt` (add `isDynamicBackgroundEnabled: Boolean = false` + `ViewerPreferenceUpdate.DynamicBackground`)
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/data/preferences/UserPreferencesKeys.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/data/preferences/PreferencesKeys.kt`
  - `core/src/main/java/dev/diegoflassa/comiqueta/core/data/preferences/ViewerPreferencesRepository.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/PageEdgeColorExtractor.kt` (new)
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/ViewerContract.kt` (or existing `ViewerUIState`/`ViewerIntent` file — add `isDynamicBackgroundEnabled`, `dynamicBackdropColor: Color?`, `isDynamicBackdropLight: Boolean`, plus viewer preference update intent)
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/ViewerViewModel.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/SettingsContract.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/SettingsViewModel.kt`
- **Audit rows carried out:** §5.3 (backdrop), §5.4 (`viewerSettingsSection`), §6 #29, #33; §8.5 (dynamic backdrop contrast note).
- **Behaviour change:**
  - **Today → after:** Viewer canvas is always static `#000000` with no preference to adapt to artwork → adds toggleable `isDynamicBackgroundEnabled` preference (default `false`) persisted in DataStore via `ViewerPreferencesRepository`; when enabled, `PageEdgeColorExtractor` samples the current page's border pixels on `Dispatchers.Default`, caches `(comicPath, pageIndex) → BackdropSample(argb, isLight)` in a small bounded LRU cache, and updates `ViewerUIState`. When disabled, extraction does not run and backdrop stays `#000000`.
  - **User gain:** Owner-requested optional page-matched reading ambience with zero impact for users who prefer pure black letterboxing.
  - **Pinning test:** Unit tests for `PageEdgeColorExtractor` (white edge → light, black edge → dark, neutral fallback on empty/null bitmap, LRU hit/eviction) and `ViewerPreferencesRepository` round-trip (`T13`).
- **Invariants & risks:** Re-check `CancellationException` propagation; `ViewerViewModel` logs extraction failures cleanly via `TimberLogger` (no silent catch); `UpdateViewerPreferenceUseCase` reused by both Settings and Viewer (`T10`).
- **Tests & acceptance criteria:** `:core:testDebugUnitTest`, `:feature-viewer:testDebugUnitTest`, and `:feature-settings:testDebugUnitTest` pass.

### T10 — Comic Viewer Overlay Chrome, `ViewerOptionsSheet`, Dynamic Backdrop, Placeholders & Foldable Polish
- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` — High regression sensitivity around viewer gesture locks (KI-01/KI-02), webtoon position tracking (KI-08), adaptive system-bar icons, cutout insets, and foldable Book/Tabletop layouts.
- **Fallback:** `Grok 4.7` — Same T1 tier from xAI for gesture-safe overlay, in-place options sheet, and foldable reader layout work.
- **Fallback notes:** Read `KI-01-VIEWER-PINCH-ZOOM-FIX.md`, `KI-08-READING-PROGRESS.md`, `WebtoonContentTest.kt`, and `ViewerTopBarContrastTest.kt` before editing; do NOT touch `PageTransform.kt`, `PageZoom.kt`, or `pageFlip/*`.
- **Dependencies:** T01, T02, T03, T04, T09.
- **Exact files:**
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/ViewerScreen.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/ViewerBars.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/ViewerOptionsSheet.kt` (new)
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/ThumbnailNavBar.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/ViewerBody.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/PageArtwork.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/WebtoonContent.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/LightSystemBarIcons.kt`
  - `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/ZoomablePage.kt` (token + Book hinge gutter passthrough only)
- **Audit rows carried out:** §5.3 (all rows); §6 #25, #26, #27, #32; §9.3 (Viewer); §10.2 (Viewer previews).
- **Behaviour change:**
  - **Today → after:** Changing reading mode requires exiting the comic to Settings (6+ taps), and the canvas is always `#000000` → adds `Icons.Outlined.Tune` button in `ViewerTopBar` (behind `BounceGuard`) opening **`ViewerOptionsSheet`** (`ModalBottomSheet`, `maxWidth = 420.dp` on Expanded+) with toggles for Webtoon Mode, Double Page View, Match Page Background, and Page-Flip Sound via `UpdateViewerPreferenceUseCase`; animates canvas backdrop when `isDynamicBackgroundEnabled` is true and sets `LightSystemBarIcons(useDarkIcons = !isUiVisible && isDynamicBackdropLight)`.
  - **User gain:** Switch reading modes in 2 taps in place without leaving the comic; seamless optional page-matched backdrop with legible system bars.
  - **Pinning test:** `ViewerOptionsSheet` toggle dispatch test + dynamic backdrop polarity test in `ViewerOverhaulTest` (`T13`).
- **Before → After:**
  - Unify `ViewerTopBar` and `ViewerBottomBar` on `viewerBarSurface`/`viewerBarOnSurface`, extend bar backgrounds behind status/nav bars while padding content for `statusBars` / `navigationBars` / `displayCutout`, add title ellipsis, add `Slider` + Prev/Next buttons wired to existing `GoToPage`/`NavigatePreviousPage`/`NavigateNextPage`.
  - Fix `ThumbnailNavBar` selected border (`viewerThumbnailBorderSelected` = `#FFFFFF`), unloaded cell contrast, and stable `LazyRow` keys.
  - Fix `ViewerErrorText` (`viewerErrorOnBlack` card), `NoComicMessage` (`#F4F0EF` with localized T04 strings), `PagePlaceholder` & `WebtoonPageItem` (`viewerPlaceholderSurface`/`viewerPlaceholderContent`).
  - Keep `PageArtwork` paper locked to `comicPagePaper` (`#FFFFFF`), add `hingeGapDp` spread separation in Book posture, dock `ViewerBottomBar` in lower hinge pane in Tabletop posture, cap `WebtoonContent` width to `840.dp` on Expanded+.
  - Replace forbidden `@PreviewScreenSizes` + inline FQNs in `ViewerScreen.kt` with compliant `@ComiquetaScreenPreviews` and synthetic `ImageBitmap` pages.
- **Tests & acceptance criteria:** All existing `:feature-viewer:testDebugUnitTest` suites (`ViewerScreenGuardTest`, `ViewerScreenResumeTest`, `ViewerScreenSystemBarsTest`, `ViewerTopBarContrastTest`, `WebtoonContentTest`, `ZoomablePageBackgroundTest`, `PageTransformTest`) remain green.

### T11 — Categories Screen & Dialogs Visual, Adaptive, Inline Validation & Retry Overhaul
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Specified M3 list/dialog/IME overhaul, inline `dialogError` validation, Retry wiring, and exact `%1$s` format-arg accessibility fix.
- **Fallback:** `Gemini 3.2 Pro High` — Same T2 tier from Google for CRUD list, validation state, and dialog UI polish.
- **Fallback notes:** Preserve `CategoriesScreenTestTags`, `CategoriesScreenGuardTest`, and `CategoryDeleteQuestionTest`; keep `isSaving`/`isDeleting` bindings exact.
- **Dependencies:** T01, T02, T03, T04.
- **Exact files:**
  - `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesContract.kt` (or existing UIState file — add `dialogError: String? = null`)
  - `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesViewModel.kt` (L173-179 sets `dialogError` instead of `ShowToast`; clears `dialogError` on `SetNewCategoryName` / `DismissDialog`)
  - `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesScreen.kt`
  - `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/components/CategoriesContent.kt`
  - `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/components/CategoryEditDialog.kt`
  - `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/ui/components/CategoryDeleteDialog.kt`
- **Audit rows carried out:** §5.5 (all rows); §6 #28; §9.3 (Categories); §10.2 (Categories previews).
- **Behaviour change:**
  - **Today → after:** Validation refusals (blank/reserved/duplicate name) emit a transient `CategoriesEffect.ShowToast` (`CategoriesViewModel.kt:176`) and error state has no retry button → refusals populate `uiState.dialogError` displayed inline as `isError` + `supportingText` beneath `OutlinedTextField` (cleared when the user edits or dismisses), and error state displays a `"Retry"` button calling existing `CategoriesIntent.LoadCategories`.
  - **User gain:** Persistent, contextual validation error feedback directly in the dialog plus 1-tap error recovery.
  - **Pinning test:** `CategoriesViewModel` refusal test asserting `dialogError` set (not toast) and cleared on typing + Retry test (`T13`).
- **Before → After:** Carded `CategoryItem` rows inside `ReadableWidthBox` (`640.dp` medium / `720.dp` expanded+), `88.dp` bottom list clearance above FAB, pass `category.name` into `edit_category_desc` and `delete_category_desc`, `ComiquetaStateView` for Empty/Error, `CategoryEditDialog` with `TextButton` Cancel + `FocusRequester` + `ImeAction.Done` submit + `Words` capitalization, `CategoryDeleteDialog` backed by destructive `ComiquetaConfirmDialog`, optional `showBackButton: Boolean = true` parameter for T12 supporting-pane mode, complete previews (with scrim on dialogs and inline error state).
- **Tests & acceptance criteria:** `CategoriesScreenGuardTest` & `CategoryDeleteQuestionTest` pass; new test verifies Edit/Delete `contentDescription` includes the real category name (no `%1$s`), inline `dialogError` renders and clears, and keyboard `Done` triggers `SaveCategory`.

### T12 — Settings Screen Theme Selector, Dynamic Backdrop Toggle, Visual Polish & Nav3 Supporting Pane
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Wires `appearanceSection` (`AppThemeMode`), dynamic-backdrop toggle, section card unification, destructive action styling, `SettingsColors` cleanup, and Nav 3 supporting pane.
- **Fallback:** `Grok 4.5` — Same T2 tier from xAI for multi-section settings layout, preference toggles, and Nav 3 scene strategy wiring.
- **Fallback notes:** Preserve `SettingsScreenTestTags`, `SettingsScreenContrastTest`, `SettingsScreenGuardTest`, `SettingsRowGuardTest`, `SettingsPrivacyCardTest`, and `ComiquetaRootBackTest`. If `adaptive-navigation3` conflicts with Nav 3 `1.2.2`, keep centered single-pane (`760.dp`) and record the note.
- **Dependencies:** T01, T02, T03, T04, T09, T11.
- **Exact files:**
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/SettingsContract.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/SettingsViewModel.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/SettingsScreen.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/AppearanceSection.kt` (new)
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/PermissionsSection.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/MonitoredFoldersSection.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/ViewerSettingsSection.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/AppStartSection.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/SettingsActionSections.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/PrivacySwitchesSection.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/SettingsConfirmation.kt`
  - `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/ui/components/SettingsColors.kt` (remove obsolete workarounds / delete if 0 callers)
  - `app/src/main/java/dev/diegoflassa/comiqueta/navigation/NavDisplay.kt`
- **Audit rows carried out:** §5.4 (all rows); §6 #3, #29; §9.3 (Settings); §10.2 (Settings previews).
- **Behaviour change:**
  - **Today → after:** No theme selector and no dynamic-backdrop toggle in Settings → adds `AppearanceSection` (`SingleChoiceSegmentedButtonRow`: `System` / `Light` / `Dark` bound to `AppThemeMode` via `IAppPreferencesRepository`) and adds **"Match Page Background"** `SwitchRow` in `ViewerSettingsSection` bound to `ViewerPreferenceUpdate.DynamicBackground`.
  - **User gain:** Direct control over app theme and viewer backdrop ambience in Settings.
  - **Pinning test:** `SettingsViewModel` + Compose tests asserting `AppThemeMode` selection and dynamic-backdrop toggle persistence (`T13`).
- **Before → After:** Unify all sections (now 9 with `Appearance`) in `surfaceContainerLow` cards inside `ReadableWidthBox` (`680.dp` medium / `760.dp` expanded+); add tonal Granted pills, folder icons, tonal preload stepper buttons, navigation chevrons, destructive `error`-tinted Clear DB row and destructive `ComiquetaConfirmDialog`; remove `SettingsColors` contrast hacks; wire Nav 3 `SupportingPaneSceneStrategy` in `NavDisplay.kt` (`Settings` = `mainPane`, `Categories` = `supportingPane` with `showBackButton = !isSupportingPane`) and M3 directional transitions.
- **Tests & acceptance criteria:** All `:feature-settings:testDebugUnitTest` (including `SettingsScreenContrastTest` in Light + Dark!) and `:app:testDebugUnitTest` pass.

### T13 — Contrast, Adaptive Layout, Behaviour, Accessibility & Preview Regression Test Suite
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Adds targeted Robolectric pixel-contrast, window-size/posture, and behaviour-pinning tests mirroring existing repository test conventions.
- **Fallback:** `Gemini 3.2 Pro High` — Same T2 tier from Google for Compose Robolectric and ViewModel test authoring.
- **Fallback notes:** Copy `SettingsScreenContrastTest.kt`, `HomeBottomAppBarLandscapeTest.kt`, and `ViewerTopBarContrastTest.kt` conventions; pin KI-TBD #22 landscape visibility on Home and every behaviour change introduced in `T01`–`T12`.
- **Dependencies:** T05–T12.
- **Exact files:**
  - `core/src/test/java/dev/diegoflassa/comiqueta/core/data/preferences/PreferencesOverhaulTest.kt` (new — `AppThemeMode` & `isDynamicBackgroundEnabled` round-trip/defaults)
  - `feature-home/src/test/java/dev/diegoflassa/comiqueta/home/ui/home/HomeAdaptiveLayoutTest.kt` (new — `HomeBottomAppBar` visible/unchanged on portrait windows, `HomeNavigationRail` + visible comics on landscape, adaptive column counts, `PullToRefreshBox` + `isRefreshing`)
  - `feature-home/src/test/java/dev/diegoflassa/comiqueta/home/ui/widgets/HomeContrastRegressionTest.kt` (new — `BottomNavItem`, `ComicListItem`, `ComicCoverItem`, `CategoriesSection`, `StatisticsScreen` in Light + Dark + `StatisticsViewModel.retry()`)
  - `feature-viewer/src/test/java/dev/diegoflassa/comiqueta/viewer/ui/PageEdgeColorExtractorTest.kt` (new — light/dark edge sampling, empty/null fallback, LRU cache)
  - `feature-viewer/src/test/java/dev/diegoflassa/comiqueta/viewer/ui/components/ViewerOverhaulTest.kt` (new — contrast, scrubber intents, `ViewerOptionsSheet` toggles, dynamic backdrop + `LightSystemBarIcons` polarity, Book/Tabletop posture layout)
  - `feature-categories/src/test/java/dev/diegoflassa/comiqueta/categories/ui/CategoriesOverhaulTest.kt` (new — `%1$s` a11y fix, error contrast + Retry, inline `dialogError` set/clear, keyboard Done submit, destructive delete styling)
  - `feature-settings/src/test/java/dev/diegoflassa/comiqueta/settings/ui/SettingsOverhaulTest.kt` (new — `AppearanceSection` `System`/`Light`/`Dark` + dynamic-backdrop switch wiring)
- **Audit rows carried out:** §3.1 behaviour pinning; §8.2 contrast regression pinning; §9.3 boundary checks; KI-TBD #22 landscape pinning test (`CORE_RULES.md` §12).
- **Tests & acceptance criteria:** Every new Robolectric and unit suite passes in both Light and Dark themes; every pre-existing unit and instrumented test stays green.

### T14 — Gradle Build Validation (Final Step — Described Only)
- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` — Runs ordered Gradle gates (`detekt`, `lint`, `test`, approved `connectedDebugAndroidTest`, `assembleDebug`) and fixes root causes with zero suppressions.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` — Same T2 tier from OpenAI for systematic build/lint/test verification.
- **Fallback notes:** Never use `@Suppress`; check `conductor/rules/CI.md` and `GRADLE_RULES.md` §27 before any device install/test.
- **Dependencies:** T01–T13.
- **Exact commands & acceptance:** Specified in Section 15 below (described only — never executed during planning).

---

## 12. Deferred / Truly Out of Scope

With owner decision #6 lifting the visual-only restriction, the previously excluded UX wins (`AppThemeMode`, pull-to-refresh, Statistics/Categories Retry, inline `dialogError`, dynamic page-matched viewer backdrop, `ViewerOptionsSheet`, and clearer localized copy) are now **in scope (`T01`–`T12`)**. Only items requiring new features/assets, engine rewrites, or unwanted API churn remain deferred:

| Screen / Area | Deferred Item | Why Deferred |
|---|---|---|
| **HomeScreen** | Sort order selector (Title A–Z, Recently Added, Recently Read, Progress) | Requires new `SortOrder` domain model, `PaginatedComicsParams`, and `ComicsDao` queries — separate feature scope. |
| **HomeScreen** | Multi-select bulk organize (batch Favorite / Category) | Separate workflow feature outside the UI/UX overhaul. |
| **ViewerScreen** (`CurlPages`) | Wire `isMangaMode` (Right-to-Left page turn, reversed tap zones & spread order) | Requires `PageFlip` curl-engine geometry reversal and dedicated gesture testing. |
| **ViewerScreen** (`CurlPages`) | Bundle real `R.raw.page_flip` audio asset and wire `MediaPlayer` | `CurlPages.kt:77` has `mediaPlayer = null`; requires procuring/licensing a sound asset. |
| **Monetization / Bookmarks** | Play Billing / in-app purchases & Bookmarks feature | Not present in this checkout (no dependency, entity, DAO, or UI). |
| **Navigation / Ads** | Delete or implement dead `Screen.Catalog`, `Screen.Bookmark`, `Screen.Favorites` and unused `:feature-ads` controllers (`NativeAdView`, `AppOpenAdController`, `InterstitialAdController`, `RewardedAdController`) | Unrequested API/serialization cleanup; preserving avoids risk (`CORE_RULES.md` §0). |
| **Theme** | Dynamic Material You (`dynamicColor`) | Intentionally omitted (`ComiquetaTheme.kt:32-36`) to preserve editorial ink-and-paper brand identity. |

---

## 13. Risks, and How Each One Is Checked

| Risk | Affected Surface | Mitigation & Verification Check |
|---|---|---|
| **Dark `surfaceVariant` recolouring transparent comic pages** | `PageArtwork.kt:25` | `T01` introduces dedicated `comicPagePaper = Color(0xFFFFFFFF)` and updates `PageArtwork.kt:25` in the same task; verified by `ZoomablePageBackgroundTest` + rendered check on a transparent-background comic page in Dark mode. |
| **Dynamic page-matched backdrop memory, flicker, or contrast loss (`T09`, `T10`)** | `PageEdgeColorExtractor`, `ViewerScreen`, `LightSystemBarIcons` | Default OFF (`#000000`); sample bounded border pixels off main thread with small LRU cache (never recycle/mutate display `Bitmap`s, rethrow `CancellationException`); animate transitions smoothly; keep `viewerBarSurface` at 88% alpha (≥11.79:1 over pure white); adapt `LightSystemBarIcons` polarity when immersive over light backdrop. Verified by `PageEdgeColorExtractorTest` & `ViewerOverhaulTest` (`T13`). |
| **Pull-to-refresh cancelling active paging or wiping `searchField` draft (`T07`)** | `HomeViewModel`, `ComicsContent` | Use distinct `isRefreshing` boolean (never set `isLoading = true` during pull-to-refresh), never call `clearSearchField()`, always reset `isRefreshing = false` in `finally` (rethrowing `CancellationException`). Pinned in `T13`. |
| **`AppThemeMode` launch-frame flash (`T01`, `T12`)** | `ComiquetaRoot`, `MainActivity` | Default to `SYSTEM` immediately until first DataStore emission; keep `themes.xml` DayNight consistent with `SYSTEM`. Pinned in `PreferencesOverhaulTest` (`T13`). |
| **Breaking existing pixel-contrast tests during theme inversion fix** | `ComiquetaColorSchemeContrastTest`, `SettingsScreenContrastTest`, `SectionHeaderContrastTest`, `ComicMenuContrastTest`, `ViewerTopBarContrastTest` | All proposed tokens are mathematically verified in §8.3–§8.5 (every text pair ≥5.02:1, every control/icon ≥3.85:1). Re-run every contrast suite after T01 and after each feature task. |
| **Breaking KI-06 portrait bottom bar geometry assertions** | `HomeBottomAppBarTest`, `HomeBottomAppBarLandscapeTest`, `HomeScreenTest`, `BottomBarShapeTest` | Keep `HomeBottomBarGeometry` and `ComiquetaShapes.bottomBarShape` completely unchanged; `HomeBottomAppBar` stays visible on ALL portrait windows (`windowHeight >= windowWidth`), while `HomeNavigationRail` activates only in landscape (`windowWidth > windowHeight`). |
| **KI-TBD #22 Home landscape layout (owner-confirmed, 2026-12-25)** | `HomeScreenContent.kt`, `ComicsContent.kt` | Resolved via `HomeNavigationRail` + collapsible `HomeTopBar` in landscape (`windowWidth > windowHeight`), pinned by `HomeAdaptiveLayoutTest` (`T13`). |
| **Viewer gesture conflict / NaN regression (KI-01, KI-02) or Webtoon page-reporting drift (KI-08)** | `ZoomablePage`, `CurlPages`, `WebtoonContent`, `ViewerBottomBar` | Zero edits to `PageTransform.kt`, `PageZoom.kt`, `pageFlip/*`, or `webtoonPosition()`. `ViewerBottomBar` `Slider` only renders while `isUiVisible == true` in its own overlay bounds. Verified by `PageTransformTest`, `WebtoonContentTest`, and device `ViewerZoomPanGestureTest`. |
| **Single-activation guard regression (KI-09 / `UI_RULES.md` §19)** | All 5 screens + new controls | Preserve every existing `BounceGuard`/`ActionGuard` and close-before-confirm ordering; guard new `ViewerTopBar` options trigger, `ViewerOptionsSheet` toggles, and Retry buttons. Verified by all `*GuardTest` suites. |
| **AdMob `BannerAdView` UMP consent gate (KI-TBD #36 — kept TBD per owner, 2026-12-25) or height clipping** | `HomeScreenContent.kt`, `BannerAdView.kt`, `SettingsScreen.kt` | Keep `LocalAdConsentState` checks and unconstrained adaptive `AdView` height untouched; live UMP consent verification remains **TBD** waiting on the published AdMob consent message. Verified locally by `HomeScreenAdBannerTest`, `BannerAdViewSizeTest`, `SettingsPrivacyCardTest`, `MainActivityAdConsentTest`. |
| **`adaptive-navigation3` version compatibility with Compose BOM `2026.12.00` & Nav 3 `1.2.2` (deps owner-approved, 2026-12-25)** | `gradle/libs.versions.toml`, `:core`, `:app` (`NavDisplay.kt`) | T02 verifies Gradle resolution first; if `adaptive-navigation3` is incompatible with `1.2.2`, T12 cleanly falls back to single-pane `ReadableWidthBox` (`760.dp`) on `Settings` and `Categories`. |
| **600-line file-size cap (`AI_BEHAVIOR.md` §9) & detekt boundary rules** | All edited `.kt` files | Keep widget previews concise via `@ComiquetaScreenPreviews`/`@ComiquetaWidgetPreviews`; keep `HomeScreenPreviews.kt`/`HomeScreenStatePreviews.kt` split; run `./gradlew detekt` in T14. |
| **Rendered fidelity cannot be proven by source audit alone** | Real comic covers/pages, foldable emulator postures, 200% font scale, live AdMob UMP consent | Explicitly tracked in §14 and validated via Compose previews, Robolectric native-graphics tests (T13), and emulator/device checks (T14). |

---

## 14. Self-Check

- [x] **Every screen reconciled & linked:** All 5 reachable screens (`HomeScreen` → T05/T06/T07; `StatisticsScreen` → T08; `ViewerScreen` → T09/T10; `SettingsScreen` → T01/T09/T12; `CategoriesScreen` → T11/T12) have dedicated full audit entries (§5.1–§5.5); all 3 unregistered `Screen` keys (`Catalog`, `Bookmark`, `Favorites`) are documented as unreachable exclusions with preservation checks (§4.1, §5.6).
- [x] **Every dialog, sheet, menu, banner & shared component mapped:** All 33 shared/non-screen elements (`ComicMenu`, `ViewerOptionsSheet`, `PageEdgeColorExtractor`, `ComicCategoryDialog`, `CategoryEditDialog`, `CategoryDeleteDialog`, `SettingsConfirmationDialog`, `ScanBanner`, `BannerAdView`, 4 unused ad controllers, theme/scaling/guards, all feature widgets, app shell) are mapped with callers and linked to a task or justified exclusion (§6).
- [x] **Source evidence (`file:line` + symbol):** Every "Today" claim cites verified `file:line` and composable/function names from the 2026-12-25 working tree.
- [x] **Behaviour changes explicitly specified & pinned:** Every behaviour change introduced after owner decision #6 (`AppThemeMode`, non-destructive `RefreshLibrary`, `StatisticsViewModel.retry()`, `isDynamicBackgroundEnabled` + `PageEdgeColorExtractor`, `ViewerOptionsSheet`, Categories inline `dialogError` + Retry, localized copy fixes) states **today → after, user gain, files changed, and pinning test** (`T01`, `T04`, `T07`–`T13`).
- [x] **Theme contrast mathematically computed:** All 12 existing failures and all proposed Light, Dark, and Viewer/Cover overlay token pairs verified via WCAG 2.1 luminance & alpha-compositing formulas (§8).
- [x] **Accessibility checked:** Touch targets ≥ 48 dp, TalkBack merge on `SectionHeader`, `%1$s` format-arg bug caught in `CategoriesContent`, `"Collapse home"`/`"Expand home"` fixed, `"No title"`/`"No subtitle"` fixed, non-colour indicators on `CategoriesSection` / `BottomNavItem` / `DataManagement`, 200% font scale & localized strings across all 4 locales (`EN`, `DE`, `ES`, `PT-BR`).
- [x] **Adaptive & foldable layouts covered:** Compact/Medium/Expanded/Large/XL width, Compact height (KI-TBD #22), and Foldable Book & Tabletop postures specified for every screen via one shared `LocalComiquetaWindowLayout` mechanism (§9).
- [x] **Previews & stricter-rule merge documented:** Keeps `PREVIEW_STANDARD.md` §1 Moto G100 + Galaxy Tab A7 specs while adding Part 1's stricter Dark, Phone Landscape, Foldable, Tablet Landscape, and 200% font-scale requirements, removing remote `placehold.co` URLs (§10).
- [x] **Model routing compliant:** Dated pool (`2026-10-30`, §24.6) declared in §1; every task (`T01`–`T14`) has Recommended + different-provider Fallback + individual one-line justifications in both §2 and §11, plus concrete Fallback notes.
- [x] **Pending rendered evidence & owner clarifications tracked:** All 6 owner decisions integrated (portrait bottom-bar invariant, landscape `HomeNavigationRail`, adaptive deps approval, dynamic page-matched viewer backdrop + Settings toggle now IN SCOPE, delegated foldable testing via Robolectric in `T13` + optional AVD in `T14`, KI-TBD #36 kept **TBD**, visual-only restriction lifted). Real comic cover/page contrast over busy artwork, transparent PNG white-paper rendering, and live AdMob banner height remain explicitly pending runtime checks.

---

## 15. Gradle Build Validation (Last Task — Described Only, Not Executed Now)

Per `PART 2`, `.agents/skills/planning/SKILL.md`, `conductor/rules/CI.md`, and `conductor/index.md`, the final task (**T14**) runs the following commands in order during execution (after user confirmation where required by `CORE_RULES.md` §1 / `GRADLE_RULES.md` §27). Fix every project warning and failure at its root cause — **zero `@Suppress` annotations** — and report pass/fail/skipped status, reasons, and elapsed timing for each command:

1. `./gradlew detekt` — Verifies static analysis rules (`config/detekt/detekt.yml`), layer boundaries (`detektDomainBoundary`, `detektFeatureBoundary`, `detektFeatureUiBoundary`), and `checkModuleGraph` with zero baseline regressions.
2. `./gradlew lint` — Fixes all project lint warnings (including `MissingTranslation`, accessibility, and deprecations) at the source without suppressions.
3. `./gradlew test` — Runs all JVM and Robolectric unit/contrast/guard/adaptive/behaviour test suites across `:app`, `:core`, `:feature-home`, `:feature-viewer`, `:feature-categories`, `:feature-settings`, and `:feature-ads`; confirms newly added `T13` tests executed and passed.
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` — Runs only on an available, owner-approved physical device or emulator (including foldable emulator Book/Tabletop checks where available; `:app` is excluded per `conductor/index.md` / `CI.md`). Confirm tests actually executed and passed.
5. `./gradlew assembleDebug` — Verifies clean debug APK assembly with zero compilation errors or new warnings.

**Success criteria:** Every executed command ends `BUILD SUCCESSFUL`, every planned test visibly ran and passed, zero suppressions were added, and rendered/device checks not run in CI are explicitly reported as pending rather than claimed from source review.
<!-- END OF "Gemini 4 Neon High" PLANNING PROPOSAL -->

----- Haiku 5.5 -----
<!-- PASTE "Haiku 5.5" PLANNING PROPOSAL BELOW THIS LINE -->

Author: Claude Haiku 5.5

# Comiqueta - UI/UX overhaul proposal (FEATURE mode, planning only)

Written on 2026-12-25 from the files on disk that day, uncommitted changes included, under the scope the owner set on
that day (decision 6 in "Clarifications already answered": behaviour may change where it serves the user). Source review
only: no Gradle, Git, device or emulator was run. Every claim about the app carries `file:line` and the name of the
composable or function beside it. "Predicted" marks a rendered effect inferred from source that nobody has seen.

The app named in Part 1 (Comiqueta, a library and comic reader) matches the app described in `AGENTS.md`
("premium Android comic reader"), so the brief applies to this repository as written.

**Path shorthand used in every citation** (`prefix` + rest = file under that folder):

| Prefix | Folder |
|---|---|
| `app:` | `app/src/main/java/dev/diegoflassa/comiqueta/` |
| `core:` | `core/src/main/java/dev/diegoflassa/comiqueta/core/` |
| `home:` | `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/` |
| `viewer:` | `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/` |
| `settings:` | `feature-settings/src/main/java/dev/diegoflassa/comiqueta/settings/` |
| `categories:` | `feature-categories/src/main/java/dev/diegoflassa/comiqueta/categories/` |
| `ads:` | `feature-ads/src/main/java/dev/diegoflassa/comiqueta/ads/` |

## 1. Model pool declaration

Routed against the pool of `conductor/rules/PLANNING_RULES.md` §24.6, dated **2026-10-30**, with the tiers of
`conductor/knowledge/KI-05-MODEL-SELECTION.md` (both read on 2026-12-25). A recommended model is Claude; a fallback
comes from another provider and is of the same tier.

| Routing used in this plan | Tier (KI-05) | Used for |
|---|---|---|
| `Claude Opus 5.5 · Think ON · Effort Extra High` | T1 judgement | open design decisions: colour roles, the window-class mechanism, the viewer's gesture and state changes, the Home rail and wide-window panes |
| `Claude Sonnet 5.5 · Think ON · Effort Extra High` | T2 specified execution | tasks whose decisions are written in the task body and whose files are named |
| `Grok 4.7` | T1 | fallback for the Opus routings |
| `Gemini 3.2 Pro High` | T2 | fallback for the Sonnet routings |
| `Claude Haiku 5.5 · Think ON · Effort Extra High` | T3 mechanical | not used: no task here is a pure sweep; the author's own model is not a routing input |

Per `PLANNING_RULES.md` §24.4, a fallback is recorded only where another provider's model produces code of the same
quality. Where none does, the task says `Fallback: none - <why>`.

## 2. Task Index & Routing Table

Routing is the local pool (`PLANNING_RULES` §24.6). Each task names one recommended model and a fallback from a different provider, with the reason in one line.

| Task | Title | Depends on | Recommended | Fallback | Why |
|---|---|---|---|---|---|
| T01 | Colour roles and contrast | none | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Palette decides readability everywhere |
| T01B | Dark page (only if Q1 = swap) | T01, Q1 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Changes every page and preview |
| T02 | Fixed type and spacing | T01 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Mechanical change, checked by grep |
| T03 | Window classes, posture, window background | T02, T01 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Shared mechanism for every adaptive screen |
| T04 | Shared states, dialogs, feedback, field, bar, back | T01, T02 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Specified components with tests |
| T05 | Home chrome: rail, collapsing bar, banner | T01 to T04 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Changes navigation placement and thumb reach |
| T06 | Home library content | T04, T01 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Specified per element with tests |
| T07 | Home states and the filter defect | T04, T06 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Fixes filter state in the ViewModel |
| T08 | Scan banner position | T02, T04 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Position only, existing tests |
| T09 | Statistics | T01, T02, T04 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Contained screen with a clear test list |
| T10 | Viewer chrome and states | T01, T02, T04 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Reading path and protected gestures |
| T11 | Viewer reading mode and fold | T03, T10 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Position and posture rules |
| T12 | Categories | T01, T02, T04 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Contained screen; dialog timing decided here |
| T13 | Settings | T01 to T04 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Consent-adjacent rows and destructive actions |
| T14 | Page-matched background (not in first delivery) | T10, T11, T13, Q3 | Claude Opus 5.5 · Think ON · Effort Extra High | Grok 4.7 | Touches the protected reading surface |
| T15 | Adaptive, contrast, accessibility and previews | T05 to T13 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Checklist with pass or fail |
| T16 | Gradle build validation | all | Claude Sonnet 5.5 · Think ON · Effort Extra High | Gemini 3.2 Pro High | Fixed commands; failures go back to the owner task |

Each task's routing lines are repeated at its head in section 11.

## 3. Scope, project constraints, protected surfaces and non-goals

### 3.1 Scope

Five reachable screens (S1 to S5 in section 4), every shared element they draw (section 6), and every window class from
compact to extra-large, folded, unfolded and half-opened, in both system themes. A task may change behaviour (State,
Intent, ViewModel, use case, repository, persistence, build) when it names the user gain and the test that pins it.

### 3.2 Constraints every task keeps

- Layering UI -> ViewModel -> domain -> data, as `AGENTS.md` states it. `UI_RULES.md` §9 extracts a reusable element into
  its own file and builds it on a Material 3 component, never a `Box` with a click handler.
- Strings are resources in every shipped locale, per `UI_RULES.md` §10. Every feature module ships `values`,
  `values-de`, `values-es` and `values-pt-rBR`. `core:` also ships a `values-pt` folder (`core/src/main/res/values-pt`)
  that no other module has, so a task that touches `core:` strings says what happens to it. `core:` has 9 strings in
  `values` and 8 in each of `values-de`, `values-es` and `values-pt-rBR`.
- Single activation per control (`UI_RULES.md` §19, KI-09). Every new control names its guard, or its exemption as the
  existing code does with a `§19 exempt` comment (for example `home:ui/widgets/ComicSearchField.kt:48`).
- Logging per `LOGGING_RULES.md` §8 and the `[Comiqueta][X]` filter names of KI-04. A regression test accompanies every
  defect fix (`CORE_RULES.md` §12).
- No `fallbackToDestructiveMigration()`. **No task here changes the Room schema.** A schema change would follow
  `CORE_RULES.md` §13 and is out of scope for this overhaul.
- File size: 200-400 physical lines targeted, 600 the decomposition target, 625 the hard cap (`AI_BEHAVIOR.md` §9).
- Owner decisions of 2026-12-25 (Clarifications, decisions 1 to 6): the Home bottom bar keeps its 360 x 56 cut-out format
  in every portrait window; landscape layout is free; `material3.adaptive`, `adaptive-navigation3` and `androidx.window`
  may be added to `gradle/libs.versions.toml`; the page-matched reader background, if built, is a Settings toggle; the
  UMP consent flow stays TBD (KI-TBD #36).

### 3.3 Standards where the brief and a local rule differ (the stricter one is followed)

| Topic | Brief | Local rule and code | Followed |
|---|---|---|---|
| Preview devices | phone, foldable, tablet, landscape | `PREVIEW_STANDARD.md` §1: the two fixed profiles, phone and tablet, for every state | both: the two fixed profiles on every state, plus a foldable and a landscape preview where the screen has a layout for them |
| Preview wrapper | not stated | `PREVIEW_STANDARD.md` §2 writes `ComiquetaTheme { ... }`, but `ComiquetaTheme` is an `object` (`core:theme/ComiquetaTheme.kt:10`), not a composable. The code wraps with `ComiquetaThemeContent { }` in 82 files | the code's form. The rule text is stale and is listed for correction |
| Screen states | as they exist today | `COMPOSE_RULES.md` §17: loading (shimmer skeleton), empty (illustration and CTA), error (inline banner and retry), content | the local rule. Today's `home:ui/home/HomeScreenContent.kt:122-129` shows a bare spinner, so loading is a gap |
| Font scale | 200 % | `COMPOSE_RULES.md` §17: 1.3x | 200 % (the stricter one) |
| Icon descriptions | a `contentDescription` on every meaningful icon | `COMPOSE_RULES.md` §11: a decorative icon uses `null` | both: a meaningful icon has a description, and a decorative one (a chevron that repeats a label) has `null` |
| Touch targets | 48 dp | `COMPOSE_RULES.md` §11 and §17: 48 dp x 48 dp | 48 dp |

### 3.4 Protected surfaces (preserved, and checked after every theme or shared-widget task)

- File access and archives: the storage access framework and the readers in `core:data/archive/` (`ArchiveReaders.kt`,
  `ComicArchiveReader.kt`, `ComicDocumentReader.kt`, `ComicPageOrder.kt`, `PageSampling.kt`). No task edits them.
- Reading progress and its writers (KI-08, `viewer:ui/ReadingProgressRecorder.kt`). Zoom and pan maths (KI-01, KI-02,
  `viewer:ui/components/ZoomablePage.kt`). Single activation (KI-09).
- Ad eligibility and consent: `LocalAdConsentState` is provided at `app:MainActivity.kt:64`, and the Home banner asks it
  at `home:ui/home/HomeScreenContent.kt:102`. No task loads an ad in a new place or before the gate opens.
- Privacy switches, their defaults and what they control (`settings:ui/components/PrivacySwitchesSection.kt`). Log filter
  names (KI-04).

### 3.5 Unreachable surfaces (excluded, with the preservation check)

| Surface | Evidence | Preservation check |
|---|---|---|
| `Screen.Catalog`, `Screen.Bookmark`, `Screen.Favorites` (`core:navigation/Screen.kt:15`, `:18`, `:21`) | no `entry<...>` for them in `app:navigation/NavDisplay.kt:43-63`; the only reference is `core/src/test/.../BackStackStateTest.kt` | keys and serialisation untouched; `BackStackStateTest` stays green |
| Native, interstitial, rewarded and app-open ad controllers (`feature-ads`: `NativeAdView.kt`, `InterstitialAdController.kt`, `RewardedAdController.kt`, `AppOpenAdController.kt`) | no caller outside `feature-ads`. The one match outside it is `core:data/config/Config.kt:42`, an ad unit identifier | files not edited; no new call site added |

### 3.6 Named in the brief and absent from the code

Purchases and billing (no billing dependency in any `*.kts` or `*.toml` file), a bookmarks screen (its key is unreachable,
see 3.5), a reading-direction setting (the only "right to left" in the viewer is the page-curl animation direction,
`viewer:ui/anim/pageFlip/PageCurlState.kt:277`), and pull-to-refresh (no match in any Kotlin file). Nothing below plans
around them, and none is added.

### 3.7 Non-goals

New file formats; accounts, sync or a server; a theme picker (the theme follows the system:
`core:theme/ComiquetaTheme.kt:26`, and that choice is preserved); Room schema changes; new ad placements; the release of
any build; the live UMP consent flow (Clarifications, decision 5, KI-TBD #36).

## 4. Screen inventory and reconciled counts

| # | Screen | Composable (file:line) | Content composable (file:line) | Reached from |
|---|---|---|---|---|
| S1 | Home | `home:ui/home/HomeScreen.kt:22` `HomeScreen` | `home:ui/home/HomeScreenContent.kt:37` `HomeScreenContent` | start destination, `app:navigation/NavDisplay.kt:44` |
| S2 | Statistics | `home:ui/stats/StatisticsScreen.kt:36` `StatisticsScreen` | `home:ui/stats/StatisticsScreen.kt:46` `StatisticsScreenContent` | Home top bar, `home:ui/widgets/HomeTopBar.kt:69-80`; `NavDisplay.kt:60` |
| S3 | Viewer | `viewer:ui/ViewerScreen.kt:46` `ViewerScreen` | `viewer:ui/ViewerScreen.kt:125` `ViewerScreenContent` | a comic on Home, `home:ui/home/HomeScreenWiring.kt:42`; `NavDisplay.kt:53` |
| S4 | Settings | `settings:ui/SettingsScreen.kt:71` `SettingsScreen` | `settings:ui/SettingsScreen.kt:138` `SettingsScreenContent` | Home top bar, `home:ui/widgets/HomeTopBar.kt:81-92`; `NavDisplay.kt:47` |
| S5 | Categories | `categories:ui/CategoriesScreen.kt:41` `CategoriesScreen` | `categories:ui/CategoriesScreen.kt:68` `CategoriesScreenContent` | Settings, "manage categories"; `NavDisplay.kt:50` |

**Reconciliation.** 7 files in `app`, `core` and the features are named `*Screen.kt` (checked with `find`). Five of them are
screens (the table above). `core:navigation/Screen.kt` is the key type, and `app:LastScreen.kt` is the last-destination
memory: neither is a screen. The sealed `Screen` interface has 8 keys: `Home`, `Catalog`, `Bookmark`, `Favorites`,
`Settings`, `Categories`, `Statistics`, `Viewer`. `NavDisplay.kt:43-63` registers 5 entries. Three keys have no entry
and are unreachable (3.5). Favourites exist only as a tab inside Home (`home:ui/enums/BottomNavItems.kt`). The system
splash (`installSplashScreen`, `app:MainActivity.kt`) is audited as E1 in section 6. 5 screens
are audited in section 5, and every screen-level composable of the five appears in section 5.

## 5. Full visual audit, screens

Columns: Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task. "M3" is Material Design 3, "A11y" is Android accessibility guidance, "Adaptive" is Android adaptive-layout guidance. Contrast values are computed from the colour tokens in `core:theme/Color.kt` (WCAG 2.x relative luminance). Where a container's colour is Material 3's default for the component, that default is stated and the value is "predicted" until a render check confirms it.

### 5.1 S1 Home

**Reachability:** always (start destination, `app:navigation/NavDisplay.kt:44`). No access condition.

**Today.** `HomeScreenContent` (`home:ui/home/HomeScreenContent.kt:37-93`) puts a `Scaffold` with a top bar, a bottom bar and a snackbar host (`:52-64`) above a banner ad that shows only while the consent gate is open (`:84-91`, gate in `shownBannerUnit`, `:100-109`). The body (`HomeBody`, `:113-145`) is a spinner while `isLoading` (`:122-129`), the empty state (`:131-138`), or `ComicsContent` (`:140-142`). `ScanBanner` overlays the top of the body (`:74-80`). The top bar has the app title and two `IconButton`s, Statistics and Settings (`home:ui/widgets/HomeTopBar.kt:37-94`). `ComicsContent` (`home:ui/widgets/ComicsContent.kt:64-113`) is one `LazyColumn`: the search field first (`:88`), the latest and favourite shelves on the Home tab with no query (`:90-93`), the category tabs (`:95-105`), then the "all comics" section as a list or a grid (`:107`, `:147-223`). The bottom bar has four destinations (Home, Read, New, Favorites) and a centre add button (`home:ui/widgets/HomeBottomAppBar.kt:55-127`, `:211-245`). A comic's menu holds favourite and category (`home:ui/widgets/ComicMenu.kt:40-94`). Choosing a category opens an `AlertDialog` with radio rows (`home:ui/widgets/ComicCategoryDialog.kt:38-96`). `uiState.error` is set (`home:ui/home/HomeViewModel.kt:348`, `:410`) and no Home composable reads it. A failed load sends a snackbar with Retry (`HomeViewModel.kt:349-353`, shown at `home:ui/home/HomeScreenWiring.kt:45-54`) or a toast (`HomeViewModel.kt:394`, shown at `HomeScreenWiring.kt:44`). Paging load states are logged only (`LogLoadStates`, `HomeScreenWiring.kt:66-80`).

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Window and insets | `HomeScreenContent.kt:52-64`: `Scaffold` in a `Column`, bottom bar always present | Portrait: unchanged. Landscape: a `NavigationRail` at the start carries the four destinations and the add action; the bottom bar is not drawn there (decision 1 allows it) | More comics on screen when a phone is held sideways | Adaptive: rail in landscape windows only (decision 1) | Landscape layout changes; portrait does not | T05 |
| Top bar, landscape | `home:ui/widgets/HomeTopBar.kt:37-56` `TopAppBar`, `wrapContentHeight()` | Landscape only: a compact bar that collapses on scroll; portrait keeps the bar | Vertical space back where height is compact | M3 top app bar | None in portrait | T05 |
| Statistics action | `HomeTopBar.kt:69-80` `IconButton`, `Icons.Outlined.Analytics`, description `statistics_title`, `rememberBounceGuard` | No change: 48 dp target, described, guarded; a text label would cost the width the title needs | - | M3 | None | - |
| Settings action | `HomeTopBar.kt:81-92` same pattern | No change, for the same reason | - | M3 | None | - |
| Search field: clear | `home:ui/widgets/ComicSearchField.kt:49-84` `OutlinedTextField`, no `trailingIcon`. `HomeIntent.ClearSearch` exists (`home:ui/home/HomeIntent.kt:67`) and is handled (`HomeViewModel.kt:234`) but no control sends it | Trailing `IconButton` (description `clear_search`, new string) that sends `ClearSearch`, shown only when the field is not empty | One tap to leave a search, not holding delete | M3 search; COMPOSE §11 (`IconButton`) | Clear empties the query through the existing intent | T06 |
| Search field: IME action | `ComicSearchField.kt` sets no `keyboardOptions`; no `ImeAction` appears in any UI module (checked) | `ImeAction.Search` with `keyboardActions` that hides the keyboard (filtering already happens as the user types, `HomeViewModel.kt:87`) | The keyboard's own key closes it; the list is visible | M3 search; A11y focus order | Search key hides the keyboard | T06 |
| Search field: colours | `core:theme/Color.kt:171-174` `getOutlinedTextFieldDefaultsColors`: fill and border `F8F8F8` in both themes. Field edge against the page: 15.35:1 on the light page `231F20`, 1.06:1 on the dark page `FFFFFF` (computed) | Themed `surfaceContainerHigh` container and a 1 dp `outline` border (contrast in section 8) | The field is findable on the dark page | A11y: 3:1 for a control border | None | T01 |
| Search field: icon | `ComicSearchField.kt:67-76` leading `Icon`, description `search_icon_description`, tint `onSurfaceVariant` | Description `null`: the placeholder names the field (COMPOSE §11, decorative icon) | One announcement, not two | COMPOSE §11 | None | T06 |
| Scan banner | `home:ui/widgets/ScanBanner.kt:62-79`, overlaid at `HomeScreenContent.kt:74-80` | Sits above the list, not over the search field; see row E5 in section 6 | The search stays usable during a scan | M3 banner; A11y | Position | T08 |
| Latest and favourite shelves | `ComicsContent.kt:90-93` `comicShelf(...)`; `home:ui/widgets/HorizontalComicsRow.kt:47-100` `LazyRow` of `ComicCoverItem`, which has no title (`ComicCoverItem.kt:51-71`) | Cover, 2:3, then the title on two lines with ellipsis beneath the cover (same entry as the grid) | A comic is identified without opening its menu | M3 cards; content first | Titles now shown on shelves | T06 |
| Shelf scroll indicator | `HorizontalComicsRow.kt:50` default `itemsPerPage = 4`; `:56-73` pages = items / 4, not what is visible | Pages computed from the visible items of the `LazyRow` (`visibleItemsInfo`) | The indicator tells the truth on wide windows | Adaptive | None | T06 |
| Category tabs | `home:ui/widgets/CategoriesSection.kt:51-98` `SecondaryTabRow` with equal fixed widths (no `scrollable`), labels `maxLines = 1` (`:92`), `containerColor = background` (`:53`) | A horizontally scrolling row of `FilterChip`s, "All" first; the selected chip has a check mark and a fill | Every category name readable however many there are; the chosen one is not known by colour alone | M3 filter chips; A11y non-colour selection | Selecting works as before (`HomeIntent.CategorySelected`) | T06 |
| Category and tab (defect) | `HomeViewModel.kt:214-228`: `CategorySelected` sets `selectedCategory`, clears `flags` and leaves `currentBottomNavItem` unchanged (it is not in the `copy`), so the list loads with no flags | A category keeps the flags of the current tab: on "Read" the category shows its read comics; on "All" it shows every comic in it | The list matches the highlighted tab and chip; no silent change of filter | A11y: the state shown matches the display | Under "Read" plus a category, the list narrows to read comics (was: every comic in the category) | T07 |
| Section headers | `home:ui/widgets/SectionHeader.kt:66-72` title at `fontSize = 18.sp`, `FontWeight.Bold` (not a type role); whole row toggles (`:56`); a second `IconButton` toggles too (`:74-82`) | Title in a `titleMedium` role; the view choice as a two-segment `SingleChoiceSegmentedButtonRow` in place of the two icon buttons (`:94-126`) | The current view is read from the control's shape and label, not only its tint | M3 segmented button; type roles | None | T06 |
| List row | `home:ui/widgets/ComicListItem.kt:61-84`: `Card` with `clickable(enabled)` (`:68`), title `maxLines = 1` (`:116`), no ellipsis, cover `ContentScale.Crop` (`:97`), inline `ComicMenu` (`:81`) | Title two lines with ellipsis; cover `ContentScale.Fit` on a neutral ground; long-press on the row opens the same menu (`combinedClickable`, with `onLongClickLabel`) | Long titles stay distinguishable; a second route to the menu | M3 list item; COMPOSE §10 | Long-press opens the menu | T06 |
| List row: title colour | `ComicListItem.kt:115` `comicListItemTitleTextColor` = `000000` in both themes. Light: 19.92:1 on the card (`FCF8F8`). Dark: 1.29:1 on the card (`231F20`), predicted from the Material 3 card default (`surface`) | `onSurface` (light `1C1B1B`, dark `F8F8F8`) | Title readable in the dark theme | A11y 4.5:1 | None | T01 |
| List row: subtitle | `ComicListItem.kt:121-128` `comicListItemSubtitleTextColor` = `B1B1B1`. Light: 2.03:1 on `FCF8F8` (computed); dark: 7.60:1 | Subtitle token: light `5F5E5E`, dark `B1B1B1` (section 8) | The reading position is readable | A11y 4.5:1 | None | T01 |
| Read badge | `ComicListItem.kt:146-157` and `ComicCoverItem.kt:88-97`: `Color.Green`. Light: 1.30:1 on the card. Dark: 11.88:1 | A check on a filled disc in a `readBadge` token; the check glyph stays, so colour is not the only cue | Read comics recognisable | A11y non-colour; 3:1 | None | T01 |
| Reading progress | `ComicListItem.kt:131-141` `primary` fill on `surfaceVariant` at alpha 0.5; `ComicCoverItem.kt:76-84` the same. Light: 1.86:1 fill on track (computed) | `readingProgress` token; on covers a 60 % black strip under the bar (`onCoverScrim`) | Progress visible on every cover | A11y 3:1 | None | T01 |
| List row: chevron and menu icon | `ComicListItem.kt:159-167` chevron tinted `comicListItemIconColor` (`333333`); `ComicMenu.kt:54-64` menu icon the same. Dark: 1.29:1 on the card (predicted) | `onSurface`, both | The affordances are visible | A11y 3:1 | None | T01 |
| Grid | `ComicsContent.kt:217-259` rows built by hand from the paged items; `currentGridColumnCount` (`:251-259`) reads the window width in dp against 600 and 840 dp; cover 150 dp high (`ComicCoverItem.kt:53`), no title | Columns from the shared window class (T03), cells fill the width with a minimum of 112 dp; cover 2:3 with title beneath | No empty columns on a tablet; titles in grid view | Adaptive grid; M3 | None | T06 |
| Results and empty filter | `ComicsContent.kt:173-182` `no_comics_found_for_search` text, no action | Action "Clear search" when a query exists, "Show all" when a category is chosen; both call existing intents (`ClearSearch`, `CategorySelected(null)`) | One tap out of a dead end | M3 empty state | Two new buttons | T07 |
| Initial loading | `HomeScreenContent.kt:122-129` one `CircularProgressIndicator` with `testTag(LOADING)` | Skeleton of the list shape (shimmer off when the system's animator duration scale is 0), root keeps `testTag(LOADING)` | No flash of the wrong state before comics arrive (predicted) | COMPOSE §17: loading state | Spinner replaced by the skeleton | T04, T07 |
| Load error | `HomeViewModel.kt:348-353` sets `uiState.error` and sends `ShowErrorWithRetry`; no composable draws `error`; `:394` toast | Inline error state in the list area: message, Retry (`HomeIntent.RetryLoadComics`, existing), and the snackbar removed for this case | The reason stays on screen; a failure no longer looks like an empty library | COMPOSE §17: error with retry; feedback beside its cause | The error state replaces the list while the failure lasts | T07 |
| Empty library | `HomeScreenContent.kt:131-138` → `home:ui/widgets/EmptyStateContent.kt:37-80`: a `Box` and `Column` with no scroll (`:43-49`) | `verticalScroll` on the content; illustration area sized from the window's height class; one button "Add folder" (the existing one) | Reachable in landscape and at 200 % font | M3 empty state; COMPOSE §17 | None | T07 |
| Empty-state icon | `EmptyStateContent.kt:70-74` icon described as `add_folder_button`, the same as the button label | Description `null` (decorative) | One announcement, not two | COMPOSE §11 | None | T07 |
| Toasts | `HomeScreenWiring.kt:44` `ShowToast`, emitted at `HomeViewModel.kt:394`, `:409`, `:426`, `:440`, `:444`, `:455`, `:465` | Snackbar with the same text through the shared host (E7) | Readable, not hidden by the bars | M3 snackbar | Same messages, new surface | T07 |
| Snackbar host | `HomeScreenContent.kt:57` in the `Scaffold` | No change: the `Scaffold` already keeps it above the bottom bar | - | M3 | None | - |
| Bottom bar format (portrait) | `home:ui/widgets/HomeBottomAppBar.kt:55-69`, `HomeBottomBarGeometry.kt:35-53`: 360 x 56 scaled by the window's shorter side, cut-out shape `bottomBarShape` (`HomeBottomAppBar.kt:105-107`) | Format unchanged (decision 1). Colours of unselected items per T01 (light: 1.80:1 today, computed) | Unselected destinations readable | A11y 4.5:1 text, 3:1 icon | None | T01 |
| Bottom bar destinations | `home:ui/widgets/BottomNavItem.kt:38-60` `selectable(role = Role.Tab)` with `rememberBounceGuard`; icon `contentDescription = null` (`:52`) | No change: the label says it | - | A11y | None | - |
| Centre add button | `HomeBottomAppBar.kt:211-245` `FloatingActionButton`, description `add_fab_description` | No change in portrait: format protected, already described | - | - | None | - |
| Banner ad | `HomeScreenContent.kt:84-91`, gate `:100-109` | No change: eligibility and consent are protected | - | - | None | - |
| Open-comic guard | `ComicsContent.kt:70-78` one `rememberBounceGuard` for every comic tap | No change | - | UI_RULES §19 | None | - |

**Interaction review.** Resume a comic: one tap on a shelf cover or a row (`ComicsContent.kt:140`, `ComicListItem.kt:68`): unchanged.
Find by name: today the user taps the field, types, and deletes to leave; after T06, one tap on the clear button. Change view: one tap, unchanged. Assign a category: today the menu (1), "choose category" (2), a radio row in a dialog (3); after T06 a bottom sheet with the same three taps, its rows at thumb height. Switch destination: one tap, unchanged. Add a folder: the centre button, then the system picker, unchanged. Thumb reach: destinations and the add button sit at the bottom; Statistics and Settings sit top-right (two taps away from a thumb on a large phone; kept, because they are rarely used). Feedback: failures use snackbars and the error state; a scan uses the banner; a favourite change shows no message, only the heart changing (kept, because the change is visible). Keyboard: the manifest sets `adjustResize` (`app/src/main/AndroidManifest.xml:32`), and the field is the first list item, so it is not covered while typing.

**Adaptive.** Compact portrait: as today, with the changes above. Medium (a tablet in portrait, an unfolded foldable in portrait): the same structure, grid columns from the content width (4 at 600 dp, per `ComicsContent.kt:46`), content capped at 840 dp. Expanded and large in portrait: the bottom bar stays (decision 1), content capped at 1200 dp. Expanded and large in landscape (a phone or a tablet): a `NavigationRail` at the start with the four destinations and the add action, a compact top bar, the banner under the content. There is no second pane: opening a comic is full screen by design (S3, section 5.3). Compact height (a phone in landscape): the rail replaces the bottom bar, and the scan banner sits above the list. Book posture: rail and the list on the left of the hinge, the grid on the right. Tabletop posture in landscape: the list above the fold, the destinations in a bar below it. In portrait the bottom bar stays. State kept through every change: the query (`HomeUIState.searchField`, a `TextFieldState` in the ViewModel, `home:ui/home/HomeUIState.kt:16`), the destination, the category and the view mode (ViewModel), the expanded shelves and sections (`rememberSaveable`, `ComicsContent.kt:79-81`), and the list position (`rememberLazyListState`). The manifest declares no `configChanges` and no orientation lock, so a rotation recreates the activity and relies on those.

**Previews.** Present: `home:ui/home/HomeScreenPreviews.kt` (6 previews) and `home:ui/home/HomeScreenStatePreviews.kt` (12), plus one or two per widget file. Gaps: loading (skeleton), error, long titles, many categories, landscape, foldable, the filtered and empty-result states. The two `*Previews.kt` files break `PREVIEW_STANDARD.md` §4 ("No separate `*Previews.kt`"); T15 folds them into their screen files.

### 5.2 S2 Statistics

**Reachability:** from the Home top bar, `home:ui/widgets/HomeTopBar.kt:69-80` (`app:navigation/NavDisplay.kt:60`). No access condition.

**Today.** `StatisticsScreenContent` (`home:ui/stats/StatisticsScreen.kt:46-103`) is a `Scaffold` with a `TopAppBar`, a back `IconButton` and a `BackHandler` (`:53`, `:58-72`). Its body switches on `StatisticsUIState` (`:81-99`): a spinner while `Loading` (`:81-87`), `StatisticsContent` for `Success` (`:88-90`), and a single error line for `Error` (`:91-99`) with no retry. `StatisticsViewModel` starts in `Loading` (`:25`), debounces the source by 500 ms (`:37`), maps a failure to `Error` (`:38-41`), and emits `Success` with zero counts for an empty library (`:46`; preview `:140-142`). `StatisticsContent` (`home:ui/widgets/StatisticsContent.kt`) is one `LazyColumn` (`:46-49`) of `StatSection` cards (`:144-149`): section title in `primary` (`:152-157`), label and value in two separate `Text`s in `onSurfaceVariant` (`:189-201`), and format names as literal strings "CBZ", "CBR", "CB7", "CBT", "PDF" (`:102-106`). `loadStats()` is private (`:33`), so the screen has no retry path.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Window and back | `StatisticsScreen.kt:53-72` `TopAppBar`, back `IconButton`, `BackHandler` | No change to the bar or the back action | - | M3 top app bar | None | - |
| Content width | `StatisticsContent.kt:46-49` `LazyColumn` with page padding and no width limit | One column capped at 600 dp and centred; from the expanded window class (T03), the `StatSection` cards in two columns | Lines of text keep a readable length on a tablet or in landscape | Adaptive; M3 layout | Layout only | T09 |
| Section titles | `StatisticsContent.kt:152-157` colour `primary`. Light: `BCBCBC` on the card `FFFFFF`, 1.90:1 (computed). Dark: `231F20` on `FFFFFF`, 16.30:1 | `titleMedium` in `onSurface`: light `1C1B1B` on `FFFFFF`, 17.19:1 (computed) | The section names are readable in the light theme | A11y 4.5:1 for text | None | T01, T09 |
| Section cards | `StatisticsContent.kt:144-149` container `surfaceVariant`, which is `FFFFFF` in both schemes. Dark: 1.00:1 against the dark page `FFFFFF`, so the card has no visible edge | Container `surfaceContainer` (token in T01); the edge depends on the page decision in Q1 | Cards are visible in the dark theme | A11y: a boundary the reader needs to see is 3:1 | Colour only | T01, T01B |
| Row label and value | `StatisticsContent.kt:189-201` two `Text`s in `onSurfaceVariant`: light 9.37:1, dark 12.63:1 (computed) | One row, one focus stop: `semantics(mergeDescendants = true)`, so the label and value are read as one phrase | One announcement per row for TalkBack | A11y: one focus stop per row | None visible | T09 |
| Format names | `StatisticsContent.kt:102-106` literal "CBZ", "CBR", "CB7", "CBT", "PDF" | Resource strings in all four locales, with the same text in each | No hard-coded UI text | COMPOSE §15 and §17; strings skill | None | T09 |
| Loading | `StatisticsScreen.kt:81-87` spinner with no description | Keep the spinner in the content area with a description ("Loading statistics") | TalkBack says what is happening | COMPOSE §17 loading state; A11y | None | T09 |
| Error | `StatisticsScreen.kt:91-99` line in `MaterialTheme.colorScheme.error`: light `BA1A1A` on the page `231F20`, 2.52:1; dark `FFB4AB` on `FFFFFF`, 1.70:1 (computed). No action | Colour from `errorOnBackground`: light `FFB4AB` 9.60:1 and dark `BA1A1A` 6.46:1 on their pages (computed). A Retry button, backed by a public retry function in the ViewModel that reruns `loadStats()` | A failed load can be retried in place | COMPOSE §17 error with retry; A11y 4.5:1 | New public function; one new string | T01, T09 |
| Empty library | `StatisticsViewModel.kt:46` emits zero counts; preview `StatisticsScreen.kt:140-142` | One line when every count is zero ("No comics in the library yet"), above the zeros, with no action | Zeros no longer read as a fault | COMPOSE §17 empty state | None | T09 |
| Load timing | `StatisticsViewModel.kt:37` `debounce(500L)` on the stats flow; with one emission the first result arrives 500 ms late (inferred from `debounce`, to be measured) | No change until measured. T15 records the time from opening to the first result | - | - | None now | T15 |

**Interaction review.** Open: one tap on the Statistics action, unchanged. Back: the arrow or the system back, unchanged. Retry after a failure: new, one tap. Nothing else on this screen takes an action.

**Adaptive.** Compact: as today. Medium: one column capped at 600 dp and centred. Expanded and large: two columns of `StatSection` cards, the card width set by the shared window class (T03). Compact height: unchanged, the content scrolls.

**Previews.** Present: four state functions, Loading, Empty, Error and Data, each with phone and tablet annotations (`home:ui/stats/StatisticsScreen.kt:130-158`, 8 annotations). Gaps to close in T15: dark theme, landscape, the 200 % font scale, and the expanded two-column layout (none exists yet).

### 5.3 S3 Viewer

**Reachability:** from a comic on Home (`home:ui/home/HomeScreenWiring.kt:42`, `app:navigation/NavDisplay.kt:53`). No access condition.

**Today.** `ViewerScreen` (`viewer:ui/ViewerScreen.kt:46-122`) wires the view model. `ViewerScreenContent` (`:125-189`) is a `Scaffold` whose container is `Color.Black` (`:153`) in both schemes. Immersive mode hides the system bars while the UI is hidden (`:95-114`). Toasts for `ShowError` and `ShowMessage` (`:82-89`). The body (`viewer:ui/components/ViewerBody.kt:29-51`) shows a white spinner while loading (`:36-38`), an error line (`:54-65`), the webtoon column or the curl pages, or the no-comic message (`:68-89`). `ViewerBars.kt` holds the top bar (`viewer:ui/components/ViewerBars.kt:43-79`: title `:58`, container `surface` at 85 % alpha `:73`), an overflow menu with one item, "Set as cover" (`:82-110`), and the bottom bar with the thumbnail strip and the "page x of y" line (`:113-150`). `ThumbnailNavBar.kt` is a `LazyRow` 80 dp high (`:62`), and its selected cell is ringed by 2 dp `primary` (`:111-116`). Pages turn on a curl (`viewer:ui/components/CurlPages.kt`); taps split 30 / 40 / 30 (`:19-20`, `:115-118`), and the centre tap toggles the bars (`:120-128`). The page-flip sound never plays: the `MediaPlayer` is null (`:77-79`).

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Top bar | `ViewerBars.kt:43-79` `TopAppBar`, container `surface` at 85 % (`:73`). Computed: bar `D6D3D3` on black, title `1C1B1B` 11.55:1 (light); bar `1E1A1B`, title `F8F8F8` 16.22:1 (dark) | No change to the bar, its fade or its colour | - | M3 top app bar | None | - |
| Title length | `ViewerBars.kt:58` `Text(uiState.comicTitle)` with no `maxLines` or overflow | One line with an ellipsis. TalkBack still reads the full title | A long title no longer pushes the controls | M3 top app bar | None | T10 |
| Error | `viewer:ui/components/ViewerBody.kt:54-65` in `colorScheme.error` on the black page: light `BA1A1A` 3.25:1, which fails 4.5:1; dark `FFB4AB` 12.37:1 (computed). The whole text is the dismiss target (`:59-62`, `ViewerIntent.ErrorShown`). No Back action and no retry (no retry intent exists, `viewer:ui/ViewerIntent.kt:44`) | Colour `FFB4AB` in both themes, since the page is black in both (12.37:1, computed). A Close button in place of the tap-to-dismiss text. Back stays available | Dismissing is visible, and the message is readable in both themes | A11y 4.5:1; M3 button | Dismiss by button instead of any tap on the text | T10 |
| Loading | `ViewerBody.kt:36-38` white spinner with `testTag(LOADING)` and no description | Keep; description "Loading comic" | TalkBack says what is happening | A11y; COMPOSE §17 | None | T10 |
| No-comic message | `ViewerBody.kt:68-89` two `Text`s with no colour set. The Scaffold's container is black (`ViewerScreen.kt:153`) and its content colour is not set, so the rendered colour is to be measured in T15 | Every viewer page text uses one fixed colour, `FFFFFF`, in both themes, because the page is black in both | Readable whichever theme is set | A11y 4.5:1 | None | T10 |
| Thumbnail ring | `ThumbnailNavBar.kt:111-116`: cell `surfaceVariant` (`FFFFFF`); selected ring 2 dp `primary`. Ring against the bar: light 1.28:1, dark 1.06:1. Ring against the cell: light 1.90:1, dark 16.30:1 (computed) | Ring in `onSurface` and 3 dp wide. Against the bar: light 11.55:1, dark 16.22:1 (computed). The outer edge, which meets the bar, is the visible one | The current page is found in both themes | A11y 1.4.11: a state indicator at 3:1 | None | T10 |
| Page-flip sound | `settings:ui/components/ViewerSettingsSection.kt:67-72` switch; the sound never plays (`CurlPages.kt:77-79`) | Not changed by this plan; see Q2 | - | - | None | Q2 |
| Page turning | `CurlPages.kt:19-20`, `:115-118` taps 30 / 40 / 30; centre toggles the bars `:120-128` | No change: reading navigation is protected (section 3.4) | - | - | None | - |
| Webtoon mode | `viewer:ui/components/WebtoonContent.kt:106-109` clickable column toggles the bars; page padding 4 dp (`:133`); placeholder 400 dp (`:148`); pages fill the width (`:141`) | Page width capped at a value set in T11 (720 dp proposed) and centred on wide windows | Pages keep a comic's proportions on a tablet | Adaptive | Narrower column on wide windows | T11 |
| Toasts | `ViewerScreen.kt:82-89` `Toast` for `ShowError` and `ShowMessage`. Sources: `ViewerViewModel.kt:243, :247, :255, :356, :376` | The shared snackbar pattern (E7, section 6) | Messages stay with the bars | M3 snackbar | Same text, new surface | T10 |
| Overflow menu | `ViewerBars.kt:82-110` one item, "Set as cover", disabled while `isSettingCover` | No change | - | M3 menu | None | - |
| Bottom bar and page count | `ViewerBars.kt:113-150` background `surface` at 85 % (`:127`); page count in `onSurface`, `bodyMedium` (`:145-146`) | No change | - | - | None | - |

**Interaction review.** Open a comic: one tap on Home, unchanged. Turn a page: a drag or a tap, unchanged. Jump to a page: a tap on a thumbnail, unchanged. Show or hide the bars: a tap in the centre, unchanged. Back: the arrow or the system back, unchanged. Clear an error: today, a tap anywhere on the text; after T10, a Close button.

**Adaptive.** Compact, portrait and landscape: as today. Expanded: the curl pages fill the window; the webtoon column is capped (T11). The existing double-page setting is unchanged. No second pane, and no posture-driven spread (section 12).

**Previews.** Present: `ViewerBars.kt` one function, phone and tablet (`:153-166`); `ViewerBody.kt` one function, the empty state, phone and tablet (`:91-95`); `ThumbnailNavBar.kt` 4 annotations; `WebtoonContent.kt` 4 annotations; `CurlPages.kt` 2 annotations. `ViewerScreen.kt` has none. Gaps: the loading, error and webtoon states, the selected and unselected thumbnail, the dark theme, and landscape.

### 5.4 S4 Settings

**Reachability:** from the Home top bar, `home:ui/widgets/HomeTopBar.kt:81-92` (`app:navigation/NavDisplay.kt:47`). No access condition.

**Today.** `SettingsScreen` (`settings:ui/SettingsScreen.kt:71-135`) wires the privacy switches and the pending confirmation (`:88`), shows a toast when a save fails (`:96-100`), and refreshes the permission statuses (`:102-106`). `SettingsScreenContent` (`:138-159`) is a `Scaffold` with a back guard and a `BackHandler`; `SettingsTopBar` is at `:163-179`. `SettingsList` (`:199-231`) is one `LazyColumn` with horizontal padding of `paddingLarge` (`:199-203`) and these sections in order: permissions, monitored folders, viewer settings, app start, manage categories, data management, privacy switches, privacy options (`:205-231`). A full-screen spinner shows only while the permission statuses and the folders are both empty (`:234-240`). The effects are handled in `settings:ui/SettingsScreenWiring.kt:40-56`: permission requests, app-settings and folder-picker launches, toasts, the confirmation dialog, and navigation to Categories through `navigationViewModel.navigateToCategories()` (`:52`).

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Section order | `SettingsScreen.kt:205-231`: eight sections in one list, the reading settings between the folders and the privacy settings | Three groups, each a titled card: Library (folders, categories, data management), Reading (viewer settings, app start), Privacy and permissions (permissions, privacy switches, privacy options) | A task is found under the heading that names it | M3 list and card; content first | None | T13 |
| Permissions | `settings:ui/components/PermissionsSection.kt:62-105`. Title `:68-74`; rows `:84-103`. Each row: name at 16 sp (`:135`), description at 12 sp in `pageSecondaryText` (`:139-141`; light 10.80:1, dark 6.69:1, computed). The rows sit on the page, not on a card | When every permission is granted, one row "Permissions granted" that expands on tap. When one is missing, only the missing rows show. The expanded state is kept with `rememberSaveable` | The common case takes one line | M3 list; A11y | None | T13 |
| Permission names | `PermissionsSection.kt:36-44`: names are derived from the manifest string (`substringAfterLast('.')`) in English for every permission except notifications. Descriptions fall back to one generic string for all others (`:47-52`) | Name and description resources for every permission the app requests (strings skill) | Labels appear in the user's language | COMPOSE §15 | None | T13 |
| Permission buttons | `PermissionsSection.kt:144-156`: "Grant permission" or "App settings", each guarded (`:90-95`) | No change | - | M3 button; UI_RULES §19 | None | - |
| Folder list | `settings:ui/components/MonitoredFoldersSection.kt:48-97`. "Add folder" full width (`:62-73`, test tag). Rows keyed by URI (`:84-95`). A row opens the folder on tap (`:113-119`). Its delete `IconButton` (`:134-143`) names the folder in its description and is tinted `errorOnBackground` | No change. The removal asks first (commit 04c3124) through `SettingsConfirmation.kt:26-61` | - | M3 list | None | - |
| Viewer settings card | `settings:ui/components/ViewerSettingsSection.kt:39-77`: one `Card` with the preload stepper (`:80-114`, 0 to 5 pages, `MAX_PRELOAD_PAGES` `:37`) and three switch rows: webtoon, double page, page-flip sound (`:53-72`) | No change to the rows. The page-flip sound row waits for Q2 | - | M3 card | None | Q2 |
| Preload stepper | `ViewerSettingsSection.kt:96-100`: the count is a bare `Text` beside two `IconButton`s, whose ends are disabled (`:92`, `:107`) | The count is part of the row's text, and the two buttons keep their descriptions. The value is announced with the row | The current value is heard when the row is focused | A11y: state in the control's own text | None | T13 |
| Switch rows | `ViewerSettingsSection.kt:118-140` `SwitchRow`: a `ListItem` whose tap and whose `Switch` share one guard; colours `settingsRowColors` (`settings:ui/components/SettingsColors.kt:28-36`) and `settingsSwitchColors` (`:42-46`). The unchecked switch takes Material's defaults: thumb `outline`, light 3.47:1 and dark 3.17:1 on its track (computed, default track assumed) | No change | - | M3 switch; A11y 3:1 for the switch | None | - |
| App start | `settings:ui/components/AppStartSection.kt:26-44`: one card, one switch row "return to last screen", on by default (`:23`) | No change | - | - | None | - |
| Manage categories | `settings:ui/components/SettingsActionSections.kt:40-61`: a card with a `ListAlt` icon (described) and a `ListItem` that sends `NavigateToCategoriesClicked` through a guard | Moves to the Library group. Otherwise no change | - | M3 list | None | T13 |
| Data management | `SettingsActionSections.kt:63-93`: one card with "Clear local database" (`:74-82`, test tag, disabled while clearing) and "Rescan comic folders" (`:84-89`). Neither has an icon or a guard; the comments name UI_RULES §19 as the reason, and the confirmation carries the guard (`SettingsConfirmation.kt:40-41`) | Clear's title in the scheme's `error` colour: light `BA1A1A` 6.13:1 on the card, dark `FFB4AB` 9.60:1 (computed). Both rows get a described icon | The destructive row is marked before it is read | M3 list; A11y: the label says what the colour means | None | T13 |
| Privacy options | `SettingsActionSections.kt:99-149`: a card with a `Policy` icon (described), shown only where the consent platform requires it (KDoc `:95-98`). A failure shows a toast with the consent SDK's own message (`:113-120`) | Keep the row. The error toast shows a resource text with the error code, not the SDK's message | The error is in the app's language | COMPOSE §15 | None | T13 |
| Privacy switches | `settings:ui/components/PrivacySwitchesSection.kt:26-62`: one card, three switch rows: crash reports, usage data, session recording (`:35-57`). Defaults: crash reports on, the other two off (`PrivacySwitches.kt:7-9`) | No change to the rows; moved under Privacy and permissions | - | - | None | T13 |
| Confirmation dialog | `settings:ui/components/SettingsConfirmation.kt:26-61`: `AlertDialog`; its text in `onSurface` (`:31`, `:38`). The confirm `TextButton` (`:42-48`, `action_confirm`) and the cancel `TextButton` (`:52-58`) share one colour, `onSurface` | Confirm in the `error` colour when the action removes data: light `BA1A1A` 5.26:1 on the dialog's `EBE7E6`, dark `FFB4AB` 8.45:1 on `2A2A2A` (computed). Cancel unchanged | The destructive answer is marked | M3 dialog; A11y | None | T13 |
| Load spinner | `SettingsScreen.kt:234-240`: full-screen spinner while the permissions and the folders are both empty | No change | - | - | None | - |
| Save-failure toast | `SettingsScreen.kt:96-100` | The shared snackbar (E7) with the same text | Readable and dismissable, like Home's | M3 snackbar | Same text, new surface | T04 |
| Back and top bar | `SettingsScreen.kt:138-159` back guard and `BackHandler`; `SettingsTopBar` `:163-179` | No change | - | - | None | - |

**Interaction review.** Turn a switch on: one tap on the row or the switch, unchanged. Add a folder: one tap, then the system picker, unchanged. Remove a folder: the bin, then the confirmation, unchanged. Clear the library: the row, then the confirmation, unchanged. Change the preload count: two taps on the stepper, unchanged. Grant a permission: one tap, unchanged; after T13 the granted set is one row.

**Adaptive.** Compact: as today. Medium and expanded: the list is capped at 600 dp and centred (T13). Landscape on a phone: full width, as today.

**Previews.** Present, each as phone and tablet: `PermissionsSection.kt:192-245`, four state functions (none required, granted, rationale, permanently denied); `MonitoredFoldersSection.kt:161-213`, three (empty, data, busy); `ViewerSettingsSection.kt:152-183`, three (default, no preload, maximum preload); `AppStartSection.kt:47-62`, two (on phone and tablet, off in dark on phone); `PrivacySwitchesSection.kt:65-82`, two (default phone and tablet, on in dark on phone); `SettingsActionSections.kt:152-163`, one; `SettingsConfirmation.kt:63-81`, one. `SettingsScreen.kt` carries 9 annotations, which T15 checks against the screen states. Gaps: the dark theme for most sections, the landscape size, and the 200 % font scale.

### 5.5 S5 Categories

**Reachability:** from Settings, "Manage categories" (`settings:ui/components/SettingsActionSections.kt:40-61`, `settings:ui/SettingsScreenWiring.kt:52`), the route at `app:navigation/NavDisplay.kt:50`. No access condition.

**Today.** `CategoriesScreen` (`categories:ui/CategoriesScreen.kt:40-64`) collects the effects: a `Toast` for `ShowToast` (`:52-54`) and back navigation (`:56-58`). `CategoriesScreenContent` (`:66-113`) is a `Scaffold` with a back guard and a `BackHandler` (`:73-77`), a `TopAppBar` titled by `manage_categories_title` (`:81-92`), and an add `FloatingActionButton` (`:94-102`). The body, `categories:ui/components/CategoriesContent.kt:36-78`, shows a centred spinner only while loading with no categories (`:42-47`), a centred error line in `colorScheme.error` (`:48-56`), a centred empty message (`:57-64`), or a `LazyColumn` of rows (`:65-76`). A row (`:81-113`) has the name, an edit `IconButton` and a delete `IconButton`, each naming the category in its description (`:102`, `:110`). The edit dialog (`categories:ui/components/CategoryEditDialog.kt:21-58`) has one `OutlinedTextField` and two `Button`s: "Save" (`:42-50`, disabled while the name is blank or saving) and "Cancel" (`:51-56`). The delete dialog (`categories:ui/components/CategoryDeleteDialog.kt:21-46`) has two `Button`s, "Delete" (`:30-38`) and "Cancel" (`:39-45`). Save and delete are guarded in the ViewModel (`categories:ui/CategoriesViewModel.kt:108-112`, `:123-127`). Save closes the dialog before the write (`:180`), so the dialog never shows its saving state. A load failure sets `error` and sends a toast (`:153-158`), and the error line has no retry. A refused name (`refusalOf`, `:174-177`) shows a toast and leaves the dialog open.

| Element | Today (file:line) | Proposed change | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| Top bar | `CategoriesScreen.kt:81-92` title, back `IconButton` with `action_back` and its test tag; back guard `:73-77` | No change | - | M3 top app bar | None | - |
| Category name | `CategoriesContent.kt:96` `Text(category.name)` with no `maxLines` | Two lines at most, then an ellipsis | A long name does not push the buttons out of view | M3 list | None | T12 |
| Row buttons | `CategoriesContent.kt:98-111`: edit and delete `IconButton`s, each with the name in its description. Delete is disabled while a delete runs (`:70`, `:107`) | No change | - | M3 icon button | None | - |
| Delete dialog | `CategoryDeleteDialog.kt:30-45`: "Delete" and "Cancel" are both filled `Button`s with the same weight. Neither is marked as destructive. The text is `onSurface` (`:25`) | "Delete" filled in the `error` colour with `onError` text: light `FFFFFF` on `BA1A1A` 6.46:1, dark `690005` on `FFB4AB` 7.72:1 (computed). "Cancel" as a `TextButton`. Labels unchanged | The destructive answer is marked | M3 dialog; A11y: the label says what happens | None | T12 |
| Edit dialog field | `CategoryEditDialog.kt:33-40`: `OutlinedTextField`, label `category_name_label`, `singleLine`, `dialogTextFieldColors` (`core:theme/Color.kt:186-194`). No `ImeAction` and no focus request in any UI module | `ImeAction.Done`: the key saves a valid name. The field is focused when the dialog opens | Typing starts at once; the key finishes the task | M3 text field; A11y | The Done key saves | T12 |
| Name refused | `CategoriesViewModel.kt:174-177`: `refusalOf` sends a toast and the dialog stays open. Save is disabled while the name is blank (`CategoryEditDialog.kt:45`) | The refusal shows under the field as supporting text, and the toast is removed for this case | The error sits where the fix happens | M3 text field: supporting text; A11y: announced with the field | Toast replaced by inline text | T12 |
| Saving | `CategoryEditDialog.kt:45` disables Save while `isSaving`, but `CategoriesViewModel.kt:180` closes the dialog before the write, so the state is never on screen. The list shows its spinner only when it is empty (`CategoriesContent.kt:42-47`) | The dialog stays open until the write ends, Save shows a progress indicator, and the dialog closes on success | The user sees the save and its outcome in place | COMPOSE §17 loading state | The dialog closes after the write, not before it | T12 |
| Load error | `CategoriesContent.kt:48-56` in `colorScheme.error`: light `BA1A1A` on the page `231F20`, 2.52:1; dark `FFB4AB` on `FFFFFF`, 1.70:1 (computed). No retry, though the text says "Please try again" | Colour from `errorOnBackground` (light `FFB4AB` 9.60:1, dark `BA1A1A` 6.46:1, computed). A Retry button that reruns the load, through a public function in place of the private `loadCategories()` (`CategoriesViewModel.kt:149`) | A failure can be retried in place | COMPOSE §17 error with retry; A11y 4.5:1 | New public function; new button | T01, T12 |
| Empty list | `CategoriesContent.kt:57-64` centred text, no action | One action "Add category" that opens the add dialog (the existing `CategoryAdd` intent) | One tap from an empty list | COMPOSE §17 empty state | None | T12 |
| Add action | `CategoriesScreen.kt:94-102` `FloatingActionButton`, description `add_category_desc`, §19 exempt comment `:95` | No change. The empty-state action repeats it, which is intended | - | M3 FAB | None | - |
| Outcome messages | `CategoriesScreen.kt:52-54` `Toast`. Sources: `CategoriesViewModel.kt:158, :176, :185, :188, :195, :242, :248, :258, :264` | The shared snackbar (E7) with the same texts | Readable and dismissable, like Home's | M3 snackbar | Same messages, new surface | T04 |

**Interaction review.** Add: the FAB, the name, Save; after T12, the Done key also saves. Edit: the row's edit button, the change, Save; unchanged. Delete: the bin, then Delete; unchanged. Back: the arrow or the system back; unchanged.

**Adaptive.** Compact: as today. Medium and expanded: the list is capped at 600 dp and centred (T12). The dialogs keep the Material width. Landscape on a phone: full width.

**Previews.** Present: `CategoriesScreen.kt:116-193`, six state functions (main, main dark, with dialog, with dialog dark, empty, empty dark), phone and tablet; `CategoriesContent.kt:124-165`, five (loading, loading dark, error, error dark, deleting), phone and tablet; `CategoryEditDialog.kt:61-131`, five (add, add dark, edit, edit dark, saving), phone and tablet; `CategoryDeleteDialog.kt:48-58`, one function with phone, tablet and phone dark. Gaps: a long name on two lines, the empty list with the new action, and the saving state as the code will produce it.

## 6. Full visual audit, shared and non-screen elements

Each shared element is planned once. The Callers column lists every caller found by a search of the repository (`*.kt`, main and test). Where a caller is a preview or a test, it is marked so.

| Element | Today (file:line) | Callers | Proposed change (once) | Usability gain | Guideline followed | Behaviour impact | Task |
|---|---|---|---|---|---|---|---|
| E1 System splash and window | `app/src/main/java/dev/diegoflassa/comiqueta/MainActivity.kt:42-45` runs `installSplashScreen()` and `enableEdgeToEdge()`. `app/src/main/res/values/themes.xml:4-13` splash background `launcher_color`, which is `#1B1B1B` (`colors.xml:3`). `themes.xml:15-17` the post-splash theme uses `Theme.Material3.DayNight.NoActionBar` and sets no window background. In the dark theme the page is white (`core:theme/Color.kt:121`), so a near-black splash is followed by a white page | One activity, every launch | The splash and the window background take the active scheme's page colour, so the frame between splash and first composition matches the page. The status and navigation bar colours follow the same page | No flash between splash and first screen | M3 colour roles; Android splash guidance | Launch visuals only | T03 (window), T01B (page colour) |
| E2 Theme wrapper and colour roles | `core:theme/ComiquetaTheme.kt:25-47`: `ComiquetaThemeContent` chooses the scheme from `isSystemInDarkTheme()` (`:26`, `:32-40`). Tokens in `core:theme/Color.kt:14-166`. Role helpers `Color.kt:272-454`, including `errorOnBackground` (`:292-301`) and the per-screen list tokens. Dialog field colours `Color.kt:186-194`. Contrast test: `core/src/test/java/dev/diegoflassa/comiqueta/core/theme/ComiquetaColorSchemeContrastTest.kt` | Every screen, every dialog, 82 preview files (`ComiquetaThemeContent`) | One role set, used everywhere (section 8): titles `onSurface`; secondary text `onSurface` at 80 %; cards `surfaceContainer`; errors chosen by the surface they sit on; the per-screen literals `comicListItemTitleTextColor`, `comicListItemSubtitleTextColor`, `comicListItemIconColor` retired. The dark page decision is in T01B | Every text and control readable in both themes | M3 colour roles; A11y 4.5:1 text, 3:1 non-text | Colours only; the list rows and the Statistics cards change | T01, T01B |
| E3 Window scaling | `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/Scaling.kt:8-9` (reference 360 x 640 dp) and `:27-30` (`calculateScale` = square root of width ratio times height ratio). `Dp.scaled()` `core/ui/extensions/DpExtensions.kt:13`; `TextUnit.scaled()` `SpExtensions.kt:13`; `TextStyle.scaled()` `TextStyleExtensions.kt:7`. About 130 non-declaration calls in main sources | Every feature screen and most shared widgets | Text and spacing use Material type roles and fixed dp tokens. Layout changes between window classes come from T03 instead. The helpers are removed after the last caller (T02) | Text size no longer depends on the window's shape: the same role has the same size on a phone and a tablet; the user's font setting is the only size change | M3 type roles; A11y font scale 200 % | Text and spacing sizes change on tablets and in landscape | T02 |
| E4 Zoom and pan | `feature-viewer/.../viewer/ui/components/ZoomablePage.kt:33` (`ZoomablePage`), gesture `:57`, transform applied `:73-76`; 10 previews `:124-171`. Protected by KI-01 and KI-02 | Caller `viewer:ui/components/CurlPages.kt:54`; preview `ZoomablePage.kt:126`; test `feature-viewer/src/test/.../ZoomablePageBackgroundTest.kt:76` | No change to the gesture code. T10 and T11 add tests that pin zoom reset on a page change and across a rotation, and check that a page turn never starts inside a zoomed page | Zoom stays where the user left it, and resets on a new page | A11y: gesture alternatives (the page buttons) stay | None | T10, T11 |
| E5 Scan banner | `home:ui/widgets/ScanBanner.kt:62-79`, overlay `home:ui/home/HomeScreenContent.kt:74-80` | Caller `HomeScreenContent.kt:74`; previews and `ScanBannerResultTest` (test) | Above the list, not over the search field; text and buttons in the banner tokens of E2 | The search stays usable during a scan | M3 banner; A11y | Position only | T08 |
| E6 Banner ad | `home:ui/home/HomeScreenContent.kt:84-91`, gate `:100-109`; `feature-ads/.../BannerAdView.kt`; consent state `app/.../MainActivity.kt:64` (`LocalAdConsentState`) | Home only | No change to eligibility, consent or the ad unit. In landscape the banner sits under the content (T05) | None to the user beyond placement | Protected (brief) | Placement in landscape only | T05 |
| E7 Feedback channel | Toasts: `categories:ui/CategoriesScreen.kt:52-54`, `settings:ui/SettingsScreen.kt:96-100`, `settings:ui/components/SettingsActionSections.kt:113-120`, `viewer:ui/ViewerScreen.kt:82-89`. Snackbar: `home:ui/home/HomeScreenContent.kt:57`, shown in `home:ui/home/HomeScreenWiring.kt:44-54` | Home, Categories, Settings, Viewer | One feedback pattern: a snackbar host per screen, one helper that shows a text with an optional action (Retry where a retry exists). Toasts removed. Home first (T07), then the others | Messages stay on screen until dismissed, and Retry sits beside the message that failed | M3 snackbar; COMPOSE §17 feedback next to its cause | Same texts, new surface; Retry added where a retry exists | T04, then T07, T10, T12, T13 |
| E8 Dialogs | `home:ui/widgets/ComicCategoryDialog.kt:38-96` (radio rows, caller `home:ui/home/ComicOrganizing.kt:22`); `categories:ui/components/CategoryEditDialog.kt:21-58` (caller `CategoriesScreen.kt:107`); `categories:ui/components/CategoryDeleteDialog.kt:21-46` (caller `CategoriesScreen.kt:110`); `settings:ui/components/SettingsConfirmation.kt:26-61`. The consent platform's privacy form is outside the app's UI | Four dialogs in three features, plus tests | One `ComiquetaDialog` wrapper: title, text, confirm, dismiss, and a destructive confirm style. Text colours from E2. The category chooser becomes a bottom sheet (T06). Confirmations stay | One dialog style; the destructive answer is marked | M3 dialog and bottom sheet; A11y | Destructive confirm looks different; no change to what is confirmed | T04; T06 (sheet); T12, T13 (adopt) |
| E9 Menus | Comic menu: `home:ui/widgets/ComicMenu.kt:40-94`, callers `ComicCoverItem.kt:100` and `ComicListItem.kt:81`. Viewer overflow: `viewer:ui/components/ViewerBars.kt:82-110` | Home (two callers), Viewer | The comic menu stays a dropdown in place. Long-press on a list row opens the same menu. Category assignment leaves the menu for a sheet (E8). The viewer overflow keeps its one item | One place for every per-comic action, reached two ways | M3 menu; A11y long-press label | Long-press added on list rows | T06; T10 |
| E10 Empty states | `home:ui/widgets/EmptyStateContent.kt:37-80`: a `Box` and `Column` that does not scroll (`:43-49`), with the icon described as the button label (`:70-74`). Callers `home:ui/home/HomeScreenContent.kt:132`, `home:ui/widgets/HomeBottomAppBar.kt:280` and `:292`. Categories: `categories:ui/components/CategoriesContent.kt:57-64`, text only. Statistics: none (T09) | Home (three callers), Categories | One `EmptyState`: decorative icon (description null), headline, supporting text, an optional action; scrolls when the window is short | A dead end always has a way out | M3 empty state; COMPOSE §17 | Actions added where a task exists | T04; adopt in T07, T09, T12 |
| E11 Loading states | Home: `HomeScreenContent.kt:122-129` (one spinner, test tag `LOADING`). Statistics: `StatisticsScreen.kt:81-87`. Viewer: `viewer:ui/components/ViewerBody.kt:36-38`. Categories: `CategoriesContent.kt:42-47`. Settings: `SettingsScreen.kt:234-240` (full screen) | Five screens | One `LoadingState`: a centred spinner with a description; for lists, a skeleton that stops when the system animator duration scale is 0 | The user knows the app is working and what it is loading | COMPOSE §17 loading state | Skeleton on Home (T07) | T04; T07 |
| E12 Error states | Home: `HomeViewModel.kt:348-353` sets the error, and no composable draws it (see 5.1). Statistics: `StatisticsScreen.kt:91-99`. Viewer: `viewer:ui/components/ViewerBody.kt:54-65`. Categories: `CategoriesContent.kt:48-56` | Four screens | One `ErrorState`: message in the page-aware error colour (E2), a Retry where the ViewModel has a retry, and a Back where the screen cannot work without its data | A failure says what happened and offers the next step | COMPOSE §17 error with retry; A11y 4.5:1 | New Retry functions (T07, T09, T12) | T04; T07, T09, T10, T12 |
| E13 Section header | `home:ui/widgets/SectionHeader.kt:56-126`: title at 18 sp bold (`:66-72`); the whole row and a second icon button toggle (`:56`, `:74-82`); the view choice is two icon buttons (`:94-126`). Callers `home:ui/widgets/ComicsContent.kt:131`, `:159`; tests `HomeWidgetSemanticsTest`, `SectionHeaderContrastTest`, `SectionHeaderTest` | Home | Title in `titleMedium`. The view choice becomes a two-segment button. One toggle target per row | The current view is read from the control's label and shape | M3 segmented button; type roles | Control type changes; behaviour the same | T06 |
| E14 Comic items | Cover: `home:ui/widgets/ComicCoverItem.kt:51-97`, placeholder `ic_placeholder_comic` `:64-65`. List row: `home:ui/widgets/ComicListItem.kt:61-168`, placeholder `:92-93`, paging placeholder line `:119`. Shelf: `home:ui/widgets/HorizontalComicsRow.kt:47-100`. Callers: `ComicsContent.kt` only | Home | Covers 2:3 with the title beneath on two lines; list titles on two lines; progress and read marks in the E2 tokens; the check glyph stays with the read mark | Comics are told apart on the shelves and in the grid; progress and read state are visible on every cover | M3 cards; A11y 3:1 non-text; COMPOSE §10 | Titles shown on shelves | T01, T06 |
| E15 Settings rows and switches | `settings:ui/components/ViewerSettingsSection.kt:118-140` (`SwitchRow`), `:142-149` (`RowDivider`); colours `settings:ui/components/SettingsColors.kt:19-46`; list rows in `SettingsActionSections.kt` and `PermissionsSection.kt` | Every Settings section | One row component for every Settings row (leading, text, supporting, trailing), with `stateDescription` on the switch and the stepper. Groups from T13 | Every setting reads the same way | M3 list item; A11y state | None | T13 |
| E16 Top app bars | Home `home:ui/widgets/HomeTopBar.kt:37-94`; Statistics `StatisticsScreen.kt:53-72`; Viewer `viewer:ui/components/ViewerBars.kt:43-79` (surface at 85 %, `:73`); Categories `CategoriesScreen.kt:81-92`; Settings `settings:ui/SettingsScreen.kt:163-179` | Five screens | One `ComiquetaTopBar`: title (one line, ellipsis), navigation icon or none, actions, and a compact variant for landscape. The viewer keeps its translucent surface as a parameter | One bar, one title style, one place for Back | M3 top app bar; COMPOSE §11 | Title ellipsis | T04; T05 (Home collapse), T10 (viewer) |
| E17 Bottom bar, FAB and rail | `home:ui/widgets/HomeBottomAppBar.kt:55-127` and `:211-245` (centre FAB); destinations `home:ui/widgets/BottomNavItem.kt:38-60` (callers `HomeBottomAppBar.kt:168`, `:176`, `:193`, `:201`); geometry `home:ui/widgets/HomeBottomBarGeometry.kt:35-53` | Home | Portrait format kept (decision 1). Colours from E2. In landscape the same four destinations and the FAB go to a navigation rail (T05) | The same destinations in both orientations | M3 bottom app bar, navigation rail | Landscape layout only | T05 |
| E18 Back and guards | BackHandler: `CategoriesScreen.kt:73-77`, `SettingsScreen.kt:138-159`, `StatisticsScreen.kt:58-72`. Viewer back button `viewer:ui/components/ViewerBars.kt:59-69`. Guard mechanism `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/guard/BounceGuard.kt:26-60` (`rememberBounceGuard`, `:56`) | Every screen | No change to the guard mechanism. One helper so that the arrow and the system Back share one guard in every screen (UI_RULES §19.6) | Back works the same everywhere | Android predictive Back; UI_RULES §19 | None | T04 |
| E19 Text fields | Search: `home:ui/widgets/ComicSearchField.kt:49-84` (no clear, no IME action). Dialog field: `categories:ui/components/CategoryEditDialog.kt:33-40`. Colours `core:theme/Color.kt:168-179` (search) and `:186-194` (dialog) | Home search; Categories edit dialog | One `ComiquetaTextField`: `surfaceContainerHigh` fill, outline border (3:1), IME action per field (`Search` on Home, `Done` in dialogs), a clear action where a query can be cleared | Fields are findable, clearable and submittable with the keyboard's own key | M3 text field; A11y 3:1 border | Clear button; the keyboard key acts | T04; T06 (search); T12 (dialog) |

**Interaction review of the shared layer.** The most frequent actions are the ones the shared elements carry: open a comic (E14, one tap), search (E19), go Back (E18), confirm a delete (E8). Each keeps its tap count. What changes is the feedback (E7) and the failure path (E12).

## 7. Consistency patterns

The patterns below must look and work the same everywhere. Each names the shared component that carries it, so the screens converge on one solution.

| Pattern | Where it differs today (file:line) | Shared component that carries it | Task |
|---|---|---|---|
| Section title | Settings `titleLarge` with padding (`PermissionsSection.kt:68-74`, `MonitoredFoldersSection.kt:54-60`); Home 18 sp bold (`SectionHeader.kt:66-72`); Statistics in `primary` (`StatisticsContent.kt:152-157`) | One `SectionTitle` in `titleMedium`, `onSurface` | T04 |
| List row | Home `ComicListItem` in a `Card` with one-line title (`:116`); Settings `ListItem` rows (`SettingsActionSections.kt:46-57`); Categories plain `Row` (`CategoriesContent.kt:80-113`) | `SettingsRow` (E15) for settings; `ComicListItem` (E14) for comics; the categories row adopts the settings row | T06, T12, T13 |
| Delete confirmation | Folder removal asks first (`SettingsConfirmation.kt:26-61`); category delete (`CategoryDeleteDialog.kt:30-45`), two equal filled buttons; clear library (`SettingsConfirmation.kt`) | `ComiquetaDialog` destructive style (E8) | T04; T12; T13 |
| Form error | Category name refusal is a toast (`CategoriesViewModel.kt:174-177`); the field has no error text | Supporting text of `ComiquetaTextField` (E19) | T04; T12 |
| Primary action place | Dialog confirm is the right-hand button in every dialog; the Home primary action is the centre FAB (`HomeBottomAppBar.kt:211-245`); Categories' is the FAB (`CategoriesScreen.kt:94-102`); Statistics and Viewer have none | Dialog: right-hand confirm (E8). Screen: one FAB or bottom action per screen, chosen by T05, T12 | T04; T12 |
| Empty state | Home (`EmptyStateContent.kt:37-80`), Categories (`CategoriesContent.kt:57-64`, text only), Statistics (none) | `EmptyState` (E10) | T04; T07, T09, T12 |
| Loading | Five spinners (E11) | `LoadingState` (E11) | T04 |
| Error and retry | Statistics and Viewer show text only; Categories tells the user to try again with no button | `ErrorState` (E12) | T04 |
| Feedback after an action | Toast (Categories, Settings, Viewer) or snackbar (Home) | Feedback helper (E7) | T04 |
| Filter bar | Home category tabs are a `SecondaryTabRow` with fixed widths (`CategoriesSection.kt:51-98`) | A filter row of chips (`FilterChip`) in one component, used by Home only | T06 |
| Text sizes | Literal `sp` values (`PermissionsSection.kt:135`, `:139`, `SectionHeader.kt:66`); window-scaled sizes (E3) | Material type roles only (E3) | T02 |
| Icon descriptions | Null where the label speaks (`BottomNavItem.kt:52`); described where a label exists (`EmptyStateContent.kt:70-74`, the icon repeats the button label) | Rule: decorative icons have a null description; meaningful icons have one (COMPOSE §11) | T04; T07 |
| Error colour | `colorScheme.error` on the page in Statistics (`StatisticsScreen.kt:91-99`), Categories (`CategoriesContent.kt:55`) and Viewer (`ViewerBody.kt:57`); `errorOnBackground` in Settings (`PermissionsSection.kt:174`) | `errorOnBackground` generalised to the surface it sits on (E2) | T01 |
| Dialog text colour | Set explicitly in `SettingsConfirmation.kt:31-38` and `CategoryDeleteDialog.kt:25`; default elsewhere | `ComiquetaDialog` sets it once (E8) | T04 |
| Card or no card | Settings permissions sit on the page (`PermissionsSection.kt:121`); other Settings sections sit in cards (`SettingsActionSections.kt:45`) | Cards for every group (T13) | T13 |
| Preview naming and profiles | `Xxx · State · Device` names and the phone and tablet pair (PREVIEW_STANDARD §1); `HomeScreenPreviews.kt` and `HomeScreenStatePreviews.kt` are separate files (PREVIEW_STANDARD §4 breach) | The standard, enforced by T15 | T15 |
| Guard on taps | Every tap is guarded (`rememberBounceGuard`) except the §19-exempt ones, each with a comment | `rememberBounceGuard` (E18); the exemption comments stay | T04 |

## 8. Colour tokens and contrast table, both themes

Source evidence: `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Color.kt`. Every contrast value is WCAG 2.x relative luminance, computed from the hex values in the source, and composited where a colour carries alpha. "Predicted" marks a value that depends on a Material 3 default the code does not set; those are checked in the rendered pass (T15). The dark page has two candidates: the current white page (`Color.kt:121`) and the near-black candidate used only if owner decision Q1 is "swap". No value below is a render result.

### 8.1 Existing roles

| Role | Light (value, source) | Dark (value, source) | Used by |
|---|---|---|---|
| `background` (the page) | `231F20` (`Color.kt:56`) | `FFFFFF` (`Color.kt:121`) | Every Scaffold page |
| `onBackground` | `FFFFFF` (`:57`) | `333333` (`:122`) | Text on the page; `pageSecondaryText` (`settings:ui/components/SettingsColors.kt:19-21`) |
| `surface` | `FCF8F8` (`:58`) | `231F20` (`:123`) | Top and bottom bars, list rows by default, the Material card default (predicted) |
| `onSurface` | `1C1B1B` (`:59`) | `F8F8F8` (`:124`) | Titles on surface |
| `surfaceVariant` | `FFFFFF` (`:60`) | `FFFFFF` (`:125`) | Statistics cards (`StatisticsContent.kt:144-149`), thumbnail cells (`ThumbnailNavBar.kt:111`) |
| `onSurfaceVariant` | `444748` (`:61`) | `333333` (`:126`) | Subtitles, row labels (`StatisticsContent.kt:189-201`) |
| `primary` | `BCBCBC` (`:37`) | `231F20` (`:104`) | Section titles (`StatisticsContent.kt:152-157`), the progress fill, tab and bar selections |
| `secondary` | `5F5E5E` (`:42`) | `C8C6C5` (`:108`) | Switch track when on (`SettingsColors.kt:43-46`) |
| `error` | `BA1A1A` (`:52`) | `FFB4AB` (`:117`) | Error text (Statistics, Categories, Viewer) |
| `outline` | `747878` (`:62`) | `8E9192` (`:127`) | Switch thumb when off (predicted default) |
| `surfaceContainer` | `F1EDEC` (`:72`) | `201F1F` (`:137`) | Not used by any card today |
| `surfaceContainerHigh` | `EBE7E6` (`:73`) | `2A2A2A` (`:138`) | The ground of a dialog (predicted default) |
| `comicListItemTitleTextColor` | `000000` (`:98`) | `000000` (`:163`) | Comic list titles |
| `comicListItemSubtitleTextColor` | `B1B1B1` (`:99`) | `B1B1B1` (`:164`) | Comic list subtitles |
| `comicListItemIconColor` | `333333` (`:100`) | `333333` (`:165`) | Chevron and menu icon in comic rows |
| `bottomAppBarUnselected*` | `BCBCBC` (`:85`, `:87`) | `BCBCBC` (`:150`, `:152`) | Unselected bottom destinations |
| `trackBarThumbColor` | `333333` (`:95`) | `333333` (`:160`) | Progress fill |

### 8.2 Proposed role set (T01, and T01B for the dark page)

| Role | Light (T01) | Dark (T01, current page) | Dark (T01B, if Q1 = swap) | Rule |
|---|---|---|---|---|
| Page | `231F20`, unchanged | `FFFFFF`, unchanged until Q1 | `0E0E0E` | The page is `background`; no literal page colours |
| Bars | `surface` `FCF8F8` | `surface` `231F20` | `surface` `141313` | Bars sit on the page |
| Card | `surfaceContainer` `F1EDEC` | `surfaceContainer` `201F1F` | `surfaceContainer` `1C1B1B` | Every card, Statistics included |
| Field and dialog ground | `surfaceContainerHigh` `EBE7E6` | `surfaceContainerHigh` `2A2A2A` | `surfaceContainerHigh` `2A2A2A` | Text fields and dialogs |
| Title text | `onSurface` `1C1B1B` | `onSurface` `F8F8F8` | `onSurface` `F8F8F8` | Replaces the three list literals |
| Secondary text | `onSurface` at 80 % | `onSurface` at 80 % | `onSurface` at 80 % | Subtitles and descriptions |
| Tertiary icon and bottom bar unselected | `onSurface` at 70 % | `onSurface` at 70 % | `onSurface` at 70 % | Icons and labels that are not selected |
| Error on a card or dialog | `error` `BA1A1A` | `error` `FFB4AB` | `error` `FFB4AB` | Chosen by the surface |
| Error on the page | `errorOnBackground` `FFB4AB` | `errorOnBackground` `BA1A1A` (white page) | `errorOnBackground` `FFB4AB` | Chosen by the page |
| Control border | `outline` `747878` | `outline` `8E9192` | `outline` `8E9192` | 3:1 minimum |
| Secondary fill (progress, read mark) | `secondary` `5F5E5E` | `primary` `231F20` on the track (progress); `secondary` `C8C6C5` (read mark) | `onSurface` `F8F8F8` on the track (progress); `secondary` `C8C6C5` (read mark) | Fills on the card |
| Read mark glyph | `onSecondary` `FFFFFF` on `secondary` | `onSecondary` `313030` on `secondary` | the same | The check glyph carries the state, not the colour alone |

### 8.3 Contrast, foreground on the surface it sits on

| Pair | Light today | Light proposed | Dark today (white page) | Dark proposed (current page) | Dark proposed (T01B) | Status and task |
|---|---|---|---|---|---|---|
| List title on card | 19.92 (`000000` on `FCF8F8`) | 14.78 (`1C1B1B` on `F1EDEC`) | 1.29 (`000000` on `231F20`) | 15.48 (`F8F8F8` on `201F1F`) | 16.18 (`F8F8F8` on `1C1B1B`) | Dark fails today; T01, T06 |
| List subtitle on card | 2.03 (`B1B1B1` on `FCF8F8`) | 8.19 (80 % on `F1EDEC`) | 7.60 (`B1B1B1` on `231F20`) | 10.34 (80 % on `201F1F`) | 10.70 (80 % on `1C1B1B`) | Light fails today; T01, T06 |
| Section title, Statistics | 1.90 (`BCBCBC` on `FFFFFF`) | 14.78 (`1C1B1B` on `F1EDEC`) | 16.30 (`231F20` on `FFFFFF`) | 15.48 (`F8F8F8` on `201F1F`) | 16.18 (`F8F8F8` on `1C1B1B`) | Light fails today; T01, T09 |
| Tertiary icon on card | 11.99 (`333333` on `FCF8F8`) | 5.89 (70 % on `F1EDEC`) | 1.29 predicted (`333333` on `231F20`) | 8.20 (70 % on `201F1F`) | 8.47 (70 % on `1C1B1B`) | Dark fails today; T01 |
| Error on page | 2.52 (`BA1A1A` on `231F20`) | 9.60 (`FFB4AB` on `231F20`) | 1.70 (`FFB4AB` on `FFFFFF`) | 6.46 (`BA1A1A` on `FFFFFF`) | 11.37 (`FFB4AB` on `0E0E0E`) | Fails today in both; T01, T01B |
| Error on card | 5.56 (`BA1A1A` on `F1EDEC`) | 5.56 | 9.68 (`FFB4AB` on `201F1F`) | 9.68 | 10.12 (`FFB4AB` on `1C1B1B`) | Passes; T01 |
| Control border | 4.24 (`747878` on `FCF8F8`) | 3.84 (`747878` on `F1EDEC`) | 5.13 (`8E9192` on `231F20`) | 5.18 (`8E9192` on `201F1F`) | 5.41 (`8E9192` on `1C1B1B`) | Passes; T01 |
| Bottom bar, unselected | 1.80 (`BCBCBC` on `FCF8F8`) | 6.21 (70 % on `FCF8F8`) | 8.58 (`BCBCBC` on `231F20`) | 8.15 (70 % on `231F20`) | re-measure | Light fails today; T01 |
| Bottom bar, selected | 11.99 (`333333` on `FCF8F8`) | 16.30 (`1C1B1B` on `FCF8F8`) | 16.30 (`FFFFFF` on `231F20`) | 16.30 (`F8F8F8` on `231F20`) | re-measure | Passes; T01 |
| Progress fill on track | 1.86 (`BCBCBC`, computed in 5.1) | 6.00 (`5F5E5E` on track over `F1EDEC`) | 5.07 (`231F20` on track over `231F20`) | 5.05 (`231F20` on track over `201F1F`) | 3.12 (`F8F8F8` on `8E8D8D`) | Light fails today; T01 |
| Read mark, disc | 1.30 (`00FF00` on `FCF8F8`) | 6.46 (`FFFFFF` on `5F5E5E`) | 11.88 (`00FF00` on `231F20`) | 7.73 (`313030` on `C8C6C5`) | 7.73 | Light fails today; T01 |
| Dialog text | 14.00 (`1C1B1B` on `EBE7E6`) | 14.00 | 13.52 (`F8F8F8` on `2A2A2A`) | 13.52 | 13.52 | Passes; unchanged |
| Field text | 11.90 (`333333` on `F8F8F8`) | 14.00 (`1C1B1B` on `EBE7E6`) | predicted | 13.52 (`F8F8F8` on `2A2A2A`) | 13.52 | Passes; T01, T19 |
| Field border | 15.35 (`F8F8F8` on the light page `231F20`; edge visible) | 3.64 (`747878` on `EBE7E6`) | 1.06 (`F8F8F8` on the white page `FFFFFF`; edge almost invisible) | 4.52 (`8E9192` on `2A2A2A`) | 4.52 | Dark fails today; T01 |
| Viewer error, black page | 3.25 (`BA1A1A` on `000000`) | 12.37 (`FFB4AB` on `000000`) | 12.37 | 12.37 | 12.37 | Light fails 4.5:1; T10 |
| Viewer bar title | 11.55 (`1C1B1B` on bar `D6D3D3`) | 11.55 | 16.22 (`F8F8F8` on bar `1E1A1B`) | 16.22 | re-measure | Passes; no change |
| Viewer thumbnail ring | 1.28 vs bar (`BCBCBC`) | 11.55 (`1C1B1B` vs bar) | 1.06 vs bar (`231F20`) | 16.22 (`F8F8F8` vs bar) | re-measure | Fails today; T10 |
| Scan banner | passes (`FFFFFF` on `333333`, `BCBCBC` on `333333`, computed earlier) | unchanged | passes (`231F20` on `F2F2F2`, computed earlier) | unchanged | re-measure | Passes; unchanged |

Notes on the table. Light proposed "Error on page" is the dark-theme colour on the light page, because `errorOnBackground` chooses by scheme; it is listed in the light column because it is the light scheme's page. The dark-today row for error on page is the white page. The predicted rows depend on the Material 3 card and switch defaults, which the code does not set; T15 measures them on a render. "Re-measure" rows depend on the T01B decision and are measured in T01B before the swap is merged.

### 8.4 Overlays and system bars

| Surface | Source | Value | Status |
|---|---|---|---|
| Viewer bars over black | `viewer:ui/components/ViewerBars.kt:73`, `:127` (`surface` at 85 %) | light `D6D3D3` over `000000`; dark `1E1A1B` over `000000` (computed) | Text passes (section 8.3); keep |
| Scan banner | `home:ui/widgets/ScanBanner.kt:62-79`; `Color.kt:44-47`, `:110-112` | `secondaryContainer` with its own pair | Passes (summary of the earlier computation); keep |
| System bars | `core:theme/ComiquetaTheme.kt:41`: the activity draws edge to edge and picks the icon colour; `app/src/main/res/values/colors.xml:3` `launcher_color` `#1B1B1B` for the splash status bar | Icon colour follows the system theme, not the page | Predicted mismatch in the dark theme under the white page; T03 measures it |
| Consent and ad surfaces | system and ad SDK | not styled by the app | Outside the palette; no change |

## 9. Adaptive layouts

### 9.1 Size classes and postures used

- Width (brief): compact below 600 dp; medium 600 to 839 dp; expanded 840 to 1199 dp; large 1200 to 1599 dp; extra-large from 1600 dp.
- Height (brief): compact below 480 dp; medium 480 to 899 dp; expanded from 900 dp.
- Posture (brief): `FoldingFeature` from Jetpack WindowManager. A horizontal fold that is half open is tabletop; a vertical fold that is half open is book. Nothing interactive, and no text, is placed across the fold.
- The code today: its own breakpoints of 600 and 840 dp for the comic grid (`home:ui/widgets/ComicsContent.kt:48-49`, read by `:251-259`); a scale from the window's short side for the bottom bar (`home:ui/widgets/HomeBottomBarGeometry.kt:35-53`); and the `.scaled()` helpers (E3). The catalogue has no adaptive or window library today. Clarifications decision 2 approves `material3.adaptive`, `adaptive-navigation3` and `androidx.window`, with a single-pane fallback if `adaptive-navigation3` conflicts. The Compose BOM `2026.12.00` is present (`gradle/libs.versions.toml:45`) and Navigation 3 is `1.2.2` (`gradle/libs.versions.toml:51-52`); whether the BOM manages the adaptive versions is checked in T03 and in the Gradle validation (section 15). Nothing is run here.
- Android recommends window size classes over device names or tablet flags. Nothing in this plan branches on a device model or an `isTablet` flag.

### 9.2 Shared mechanism

- T03 adds one package, `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/adaptive/`, with: `WindowLayoutInfo` (width class, height class, posture), a `rememberWindowLayout()` composable that reads the activity's window size class and the folding feature, and a `ContentWidth` primitive (centres content and caps it at 600, 840 or 1200 dp).
- Dependencies (approved by Clarifications decision 2): `material3.adaptive`, `adaptive-navigation3` and `androidx.window` are added to `gradle/libs.versions.toml`, with versions chosen in T03 against BOM `2026.12.00` and Navigation 3 `1.2.2`. The Gradle rule file is opened before the catalog is edited (`.agents/rules/gradle.md`).
- Layout primitives shared by the screens: `ContentWidth`; the one-pane adaptive grid (Home and Statistics) with a minimum cell width; the navigation rail (T05, landscape windows only) and the bottom bar (every portrait window, decision 1); the bottom sheet, capped at 600 dp wide and at the window height on a short window.
- No two-pane list and detail. The brief allows a second pane only where it helps the user. Here the only detail is the viewer, which is full screen by design (section 5.3), so every screen takes a one-pane adaptive layout. No detail is open when the window narrows, so there is no state to reconcile at a width change.
- State kept through every change: the search query (`home:ui/home/HomeUIState.kt:16`, a `TextFieldState` in the ViewModel); the destination, the category and the view mode (ViewModel); the expanded shelves and sections (`rememberSaveable`, `ComicsContent.kt:79-81`); the list position (`rememberLazyListState`); the viewer page (`viewer:ui/ViewerUIState.kt:14`, held by the ViewModel, with `comic.lastPageRead` as the restore point after process death, `ViewerViewModel.kt:314`); the Settings expanded groups (to add in T13); and the category name being typed (ViewModel state, `CategoriesUIState`). The manifest declares no `configChanges` and no orientation lock (`app/src/main/AndroidManifest.xml:32` sets `adjustResize`), so a rotation recreates the activity and the states above must survive it. T15 pins this with a test per screen.

### 9.3 Screen layouts

| Screen | Compact (below 600 dp) | Medium (600 to 839 dp) | Expanded (840 to 1199 dp) | Large and extra-large | Landscape phone (height compact) | Book or tabletop posture | Previews that show it |
|---|---|---|---|---|---|---|---|
| S1 Home | As today: shelves, tabs, list or grid (grid columns from width) | Grid at 4 columns from 600 dp (`ComicsContent.kt:46`); content capped at 840 dp | Portrait: bottom bar kept (decision 1); landscape: navigation rail at the start (T05); grid from the content width; content capped at 1200 dp | As expanded, capped at 1200 dp | Rail replaces the bottom bar; scan banner above the list | Book in landscape: rail and list left of the fold, grid right. Tabletop: list above the fold; in landscape the destinations sit in a bar below it; in portrait the bottom bar stays | Phone and tablet pairs (`HomeScreenPreviews.kt`, `HomeScreenStatePreviews.kt`); landscape and posture by the rendered check (T15) |
| S2 Statistics | One column | One column capped at 600 dp, centred | Two columns of section cards (T09) | As expanded, capped at 1200 dp | One column; the content scrolls | Book: one column in each half | Phone and tablet pairs (`StatisticsScreen.kt:130-158`) |
| S3 Viewer | Full-screen page with bars | Full-screen page | Full-screen page; webtoon column capped at 720 dp (T11) | As expanded | Full-screen page; bars shorter | Book: the page is laid out in the larger segment and is not split by the fold; the artwork is not cropped (brief) | Phone and tablet pairs (`ViewerBars.kt:153-166`, `ViewerBody.kt:91-95`) |
| S4 Settings | One column, cards | One column capped at 600 dp, centred | As medium | As medium | One column | Book: one column in each half | Phone and tablet pairs (section 5.4) |
| S5 Categories | One column | One column capped at 600 dp, centred | As medium | As medium | One column | One column in each half | Phone and tablet pairs (section 5.5) |
| Dialogs (E8) | Material width | Material width | Material width | Material width | Dialog height scrolls | Centred in the larger segment | Phone and tablet pairs (see section 10) |
| Category chooser (sheet, T06) | Bottom sheet | Bottom sheet capped at 600 dp | As medium | As medium | Full height, scrolling | Bottom sheet in the larger segment | To add (T06) |

### 9.4 Render checks at the width boundaries

Render or test at 599, 600, 839, 840, 1199 and 1200 dp wide, and at 479, 480, 899 and 900 dp high. Posture is first tested with Robolectric posture tests for a book and a tabletop posture (decision 4); an optional foldable AVD check runs during execution, and the owner's device is checked once it is confirmed (the device rule in section 15). Split-screen and rotation are checked on every screen with the states in section 9.2 filled in. A static preview cannot show posture or state retention, so those are checked by the Robolectric tests and, where run, on the foldable AVD or the device.

## 10. Preview coverage, missing states and device matrix

### 10.1 Standard and conflict

- PREVIEW_STANDARD §1 fixes two profiles: phone at `spec:width=1080px,height=2520px,dpi=420` and tablet at `spec:width=1200px,height=2000px,dpi=240`. A dark variant is optional, with `uiMode`. The code follows both (all 215 annotations below use them).
- The brief asks for landscape, unfolded foldable and `Devices.PHONE`, `Devices.FOLDABLE` and `Devices.TABLET` previews as well. Where the brief and a local rule differ, the stricter one is followed (section 3.3). So this plan adds no landscape or foldable profile. Landscape and posture are covered by the render checks in section 9.4 and by the device check in section 15. Adding those profiles would change PREVIEW_STANDARD §1 ("fixed - do not deviate"), which needs an owner decision; it is recorded in section 13 and in the closing reply, not as one of Q1 to Q3.
- PREVIEW_STANDARD §4 forbids separate `*Previews.kt` files. `home:ui/home/HomeScreenPreviews.kt` (6 annotations) and `home:ui/home/HomeScreenStatePreviews.kt` (12) breach it. T15 folds them into their screen files.

### 10.2 Coverage today

Counts of `@Preview` annotations in the four feature modules (a search of `src/main`; `core`, `app` and `feature-ads` have none):

| Screen or group | Annotations | Where |
|---|---|---|
| S1 Home (all widgets and the two preview files) | 122 | `home:ui/home/`, `home:ui/widgets/` (except `StatisticsContent.kt`) |
| S2 Statistics | 10 | `home:ui/stats/StatisticsScreen.kt` (8) and `home:ui/widgets/StatisticsContent.kt` (2) |
| S3 Viewer | 24 | `viewer:ui/components/` (`ZoomablePage` 10, `ThumbnailNavBar` 4, `WebtoonContent` 4, `CurlPages` 2, `ViewerBody` 2, `ViewerBars` 2) |
| S4 Settings | 39 | `settings:ui/SettingsScreen.kt` (9) and the components (30) |
| S5 Categories | 28 | `categories:ui/CategoriesScreen.kt` (9), `CategoriesContent.kt` (8), `CategoryEditDialog.kt` (8), `CategoryDeleteDialog.kt` (3) |
| Total | 215 | |

Screen by screen, the states with no preview today:
- S1 Home: skeleton loading, error, long titles, many categories, landscape, foldable posture, filtered result, empty result.
- S2 Statistics: dark theme, landscape, 200 % font, the two-column layout that does not exist yet.
- S3 Viewer: loading, error, webtoon mode, the selected and the unselected thumbnail, dark theme, landscape. The viewer screen itself (`viewer:ui/ViewerScreen.kt`) has no preview.
- S4 Settings: dark theme in most sections, landscape, 200 % font.
- S5 Categories: a long name on two lines, the empty list with the new action, the saving state as the code will produce it.

### 10.3 Device matrix

| Check | Phone (portrait) | Tablet (portrait) | Dark theme | Landscape | Unfolded foldable | Book or tabletop |
|---|---|---|---|---|---|---|
| Preview, every state (PREVIEW_STANDARD §1) | Yes, every state | Yes, every state | Optional variant for states with dark styling | No profile (section 10.1) | No profile (section 10.1) | No profile (section 10.1) |
| Render check (T15, 9.4) | Yes | Yes | Yes | Yes | Yes | Yes |
| Test (Robolectric or instrumented, per screen) | Pins the rule in the task | Pins the rule in the task | Contrast tests (`ComiquetaColorSchemeContrastTest`, `SettingsScreenContrastTest`, `ComicMenuContrastTest`, `SectionHeaderContrastTest`) | Window-class tests (T03) | Window-class tests (T03) | Posture tests (T03) |
| Device check | Owner's device, once confirmed (section 15) | Same | Same | Same | Owner's device if it folds | Owner's device if it folds |

Long text and a 200 % font are checked in the phone and tablet previews as extra states (T15), with fixtures that are realistic and localised (EN, PT, ES, DE). No live service is used in a preview.

## 11. Tasks

Tasks are ordered so that shared work comes before its consumers. Every task leaves the build green. Paths use the shorthand of section 4 (`home`, `viewer`, `settings`, `categories`, `core`, `app`). A task that adds or changes a behaviour states what the app does today and what it will do, and the test that pins it. Each task names its routing from the local pool (`PLANNING_RULES` §24.6); Haiku is not used for routing (section 1). A task that changes a bug is closed only with a regression test (CORE_RULES §12).

### T01 - Colour roles and contrast

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7` (different provider; the token table is checkable by the contrast test). **Why:** the palette decides readability on every screen, and one mistake would ship everywhere.
- **Covers:** E2, E14, E16 (bar colours), E19 (colours), E13 (colours); audit rows in 5.1 (list title, subtitle, read badge, progress, chevron, bottom bar), 5.2 (section titles, cards), 5.3 (ring, bar), 5.4 (switch, clear entry), 5.5 (error text, delete confirm); section 8.2 roles.
- **Depends on:** none.
- **Files:** `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Color.kt` (role tokens, `getOutlinedTextFieldDefaultsColors` `:168-179`, `dialogTextFieldColors` `:186-194`, the helpers `:272-454`); `home/ui/widgets/ComicListItem.kt`, `ComicCoverItem.kt`, `HorizontalComicsRow.kt`, `ComicMenu.kt`, `BottomNavItem.kt`, `HomeBottomAppBar.kt`, `SectionHeader.kt`, `ComicSearchField.kt`; `home/ui/widgets/StatisticsContent.kt`, `home/ui/stats/StatisticsScreen.kt`; `settings/ui/components/SettingsColors.kt`; `viewer/ui/components/ViewerBody.kt`, `ViewerBars.kt`, `ThumbnailNavBar.kt`; `categories/ui/components/CategoriesContent.kt`, `CategoryDeleteDialog.kt`; tests `core/src/test/java/dev/diegoflassa/comiqueta/core/theme/ComiquetaColorSchemeContrastTest.kt`, `settings/src/test/.../SettingsScreenContrastTest.kt`, `home/src/test/.../ComicMenuContrastTest.kt`, `SectionHeaderContrastTest.kt`.
- **Before → after:** the literal list tokens and the per-screen colours become the roles of section 8.2. Light page, bars and the read mark's disc keep their hue; the dark page is unchanged here (T01B decides it).
- **Behaviour change:** colours only. Today the dark list title is `000000` on `231F20` (1.29:1, 8.3); after, `onSurface` (15.48:1). A regression test pins that title (bug fix, CORE_RULES §12).
- **Layouts:** unchanged.
- **Invariants:** no literal colour in the listed files outside `Color.kt`; the system theme still chooses the scheme (`ComiquetaTheme.kt:26`); brand colours unchanged.
- **Tests and previews:** extend `ComiquetaColorSchemeContrastTest` to every "Proposed" row of section 8.3 for both themes, thresholds 4.5:1 for text and 3:1 for non-text; mutation check (put one old token back, the test fails). Previews: each changed component keeps its phone and tablet pair and adds the dark variant where the colour changed.
- **Acceptance:** every "Proposed" row of 8.3 passes its threshold in the test; `grep -n "Color(0x"` finds no literal colour in the listed screen and widget files; the regression test fails on the old token and passes on the new.
- **Risks:** the cards change tone in both themes (the Statistics cards most); checked in T15 renders.

### T01B - Dark page (only if owner decision Q1 is "swap")

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** it changes the page of every screen and every preview; the contrast reasoning must hold everywhere.
- **Covers:** the dark page row of section 8.2 and the "T01B" column of section 8.3; section 3.3 (preview wrapper unaffected).
- **Depends on:** T01; owner decision Q1. If Q1 is "keep as it is", this task is dropped and the dark page stays white.
- **Files:** `core/.../theme/Color.kt` (dark scheme `:121-139`, the dark light-bar and surface tokens); `ComiquetaThemeContent` unchanged; `core/src/test/.../ComiquetaColorSchemeContrastTest.kt`; the previews of the screens in section 10.
- **Before → after:** the dark page `FFFFFF` (`Color.kt:121`) becomes `0E0E0E`, bars `141313`, cards `1C1B1B`, fields and dialogs `2A2A2A`. Light theme unchanged.
- **Behaviour change:** the dark theme looks dark. Today it is white; the owner asked about this on 2026-12-25. Measured values: section 8.3, "T01B" column.
- **Layouts:** unchanged.
- **Invariants:** protected surfaces keep their meaning (for example the viewer's black page, 3.4).
- **Tests and previews:** the contrast test covers the dark scheme for the T01B values; re-measure the rows marked "re-measure" before merge; dark previews of every changed state.
- **Acceptance:** every "T01B" value of 8.3 passes; the window background and the splash follow the page (E1, T03).
- **Risks:** a dark page makes the white-based viewer chrome and the splash look different; checked in T15.

### T02 - Fixed type and spacing (window scaling removed)

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High` (different provider; mechanical and checkable by grep). **Why:** about 130 call sites change in one pattern, and the risk is in the verification, not in the judgement.
- **Covers:** E3; the "text sizes" pattern of section 7.
- **Depends on:** T01.
- **Files:** `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/Scaling.kt`, `core/ui/extensions/DpExtensions.kt`, `SpExtensions.kt`, `TextStyleExtensions.kt` (removed in the last slice); every main source file that calls `.scaled(` (list them with `grep -rl "\.scaled("` at the start of the task); dimension tokens in `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Dimen.kt`.
- **Before → after:** sizes are `value.scaled()`; after, they are Material type roles and `Dimen` tokens. Each slice is one module, and the helpers are removed only in the last slice, so each slice builds.
- **Behaviour change:** text and spacing change size on tablets and in landscape (the window factor `sqrt(w/360 * h/640)` no longer applies). On a phone in portrait the sizes stay close to today; this is measured, not assumed, in T15.
- **Layouts:** the layout is unchanged except for size; the window layout comes from T03.
- **Invariants:** the 200 % font scale keeps working; no text is truncated without an ellipsis.
- **Tests and previews:** a unit test for each `Dimen` token that replaces a scaled value; the existing previews still build; the 200 % font preview added for each screen in T15.
- **Acceptance:** `grep -rn "\.scaled("` finds nothing in the feature and core UI code after the last slice; the helpers are removed; a phone-portrait preview of each screen differs from before by no more than the rounding the new tokens introduce (checked in T15).
- **Risks:** localised strings are longer; long German text can clip (T15 checks it).

### T03 - Window classes, folding posture and the window background

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** it introduces the shared mechanism every adaptive screen uses, and a wrong breakpoint or posture rule would break all of them.
- **Covers:** section 9.2 mechanism; E1 (window and splash); the adaptive rules of section 9.1.
- **Depends on:** T02 (the scale helpers stop being used before the mechanism replaces them); T01 for colours.
- **Files:** new `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/adaptive/WindowLayoutInfo.kt`, `rememberWindowLayout.kt`, `ContentWidth.kt`; `app/src/main/java/dev/diegoflassa/comiqueta/MainActivity.kt` (`:42-45`, the window background and bar colours); `app/src/main/res/values/themes.xml` (`:4-17`) and `colors.xml` (`:3`); `gradle/libs.versions.toml` (new entries for `material3.adaptive`, `adaptive-navigation3` and `androidx.window`, approved by Clarifications decision 2); the `build.gradle.kts` of the modules that use them (open `.agents/rules/gradle.md` first); tests under `core/src/test`.
- **Before → after:** no shared size class: the 600 and 840 dp breakpoints are private constants (`home/ui/widgets/ComicsContent.kt:48-49`), read by `currentGridColumnCount` (`:251-259`); after, one `WindowLayoutInfo` (width class, height class, posture) and one `ContentWidth`. The splash and the window background follow the active page (E1); the page colour itself is T01B's decision.
- **Behaviour change:** none visible until a screen adopts the mechanism (T05 to T13). Launch colours change: the splash no longer shows `#1B1B1B` before a white page in the dark theme (once T01B is merged).
- **Layouts:** boundaries exactly as section 9.1: 600, 840, 1200, 1600 dp wide; 480 and 900 dp high; posture from `FoldingFeature` (horizontal fold = tabletop, vertical = book).
- **Invariants:** no device-name or `isTablet` branch; state retention (section 9.2) is not affected; the manifest stays without `configChanges`.
- **Tests and previews:** Robolectric unit tests at every boundary (599, 600, 839, 840, 1199, 1200, 1599, 1600 dp; 479, 480, 899, 900 dp) and for each posture (decision 4); no new preview profile (section 10.1).
- **Acceptance:** the test table matches section 9.1; `grep -rn "screenWidthDp\|isTablet"` finds no layout branch in the feature modules; the splash background matches the scheme's page.
- **Risks:** the adaptive and window dependencies (decision 2) must resolve with BOM `2026.12.00` and Navigation 3 `1.2.2`; if `adaptive-navigation3` conflicts, the single-pane fallback of decision 2 applies; checked in section 15.

### T04 - Shared states, dialogs, feedback, text field, top bar and back handling

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High`. **Why:** these components are specified in full in this plan, so the work is building to a spec with tests.
- **Covers:** E7, E8, E10, E11, E12, E16, E18, E19 (components); the consistency rows for section title, delete confirmation, form error, empty state, loading, error, feedback, dialog text colour and guard.
- **Depends on:** T01, T02.
- **Files:** new in `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/components/`: `ComiquetaDialog.kt`, `FeedbackHost.kt`, `LoadingState.kt`, `ErrorState.kt`, `EmptyState.kt`, `ComiquetaTopBar.kt`, `ComiquetaTextField.kt`, `SectionTitle.kt`, `ScreenBack.kt`; the strings of the components in `core/src/main/res/values*/strings.xml` (EN, PT, ES, DE, through the strings skill). No consumer changes in this task; they come in T05 to T13, each in its own slice.
- **Before → after:** each screen has its own dialog, toast or snackbar, spinner, error line and top bar (section 6). After: one component each, with the behaviour of section 6 (E7 to E19).
- **Behaviour change:** none for the user until a consumer adopts a component; the components keep the texts and the actions they replace.
- **Layouts:** `ComiquetaTopBar` has a compact variant for landscape (used in T05); `ComiquetaDialog` keeps the Material width; `FeedbackHost` shows above the bars.
- **Invariants:** every tappable control uses `rememberBounceGuard`, and Back and the arrow share one guard (E18, UI_RULES §19); destructive confirmations stay.
- **Tests and previews:** one test per component (the Retry callback fires once, the destructive confirm carries the destructive style, a feedback message appears once, the top bar's Back and system Back send one intent, the text field's IME action fires); previews per component, phone and tablet, plus dark.
- **Acceptance:** each component has its tests and previews; no screen file is changed by this task except where a component is required by a preview; the build is green.
- **Risks:** the strings in four locales are a translation task; the wording is checked by a native speaker before release (owner).

### T05 - Home chrome: landscape rail, collapsing bar and banner placement

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** it changes where the primary navigation sits on every landscape window, and thumb reach and tap counts must be checked.
- **Covers:** S1 rows "Window and insets", "Top bar, landscape", "Banner ad" (placement); E6 placement; E16 (Home); E17. Clarifications decision 1 and KI-TBD #22 set the rule: the bottom bar stays in every portrait window.
- **Depends on:** T01 to T04.
- **Files:** `home/ui/home/HomeScreenContent.kt` (`:52-64` scaffold, `:84-91` banner placement, `:74-80` scan banner placement with T08); `home/ui/widgets/HomeTopBar.kt` (`:37-56` the `TopAppBar`, `wrapContentHeight()`; the compact variant is new); `home/ui/widgets/HomeBottomAppBar.kt` (`:55-127`, hidden in landscape); `home/ui/widgets/HomeBottomBarGeometry.kt` (`:35-53`); `home/ui/widgets/BottomNavItem.kt` (`:38-60`); new `home/ui/widgets/HomeNavigationRail.kt`; `home/ui/home/HomeScreenWiring.kt` (no change to intents).
- **Before → after:** the bottom bar and the FAB in every orientation (every portrait window keeps them, decision 1). After: in landscape windows (width greater than height), a navigation rail at the start carries the same four destinations and the add action; the bottom bar is not drawn; the top bar collapses on scroll in landscape.
- **Behaviour change:** the same destinations and the same intents, in a different place, in landscape. Tap counts do not change (section 5.1).
- **Layouts:** every portrait window (height at least width) keeps the bottom bar with its 360x56 cut-out, whatever the width (decision 1). Compact portrait: as today. Medium portrait: content capped at 840 dp. Expanded portrait: content capped at 1200 dp, bottom bar kept. Landscape (width greater than height): a rail at the start replaces the bottom bar; content capped at 1200 dp; the banner sits under the content, as in the S1 "Banner ad" row. Book posture in landscape: rail and list left of the fold, grid right. Tabletop: the bottom bar stays in portrait; in landscape the rail is used and no text sits across the fold.
- **Invariants:** the banner ad's eligibility and consent (E6); the destination state survives rotation (section 9.2); the bottom bar's 360x56 cut-out format in every portrait window (decision 1).
- **Tests and previews:** a test that every destination sends the same intent from the rail as from the bar; the bar is absent and the rail present in landscape only, and the bar is present at expanded width in portrait (decision 1); destination kept through a recreate; previews of each layout (phone, tablet, landscape by render check in T15).
- **Acceptance:** in landscape there is no bottom bar, one rail with four destinations and the FAB; in every portrait window the bottom bar is unchanged (checked by the preview comparison in T15).
- **Risks:** a rail on a phone in landscape takes width from the list; T15 checks the list at the landscape widths of section 9.4.

### T06 - Home library content: search, shelves, grid, menus and the category chooser

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High`. **Why:** the changes are specified per element (5.1) and each has a test; the judgement is already written in the audit.
- **Covers:** S1 rows "Search field: clear", "Search field: IME action", "Search field: icon", "Latest and favourite shelves", "Shelf scroll indicator", "Category tabs", "Section headers", "List row", "Grid", "Assign a category" (sheet); E9, E13, E14, E19 (search).
- **Depends on:** T04 (components), T01 (colours).
- **Files:** `home/ui/widgets/ComicSearchField.kt` (`:49-84`; clear `IconButton`, `ImeAction.Search`); `home/ui/widgets/ComicsContent.kt` (`:88`, `:90-93`, `:95-105`, `:107`, grid `:217-259`, `rememberSaveable` `:79-81`); `home/ui/widgets/CategoriesSection.kt` (`:51-98` to a chip row); `home/ui/widgets/ComicCoverItem.kt` (`:51-97`, title under the cover); `home/ui/widgets/ComicListItem.kt` (`:61-168`; `clickable` at `:68` becomes `combinedClickable` with `onLongClickLabel`); `home/ui/widgets/HorizontalComicsRow.kt` (`:47-100`, the indicator from `visibleItemsInfo` at `:56-73`); `home/ui/widgets/SectionHeader.kt` (`:56-126`); `home/ui/widgets/ComicMenu.kt` (`:40-94`); `home/ui/widgets/ComicCategoryDialog.kt` (`:38-96` to a bottom sheet); `home/ui/home/ComicOrganizing.kt` (`:22`, the sheet caller).
- **Before → after:** per section 5.1: a clear button, an IME search key, titles under covers, a chip row, a two-segment view choice, long-press on rows, and the category chooser as a sheet.
- **Behaviour change:** search clears in one tap; the keyboard's search key hides the keyboard; the list row gains a long-press that opens the same menu (`combinedClickable`, audit row "List row"); the category chooser opens as a sheet (same three taps). The shelf indicator's page count follows the visible items; today it is items divided by `itemsPerPage`, default 4 (`HorizontalComicsRow.kt:50`, `:56-73`).
- **Layouts:** grid columns from the window class (T03): compact by width, medium 4 columns at 600 dp, expanded from the content width (cap 1200 dp).
- **Invariants:** the open-comic guard (`ComicsContent.kt:70-78`); the favourite and category intents; the list keys.
- **Tests and previews:** Compose tests for clear, the IME search key, long-press, the chip selection, the view segmented button, the shelf indicator (the page count follows the visible items; a regression test, red first), the sheet's three taps; previews for long titles and many categories (section 10.2).
- **Acceptance:** the taps in section 5.1's interaction review hold; no visible title is truncated to one line on a shelf; each changed control has its label and state read by TalkBack (a test on semantics).
- **Risks:** chips and a segmented button change what a returning user sees first; the chips keep the category names in the same order.

### T07 - Home loading, error, empty and the category filter defect

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** it fixes the filter state (a list that narrows silently), which touches the ViewModel's state and must be right.
- **Covers:** S1 rows "Category and tab (defect)", "Initial loading", "Load error", "Empty library", "Empty-state icon", "Results and empty filter", "Toasts", "Snackbar host"; E7, E10, E11, E12 (Home).
- **Depends on:** T04, T06.
- **Files:** `home/ui/home/HomeViewModel.kt` (`CategorySelected` `:214-228`; load error `:348-353`; toasts `:394`, `:409`, `:426`, `:440`, `:444`, `:455`, `:465`); `home/ui/home/HomeIntent.kt` (`RetryLoadComics` exists); `home/ui/home/HomeScreenWiring.kt` (snackbar `:44-54`; `LogLoadStates` `:66-80` unchanged); `home/ui/home/HomeScreenContent.kt` (loading `:122-129`, empty `:131-138`, error state); `home/ui/widgets/EmptyStateContent.kt` (`:37-80`, scroll, icon description null); `home/ui/widgets/ComicsContent.kt` (`:173-182` filtered result actions).
- **Before → after:** choosing a category clears the tab's flags, so under "Read" a category shows every comic in it (the defect: `CategorySelected` leaves `currentBottomNavItem` unchanged, and the list loads with no flags, `HomeViewModel.kt:214-228`). After: the category keeps the tab's flags. A failed load shows the error state with Retry; a spinner becomes a list skeleton; toasts become snackbars; the empty filter gets "Clear search" or "Show all".
- **Behaviour change:** under "Read" plus a category, the list shows only read comics in that category. This is a change of behaviour, stated openly; the owner's library data is not changed.
- **Layouts:** the error and empty states scroll in short windows; the skeleton follows the grid or the list.
- **Invariants:** the scan observer's refresh (`HomeScanObserver.kt:68`); the paging load-state log.
- **Tests and previews:** a regression test for the category defect (red first, then green); a test that the error state appears on a failed load and that Retry sends `RetryLoadComics`; a test that the skeleton's root keeps `testTag(LOADING)`; a test that the filtered-empty actions send `ClearSearch` and `CategorySelected(null)`; the snackbar text equal to the old toast text.
- **Acceptance:** the regression test passes; a failed load never shows the empty library; every toast text from section 5.1 is shown once as a snackbar.
- **Risks:** a skeleton on a slow device could look like the old spinner; the skeleton stops when the animator duration scale is 0.

### T08 - Scan banner position

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High`. **Why:** a position change with one visible result and existing tests.
- **Covers:** S1 row "Scan banner"; E5.
- **Depends on:** T02, T04; T01 for its colours (already in place).
- **Files:** `home/ui/widgets/ScanBanner.kt` (`:62-79`); `home/ui/home/HomeScreenContent.kt` (`:74-80`, the overlay becomes the first item of the body column); tests `home/src/test/.../ScanBannerResultTest.kt`, `HomeScanBannerTest.kt`.
- **Before → after:** the banner overlays the top of the body; after, it sits above the list and pushes it down while a scan runs.
- **Behaviour change:** position only; the same text, the same buttons, the same scan state.
- **Layouts:** the same in every width and orientation: the scan banner sits above the list (T08). The ad banner's landscape placement is T05's.
- **Invariants:** the banner's states and its `onIntent` calls.
- **Tests and previews:** a test that the search field's bounds do not overlap the banner; the existing banner tests keep passing; the scanning preview in each width.
- **Acceptance:** no overlap in the test; search usable during a scan (test types into the field while the banner shows).
- **Risks:** the list moves down during a scan; acceptable and stated.

### T09 - Statistics (S2)

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High`. **Why:** a contained screen with a clear test list; the only design question (columns) is decided here.
- **Covers:** S2 rows (5.2): content width, section titles, section cards, row labels, format names, loading, error, empty library, load timing; E10, E11, E12, E16 (Statistics).
- **Depends on:** T01, T02, T04.
- **Files:** `home/ui/stats/StatisticsScreen.kt` (`:53-72` back and top bar, `:81-99` states, previews `:130-158`); `home/ui/widgets/StatisticsContent.kt` (`:46-49`, `:102-106`, `:144-157`, `:189-201`); `home/ui/stats/StatisticsViewModel.kt` (a public retry that runs `loadStats()`, private at `:33`; `debounce` at `:37` left until measured); `home/ui/stats/StatisticsUIState.kt` (no change); strings in four locales.
- **Before → after:** a single column; literal format names; no retry; zeros shown with no explanation. After: one column capped at 600 dp on medium, two columns of section cards on expanded; format names as resources; a Retry in the error state; one line explaining an empty library.
- **Behaviour change:** a failed load can be retried; an empty library shows a line that explains it.
- **Layouts:** compact one column; medium one column capped at 600 dp centred; expanded two columns; large capped at 1200 dp.
- **Invariants:** the back action; the statistics values and their formatting.
- **Tests and previews:** a ViewModel test: Retry runs the load again (fake use case); a Compose test: the error state shows Retry; the empty-library line shows only when every count is zero; the format names come from resources (lint `HardcodedText` clean); previews per state (section 10.2), dark and 200 % font added.
- **Acceptance:** the Retry test passes; no literal format names in the file; two columns at 840 dp (render check).
- **Risks:** the debounce's first-result delay is measured in T15 before any change; the change is made only if it is measured as a problem.

### T10 - Viewer chrome, error and loading states, thumbnail selection

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** the viewer is the reading path; the protected gestures (KI-01, KI-02, KI-08) run through it.
- **Covers:** S3 rows (5.3): top bar title, error, loading, no-comic message, thumbnail ring, toasts, bar and menu; E4 (tests only), E7 (viewer), E9 (overflow unchanged), E11 and E12 (viewer), E16 (viewer), E18 (viewer back).
- **Depends on:** T01, T02, T04.
- **Files:** `viewer/ui/components/ViewerBars.kt` (`:43-79` bar, title `:58`, overflow `:82-110`, bottom bar `:113-150`); `viewer/ui/components/ViewerBody.kt` (`:36-38` loading description, `:54-65` error with a Close button, `:68-89` no-comic colour); `viewer/ui/components/ThumbnailNavBar.kt` (`:111-116` cell `surfaceVariant`; the selected ring at `:112-116`, 2 dp `primary`, becomes `onSurface` at 3 dp); `viewer/ui/ViewerScreen.kt` (toasts `:82-89` to the feedback helper; the black container `:153` unchanged); `viewer/ui/ViewerViewModel.kt` (toasts `:243`, `:247`, `:255`, `:356`, `:376`; `ErrorShown` `:187` stays behind the Close button); `viewer/ui/ViewerIntent.kt` (`:44`, unchanged); tests (new) for the ring and the error.
- **Before → after:** the error is dismissed by tapping its text, with no Back and no Retry; the ring is 2 dp `primary` (1.28:1 light, 1.06:1 dark against the bar); toasts. After: a Close button; the ring in `onSurface` at 3 dp; the title on one line with an ellipsis; toasts become snackbars; loading has a description.
- **Behaviour change:** dismissing an error is by a button; the toasts are snackbars.
- **Layouts:** as section 9.3; the bars are unchanged in shape.
- **Invariants (protected):** the tap zones 30/40/30 and the centre toggle (`CurlPages.kt:19-20`, `:115-128`); page turning; zoom and pan (KI-01, KI-02; `ZoomablePage.kt`); reading progress (KI-08; `ViewerViewModel.kt:296`, `:314`); the set-as-cover write and its guard; the immersive mode (`ViewerScreen.kt:95-114`).
- **Tests and previews:** a test that Close sends `ErrorShown` and that the text is not the dismiss target; a test that the ring's contrast against the bar is at least 3:1 in both themes (values in 8.3); the existing tap-zone and progress tests keep passing; previews for loading, error (both themes), the selected and unselected thumbnail, long titles.
- **Acceptance:** the error contrast is at least 4.5:1 in both themes (12.37:1 in the proposal); the ring is at least 3:1; no change in the tap-zone tests; every toast text is shown once as a snackbar.
- **Risks:** a button in the error state can pull focus; the Close button is focused first only when the error appears.

### T11 - Viewer reading mode and wide or folded layout

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** posture and rotation rules affect reading position and zoom, and a mistake is visible only on the device.
- **Covers:** S3 rows "Webtoon mode", "Page turning" (unchanged), the adaptive row of 5.3; section 9.3 viewer row.
- **Depends on:** T03, T10.
- **Files:** `viewer/ui/components/WebtoonContent.kt` (`:106-109`, `:133`, `:141`, `:148`; width cap 720 dp); `viewer/ui/components/CurlPages.kt` (posture-aware layout; the tap zones unchanged); `viewer/ui/components/ViewerBody.kt` (choice of layout by posture); `viewer/ui/PageWindow.kt` (the double-page window unchanged); `viewer/ui/components/ZoomablePage.kt` (no gesture change; tests only).
- **Before → after:** webtoon pages fill the width on a tablet; a page can sit across a fold. After: the webtoon column is capped at 720 dp and centred on expanded windows; in book posture the page is laid in the larger segment, not split by the fold, and never cropped.
- **Behaviour change:** on wide windows the webtoon column is narrower; in book posture the page is placed on one side of the fold.
- **Layouts:** section 9.3, viewer row.
- **Invariants:** the reading position across rotation and fold (the ViewModel holds `currentPage`, `ViewerUIState.kt:14`; `lastPageRead` restores after process death, `ViewerViewModel.kt:314`); zoom resets on a page change; no crop of artwork.
- **Tests and previews:** an instrumented test that the page index is kept across an activity recreate; a test that the zoom resets on a page change; a test that no page bounds intersect a fake fold bound in book posture; the webtoon width test at expanded width; previews of the webtoon on tablet.
- **Acceptance:** the recreate test passes; the fold test passes; the webtoon column is at most 720 dp at expanded width.
- **Risks:** posture is first tested with Robolectric posture tests (decision 4); an optional foldable AVD check runs during execution, and the owner's device is checked once it is confirmed (section 15).

### T12 - Categories (S5)

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High`. **Why:** a contained screen with a clear test list; the one judgement (when the dialog closes) is written here.
- **Covers:** S5 rows (5.5): top bar, row name, row buttons, delete dialog, edit field, name refused, saving, load error, empty list, add action, outcome messages; E7, E8, E10, E12, E16, E19 (adoption).
- **Depends on:** T01, T02, T04.
- **Files:** `categories/ui/CategoriesScreen.kt` (toasts `:52-54` to the feedback helper; top bar `:81-92`; FAB `:94-102`); `categories/ui/components/CategoriesContent.kt` (`:42-64` states, `:96` name lines, `:98-111` row); `categories/ui/components/CategoryEditDialog.kt` (`:33-40` field with `ImeAction.Done` and a focus request, `:42-50` Save, supporting text); `categories/ui/components/CategoryDeleteDialog.kt` (`:30-45` destructive confirm, cancel as `TextButton`); `categories/ui/CategoriesViewModel.kt` (`loadCategories` `:149` to a public retry; refusal `:174-177` becomes a name error in the state; the dialog closes after the write `:180`, not before; toasts `:158`, `:176`, `:185`, `:188`, `:195`, `:242`, `:248`, `:258`, `:264`); `categories/ui/CategoriesUIState.kt`.
- **Before → after:** the dialog closes before the write, so its saving state is never shown; a refused name is a toast and the dialog stays; the delete buttons are equal; a load error has no Retry; an empty list has no action; toasts. After: the dialog stays open until the write ends; a refused name is shown under the field; Delete is the destructive style; Retry; "Add category" in the empty state; snackbars.
- **Behaviour change:** Save closes the dialog after the write, not before (a regression test for the saving state, red first); a refused name keeps the dialog open with the message under the field.
- **Layouts:** section 9.3, Categories row.
- **Invariants:** the guards on Save and Delete (`CategoriesViewModel.kt:108-112`, `:123-127`); the delete confirmation itself; `CATEGORY` names are unique (the refusal rules of `refusalOf`).
- **Tests and previews:** a ViewModel test: the dialog stays open during the write and closes on success; a refused name sets the inline error and keeps the dialog; a Compose test: Done saves a valid name; the delete dialog's confirm carries the destructive style; the empty action opens the add dialog; previews for long names and the empty action.
- **Acceptance:** the ViewModel test passes; no toast for a refused name; Save shows progress while the write runs.
- **Risks:** the write is fast, so the progress may not be visible; the change is still made for the outcome in place.

### T13 - Settings (S4)

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** it touches consent-related rows and destructive actions, where a wrong default is costly.
- **Covers:** S4 rows (5.4): section order, permissions, permission names, permission buttons, folder list, viewer settings, preload stepper, switch rows, app start, manage categories, data management, privacy options, privacy switches, confirmation dialog, save-failure toast, back and top bar; E7 (Settings), E8 (confirm), E15, E16 (Settings).
- **Depends on:** T01, T02, T03, T04. (T11 is not needed: the switch rows do not change.)
- **Files:** `settings/ui/SettingsScreen.kt` (`:96-100` toast to the feedback helper; `:163-179` top bar; `:199-231` sections to three groups); `settings/ui/SettingsScreenWiring.kt` (`:40-56`, effects); `settings/ui/components/PermissionsSection.kt` (`:36-52` names and descriptions from resources; `:62-105` expandable granted row; `:144-156` buttons unchanged); `settings/ui/components/MonitoredFoldersSection.kt` (`:48-97` in a card); `settings/ui/components/ViewerSettingsSection.kt` (`:80-114` stepper with `stateDescription`; `:118-140` switch row; the page-flip row at `:67-72`, removed if Q2 is "remove"); `settings/ui/components/SettingsActionSections.kt` (`:63-93` destructive clear colour and icons; `:99-149` privacy option, resource text for the error `:113-120`); `settings/ui/components/PrivacySwitchesSection.kt` (`:26-62`); `settings/ui/components/AppStartSection.kt` (`:26-44`); `settings/ui/components/SettingsConfirmation.kt` (`:26-61` on `ComiquetaDialog`); `settings/ui/components/SettingsColors.kt` (E2 roles); strings in four locales.
- **Before → after:** eight sections in one list; permissions always listed in full, with the names of non-notification permissions built from the permission identifier in English (`PermissionsSection.kt:36-52`); the clear action in the normal colour; a toast for a save failure; the privacy form's error toast shows the SDK's code and message (`SettingsActionSections.kt:113-120`).
- **Behaviour change:** when all permissions are granted, one row "Permissions granted" expands to the list; the permission names and descriptions come from resources; the clear action is marked destructive. The confirmations and the consent flow do not change.
- **Layouts:** section 9.3, Settings row: one column, capped at 600 dp on medium and wider.
- **Invariants:** the privacy switches' defaults (crash reports on, usage data and session recording off, `PrivacySwitches.kt:7-9`); the consent form and its position (listed only where required); the confirmations of folder removal, clearing and rescanning; the §19-exempt entries keep their comments.
- **Tests and previews:** the contrast test (`SettingsScreenContrastTest`) extended to the destructive row; `SettingsScreenGuardTest` and `SettingsRowGuardTest` keep passing; a Compose test that the granted row expands and that the expanded state survives a recreate; a test that the stepper announces its value; the confirmation's destructive style; previews of the granted row, the grouped layout, and dark.
- **Acceptance:** all granted gives one row; a missing permission shows only its row; names and descriptions have no English-derived text (grep); the save-failure feedback is a snackbar.
- **Risks:** grouping moves a setting the user knows; the groups keep the same titles and rows.

### T14 - Page-matched background (optional, not in the first delivery)

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High`. **Fallback:** `Grok 4.7`. **Why:** it touches the viewer's page colour, which the protected reading surface depends on.
- **Covers:** the brief's optional item; the viewer's black page (`viewer/ui/components/ZoomablePage.kt:49`).
- **Depends on:** T10, T11, T13. Owner decision Q3 ("keep as it is", recommended): the task is not built in the first delivery.
- **Files (only if built):** `viewer/ui/components/ZoomablePage.kt`; `viewer/ui/ViewerUIState.kt`; `settings/ui/components/ViewerSettingsSection.kt` (one new switch row, default off); `viewer/src/test/.../ZoomablePageBackgroundTest.kt` (extended), and a DataStore preference with its ViewModel and contract changes (Clarifications decisions 3 and 6).
- **Before → after:** every page sits on black (`ZoomablePage.kt:49`). After, if built: a switch in Settings, default off, that sets the page's surround to the page's own edge colour.
- **Behaviour change:** none by default. With the switch on, the surround changes; the artwork is not cropped or recoloured.
- **Invariants:** no crop, no recolour of the artwork (brief); the black default.
- **Tests and previews:** the switch default is off; the background test pins black by default and the edge colour when on.
- **Acceptance:** default behaviour unchanged; the switch is off by default, and the viewer's text and controls keep their contrast with it on and off (decision 3).
- **Risks:** a page edge colour that varies by page makes the surround change between pages.

### T15 - Adaptive, contrast and accessibility verification, and preview coverage

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High`. **Why:** a checklist applied to everything the earlier tasks built; mechanical, and each check has a pass or fail.
- **Covers:** the render and test checks of sections 8.3, 9.4, 10.3; the preview gaps of 10.2; the file-level preview rule (PREVIEW_STANDARD §4).
- **Depends on:** T05 to T13.
- **Files:** `home/ui/home/HomeScreenPreviews.kt` and `HomeScreenStatePreviews.kt` (folded into `HomeScreen.kt` and `HomeScreenContent.kt`); every screen and widget file with a gap in 10.2; `core/src/test/.../ComiquetaColorSchemeContrastTest.kt` (complete); new window and posture tests in `core/src/test`.
- **Before → after:** two separate preview files; gaps in 10.2; render checks not yet run.
- **Behaviour change:** none.
- **Layouts:** the width and height boundaries of section 9.4 are checked on each screen.
- **Tests and previews:** the contrast test covers every value of 8.3; a preview for each state in 10.2, phone and tablet, dark where styled, and a 200 % font and long-text state (EN, PT, ES, DE); a TalkBack order test on each screen; the render checks of 9.4 on the device once it is confirmed (section 15).
- **Acceptance:** no `*Previews.kt` file remains in the feature modules (glob count 0); the contrast test passes for every row; every state in 10.2 has a phone and tablet preview; the render check table is filled with pass or fail and the failures are listed.
- **Risks:** the render checks need a device; without one, the checks stop at the preview and the test level, and the proposal says so.

### T16 - Gradle build validation

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High`. **Fallback:** `Gemini 3.2 Pro High`. **Why:** a fixed list of commands run after each slice; the judgement is in the failures, which go back to the owning task.
- **Covers:** section 15.
- **Depends on:** every task before it.
- **Files:** none, except catalogue and module build changes from T03 (opened with `.agents/rules/gradle.md`).
- **Before → after:** a build that has not been run against this plan.
- **Behaviour change:** none.
- **Tests and previews:** section 15.
- **Acceptance:** the commands of section 15 pass after each slice; the result is reported with the output, not a summary.
- **Risks:** the Gradle daemon and the emulator limits; the device is confirmed first.

## 12. Out of scope

| Item | Reason |
|---|---|
| Billing and purchases | Absent from the code (section 3.6); protected by the brief. |
| Bookmarks | Absent from the code (section 3.6); protected by the brief. |
| Reading direction (right to left) | Absent from the code (section 3.6); a feature, not an overhaul. |
| Pull-to-refresh on Home | A reload exists (`HomeIntent.kt:11`) and the library already refreshes after every scan (`HomeScanObserver.kt:68`), with the scan banner showing its progress. A pull gesture would duplicate that and conflict with a scan in progress. Brief item 4 plans pull-to-refresh only where a safe reload exists; here a pull would repeat that reload and overlap the scan banner's progress. |
| Catalog, Bookmark and Favourites destinations (`core:navigation/Screen.kt:15`, `:18`, `:21`) | Registered as keys but without an entry (section 3.5). Unreachable; excluded with a preservation check. |
| Two-pane list and detail | The only detail is the viewer, which is full screen by design; a second pane would not help the reader (section 9.2). |
| A posture-driven double-page spread | The double-page setting exists and is unchanged; a posture spread is a new reading mode. |
| Landscape and foldable preview profiles | PREVIEW_STANDARD §1 fixes two profiles; adding profiles would change the standard, so this plan keeps it and assumes no owner decision to change it (section 10.1, section 13). |
| The page-flip sound | The switch exists and does nothing (`viewer/ui/components/CurlPages.kt:77-79`); the decision is Q2. |
| Ad eligibility, consent and ad units | Protected by the brief. Only the banner's placement changes (E6). The live UMP consent flow stays TBD (Clarifications decision 5, KI-TBD #36) and `LocalAdConsentState` gating is untouched. |
| Database schema | No table, entity or migration changes in this plan; CORE_RULES §13 applies if that changes. |

## 13. Risks and how each one is checked

| Risk | Where it comes from | How it is checked |
|---|---|---|
| A regression in reading position (KI-08) | Viewer chrome and posture changes (T10, T11) | Test that the page index survives a recreate; the existing progress tests |
| Zoom or pan breaks (KI-01, KI-02) | Viewer layout changes (T11) | Zoom reset test; no change to `ZoomablePage` gestures; the existing `ZoomablePageBackgroundTest` |
| Single activation broken by new controls | New buttons, the rail, the sheet (T04 to T13) | Every new tappable control uses `rememberBounceGuard`; the guard test per screen (`HomeWidgetGuardTest`, `SettingsScreenGuardTest`, `SettingsRowGuardTest`) |
| A dark page swap changes every screen and preview | T01B, only if Q1 is "swap" | Contrast test for the dark scheme; the T01B column of 8.3; the render check |
| Text clipped at 200 % font or in long German strings | T02 and every new layout | Previews with 200 % font and long text (T15); the render check |
| Posture or fold is not validated by a static preview | T03, T11 | Robolectric posture tests (decision 4); optional foldable AVD check during execution; owner's device check once confirmed (section 15) |
| A rail appears in portrait and breaks decision 1 | T05 | Test that the bottom bar is present in every portrait window; checked in the T15 render checks |
| Dependency versions do not match the BOM or Navigation 3 `1.2.2` | T03 (`material3.adaptive`, `adaptive-navigation3`, `androidx.window`, decision 2) | Gradle validation (section 15); single-pane fallback if `adaptive-navigation3` conflicts; the catalogue is read before editing |
| Landscape and foldable views are not in the preview standard | PREVIEW_STANDARD §1 | Render checks and posture tests; no profile is added (section 10.1) |
| A destructive action loses its confirmation | T12, T13 (styling) | Confirmations are kept in the tests (`SettingsScreenGuardTest`, category delete test) |
| A translation is wrong or missing | Strings in four locales (T04, T09, T13) | Strings skill check; the lint `MissingTranslation` check (section 15) |
| The filter fix changes what a user sees under "Read" | T07 defect fix | Regression test (red first); the change is stated in T07 and in the changelog |
| A feedback message is lost when it becomes a snackbar | E7 (T04, T07, T10, T12, T13) | Test that each message is shown once; the text is compared with the old toast text |
| Light-theme contrast in the Statistics cards | T01, T09 | Contrast test on `surfaceContainer` values |

## 14. Self-check

Every surface of the app is reconciled with a task or a justified exclusion. The counts are taken from the audit, not from names.

| Surface | Audit | Task or exclusion |
|---|---|---|
| S1 Home (screen, top bar, search, shelves, tabs, list, grid, menus, dialog, bottom bar, FAB, banner ad, scan banner, empty, loading, error, snackbar) | 5.1 (33 rows) | T05, T06, T07, T08 |
| S2 Statistics (top bar, content, cards, rows, states) | 5.2 (10 rows) | T09 |
| S3 Viewer (top bar, menu, bottom bar, thumbnails, error, loading, no-comic, body, gestures, sound switch) | 5.3 (12 rows) | T10, T11, Q2 |
| S4 Settings (top bar, permissions, folders, viewer, app start, categories entry, data, privacy options, privacy switches, confirmation, toast, spinner) | 5.4 (17 rows) | T13 |
| S5 Categories (top bar, rows, delete dialog, edit dialog, error, empty, FAB, toasts) | 5.5 (11 rows) | T12 |
| Shared elements E1 to E19 | 6 | T01 to T04, T06 to T13 (each element's task is in its row) |
| Dialogs: comic category (sheet from T06), category edit, category delete, settings confirmation | E8 | T04, T06, T12, T13 |
| Consent privacy form | E8 (system surface) | Excluded from change: UMP draws the privacy form and the live UMP consent flow stays TBD (Clarifications decision 5); `LocalAdConsentState` gating is untouched. The section (`settings:ui/components/SettingsActionSections.kt:99-149`) changes only in layout and text colour (T13) |
| Menus: comic menu, viewer overflow | E9 | T06, T10 |
| Sheets: category chooser | E8 | T06 |
| Pickers: folder picker (system) | 5.4, Monitored folders | Excluded: the system picker is not styled by the app |
| Snackbars and toasts | E7 | T04, T07, T10, T12, T13 |
| Navigation chrome: top bars, bottom bar, rail | E16, E17 | T04, T05 |
| Splash and window | E1 | T03, T01B |
| Zoom | E4 | Protected; tests in T10, T11 |
| Guards and Back | E18 | T04, protected |
| Previews | 10.2 (215 annotations; gaps listed) | T15 |
| Protected surfaces (3.4) | 3.4 | Checked after each task that touches them (T10, T11, T05 for the banner) |
| Unreachable surfaces (3.5) | 3.5 | Excluded (section 12) |

**Verification of citations.** Every `file:line` citation in the proposal was checked to name an existing file and a line inside it. The names beside the citations in sections 11 and 12 were read against their lines; the audit citations in sections 5 to 10 were read from the source when each section was written. Files the tasks create do not exist yet. Line numbers can move; the composable or function name beside each citation is the anchor to search for when they do.

**Contrast.** Every value in section 8 is computed from the source hex values, composited where a colour has alpha. Values marked "predicted" depend on Material defaults the code does not set, and "re-measure" rows depend on T01B. No value is a render result.

**Adaptive layouts.** Every screen in scope has a row for compact, medium, expanded and large in section 9.3. Landscape and posture are not validated by a static preview (section 9.4).

**Previews.** The counts in 10.2 come from a search of the source. The gaps in 10.2 are the states the audit found without a preview.

**Missing evidence.** The debounce's effect on first-result time (5.2, measured in T15); the rendered colour of the viewer's no-comic text, which the code does not set (5.3); the Material default colours of cards, switches and dialogs (section 8, predicted); the system bar icon colours under edge-to-edge (8.4); the viewer's posture behaviour on a foldable (section 9.4: Robolectric tests first, device or AVD later).

**Blocking questions.** Q1 decides whether T01B runs. Q2 decides whether T13 removes the page-flip row. Q3 decides whether T14 is built. None of them blocks T01 to T13, T15 or T16. The preview-profile question needs no owner answer: PREVIEW_STANDARD §1 governs it (section 10.1).

## 15. Gradle Build Validation

Described only. Nothing is run in this planning step. The commands below are run after each slice, one command per call, with the Gradle daemon on (the project's Gradle rule). Each is run only after the owner has confirmed any device the checks need (the device rule in `GRADLE_RULES` §27).

1. Build the debug variant of the affected modules, for example `./gradlew :feature-home:assembleDebug` (then the other feature modules and `:app:assembleDebug`).
2. Unit tests of the affected modules and of `core`, for example `./gradlew :core:testDebugUnitTest` and `./gradlew :feature-home:testDebugUnitTest`. The contrast tests (`ComiquetaColorSchemeContrastTest`, `SettingsScreenContrastTest`, `ComicMenuContrastTest`, `SectionHeaderContrastTest`) are part of these.
3. Static analysis: `./gradlew detekt --continue` (the project's detekt rule).
4. Lint for the changed modules, for example `./gradlew :feature-home:lintDebug`, to catch hard-coded text, missing translations and the warnings already listed in KI-TBD.
5. If the catalogue changes (T03), a dependency check that the new artifacts resolve with the BOM `2026.12.00`.
6. Device checks (render, posture, rotation, 200 % font) only after the device is confirmed, using the project's device rule. Results are reported as the output, and the failures go back to the owning task. Posture is first covered by Robolectric tests (decision 4); an optional foldable AVD check runs only if an emulator can start on this machine, which this plan does not assume.

A slice is accepted only when steps 1 to 4 pass with their output shown.

## Owner questions

Each question has a recommended answer and one "keep as it is" option, following the project's question rule.

**Q1. Dark theme page.** Today the dark theme draws a white page (`core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Color.kt:121`), and the light theme draws a near-black page (`Color.kt:56`), so the dark theme looks like a white app. This is the reverse of what the names suggest.
- **Recommended:** swap the dark theme to a near-black page (`0E0E0E`, with cards `1C1B1B`). This is task T01B, and the contrast values in section 8.3 are the ones it will meet.
- **Keep as it is:** the dark theme keeps its white page.

**Q2. Page-flip sound switch.** The Settings switch "page flip sound" is saved, but it plays nothing: the sound is a placeholder until `R.raw.page_flip` exists (`viewer/ui/components/CurlPages.kt:77-79`).
- **Recommended:** remove the switch until a sound exists.
- **Keep as it is:** the switch stays and does nothing.

**Q3. Page-matched background.** The owner asked whether the viewer can match the background to the open page (Clarifications decision 3). Today every page sits on black (`viewer/ui/components/ZoomablePage.kt:49`).
- **Keep as it is (recommended):** leave it out of the first delivery; every page stays on black, and T14 is not built.
- **Build it:** a Settings switch, default off, with its DataStore preference (Clarifications decision 3 requires a Settings toggle if the owner chooses this).

<!-- END OF "Haiku 5.5" PLANNING PROPOSAL -->

## Synthesis procedure

1. Read the complete brief, confirmed clarifications and all submitted proposals. Verify claims against current code and local rules. Resolve blocking questions before planning.
2. Compare usability, visual quality, coverage, feasibility and regression risks. Report strengths, gaps, inaccuracies, whether any submission works as written and which added nothing. Explain which ideas won and why.
3. Merge the best supported ideas and any better alternatives into one English plan. Preserve the audit, exclusions, acceptance checks and task routing. Never implement this file or a proposal directly.
4. Follow conductor/rules/PLANNING_RULES.md section 7.1 for naming, confirmation, archival and index updates. Keep one canonical plan, not editions per model. No implementation, builds, device operations or Git commands during synthesis.

## Gradle build validation (last task of the future plan only)

Verify the local planning skill and applicable variants before finalising these commands:

1. `./gradlew lint`
2. `./gradlew test`
3. `./gradlew detekt --continue` (includes `checkModuleGraph`).
4. `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` only on an available, approved test device or emulator. Keep the exclusion: the `:app` run uninstalls the real app and deletes its library.
5. `./gradlew assembleDebug` or the required debug variants.

Require project warnings and failures to be fixed at the source, without suppressions. Report pass, fail or skipped, reasons and timing per command. Verify tests actually ran. Do not claim rendered validation from source review.
