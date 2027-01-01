# Comiqueta design system reference - plan

**Status:** ✅ Complete 2027-01-01. `KI-13-DESIGN-SYSTEM.md` is written and registered.
**Backlog:** item #81. **Mode:** FEATURE (documentation only).
**Written by:** Claude Opus 5.6 (the planning role of `PLANNING_RULES.md` §24.6 names `Claude Opus 5.5 · Think ON · Effort Extra High`).
**Model pool:** dated 2026-10-30 (`PLANNING_RULES.md` §24.6). **Written against:** `dfd9d8a`.
**Source:** Slotify's plan for the same document, adapted to this app, joined with T25 of the UI overhaul plan,
which this plan replaces.

**The goal.** One document, `conductor/knowledge/KI-13-DESIGN-SYSTEM.md`, with every UI and UX decision the app uses: what was
decided, why, where it is in the code, and which test keeps it. Each one is confirmed in the code. The app does not change.

**Why.**
- *Today* the decisions are spread out: the Home bar in KI-06, reading progress in KI-08, taps in KI-09, search in KI-10, window
  sizes in KI-11, the reader's controls in KI-12, the colours only in code, and most reasons in plans that nobody opens.
- *Without it,* whoever draws a new screen, a person or an AI, reads part of it and invents the rest.
- *Why after the overhaul:* the screens are still changing (T20 to T24). Written now, it would be wrong before it was finished.

## 1. Task index

| Task | What | Why, in one line | Depends on | Recommended | Fallback | Status |
|---|---|---|---|---|---|---|
| **T1** | Collect every decision and check each one in the code | Documents written at different times carry replaced decisions | T20 to T24 of the overhaul | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` | ✅ |
| **T2** | Write `KI-13-DESIGN-SYSTEM.md` | It is the document asked for | T1 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` | ✅ |
| **T3** | One home for each fact, build validation, close-out | Two copies of a rule disagree sooner or later | T2 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` | ✅ |

One at a time, in this order. No Kotlin and no resource is edited by any of them.

## 2. Decisions

| # | Decision | Why, and what was rejected |
|---|---|---|
| D1 | It is a knowledge item, `KI-13-DESIGN-SYSTEM.md` | A KI says what the app **is**, and `ki-sync` makes it change in the same turn as the code. BipSale already keeps its own as a KI, and Slotify's plan does the same. Rejected: `conductor/rules/DESIGN_SYSTEM.md`, which T25 named, because rules are orders; `conductor/references/`, which is for documents from outside (`DOC_GOVERNANCE.md` §16). 13 was the next free number on 2026-12-31: check it again |
| D2 | The code decides what the app does (owner, 2026-12-26) | A document that says otherwise is out of date, or the code has a fault. T1 finds out which |
| D3 | It holds decisions and reasons, and links to the mechanics | How the Home bar is drawn stays in KI-06, zoom in KI-01, and so on. A value is written in one document only: the colour table is in KI-13 and nowhere else |
| D4 | No pictures: it names the previews | A preview is drawn from the code and cannot go out of date |
| D5 | Written in English, like every KI here | - |
| D6 | This plan replaces T25 of the overhaul | One live plan for one piece of work (`PLANNING_RULES.md` §7). T25's outline and its checks are kept below |

## T1 - Collect the decisions and check the code

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the sources and the rule for each disagreement are fixed below; the work is a wide, careful read.
- **Fallback:** `Gemini 3.2 Pro High` - equal on Compose code and long documents.
- **Fallback notes:** read the code for every value. A number copied from another document is how this one would start wrong.
- **Depends on:** T20 to T24 of the UI overhaul plan, so that it reads finished screens.

**Steps.**
1. **Read the code first:**
   - the theme, `core/.../core/theme/`: `Color.kt`, `ReaderColors.kt`, `Tones.kt`, `ComiquetaTheme.kt`, `Typo.kt`, `Dimen.kt`, `Shapes.kt`, `CardStyle.kt`;
   - what the screens share, `core/.../core/ui/`: `adaptive/`, `guard/`, `sound/`, `widgets/`, `ReadingModeLabel.kt`;
   - each screen with its components, state, view model, strings and tests: Home and Statistics (`feature-home`), the reader
     (`feature-viewer`), Settings (`feature-settings`), Categories (`feature-categories`), the ad banner (`feature-ads`);
   - navigation and start-up: `core/.../core/navigation/`, `MainActivity.kt`, the launcher icon.
2. **Write the rule the code follows.** A choice repeated in two or more screens is a rule of the app. A choice made in one place
   belongs to that screen.
3. **Look for the reason** in the rules (`UI_RULES.md`, `COMPOSE_RULES.md`, `PREVIEW_STANDARD.md`), the knowledge items (KI-01, KI-02,
   KI-06 to KI-12), the overhaul's decisions (D1 to D21), the archived plans and `CHANGELOG.md`. With none, write *reason not
   recorded*. Never invent one.
4. **For each decision, note:** the decision, the reason, `file:symbol`, and what keeps it - a test's name, or *none*.
5. **A document disagrees with the code:** if the document is old, T3 corrects it. If the code breaks a decision, note it with
   `file:line` and tell the owner. Known today: `COMPOSE_RULES.md` §17 asks for shimmer skeletons and three transitions, and the app
   uses neither.
6. **Two screens differ** with no reason found: note what each one does and ask the owner which is right. Do not choose.
7. Draw a preview (`android preview`) only when the code does not make the result clear.

- **Output:** the list of decisions in this plan's execution notes, by the sections of T2, with the disagreements apart.
- **Done when:** every row has its place in the code, and every file of `core/theme` and `core/ui` is in the list or is named as holding no design decision.

## T2 - Write the document

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the outline is fixed and T1 has already settled every fact.
- **Fallback:** `Gemini 3.2 Pro High` - equal on long, structured documents.
- **Fallback notes:** read `KI-AUTHORING.md` first; the document says what the app does, never what a plan intended.
- **Depends on:** T1.

**What it contains.**

| § | Section | What it records |
|---|---|---|
| - | How to use this | Which section to read for a new screen, list, dialog, setting or reader control |
| 1 | Principles | What the app puts first (the comic, the page, few confirmations) and what it deliberately does not do |
| 2 | Colour | Every role in both themes: value, use, lowest contrast; which surface goes on which; the reader's own colours; why the theme is grey; no wallpaper colours; the theme choice and its default |
| 3 | Type | The family, its weights, which style each kind of text uses, large text |
| 4 | Space, size and shape | Margins, gaps, widths, corners, borders, the smallest touch area |
| 5 | Icons, covers and the mark | The icon set and sizes, when an icon needs a label, the cover (shape, crop, badge, missing cover), the launcher icon |
| 6 | The screen's frame | The top bar, the Home bar and its cutout, the rail, the add-folder button, the ad banner, the system bars |
| 7 | Window sizes | Width, height and fold; columns; one pane or two; reading width |
| 8 | Components | Each shared one: when to use it, when not to, its states, its preview |
| 9 | States and messages | Loading, empty, nothing found, error with retry, a scan running or failed, snackbars, a refused permission |
| 10 | Behaviour | One action per tap, confirmations, what cannot be undone, field errors, Back, returning to the last comic |
| 11 | Each screen | Home, Statistics, the reader, Settings and Categories: purpose, order of the content, gestures, defaults, own decisions |
| 12 | The reader | Tap zones, zoom, page turn, the four reading modes, page slider, edges, sound, screen kept on, when a page counts as read |
| 13 | Words | The languages, tone, buttons, how errors are written, the names of tabs and settings |
| 14 | Accessibility and motion | 48 dp, screen-reader texts, never by colour alone, contrast floors, animations |
| 15 | Privacy and ads on screen | The choices offered, their defaults, where the banner sits and when it may appear |
| 16 | Decided against, and open points | What was refused and why; decisions never made, or made and not followed |
| 17 | How to change it | Steps to add a colour, a component or a screen, and the tests that must pass |

**Steps.**
1. Follow `KI-AUTHORING.md`: present tense, one *Last verified* line, no link to a file Git ignores (`DOC_GOVERNANCE.md` §26). The reason is
   written in the document itself.
2. What another KI or a rules file already owns gets one line and a link, not a copy.
3. Past about 400 lines, §11 and §12 move to `KI-13a-SCREENS.md`, and the main file stays the entry point.

- **Done when:** somebody who has never seen the app can draw a new screen from this document alone, and every value in it is the one in the code.

## T3 - One home for each fact, build validation, close-out

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - edits already decided by T1, and a fixed list of checks.
- **Fallback:** `Gemini 3.2 Pro High` - same tier.
- **Fallback notes:** a rules file is corrected only where T1 found the document old; where the owner must choose, it waits.
- **Depends on:** T2.

**Steps.**
1. Correct the documents T1 found out of date. Remove from them what KI-13 now holds and leave a link. The rules files keep only
   the orders.
2. Register KI-13: its row in `conductor/knowledge/INDEX.md`, the map in `conductor/index.md`, the KI list of `AGENTS.md`, the document list of
   `README.md`, and one line in `.agents/rules/compose-widgets.md`, so that whoever edits a screen opens it. One Portuguese line in
   `CHANGELOG.md`.
3. Check the document by script: every file, symbol, test and string named exists; every colour and size equals the code; every file
   of `core/ui/widgets` appears; every link opens; `python tools/hooks/check_agent_docs.py` passes on each edited document. Read ten
   decisions, picked at random, again in the code.
4. Build validation, in this order, fixing every warning in project code at its cause, with no `@Suppress`:
   `./gradlew detekt ktlintCheck`, `./gradlew lint`, `./gradlew test`, `./gradlew assembleDebug`. No device run: only documents change.
5. Backlog item #81 to the history, the plans index, and this plan to `archived/`.

- **Done when:** every command ends `BUILD SUCCESSFUL`, the checks above are clean, no design value is written in two documents, and the
  owner has the list of disagreements.

## 3. Out of scope

Changing the app, choosing between two screens that differ, new previews (T24 of the overhaul makes them), and pictures.

## 4. Testing checklist

- [x] Every shared file and every screen is covered, or named as holding no decision (T1)
- [x] Every value, name and link is checked by script (T3)
- [x] Ten random decisions are read again in the code (T3)
- [x] The build validation passes (T3)

## 5. Blockers and dependencies

- **Blocked** until T20 to T24 of the UI overhaul plan are done.
- If the ad consent work (backlog item #36) lands later, it updates KI-13 in its own turn (`ki-sync`). It does not block this plan.

## 6. Execution notes

Written by Claude Sonnet 5.6 (2026-12-31). Started on the owner's instruction before the phone check of the overhaul's T22:
a screen that T22 changes updates KI-13 in the same turn, and this plan stays open until T22 has run.

### T1 - Theme (`core/theme`)

- **Colour.** Two named schemes (`Color.kt`), tones by CIE L* (`Tones.kt`), every role set. Warm greys, green = read
  (`tertiary`), Material reds. Held by `ComiquetaColorSchemeContrastTest` (every value; 4.5:1 text on its own colour and on
  eight grounds; 3:1 outline). Reason: D7; greys follow the launcher and the old `GREY_12` primary: reason not recorded.
- **Reader colours** (`ReaderColors.kt`): same in both themes (D12); bars `141313` at 88 %, cover scrim black at 72 %.
  Held by `ReaderColorsContrastTest`.
- **No wallpaper (dynamic) colour:** `ComiquetaThemeContent` leaves it commented out; reason not recorded. Commented-out code.
- **Theme choice** System / Light / Dark, default System (D10).
- **Cards** `surfaceContainerLow` + 1 dp `outlineVariant` border (`CardStyle.kt`): a card is 1.04:1 / 1.10:1 on the page.
- **Type** (`Typo.kt`): downloadable Roboto, weights 400/500/700, Material 3 styles. One exception: `bottomAppBarText`
  (10 sp, device default family) for the Home bar and rail labels (KI-06).
- **Sizes** (`Dimen.kt`): 4, 8, 12, 16, 32 padding; spacers 8, 16; `inputHeight` 40 (only the reader's edge-gesture
  exclusion uses it); `bottomAppBarIconSize` 20. `paddingExtraLarge` 32 is used nowhere. No scaling by screen size (D13,
  held by `ThumbnailNavBarSizeTest`).
- **Shapes** (`Shapes.kt`): only `bottomBarShape`, the 360 x 56 cut-out (D1, KI-06, `BottomBarShapeTest`).

### T1 - Shared pieces (`core/ui`)

- `ConfirmDialog` / `ConfirmQuestion`: only for what cannot be undone (D16); title asks, text says the result, the button
  is the verb; a dangerous one is in `error`; the text scrolls; confirm is guarded, cancel is not.
- `LoadingState` (spinner centred), `EmptyState` (icon, `titleMedium`, `bodyMedium`, one button), `ErrorState`
  (`bodyLarge` and Retry), `StateAction`: 24 dp padding, 12 dp between.
- `ReadableWidth` / `ReadableWidths`: text and forms 640, lists 840, grids and statistics 1200 dp.
- `WindowLayout`: width classes at 600, 840, 1200, 1600; height at 480, 900; landscape = wider than tall; folds Book and
  Tabletop; side margin 16 dp, 24 from 600 (KI-11).
- `BounceGuard` (350 ms, navigation and menus) and `ActionGuard` (writes, scans), `UI_RULES` section 19, KI-09.
- `PageTurnSound`: `SoundPool`, one stream, interface-sound usage so silent mode mutes it; silent when off (D8, D21).
- `ReadingMode.label`: one name per mode for Settings and the reader's menu (D14).
- `extensions/` (`ContextExtensions`, `FolderName`, `StackExtensions`) and `hiltActivityViewModel`: no design decision,
  except that a folder is shown by name and place, never by its address (`folderLabel`).

### T1 - Home (`feature-home`)

- One grid holds search box, shelves, category chips and comics (`ComicsContent`); list = one column. Changing the view
  keeps the place. Covers 112 dp or more, never fewer than three, 8 dp gap, 1200 dp at most (`ComicColumns`).
- Cover tile: 2:3 whole art, title below (`bodySmall`, 2 lines), 8 dp corners; 4 dp progress bar or a tick when read, on
  the cover scrim (`ComicCoverItem`). Row: 48 x 72 cover, title `bodyLarge`, position `bodyMedium`, menu (`ComicListItem`).
- Hold or the menu button opens: favourite, category. Category: bottom sheet below 840 dp, dialog when wider or folded.
- Section header: `titleMedium`, fold button, list/grid control on the comics (`SectionHeader`, `ViewModeToggle`).
- Shelves: 112 dp covers (128 wide), a thin mark of where the row is, only when it scrolls (`HorizontalComicsRow`).
- Categories: filter chips, "All" first, one chosen, ticked and scrolled into view; label cut at 200 dp
  (`CategoriesSection`).
- Search: Material field 56 dp, 640 dp at most, clear button; Search key closes the keyboard (`ComicSearchField`, KI-10).
- Scan: a strip at the foot, 640 dp at most, folded = one line and progress; success leaves by itself, failure waits
  (`ScanBanner`); `secondaryContainer`.
- Empty / no result / load error use the shared state views; only an empty library offers "Add folder"; a tab says what
  it shows.
- Bar, rail, add button, banner: KI-06. Window sizes: KI-11. Progress and read: KI-08. Taps: KI-09.

### T1 - Reader (`feature-viewer`)

- Controls, bars, slider, thumbnails, modes, edges, sound, screen on, tabletop: KI-12 (17 rules). Zoom: KI-01, KI-02.
  Pages and failures: KI-07. Progress: KI-08. Black in both themes (D12), light system bar icons.
- Tap zones (`CurlPages`): left 30 % back, right 30 % forward, the middle toggles the bars. Zoom 1x to 5x; below 1.05x
  it snaps back to fit (`PageTransform`).
- Thumbnails 80 x 104 dp (`ThumbnailNavBarSizeTest`).
- Progress is saved after a page stays 3 s; a comic is read while its last page is the saved one (KI-08).

### T1 - Settings and Categories

- Settings order (`SettingsList`): folders, reader, appearance, app start, categories, library data, permissions, privacy
  switches, the consent form (only where UMP requires it). Text width 640 dp, the window's side margin.
- A permission not allowed is announced at the top and takes the reader to its section; all allowed fold into one line.
- Messages are snackbars; changing the preload count shows none. Confirmations: remove folder, clear library (dangerous),
  scan again (D16).
- From 840 dp Settings and Categories are side by side: Settings 360 / 420 / 480 dp at 840 / 1200 / 1600, the panes meet
  at a book hinge (`SettingsPanes`, `SettingsPanesLayoutTest`), one Back arrow.
- Categories: list 840 dp at most, 56 dp rows with edit and delete buttons named by category, built-in ones fixed; round add
  button, 88 dp of room under the last row; empty state offers "Create category"; delete asks first.
- Statistics: one, two (600 to 1199 dp) or three columns, 1200 dp at most, each format's share, loading / empty / error.
- Ads: one banner on Home only, at the foot of the page, only after the consent gate (`LocalAdConsentState`, KI-06 rule 12);
  other formats exist in `feature-ads` and no screen uses them. Launcher icon: adaptive, with a monochrome layer.

### Disagreements and open points (for the owner)

- `COMPOSE_RULES.md` section 17 asks for shimmer skeletons, an inline error banner and three transitions (fadeThrough,
  sharedAxisX, containerTransform); the app uses a spinner, an error view in the page and one 'fade' between screens.
- `paddingExtraLarge` is unused; dynamic colour is commented-out code in `ComiquetaThemeContent`.

### T1 - Added 2027-01-01 (navigation, start-up, privacy, words, motion)

- **Navigation** (`NavDisplay.kt`): one screen at a time, except Settings beside Categories; one 300 ms fade. Back on the
  first screen leaves the app (`ComiquetaRootBackTest`). `Screen.kt` has `Catalog`, `Bookmark` and `Favorites` keys with
  no entry and no user: dead code, not a design decision, so not in KI-13.
- **Start-up** (`MainActivity.kt`, `AppTheme.kt`, `LastScreen.kt`): splash on the launcher colour until the theme is read
  (1 s at most); edge to edge; last screen restored only after Android closed the app.
- **Privacy:** crash reports on, usage data and session recording off; the consent form only where UMP requires it.
- **Words:** four languages, every key in each (checked by script 2027-01-01). Motion: the fade, two
  `AnimatedVisibility`, the page curl.

**Open points found, all in KI-13 section 16 for the owner:** the two add buttons' colours; mixed capitalisation;
"Go back" beside "Back"; Home's top bar ground; `manga_mode` read and never written; Home across a book hinge; one
thumbnail ringed of two pages; commented-out wallpaper colour and unused `paddingExtraLarge`; the consent toast's
technical text. "Error loading ..." beside fuller error sentences is in section 13.

### T2 - KI-13 written (2027-01-01)

368 lines, so sections 11 and 12 stay in it. Values another KI owns are linked, not copied. A script checked every link,
file, symbol, test and quoted string, all 48 colour roles, the 13 reader colours and each contrast figure.

### T3 - One home for each fact, validation, close-out (2027-01-01)

KI-11 lost the section orders and the confirmation's wording to KI-13, and KI-06 its out-of-date device claim. KI-13 is in
the knowledge index, `conductor/index.md`, `AGENTS.md`, `README.md` (which also gained KI-05 to KI-12) and
`.agents/rules/compose-widgets.md`, with a `CHANGELOG.md` line. `COMPOSE_RULES.md` section 17 is left for the owner.

