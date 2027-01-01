# Comiqueta UI/UX overhaul - plan

**Status:** ✅ Complete (2027-01-01). Approved whole by the owner on 2026-12-26; T01 to T24 done, T25 moved to the
design system reference plan. The one question T24 left was answered and shipped the same day.
**Written:** 2026-12-26, against branch `feature/v1.0.0-ScreenUpdates` at `6fdec83`.
**Source:** one synthesis of the four proposals in `META_PLANNING_UI_OVERHAUL.md`, which is kept in `archived/`.
**Evidence:** source reading and calculated contrast only. No screen was rendered, built or run for this plan. Every statement
about how a layout looks is a prediction until T22 (phone) and T24 (previews) check it. A trial of `android preview` on 2026-12-26
drew Categories as the code is today: a dark page in the light theme and a white one in the dark theme, as N1 says.
**Backlog:** items #80 (this plan) and #22 (Home sideways, closed by T11) of the local backlog.

**Model pool:** dated 2026-10-30 (`PLANNING_RULES.md` §24.6). Tiers follow `KI-05`: Opus 5.5 where a wrong choice still compiles
and passes (paging, page and progress state, navigation); Sonnet 5.5 where this plan already fixes the design. No task needs
the top tier, and none is mechanical enough for Haiku 5.5.

## 1. Model pool used here

| Tier | Recommended | Fallbacks from another provider |
|---|---|---|
| T1 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7`, `GPT-6.1 Sol · Think ON · Effort Extra High` |
| T2 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High`, `Grok 4.5`, `GPT-6 Luna · Think ON · Effort Extra High` |

A fallback is named only where it would produce code of the same quality. It must read the task's "Fallback notes" first.

## 2. Task index and routing

| Task | Title | Depends on | Recommended | Fallback | Status |
|---|---|---|---|---|---|
| T01 | Reader: a comic that does not open says why, and offers Retry and Back | nothing | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one state and one view, fully specified. | `GPT-6 Luna · Think ON · Effort Extra High` - equal for a change this small. | ✅ code and tests in `5db3348`; phone check in T22 (2027-01-01) |
| T02 | Reader: two-page spreads keep the chosen page and can finish a comic | nothing | `Claude Opus 5.5 · Think ON · Effort Extra High` - page, curl and saved progress feed each other; a wrong fix still passes today's tests. | `GPT-6.1 Sol · Think ON · Effort Extra High` - same tier, strong at state loops. | ✅ code and tests in `5db3348`; phone check in T22 (2027-01-01) |
| T03 | Home: honest loading, error and empty states; category within the tab | nothing | `Claude Opus 5.5 · Think ON · Effort Extra High` - paging generations and races. | `GPT-6.1 Sol · Think ON · Effort Extra High` - same tier. | ✅ code and tests in `ec13a26`, `e4fee8d` and `f46d8a9`; phone check in T22 (2027-01-01) |
| T04 | Settings: confirmation survives rotation, permissions stay current | nothing | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - three listed edits. | `GPT-6 Luna · Think ON · Effort Extra High` - equal for a change this small. | ✅ |
| T05 | Categories: the typed name survives a refusal or failure | nothing | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one ViewModel, fully specified. | `Grok 4.5` - equal on specified state work. | ✅ |
| T06 | Real light and dark colours, fixed reader colours | nothing | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - every value is in section 9; the work is exact transcription plus tests. | `Gemini 3.2 Pro High` - equal on Compose theming. | ✅ |
| T07 | Theme choice: System, Light or Dark | T06 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one enum carried through known layers. | `Grok 4.5` - equal on specified Android work. | ✅ |
| T08 | Shared layout, state and dialog components; Statistics | T06 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - contracts are fixed in sections 8 and 10. | `Gemini 3.2 Pro High` - equal on Compose APIs. | ✅ |
| T09 | Home rows, covers, grid and shelves | T03, T06, T08 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified layout. | `Gemini 3.2 Pro High` - equal on layout. | ✅ |
| T10 | Home search, category chips, section header, empty states | T03, T06, T08 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified per element. | `GPT-6 Luna · Think ON · Effort Extra High` - equal on form work. | ✅ |
| T11 | Home in landscape: navigation rail (#22) | T06, T08, T09, T10 | `Claude Opus 5.5 · Think ON · Effort Extra High` - bar geometry, insets and the ad gate meet here. | `Grok 4.7` - same tier. | ✅ code and tests in `6d64f85`; phone check in T22 (2027-01-01); its device test passed with the screen sideways |
| T12 | Scan strip in the page flow, messages as snackbars | T03, T08, T11 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one strip, one host, specified. | `Gemini 3.2 Pro High` - equal on layout. | ✅ |
| T13 | Comic menu by long press, category sheet | T08, T09 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified. | `Grok 4.5` - equal. | ✅ |
| T14 | Reader controls: readable bars, page slider, awake screen | T01, T06, T08 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified per element; gestures stay untouched. | `Gemini 3.2 Pro High` - equal on Compose layout. | ✅ |
| T15 | Reader: a page that fails says so and can be retried | T02, T06 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one map in state and one placeholder. | `GPT-6 Luna · Think ON · Effort Extra High` - equal. | ✅ |
| T16 | One reading mode: Page, Two pages, Automatic, Webtoon | T02, T08, T14, T15 | `Claude Opus 5.5 · Think ON · Effort Extra High` - layout changes while reading, with zoom, curl and progress alive. | `Grok 4.7` - same tier. | ✅ code and tests in `5e50f26`; phone check in T22 (2027-01-01) |
| T17 | Page-turn sound, or no switch | T16 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - both outcomes are specified. | `GPT-6 Luna · Think ON · Effort Extra High` - equal for a change this small. | ✅ |
| T18 | Reader edges that match the page, off by default | T15, T16 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one calculation off the main thread, specified. | `Grok 4.5` - equal. | ✅ |
| T19 | Categories screen look | T05, T08 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - small and specified. | `GPT-6 Luna · Think ON · Effort Extra High` - equal. | ✅ |
| T20 | Settings screen look and order | T04, T07, T08, T16, T17, T18 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified per section. | `Gemini 3.2 Pro High` - equal on layout. | ✅ |
| T21 | Settings and Categories side by side on wide windows | T19, T20 | `Claude Opus 5.5 · Think ON · Effort Extra High` - scene strategy, back stack and the restored screen cross here. | `Grok 4.7` - same tier. | ✅ code and tests in `2cdaf8a`; phone check in T22 (2027-01-01) |
| T22 | Rendered verification pass | T01-T21 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a written checklist and fixes. | `Gemini 3.2 Pro High` - equal on screenshot review. | ✅ `6ebb4f8`, `3722392`, `4b01f50`, `2d3f6de`, `d4bde6a`, `df3733f`, `a2b1a0f`; results under T22 |
| T23 | Gradle build validation | T01-T22 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - runs a fixed list and fixes causes, never symptoms. | `GPT-6 Luna · Think ON · Effort Extra High` - equal on build and test failures. | ✅ section 16 green, all six commands, on 2027-01-01 after T24's changes |
| T24 | Visual inspection of every screen with previews | T01-T23 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the sizes, the states and the questions are fixed below; the work is adding previews, looking at each picture and fixing causes. | `Gemini 3.2 Pro High` - equal on screenshot review. | ✅ `25cf88d`; results under T24; the Book-fold question answered and shipped in `64dd6dc` |
| T25 | Design system reference document | T01-T24 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the outline and the sources are fixed below; the work is reading the finished code and telling a decision in force from a replaced one. | `Gemini 3.2 Pro High` - equal on Compose code and long documents. | ➡️ Moved to [design_system_reference_plan.md](design_system_reference_plan.md), 2026-12-31 |

**Do these first:** T01 to T05 are defects. They stand alone and are worth doing even if the rest is not.
**One at a time in shared files:** Home T03, T09, T10, T11, T12, T13; reader T01, T02, T14, T15, T16, T17, T18;
Settings T04, T07, T17, T18, T20; Categories T05, T19; app navigation T07, T21.

## 3. Decisions

**Taken by the owner**

| # | Date | Decision | Effect |
|---|---|---|---|
| D1 | 2026-12-25 | The Home bar stays visible, with its 360×56 cutout shape unchanged, in every portrait window. Only the colours, contrast and presentation of its content may change. Landscape is free. | T06 colours it, T11 replaces it only when the window is wider than tall |
| D2 | 2026-12-25 | The adaptive and window libraries may be added, with a single-pane fallback | T08 (`adaptive`, `window`), T21 (`adaptive-navigation3`) |
| D3 | 2026-12-25 | Edges that match the page must be a Settings switch | T18 |
| D4 | 2026-12-25 | Foldables are checked with posture tests on the JVM; an emulator is optional | T14, T16, T22 |
| D5 | 2026-12-25 | The consent flow (#36) stays deferred and the `LocalAdConsentState` gate is not touched | Every Home task keeps the gate as it is |
| D6 | 2026-12-25 | The overhaul is not limited to looks | Behaviour may change; each change is stated and tested |
| D7 | 2026-12-26 | The light theme becomes really light and the dark theme really dark | T06, section 9 |
| D8 | 2026-12-26 | Use an open-licensed page-turn sound if one can be found; otherwise remove the switch | T17 |
| D9 | 2026-12-26 | Add the matching edges, turned off | T18 |
| D10 | 2026-12-26 | Settings offers System, Light and Dark, starting on System | T07 |
| D19 | 2026-12-26 | The plan ends with a reference document of the design system, holding all the UI and UX decisions the app uses | T25 |
| D20 | 2026-12-26 | Every screen is inspected through its previews with the Android CLI, in light and dark, on every type of device; missing previews are created | T24 |
| D21 | 2026-12-31 | The page sound has its own on/off switch and a volume; it starts off, at 50% | T17 |

**Taken in this synthesis**

| # | Decision | Why |
|---|---|---|
| D11 | Bug fixes come first and do not wait for the new look | They are useful alone and easy to review |
| D12 | The reader's own colours never follow the theme | A page is read on black; theme colours are what makes today's error text and bars hard to read |
| D13 | Every screen task removes `.scaled()` from the files it edits, and chooses each size again | It multiplies sizes by about 1.31 on a 411×960 dp phone, so removing it blindly would shrink everything by 24 % |
| D14 | One reading mode replaces the two switches Webtoon and Double page | Today both can be on, and only one of them acts |
| D15 | No migration of the old preference values | The app has not been released |
| D16 | Confirm only what cannot be undone; name the action on the button | "Confirm" does not say what will happen |
| D17 | Tests, strings in the four languages, previews and records belong to each task | A separate late test task lets a defect live through several tasks |
| D18 | No pull-to-refresh | A pull would start a library scan, which is long and has its own button |

## 4. Scope, constraints and protected surfaces

**Scope.** Every screen, dialog, menu, message and shared element of Comiqueta, plus its theme and navigation.

**Constraints every task obeys**

- Layering `UI -> ViewModel -> Domain -> Data`. Features do not depend on each other, except on `:feature-ads`. The module graph
  check runs inside `detekt`.
- Text is a string resource in English, Portuguese, Spanish and German (`UI_RULES.md` §10). A tappable control acts once
  (§19, `KI-09`). Failures are logged (`LOGGING_RULES.md` §8).
- No `Migration`, no `fallbackToDestructiveMigration()`, and no database change at all in this plan. The version stays 3.
- Code files target 200-400 lines, 600 at most. `HorizontalComicsRow.kt` (376), `SettingsScreen.kt` (354) and
  `ComicListItem.kt` (307) are split by responsibility if a task would push them past 400.
- No `@Suppress`, no detekt baseline entry, no commit unless the owner asks in that turn.
- One-shot messages are collected in `XxxScreen`, never in `XxxScreenContent` (`COMPOSE_RULES.md` §13).

**Protected: may not change**

| Surface | Why | Guarded by |
|---|---|---|
| Geometry, scale and cutout of the Home bar in portrait | D1, `KI-06` | `HomeBottomBarGeometryTest`, `BottomBarShapeTest`, `HomeBottomAppBarInsetsTest` |
| Zoom and pan ownership, navigation lock, NaN guards | `KI-01`, `KI-02` | `ViewerZoomPanGestureTest`, `PageTransformTest` |
| Page curl drawing and its gesture zones (left 30 %, centre 40 %, right 30 %) | It is the reader's main gesture | `PageFlipSemanticsTest` |
| The 3-second dwell, column ownership, webtoon's page rule | `KI-08` rules 1, 3, 5, 10 | `ReadingProgressRecorderTest`, `WebtoonContentTest` |
| Which pages are kept decoded | `KI-08` rule 11, memory | `ViewerViewModelPageWindowTest`, `ViewerViewModelMemoryTest` |
| Search meaning, and shelves only on Home | `KI-10` rules 1-6, 9 | `ComicSearchFieldTest`, `ComicsContentSectionsTest` |
| Ad consent gate and the banner's place at the foot of Home | D5, #36 | `HomeScreenAdBannerTest`, `MainActivityAdConsentTest` |
| The privacy choices and their defaults | Legal text depends on them | `PrivacySwitchesScreenTest`, `SettingsPrivacyCardTest` |
| Returning to the last screen | Chosen by the owner | `LastScreenTest`, `MainActivityReturnTest` |

## 5. Screen inventory and reconciled counts

| # | Destination | Entry | States the user can meet | Task |
|---|---|---|---|---|
| S1 | Home (tabs Home, Read, New, Favorites) | `NavDisplay.kt:44` | loading, empty library, empty tab, no search result, content, load error, scanning, permission refused | T03, T09-T13 |
| S2 | Statistics | Home top bar | loading, content, error | T08 |
| S3 | Reader | a comic | opening, open error, page loading, page failure, single, two pages, webtoon, bars hidden | T01, T02, T14-T18 |
| S4 | Categories | Settings | loading, empty, content, error, two dialogs | T05, T19 |
| S5 | Settings | Home top bar | loading, content, confirmations | T04, T20 |

**Counts, reconciled against the source.** The four proposals disagreed because they counted different things.

- 5 destinations are reachable. `Screen.Catalog`, `Screen.Bookmark` and `Screen.Favorites` are declared, and nothing opens them.
- 4 dialogs: comic category, category edit, category delete, settings confirmation. 2 menus: comic menu, reader overflow.
- 215 `@Preview` annotations in 35 files, plus 4 functions in `ViewerScreen.kt` with `@PreviewScreenSizes`. The claim that the
  reader screen has no preview is wrong.
- 133 uses of `.scaled(` in 27 files, three of which are the extensions themselves.
- One ad surface is used: the Home banner. The native, interstitial, rewarded and app-open components have no caller.

## 6. Visual and interaction audit per screen

Line numbers are for `6fdec83`; find the element by name if they moved. "None" under behaviour means that only the look changes.
Guidelines: M3 = Material 3; A11y = Android accessibility (contrast 4.5:1 for text, 3:1 for icons and edges, 48 dp targets, text at
200 %); Adaptive = Android adaptive app quality; Rule = a rule of this repository.

### S1. Home

**What the user sees today.** A title with two buttons, a search box, a tab row of categories stretched to equal widths, two
sideways shelves, then every comic as a list or grid. A bar with a round button sits at the bottom. A scan card covers the top of
the page, search box included. On the light theme the page is almost black; on the dark theme it is white.

| ID | Element | Today | Proposed change | Usability gain | Guideline | Behaviour impact | Task |
|---|---|---|---|---|---|---|---|
| S1.1 | First load | `HomeViewModel.kt:308` sets loading and `:357` clears it at once, while pages are still coming; `HomeScreenContent.kt:115` can show "Nothing here yet" first | Spinner until the first page answers, then content or empty | No false "empty library" at each start | M3 states | Yes: state follows the page source | T03 |
| S1.2 | Load failure | `HomeScreenWiring.kt:66` only logs it; the user sees an empty page | Error text with Retry inside the page | The user knows what happened and what to do | M3 states | Yes: Retry reloads | T03 |
| S1.3 | Category while in Read, New or Favorites | `HomeViewModel.kt:214` clears the tab's filter but leaves the tab lit | The category narrows the open tab | The lit tab tells the truth | Consistency | Yes: both filters apply; the query already accepts both (`ComicsDao.kt:80`) | T03 |
| S1.4 | Adding a folder | Two messages for one action, `HomeViewModel.kt:425` and `:454` | One message | Less noise | M3 snackbar | Yes: one message removed | T03 |
| S1.5 | Top bar | `HomeTopBar.kt:77` title and two buttons; colours chosen by comparing schemes | Same layout, `onBackground` title and icons | Readable in both themes | A11y | None | T06 |
| S1.6 | Search box | `ComicSearchField.kt`: about 40 dp tall, no clear button; `HomeViewModel.kt:234` `ClearSearch` is never sent | 56 dp, clear button when it has text, keyboard Search closes the keyboard | One tap to undo a search | M3 search, A11y | Yes: clear button | T10 |
| S1.7 | Categories | `CategoriesSection.kt:51` equal-width tabs, one line, no ellipsis; long names are cut | Scrolling filter chips, the chosen one filled and ticked | Any number and length of names | M3 chips | None: one category at a time, "All" first | T10 |
| S1.8 | Shelves Latest and Favorites | `HorizontalComicsRow.kt:46` dots per 4 comics whatever the width | Covers sized by the window; the hint shows only when there is more to scroll | The hint matches what is seen | Adaptive | None | T09 |
| S1.9 | Section header | `SectionHeader.kt:66` own 18 sp size; `:74` collapse button says "Collapse home" in English | M3 type; text "Collapse section" | Understandable to a screen reader | A11y | None | T10 |
| S1.10 | List or grid | `SectionHeader.kt:84` two separate buttons | One segmented control with both options | The choice reads as one thing | M3 segmented button | None | T10 |
| S1.11 | List row | `ComicListItem.kt:111` title on one line with no ellipsis; `:86` 40 dp cover | Two lines with ellipsis; 48×72 dp cover; row outline | "Volume 12" is no longer hidden | A11y, M3 lists | None | T09 |
| S1.12 | Row subtitle | `ComicListItem.kt:125` light grey on white, 2.14:1 | `onSurfaceVariant`, at least 6.86:1 | Readable | A11y | None | T06 |
| S1.13 | Grid | `ComicsContent.kt:217` rows built by hand without keys; 3, 4 or 5 columns | Keyed grid, as many columns as fit at 112 dp or more | Smooth and right at every width | Adaptive, `COMPOSE_RULES` §12 | None | T09 |
| S1.14 | Cover card | `ComicCoverItem.kt:53` fixed height, `:69` crops the art; no title | Whole cover, 2:3 cell, title below in up to two lines | Comics without a clear cover can be told apart | M3 cards | None | T09 |
| S1.15 | Read badge and menu on a cover | `ComicCoverItem.kt:92` pure green, `:106` black patch; depend on the art | White or green on a dark scrim, at least 5.35:1 | Visible on any cover | A11y | None | T09 |
| S1.16 | Comic menu | `ComicMenu.kt:40` small button only | Also by long press on the whole row or cover | Faster and easier to hit | M3 menus | Yes: long press opens the same menu | T13 |
| S1.17 | Category choice | `ComicCategoryDialog.kt:37` radio list; choosing saves at once | Bottom sheet on phones, dialog on wide windows; same choice | Reachable with a thumb, scrolls with many names | M3 bottom sheet | None: still saves on tap | T13 |
| S1.18 | No results | `ComicsContent.kt:173` one line of text | Text plus "Clear search" when a search is active | A way out | M3 empty state | Yes: button clears | T10 |
| S1.19 | Empty library | `EmptyStateContent.kt:50` text and a round button; `:61` only on Home | Icon, title, sentence, "Add folder" button with text | Clear first step | M3 empty state | None | T10 |
| S1.20 | Scan card | `ScanBanner.kt:101` floats over the page and the search box; the whole card toggles | A strip above the bottom bar; content shrinks; OK and expand are buttons | Search stays usable during a scan | M3, A11y | Yes: position; states and the 4-second close stay | T12 |
| S1.21 | Messages | `HomeScreenWiring.kt:44` system toasts | Snackbars in the page's own host | Readable longer, styled, announced | M3 snackbar | Yes: same texts, new place | T12 |
| S1.22 | Bottom bar colours | `BottomNavItem.kt:53` unselected 1.80:1 in light, 1.90:1 in dark | Selected `primary`, filled icon and bold; others `onSurfaceVariant` | You can see where you are, without relying on colour | A11y | None; geometry untouched (D1) | T06 |
| S1.23 | Sideways | Bar, top bar and shelves leave almost no room (#22) | Navigation rail and one-row top bar when wider than tall | Comics are visible sideways | Adaptive | Yes: same four tabs and Add folder, in a rail | T11 |
| S1.24 | Ad banner | `HomeScreenContent.kt:85`, foot of the page behind the gate | No change | Protected (D5) | Rule | None | - |

**Interaction review.** Opening a comic is guarded against double taps (`ComicsContent.kt:72`) and stays so. Position in the list
is kept when returning from the reader and after rotation; the keyed grid must keep it too. Search text survives rotation. The
bottom bar must keep one activation per tap.

**Adaptive layout.** Compact portrait: as today, one column. Medium and expanded portrait: same structure, more columns, text
blocks at most 640 dp wide. Landscape at any size: rail (T11). Half-opened: no control or cover crosses a vertical hinge; the grid
starts after the rail, and a separating hinge gets a gutter of its own width.

**Previews.** `HomeScreenPreviews.kt` and `HomeScreenStatePreviews.kt` cover loading, empty and content. Missing: load error, no
result, long titles, 200 % text, landscape, scan strip.

### S2. Statistics

**What the user sees today.** Five full-width cards of label and number, even on a tablet. If loading fails, a sentence with no way
to try again.

| ID | Element | Today | Proposed change | Usability gain | Guideline | Behaviour impact | Task |
|---|---|---|---|---|---|---|---|
| S2.1 | Error | `StatisticsScreen.kt:91` text only; `StatisticsViewModel.kt:33` runs once | Shared error state with Retry | Recover without leaving | M3 states | Yes: Retry collects again, never twice at once | T08 |
| S2.2 | Card layout | `StatisticsContent.kt:44` one column | One column up to 599 dp, two from 600, three from 1200; 1200 dp at most | Everything in one look | Adaptive | None | T08 |
| S2.3 | Rows | `StatisticsContent.kt:166` label and number are read apart | Read as one item | Makes sense by ear | A11y | None | T08 |
| S2.4 | Formats | `StatisticsContent.kt:99` numbers only | Thin bar with the share of each format | Proportion at a glance | M3 | None | T08 |
| S2.5 | Card title | `StatisticsContent.kt:139` colour by scheme comparison | `onSurface` on `surfaceContainerLow` with outline | Readable in both themes | A11y | None | T06 |
| S2.6 | Empty library | Rows of zeros | No change: zeros are true and already understandable | - | - | None | - |

**Interaction review.** Read-only. **Adaptive:** as S2.2; the columns split at a separating hinge. **Previews:** loading, error and
content exist; missing: wide window, 200 % text.

### S3. Reader

**What the user sees today.** Pages on black, turned by curling, tapping the sides or dragging. A tap in the middle shows a top bar
with the title and a bottom bar with thumbnails. If a comic cannot be opened, a short message appears and the page is left reading
"No title / No subtitle", with no visible way back.

| ID | Element | Today | Proposed change | Usability gain | Guideline | Behaviour impact | Task |
|---|---|---|---|---|---|---|---|
| S3.1 | Comic does not open | `ViewerViewModel.kt:352` sets the error, sends a message, and the screen's reply (`:187`) erases it; `ViewerBody.kt` then shows `NoComicMessage` | Reason, Retry and Back stay on screen | The user is not stuck | M3 states | Yes: error stays until Retry, Back or success | T01 |
| S3.2 | Error text | `ViewerBody.kt` `error` colour on black, 3.25:1 in light; a tap erases it | `viewerErrorOnBlack`, 12.37:1; not tappable | Readable; no accidental erase | A11y | Yes: see S3.1 | T01, T06 |
| S3.3 | Choosing a right-hand page | `CurlPages.kt:92` compares pages and replaces an odd page with the one before | Compare spreads | The chosen page stays chosen | Correctness | Yes: bug fix | T02 |
| S3.4 | Finishing in two pages | The last spread of an even comic reports its left page (`ViewerViewModel.kt:384`), so the comic is never marked read | A spread that shows the last page reports the last page | "Read" works in both layouts | Correctness | Yes: bug fix, `KI-08` rule 4 | T02 |
| S3.5 | Top bar | `ViewerBars.kt:58` title without a line limit; `:73` 85 % theme colour | One line with ellipsis; 88 % dark bar that also covers the status bar | Readable over any page | A11y | None | T14 |
| S3.6 | Moving far | Thumbnails only (`ThumbnailNavBar.kt`) | Slider with the page number, above the thumbnails; goes on release | Page 180 in one gesture | M3 slider | Yes: new control | T14 |
| S3.7 | Current thumbnail | `ThumbnailNavBar.kt` ring in `primary`: 1.80:1 in light, 1.00:1 in dark | White ring, 2 dp, 13.16:1, and the state "selected" | You can see where you are | A11y | None | T06, T14 |
| S3.8 | First look | Bars hidden; nothing tells how to show them | Bars shown when a comic opens, hidden by the first page turn or middle tap | The way back is found | M3 | Yes: starting state | T14 |
| S3.9 | Screen turning off | Nothing keeps it on | Stays on while a comic is on screen | No tap every minute | Adaptive app quality | Yes | T14 |
| S3.10 | Messages | `ViewerScreen.kt:79` toasts | Snackbar above the bottom bar | Consistent | M3 snackbar | Yes: place only | T14 |
| S3.11 | Options menu | `ViewerBars.kt:81` only "Set as cover" | Adds the reading mode | Change it while reading | M3 menus | Yes | T16 |
| S3.12 | A page that fails | `ViewerViewModel.kt:439` only logs; the page shows its number for ever | "This page could not be shown" and Retry | Known and recoverable | M3 states | Yes | T15 |
| S3.13 | One failed half of a spread | `ZoomablePage.kt:79` needs the left page; without it the right one is hidden too | Each half shows its own artwork or state | Half a spread is better than none | M3 states | Yes | T15 |
| S3.14 | Placeholder | `PageArtwork.kt:54` theme colour at 30 %, about 1.05:1 | Fixed dark placeholder, 11.08:1 | Readable | A11y | None | T06 |
| S3.15 | Paper under a page | `PageArtwork.kt:25` uses `surfaceVariant`, white only by accident | Fixed white `comicPagePaper` | Transparent pages stay right when themes change | Correctness | None visible | T06 |
| S3.16 | Reading modes | `ViewerSettingsSection.kt:53`, `:60` two switches that can both be on | One choice: Page, Two pages, Automatic, Webtoon | No contradictory setting | M3 | Yes: D14 | T16 |
| S3.17 | Two pages on a fold | A spread ignores the hinge | Left page before the hinge, right page after | No art lost in the hinge | Adaptive | Yes, only on foldables | T16 |
| S3.18 | Tabletop | Same as flat | Art above the fold, slider and thumbnails below | Read hands-free | Adaptive | Yes, only on foldables | T14 |
| S3.19 | Webtoon | `WebtoonContent.kt:133` 4 dp black gap; full window width | No gap; 720 dp at most, centred | Continuous art, readable on tablets | Webtoon convention | None in progress rules | T16 |
| S3.20 | Page-turn sound | `CurlPages.kt:79` always silent; the code would not play on a real turn even with a file | Works, or the switch goes | A switch that does what it says | Correctness | Yes: D8 | T17 |
| S3.21 | Edges round a page | Black (`ZoomablePage.kt:49`) | Optional colour taken from the page's own border | Calmer reading, if wanted | Owner D9 | Yes, off by default | T18 |
| S3.22 | Curl, zoom, pan, tap zones | - | No change | Protected | `KI-01`, `KI-02` | None | - |

**Interaction review.** Page turns stay unguarded on purpose: two taps are two pages. The slider must not fight the page curl: it
sends one jump when released. Back leaves the reader from every state. Opening the menu does not turn a page.

**Adaptive layout.** Compact: one page. Expanded landscape or book posture with Automatic: two pages. Bars stretch, but their
content is at most 840 dp wide. Short height (below 480 dp): the slider and thumbnails share one row.

**Previews.** Default, webtoon and loading exist. Missing: open error, failed page, long title, tabletop, spread with one half.

### S4. Categories

**What the user sees today.** A list with edit and delete on each row, and a round button that covers the last row's buttons.
Saving a name closes the dialog at once; if the name is refused, a message appears and the typed text is gone.

| ID | Element | Today | Proposed change | Usability gain | Guideline | Behaviour impact | Task |
|---|---|---|---|---|---|---|---|
| S4.1 | Saving a name | `CategoriesViewModel.kt:180` closes before writing; `:196` erases the text whatever happens | Dialog stays with the text until the write succeeds | Fix the name, do not retype it | M3 forms | Yes: bug fix | T05 |
| S4.2 | Refused name | `CategoriesViewModel.kt:173` toast | Text under the field | The reason is next to the problem | M3 text fields | Yes: place only | T05 |
| S4.3 | Load failure | `CategoriesContent.kt:48` text only | Shared error state with Retry | Recover without leaving | M3 states | Yes: one collector at a time | T05, T19 |
| S4.4 | Last row | `CategoriesContent.kt:66` no room under the round button | Bottom space of 88 dp plus insets | Last row can be edited | M3 | None | T19 |
| S4.5 | Empty | `CategoriesContent.kt:57` one line | Sentence and "Create category" button | First step is clear | M3 empty state | Yes: button opens the same dialog | T19 |
| S4.6 | Dialog buttons | `CategoryDeleteDialog.kt`, `CategoryEditDialog.kt`: two filled buttons | Text buttons; "Delete" in the error colour, "Save" | The dangerous one is clear | M3 dialogs | None | T19 |
| S4.7 | Keyboard | No action on the keyboard | Done saves, with the same guard as the button | Faster | M3 forms | Yes: new trigger, one save | T19 |
| S4.8 | Wide windows | Full width | 840 dp at most; beside Settings from 840 dp | Short eye travel | Adaptive | Yes in T21 | T19, T21 |

**Interaction review.** Deleting asks first and says what happens to the comics; unchanged. **Adaptive:** as S4.8. **Previews:**
states exist; missing: refused name in the dialog, long name, 200 % text.

### S5. Settings

**What the user sees today.** One long page that opens with two or three permission cards, even when all are granted. Reading
choices come after. Turning the phone while a confirmation is open closes it.

| ID | Element | Today | Proposed change | Usability gain | Guideline | Behaviour impact | Task |
|---|---|---|---|---|---|---|---|
| S5.1 | Confirmation and rotation | `SettingsScreen.kt:88` kept in `remember` only | Survives rotation and process death | The question is not lost | Adaptive | Yes: bug fix | T04 |
| S5.2 | Permission state | `SettingsScreen.kt:102` read when the screen opens only | Read again on return to the app | Shows the truth after a trip to system settings | A11y, M3 | Yes: bug fix | T04 |
| S5.3 | Permission never asked | `PermissionsSection.kt:119` says "denied" before the first request | "Not allowed yet" with Allow; after a final refusal, "Open app settings" | True and useful | Android permissions guidance | Yes: text and action | T04, T20 |
| S5.4 | Rescan | `SettingsViewModel.kt:261` and `:398`: two messages | One | Less noise | M3 | Yes | T04 |
| S5.5 | Section order | `SettingsScreen.kt:205` permissions first | Folders, Reading, Appearance, App start, Categories, Library data, Permissions, Privacy | What people change comes first | M3 settings | None | T20 |
| S5.6 | Granted permissions | `PermissionsSection.kt:144` full card each | One line: "All permissions allowed", opens to details | Short page | M3 | Yes: folded when all granted | T20 |
| S5.7 | No folders | `MonitoredFoldersSection.kt:75` says to go to the main screen, though the button is right above | "No folders yet. Use Add folder." | Correct instruction | Content | None | T20 |
| S5.8 | Folder rows | `MonitoredFoldersSection.kt:99` | Name on two lines, location below, remove button 48 dp | Long paths readable | A11y | None | T20 |
| S5.9 | Pages to preload | `ViewerSettingsSection.kt:79` minus and plus; each tap shows "saved" (`SettingsViewModel.kt:214`) | Same stepper, no message on success; taps apply in order | No queue of messages | M3 | Yes: message removed | T20 |
| S5.10 | Reading switches | See S3.16 and S3.20 | One choice; sound works or goes; edges switch | - | - | Yes | T16, T17, T18, T20 |
| S5.11 | Theme | No choice | System, Light, Dark | Read as you like | M3 | Yes: D10 | T07 |
| S5.12 | Confirm buttons | `SettingsConfirmation.kt:26` "Confirm" and "Cancel" | "Remove folder", "Clear library", "Scan again" and "Cancel" | Says what will happen | M3 dialogs | None | T20 |
| S5.13 | Wide windows | Full-width cards | 640 dp at most; Categories beside it from 840 dp | Label and switch stay close | Adaptive | Yes in T21 | T20, T21 |
| S5.14 | Consent card and privacy switches | `SettingsActionSections.kt:99` | No change except colours and place in the order | Protected (D5) | Rule | None | T20 |

**Interaction review.** Whole rows are tappable where there is a switch; keep that. **Adaptive:** as S5.13. **Previews:** states
exist; missing: all permissions granted, no folders, long folder name, 200 % text.

## 7. Shared and non-screen elements

| ID | Element | Callers | Today | Proposed change | Behaviour impact | Task |
|---|---|---|---|---|---|---|
| N1 | Colour schemes | Everything | `Color.kt:36` light with a black page `:56`; `:103` dark with a white page `:121` | Section 9 | None | T06 |
| N2 | Colour helpers that compare `primary` with the light scheme | Home, Settings, dialogs | `Color.kt:279-454` | Direct scheme roles; helpers deleted | None | T06 |
| N3 | Theme entry | `MainActivity.kt:59` | `ComiquetaTheme.kt:25` follows the phone | Follows the choice of S5.11 | Yes | T07 |
| N4 | System bar icons | `MainActivity.kt:45`, `LightSystemBarIcons.kt` | Follow the phone's theme; light in the reader | Follow the app's theme; always light in the reader | Yes | T07, T14 |
| N5 | Start screen | `MainActivity.kt:43` | Grey splash, then the page | Stays until the theme choice is read, so the wrong theme never flashes | Yes: a few milliseconds | T07 |
| N6 | `Scaling.kt`, `Resolution.kt` and the three `.scaled()` extensions | 24 other files | Sizes depend on the screen's area | Removed after the last use | None | each screen task, T22 |
| N7 | Loading, empty and error views | Home, Statistics, Categories, Settings | Each screen has its own; three have no Retry | Shared components | Yes: Retry | T08, T19 |
| N8 | Confirmation dialog | Settings, Categories | Two designs | One component with a verb and an optional danger colour | None | T08, T19, T20 |
| N9 | Readable width | None | Text and controls stretch | Shared container | None | T08 |
| N10 | Navigation transition | `NavDisplay.kt` | Fade | No change | None | - |
| N11 | Back handling | `ComiquetaRoot.kt` | Own handler with more than one entry | No change; T21 checks the order with the side-by-side scene | None | T21 |
| N12 | Launcher icon, notification of a scan | System | - | No change | None | - |
| N13 | Unused ad components and destinations | None | Declared, never called | No change: outside a UI plan | None | - |
| N14 | Fonts | Theme | Downloadable, with weights tested | No change; screens use the M3 type styles instead of own sizes | None | each screen task |

## 8. Patterns every task applies

| Pattern | Rule |
|---|---|
| Loading | Spinner in the middle of the area being loaded; content already shown stays while it refreshes |
| Empty | Icon, one title, one sentence, and one button when there is something to do |
| Error | What failed in plain words, then Retry. Inside the page when the page depends on it; as a snackbar when it is an action |
| Snackbar | One host per screen, above the bottom bar or strip. No message for a success that is already visible |
| Confirmation | Only for what cannot be undone. Title asks, text says the result, button carries the verb |
| Refused input | Text under the field; the typed text is never lost |
| Spacing | Side margin 16 dp (24 from 600 dp); gaps 8, 12, 24. No scaling by screen size |
| Type | M3 styles only: `titleLarge` bars, `titleMedium` sections, `bodyLarge` rows, `bodyMedium` details, `labelSmall` badges |
| Targets | 48 dp or more, 8 dp apart; icons 24 dp |
| Selection | Never by colour alone: also icon, weight, tick or border |
| Cards and rows | `surfaceContainerLow` with a 1 dp `outlineVariant` border, because the page and the card are almost the same tone |
| Width | Text and forms 640 dp at most, lists 840, grids and statistics 1200, webtoon 720 |
| Long text | Titles two lines with ellipsis; the full title is always available to a screen reader |

## 9. Colours and contrast

All ratios below were calculated from the values with the WCAG formula. The tests of T06 must calculate them again from the code.

### 9.1 Schemes

| Role | Light | Dark |
|---|---|---|
| background / onBackground | `F7F5F4` / `1C1B1B` | `121111` / `F4F0EF` |
| surface / onSurface | `FCF8F8` / `1C1B1B` | `181717` / `F4F0EF` |
| surfaceContainerLowest | `FFFFFF` | `0E0D0D` |
| surfaceContainerLow | `F4F0EF` | `1D1B1C` |
| surfaceContainer | `EFECEB` | `231F20` |
| surfaceContainerHigh | `E8E4E3` | `2D2A2B` |
| surfaceContainerHighest | `E0DCDB` | `383536` |
| surfaceVariant / onSurfaceVariant | `EAE6E5` / `494646` | `2B2829` / `C9C5C4` |
| primary / onPrimary | `231F20` / `FFFFFF` | `E8E4E3` / `1C1B1B` |
| primaryContainer / onPrimaryContainer | `E4E0DF` / `1C1B1B` | `383536` / `F4F0EF` |
| secondary / onSecondary | `524F4F` / `FFFFFF` | `CBC7C6` / `231F20` |
| secondaryContainer / onSecondaryContainer | `E3E0DF` / `1C1B1B` | `333031` / `F4F0EF` |
| tertiary / onTertiary ("read" green) | `1B6B3A` / `FFFFFF` | `7AD896` / `00391B` |
| tertiaryContainer / onTertiaryContainer | `B8F3C8` / `00210E` | `00522A` / `A6F5BC` |
| error / onError | `BA1A1A` / `FFFFFF` | `FFB4AB` / `690005` |
| errorContainer / onErrorContainer | `FFDAD6` / `93000A` | `93000A` / `FFDAD6` |
| outline / outlineVariant | `6E6B6B` / `C8C4C3` | `959090` / `484546` |
| inverseSurface / inverseOnSurface / inversePrimary | `313030` / `F4F0EF` / `C8C6C5` | `E5E2E1` / `313030` / `5F5E5E` |

`surfaceBright` equals `surface` in light and `surfaceContainerHighest` in dark; `surfaceDim` equals `surfaceContainerHighest` in
light and `background` in dark. `surfaceTint` equals `primary`; `scrim` is black. No role keeps the library's default colour.

### 9.2 Lowest contrast on any of the eight grounds

| Text or icon colour | Light | Dark | Needed |
|---|---|---|---|
| onSurface | 12.63 | 10.72 | 4.5 |
| onSurfaceVariant | 6.86 | 7.09 | 4.5 |
| primary | 11.98 | 9.61 | 4.5 |
| secondary | 5.96 | 7.24 | 4.5 |
| tertiary | 4.81 | 6.99 | 4.5 |
| error | 4.75 | 7.15 | 4.5 |
| outline | 3.88 | 3.85 | 3.0 |

Every "on" pair of 9.1 is 6.46:1 or more in light and 7.24:1 or more in dark. The snackbar reads 11.63 and 10.21, its action 7.73 and
5.02.

### 9.3 Two places where the new greys are not enough by themselves

- **Cards.** A card on the page is only 1.04:1 in light and 1.10:1 in dark. The border of section 8 makes it visible. It is a
  decoration, so it needs no minimum ratio; everything inside meets 9.2.
- **Home bar.** With `surface` the bar would be 1.03:1 against the page, and the cutout would vanish. The bar's body, and the strip
  under the system navigation, use `surfaceContainerHighest`: 1.25:1 in light and 1.55:1 in dark. Selected items use `primary`, the
  others `onSurfaceVariant`. The round button uses `primary`, 15.0:1 and 14.94:1 against the page.

### 9.4 Reader colours, the same in both themes

| Token | Value | Use | Contrast |
|---|---|---|---|
| `comicPagePaper` | `FFFFFF` | under a page drawn on transparent | - |
| `viewerBackdrop` | `000000` | round the page | - |
| `viewerBarSurface` | `141313` at 88 % | both bars | text 11.63 over a white page, 16.66 over black |
| `viewerBarText` / `viewerBarTextSecondary` | `F4F0EF` / `C9C5C4` | title, numbers | secondary 7.69 at worst |
| `viewerThumbnailRing` | `FFFFFF` | current page | 13.16 |
| `viewerPlaceholder` / `onViewerPlaceholder` | `231F20` / `D8D4D3` | missing page | 11.08 |
| `viewerErrorOnBlack` | `FFB4AB` | open error | 12.37 |
| `coverScrim` / `onCoverScrim` / `coverReadTint` | `000000` at 72 % / `FFFFFF` / `7AD896` | badge, menu and progress on a cover | 9.29 / 5.35 over a white cover |

### 9.5 What fails today

Row subtitle on white 2.14 (light); unselected tab 1.80 (light) and 1.90 (dark); green tick on white 1.37; reader error on black 3.25
(light); "no comic" text on black 1.66 (dark); placeholders about 1.05 and 1.30; thumbnail ring 1.80 and 1.00.

## 10. Adaptive layouts

**One mechanism, in `:core`.** `WindowLayout` is calculated once in `ComiquetaRoot` and offered through a `CompositionLocal`; screens
take it as a parameter so that tests and previews can pass any value. It holds the width class, height class, `isLandscape` (window
wider than tall, from the window and never from the phone's orientation) and the fold: none, book (vertical, half-opened or
separating) or tabletop (horizontal, half-opened), with the hinge's bounds. Without a fold sensor it says "none", and everything
works in a single pane.

| Width | Home | Statistics | Reader | Categories | Settings |
|---|---|---|---|---|---|
| below 600 dp | 1 column, 3 or more covers | 1 column | 1 page | 1 column | 1 column |
| 600-839 | more covers, 24 dp margins | 2 columns | 1 page; Automatic: 1 | 840 cap | 640 cap |
| 840-1199 | more covers | 2 columns | Automatic in landscape: 2 pages | beside Settings | list pane |
| 1200-1599 | grid at most 1200 wide | 3 columns | as above | beside Settings | list pane |
| 1600 and more | as above, centred | 3 columns | as above | detail pane at most 840 | list pane at most 480 |

| Height | Effect |
|---|---|
| below 480 dp | Home uses the rail (always landscape); reader slider and thumbnails share a row; dialogs scroll |
| 480-899 | default |
| 900 and more | default; nothing stretches to fill |

| Posture | Effect |
|---|---|
| Flat | the window rules above |
| Book | reader Automatic: two pages, one on each side of the hinge; Settings and Categories split at the hinge; no control on it |
| Tabletop | reader: page above, slider and thumbnails below; dialogs stay above the fold |

**Rule for the Home bar (D1):** `isLandscape == false` always means the present bar, at every width, folded or not.

**Libraries.** `androidx.compose.material3.adaptive:adaptive` and `:adaptive-navigation3` come with the Compose BOM 2026.12.00 (1.3.0);
no version is written for them. `androidx.window:window` and `window-testing` 1.5.1 are not in the BOM and get a version. All are
stable. The scene strategy needs `@OptIn(ExperimentalMaterial3AdaptiveApi::class)` at its single use. Read before T08 and T21:
`kb://android/develop/adaptive-apps/guides/foldables/make-your-app-fold-aware` and
`kb://android/guide/navigation/navigation-3/recipes/material-listdetail` (with `android docs fetch`).

## 11. Previews and device matrix

`PREVIEW_STANDARD.md` asks for exactly two device profiles per state and no other sizes. That stays. `@PreviewScreenSizes`, which
`ViewerScreen.kt` already uses, is allowed for one content preview per screen, to show the window classes. T08 writes this into the
standard (§1.2) and, by rule 20 of `AGENTS.md`, into the two sibling projects in their own words. Approving this plan approves that
addition.

| Check | Where | Sizes |
|---|---|---|
| States | previews, phone and tablet profile | the two profiles of the standard |
| Window classes | one `@PreviewScreenSizes` per screen | stock sizes |
| Dark theme | one content preview per screen with a dark variant; from T24, every size in both themes | phone, then the sizes of T24 |
| Large text | JVM test at font scale 2.0 per screen | 411×891 dp |
| Postures | JVM tests with a given `WindowLayout`; `window-testing` for the reading of the fold | book, tabletop |
| Real device | Moto G100, Android 12, both orientations | 411×960 dp |
| Foldable, tablet | emulator, optional | 673×841, 1280×800 |

## 12. Tasks

**Paths.** `HOME` = `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui`, `VIEW` = `feature-viewer/.../viewer/ui`,
`SET` = `feature-settings/.../settings/ui`, `CAT` = `feature-categories/.../categories/ui`, `CORE` =
`core/src/main/java/dev/diegoflassa/comiqueta/core`, `APP` = `app/src/main/java/dev/diegoflassa/comiqueta`. Tests live in the same
package under `src/test` (JVM, Robolectric at SDK 36) or `src/androidTest`.

**In every task, beyond what it lists:** strings in the four languages; previews for new states with the two profiles; the
`TEST_COVERAGE.md` row; one Portuguese line in `CHANGELOG.md`; the knowledge item named under Files; `./gradlew detekt --continue`
clean; the module's tests green. A bug fix starts with a test that fails for the stated reason. Each task ends with the screens of the
module still working at 411×960 dp in both themes.

### T01 - Reader: a comic that does not open says why, and offers Retry and Back

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one state and one view, fully specified.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` - equal for a change this small.
- **Fallback notes:** read `VIEW/ViewerViewModel.kt:348-446`, `VIEW/components/ViewerBody.kt`, `VIEW/ViewerScreen.kt:75-115`; invariant: opening the same comic again reads the file again (`KI-08` rule 17); scope: the open failure only, not a page failure; check: the new test fails first because the "No title" page is shown.
- **Depends on:** nothing. **Audit rows:** S3.1, S3.2.
- **Files:** `VIEW/ViewerViewModel.kt`, `ViewerUIState.kt`, `ViewerIntent.kt`, `ViewerScreen.kt`, `components/ViewerBody.kt`, `components/ViewerBars.kt`, strings, `KI-08` if a rule changes.
- **Today -> after:** `reportNotOpened` puts the text in `error` and also sends `ShowError`; the screen shows a toast and answers `ErrorShown`, which erases `error` -> state gets `openFailure` (reason text plus the requested comic address). It is cleared only by a new open request, Retry or leaving. No `ShowError` is sent for it. The body shows the reason, Retry and Back; the top bar is visible with Back.
- **Details:** Retry sends a new intent `RetryOpen`, which opens the kept address through the normal path and is guarded in the ViewModel (`ActionGuard`), so two taps open once. `ErrorShown` stays for messages about actions. The text is no longer clickable. `NoComicMessage` stays only for a reader with no request, which the app cannot reach today; its texts "No title / No subtitle" become "No comic open" and "Go back and choose one".
- **Layout:** centred column, 640 dp at most, scrolls when short.
- **Invariants:** a failed open is never saved as reading progress; the failed comic is not kept as the open one.
- **Risks:** the screen being restored after process death must run the open again and not show an old failure.
- **Tests (regression):** `ViewerViewModelLoadFailureTest`: after a failure the state keeps the reason and no message effect is sent; `RetryOpen` opens the same address once for two taps; success clears the failure. New Robolectric screen test: failure shows reason, Retry and Back; Back leaves.
- **Done when:** the tests pass, and a comic whose file was removed shows the three elements.

### T02 - Reader: two-page spreads keep the chosen page and can finish a comic

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - page, curl and saved progress feed each other; a wrong fix still passes today's tests.
- **Fallback:** `GPT-6.1 Sol · Think ON · Effort Extra High` - same tier, strong at state loops.
- **Fallback notes:** read `VIEW/components/CurlPages.kt:20-98`, `ViewerViewModel.kt:359-414`, `KI-08` rules 4, 5, 7; invariant: no loop between the two effects; scope: double-page mode only; check: both tests fail first.
- **Depends on:** nothing. **Audit rows:** S3.3, S3.4.
- **Files:** `VIEW/components/CurlPages.kt`, `VIEW/ViewerViewModel.kt`, a small pure file `VIEW/PageSpread.kt`, `KI-08`.
- **Today -> after:** (a) the second effect compares `current * 2` with `currentPage`, so page 5 becomes page 4 -> compare spread numbers, and send `GoToPage` only when the curl is on another spread. (b) `onPageShown` receives the left page, so page N-1 of an even comic is never reported -> when the spread on screen holds the last page, the position reported is the last page; otherwise the current page, as today.
- **Details:** `PageSpread.kt` holds the arithmetic (`spreadOf(page)`, `firstPageOf(spread)`, `progressPageOf(page, pageCount, isDouble)`), used by both files and later by T16.
- **Layout:** none.
- **Invariants:** single-page and webtoon progress are unchanged; the dwell of 3 seconds is unchanged; `UpdateComicProgressUseCase` is unchanged.
- **Risks:** a comic finished in two pages is saved at its last page. Reopened, the spread that holds it must be shown, and that must not make it unread.
- **Tests (regression):** table test of the arithmetic for 1, 2, 3, 10 and 11 pages; `ViewerViewModelReadingProgressTest`: 10 pages, two at a time, last spread -> page index 9 saved and read; screen test: choosing page index 5 keeps `currentPage` 5; reopening at the last page keeps it read.
- **Done when:** the tests pass and `KI-08` rules 4 and 7 describe the new behaviour.

### T03 - Home: honest loading, error and empty states; category within the tab

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - paging generations and races.
- **Fallback:** `GPT-6.1 Sol · Think ON · Effort Extra High` - same tier.
- **Fallback notes:** read `HOME/home/HomeViewModel.kt:60-110, 205-250, 298-470`, `HomeScreenContent.kt:95-145`, `HomeScreenWiring.kt`; invariant: a filter change never shows the previous filter's answer as final; scope: states and filter, no look; check: the state table test.
- **Depends on:** nothing. **Audit rows:** S1.1 to S1.4.
- **Files:** `HOME/home/HomeViewModel.kt`, `HomeUIState.kt`, `HomeScreenContent.kt`, `HomeScreenWiring.kt`, `widgets/ComicsContent.kt`, strings, `KI-10` rule 9 if its wording needs it.
- **Today -> after:** `isLoading` lives for an instant and paging errors are only logged -> a pure function decides what Home shows from the paging refresh state, the item count and the active filter: `Loading`, `LoadError`, `EmptyLibrary`, `EmptyTab`, `NoResults`, `Content`. The initial `PagingData.empty()` carries a not-yet-loaded state, so it reads as loading. Retry calls `comics.retry()` and, for the shelves, their own.
- **Category:** `CategorySelected` keeps `flags` and changes only the category; choosing a tab keeps the category and changes the flags. Both reach the query, which already takes both. When both are active and nothing matches, the text says "No comics in this category here" with "All categories".
- **Messages:** adding a folder sends one message, "Folder added. Scanning now."; `triggerGeneralScan` started by it sends none.
- **Layout:** states sit in the list area; search, chips and tabs stay reachable.
- **Invariants:** content already shown stays during a refresh; shelves only on Home (`KI-10` rule 9); position kept when returning from the reader.
- **Risks:** a refresh error with items present must be a message with Retry, not a page that hides the comics. A late answer of an older filter must not end the new filter's loading.
- **Tests (regression):** table test of the decision function; ViewModel tests: tab Favorites plus a category asks for both, back to "All" keeps Favorites; screen tests with a paging source that is slow, fails, then works after Retry; no "Nothing here yet" while the first page is on its way; one message for an added folder.
- **Done when:** the tests pass and a cold start shows spinner then content, with no empty flash.
- **Done in code (2026-12-30):** `ec13a26` (category inside the tab), `e4fee8d` (one message for a folder), `f46d8a9` (states of the list).
  Where the code differs from the text above: a `PagingData.empty()` held in a `StateFlow` reads as already answered, not as
  loading, so each filter has pages of its own that start as an explicit loading (`ComicsPages`). Retry in the list starts the
  whole load again (`HomeIntent.RetryLoadComics`); Retry in the message calls each failed list's `retry()`. The comics of the
  filter before stay for at most 300 ms, so that typing does not blink. The empty category text also shows on the Home tab. A
  category renamed or deleted elsewhere is followed. A query that fails to start is caught before `cachedIn`; it closed the app.

### T04 - Settings: confirmation survives rotation, permissions stay current

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - three listed edits.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` - equal for a change this small.
- **Fallback notes:** read `SET/SettingsScreen.kt:76-205`, `SettingsViewModel.kt:160-300, 385-405`; invariant: confirming acts once; scope: behaviour only; check: a recreation test.
- **Depends on:** nothing. **Audit rows:** S5.1 to S5.4.
- **Files:** `SET/SettingsScreen.kt`, `SettingsScreenWiring.kt`, `SettingsUIState.kt`, `SettingsViewModel.kt`, `components/PermissionsSection.kt`, strings.
- **Today -> after:** the pending confirmation is held by `remember` and arrives by effect -> it is a saveable value (kind plus folder address) that survives rotation and process death. Permissions are read once -> read again on every resume (`LifecycleResumeEffect`). A rescan sends two messages -> one, "Scanning your folders".
- **Permission wording:** granted; not allowed yet (never asked, or may be asked again) with Allow; refused for good with "Open app settings". "Refused for good" is known only after a request returned a refusal with no rationale; before any request it is "not allowed yet".
- **Layout:** none.
- **Invariants:** removing a folder, clearing and rescanning still need the confirmation and still run once.
- **Risks:** a confirmation for a folder that disappeared meanwhile must close without acting.
- **Tests (regression):** recreate the activity with the dialog open: it is still there and confirms once; permission changed while away is shown after resume; one message for a rescan; the wording table for the three permission states.
- **Done when:** the tests pass.

### T05 - Categories: the typed name survives a refusal or failure

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one ViewModel, fully specified.
- **Fallback:** `Grok 4.5` - equal on specified state work.
- **Fallback notes:** read `CAT/CategoriesViewModel.kt:48-215`, `components/CategoryEditDialog.kt`; invariant: "All" and duplicates are refused exactly as today; scope: saving and loading; check: the text is still there after a refusal.
- **Depends on:** nothing. **Audit rows:** S4.1 to S4.3.
- **Files:** `CAT/CategoriesViewModel.kt`, `CategoriesUIState.kt`, `CategoriesIntent.kt`, `components/CategoryEditDialog.kt`, `CategoriesContent.kt`, strings.
- **Today -> after:** the dialog closes before the write and the draft is erased in `finally` -> the state holds `isSaving` and `nameError`; the dialog closes and the draft is erased only after success. Empty, reserved, taken and failed-write show under the field. Typing clears the error. While saving, Save is disabled and Back does nothing for that instant.
- **Load failure:** Retry sends `LoadCategories`; a new collector cancels the previous one.
- **Layout:** none.
- **Invariants:** the messages for "All" and for a taken name keep their texts; one save per activation.
- **Risks:** cancelling the ViewModel's work must not be reported as a failure (`CategoriesViewModelCancellationTest`).
- **Tests (regression):** each refusal keeps dialog and text; a failing write keeps both and a second Save works; success closes; two loads leave one collector; the existing guard, reserved and taken tests, moved from message to state.
- **Done when:** the tests pass.

### T06 - Real light and dark colours, fixed reader colours

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - every value is in section 9; the work is exact transcription plus tests.
- **Fallback:** `Gemini 3.2 Pro High` - equal on Compose theming.
- **Fallback notes:** read section 9 whole, `CORE/theme/Color.kt`, `ComiquetaTheme.kt`; invariant: no layout change; scope: colours and their users; check: the contrast test computes the ratios from the code.
- **Depends on:** nothing. **Audit rows:** S1.5, S1.12, S1.22, S2.5, S3.2, S3.7, S3.14, S3.15, N1, N2.
- **Files:** `CORE/theme/Color.kt` (split the reader colours into `CORE/theme/ReaderColors.kt`), `HOME/widgets/` `BottomNavItem`, `HomeBottomAppBar`, `CategoriesSection`, `ComicListItem`, `ComicCoverItem`, `ComicMenu`, `ScanBanner`, `SectionHeader`, `HorizontalComicsRow`, `ComicSearchField`, `HOME/home/HomeTopBar.kt`, `HOME/stats/StatisticsContent.kt`, `SET/components/` `SettingsColors`, `MonitoredFoldersSection`, `PermissionsSection`, `VIEW/components/` `PageArtwork`, `ViewerBody`, `ViewerBars`, `ThumbnailNavBar`, `WebtoonContent`, `BannerAdView.kt` background, `themes.xml` window background, `KI-06` colour paragraph.
- **Today -> after:** schemes of 9.1. The helpers that ask "is `primary` the light scheme's?" are deleted, and each user reads a role directly. The reader reads only the tokens of 9.4. Cards and rows get the border. The bar follows 9.3; its selected item also has a filled icon and bold label.
- **Layout:** none. **Window background:** the two page colours, in `values` and `values-night`.
- **Invariants:** bar geometry (`HomeBottomBarGeometryTest` untouched); the reader looks the same in both themes.
- **Risks:** the light and dark schemes swap places, so a hard-coded white or black that was right by accident becomes wrong. After the change, search every `Color.White`, `Color.Black`, `Color.Green` and `Color(0x` in the features; each one left must sit on a fixed colour.
- **Tests (regression):** `ComiquetaColorSchemeContrastTest` rewritten: every pair of 9.1 and every ground of 9.2 in both schemes, light page lighter than its text and dark page darker, no default Material colour; tokens of 9.4 with their minimums, bars over white and black; `SettingsScreenContrastTest`, `ComicMenuContrastTest`, `SectionHeaderContrastTest`, `ViewerTopBarContrastTest` and `ZoomablePageBackgroundTest` pass in both themes.
- **Done when:** the tests pass and no helper of `Color.kt:279-454` is left.

### T07 - Theme choice: System, Light or Dark

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one enum carried through known layers.
- **Fallback:** `Grok 4.5` - equal on specified Android work.
- **Fallback notes:** read `APP/MainActivity.kt`, `CORE/data/preferences/AppPreferencesRepository.kt`, `SET/components/AppStartSection.kt` and its ViewModel; invariant: System behaves exactly as today; scope: one preference; check: no flash of the other theme at start.
- **Depends on:** T06. **Audit rows:** S5.11, N3, N4, N5.
- **Files:** new `CORE/domain/model/AppThemeMode.kt` (enum `SYSTEM`, `LIGHT`, `DARK`), `AppPreferencesRepository` and its interface, `UserPreferencesKeys`, use cases `ObserveAppThemeUseCase` and `SetAppThemeUseCase`, `APP/MainActivity.kt`, new `SET/components/AppearanceSection.kt`, `SettingsScreen.kt`, strings.
- **Today -> after:** the theme follows the phone -> it follows the choice. `MainActivity` reads it before the first frame: the splash stays until the first value arrives (`setKeepOnScreenCondition`), and a failed read means System and a log line. `ComiquetaThemeContent(darkTheme = …)` and `enableEdgeToEdge(SystemBarStyle.auto(…, detectDarkMode = …))` get the same answer, again when it changes.
- **Details:** an unknown stored word reads as System. The section uses a three-part segmented control with text, on one row up to 200 % text, then stacked. It takes effect at once, with no message.
- **Layout:** the section is 640 dp wide at most, like the rest of Settings.
- **Invariants:** the reader keeps light system icons and restores what was there before; ad consent start-up is untouched.
- **Risks:** a preference store that never answers must not hold the splash: after 1 second it goes with System.
- **Tests (regression):** repository round trip and unknown word; `MainActivity` test per choice and phone theme (six cases) on the page colour; splash released on failure and on timeout; the section shows and changes the choice; accessibility: selected state is announced.
- **Done when:** the tests pass, and choosing Dark on a light phone survives a restart.

### T08 - Shared layout, state and dialog components; Statistics

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - contracts are fixed in sections 8 and 10.
- **Fallback:** `Gemini 3.2 Pro High` - equal on Compose APIs.
- **Fallback notes:** read sections 8, 10 and 11, `HOME/stats/`, `gradle/libs.versions.toml`, `.agents/rules/gradle.md`; invariant: with no fold data everything is one pane; scope: the components listed, each with a user in this task or a named later one; check: `WindowLayout` tests at each boundary.
- **Depends on:** T06. **Audit rows:** S2.1 to S2.4, N7, N8, N9.
- **Files:** `gradle/libs.versions.toml`, `core/build.gradle.kts`, new `CORE/ui/adaptive/WindowLayout.kt`, `CORE/ui/widgets/` `ReadableWidth.kt`, `StateViews.kt` (loading, empty, error with Retry), `ConfirmDialog.kt`; `APP/ComiquetaRoot.kt`; `HOME/stats/StatisticsScreen.kt`, `StatisticsViewModel.kt`, `StatisticsContent.kt`; core strings `common_retry`, `common_cancel`; `PREVIEW_STANDARD.md` §1.2 and the same rule in the two sibling projects; new `KI-11` for the layout rules, with its index row.
- **Contracts:** `WindowLayout(widthClass, heightClass, isLandscape, fold)`, built by a pure function from sizes and fold features, with a composable that only collects them. `ErrorState(message, onRetry)`: Retry is guarded against a double tap. `ConfirmDialog(title, text, confirmLabel, isDangerous, onConfirm, onDismiss)` scrolls when short.
- **Today -> after (Statistics):** one long column, error without a way out -> S2.1 to S2.4. The ViewModel gets a `Retry` intent; it cancels the previous collection, and a failure never ends the ability to load again. `retry` in Home's strings is replaced by `common_retry`.
- **Layout:** 1, 2 or 3 columns, 1200 dp at most, columns split at a separating hinge.
- **Invariants:** the numbers and their order.
- **Risks:** the consumer rule: T19 and T20 use `ConfirmDialog`, T10 the empty view; if one of them is dropped, its component goes too.
- **Tests (regression):** boundaries 599/600, 839/840, 1199/1200, 479/480 and equal sides (portrait); fold mapping for none, flat separating, book and tabletop; Statistics error -> Retry -> content, one collection at a time; label and number are one spoken item; 200 % text scrolls to the last card.
- **Done when:** the tests pass and the module graph check is clean.
- **State (2026-12-31):** the code, tests and `KI-11` are done. Not done: the `@PreviewScreenSizes` sentence in `PREVIEW_STANDARD.md` §1.2 and in the two sibling projects, held for the owner (the run was limited to app implementation).
- **Done (2027-01-01):** T24 wrote that rule, as the screen matrix, into `PREVIEW_STANDARD.md` and both sibling projects' copies.

### T09 - Home rows, covers, grid and shelves

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified layout.
- **Fallback:** `Gemini 3.2 Pro High` - equal on layout.
- **Fallback notes:** read `HOME/widgets/ComicsContent.kt`, `ComicListItem.kt`, `ComicCoverItem.kt`, `HorizontalComicsRow.kt`; invariant: opening guard and scroll position; scope: these widgets; check: paging keys and position tests.
- **Depends on:** T03, T06, T08. **Audit rows:** S1.8, S1.11, S1.13 to S1.15, N6.
- **Files:** the four above, `HOME/widgets/ReadingPosition.kt`, `EmptyStateContent.kt` untouched, previews, strings.
- **Today -> after:** hand-made grid rows with 3, 4 or 5 columns -> one `LazyVerticalGrid` holds the page: search, shelves, chips and header span the full width, covers use `GridCells.Adaptive(112.dp)`; list mode is one column of the same container, so changing mode keeps the first visible comic. Items are keyed by file path with a content type.
- **Cover cell:** 2:3 art area on `surfaceContainerHighest`, whole art (`ContentScale.Fit`), title `bodySmall` in up to two lines below, reading progress as a 4 dp bar on the scrim, read badge and menu button on the scrim (menu target 48 dp).
- **List row:** cover 48×72, title `bodyLarge` two lines, "Page X of Y" `bodyMedium`, progress bar, read tick in `tertiary`, chevron removed (the whole row opens).
- **Shelves:** cells 112 dp wide, 128 from 600 dp; the scroll hint appears only when the row can scroll, and follows the first visible comic. The second copy of the row that only previews use is deleted; previews use the real one.
- **Layout:** margins 16, 24 from 600 dp; covers at most 1200 dp wide in total, centred; a separating hinge gets a gutter.
- **Invariants:** one opening per tap; shelves only on Home; cover size asked from the image loader stays bounded by the cell.
- **Risks:** a grid inside another scrolling container breaks paging: there must be exactly one vertical container. Watch memory with larger covers: ask for the cell's size, never the original.
- **Tests (regression):** `ComicsContentGridTest` (columns at 360, 411, 600, 840, 1280 dp), `ComicsContentSectionsTest`, `ComicsContentFoldTest`, `ReadBadgeTest`, `ComicListItemTest`, `ComicCoverImageTest` updated; new: position kept when switching mode; two-line title not cut at 200 %; badge contrast on white and black covers; the hint absent when nothing scrolls.
- **Done when:** the tests pass and none of the four files uses `.scaled(`.
- **Done 2026-12-31:** as specified, with one difference: below 384 dp of width the covers are narrower than 112 dp (104 at 360), so that three still stand in a row (section 10). Not run on a device; that waits for T22.

### T10 - Home search, category chips, section header, empty states

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified per element.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` - equal on form work.
- **Fallback notes:** read `HOME/widgets/` `ComicSearchField`, `CategoriesSection`, `SectionHeader`, `EmptyStateContent`, and `KI-10`; invariant: what a search finds does not change; scope: these widgets; check: `ComicSearchFieldTest`.
- **Depends on:** T03, T06, T08. **Audit rows:** S1.6, S1.7, S1.9, S1.10, S1.18, S1.19.
- **Files:** the four above, `HOME/home/HomeTopBar.kt`, `HomeScreenContent.kt`, strings in four languages, `KI-10` rule 7.
- **Today -> after:** search about 40 dp and no clear button -> 56 dp with a clear button that sends `ClearSearch`, keeps the focus and empties the field at once. `KI-10` rule 7 wanted the box lower than Material's; approving this plan replaces that rule, because 40 dp is under the 48 dp minimum.
- **Chips:** `LazyRow` of filter chips, "All" first, the chosen one ticked and scrolled into view; a very long name is cut at 200 dp and read whole. Spoken as a choice of one among many.
- **Header:** `titleMedium`; list and grid as one segmented control; "Collapse section" and "Expand section" replace the wrong English texts, matching the other three languages.
- **Empty states:** the shared component of T08 for library, tab and no result. "Add folder" is a button with text; the bar's round button stays.
- **Layout:** search at most 640 dp wide from 600 dp up.
- **Invariants:** search waits and queries as today; a view choice is saved as today.
- **Risks:** clearing must win over a search still waiting to run.
- **Tests (regression):** clear empties and reloads at once, and an older pending search does not come back; keyboard Search closes the keyboard; 20 categories with long names: each reachable, one selected; the header control has one selected option; texts of collapse and expand in four languages.
- **Done when:** the tests pass and none of these files uses `.scaled(`.
- **Done 2026-12-31:** as specified. The icons inside the list and grid control are Material's 18 dp for a segmented control, not the 24 dp of section 8. Not run on a device; that waits for T22.

### T11 - Home in landscape: navigation rail (#22)

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - bar geometry, insets and the ad gate meet here.
- **Fallback:** `Grok 4.7` - same tier.
- **Fallback notes:** read `KI-06` whole, `HOME/widgets/HomeBottomAppBar.kt`, `HOME/home/HomeScreenContent.kt`, `HomeTopBar.kt`; invariant: portrait is pixel-for-pixel the bar of today apart from colours; scope: windows wider than tall; check: `theComicsOfAPageAreShown` sideways.
- **Depends on:** T06, T08, T09, T10. **Audit rows:** S1.23.
- **Files:** new `HOME/widgets/HomeNavigationRail.kt`, `HomeScreenContent.kt`, `HomeTopBar.kt`, `HomeBottomAppBar.kt` (only the choice of when it shows), `KI-06`, backlog item #22.
- **Today -> after:** sideways the bar keeps its upright size and, with the top bar, takes most of a short window -> a rail on the start side with the four tabs and Add folder at its head; one row at the top holds the title, search, Statistics and Settings. The destinations come from one list shared by the bar and the rail.
- **Layout:** chosen by `isLandscape` alone. The rail respects the display cutout and system bars, and scrolls when the height is under 400 dp. The ad banner keeps its place at the foot of the page, behind the same gate, to the right of the rail.
- **Invariants:** D1 and D5; the open tab, search, category and position survive the turn in both directions.
- **Risks:** `HomeBottomAppBarLandscapeTest` pins the bar's size sideways; it changes from "bar is upright-sized" to "bar is absent, rail present", and `KI-06` says so. The geometry tests are not touched.
- **Tests (regression):** `theComicsOfAPageAreShown` passes sideways on the phone; JVM at 960×411, 1280×800 and 800×800: rail, rail, bar; the four tabs and Add folder act once each; spoken order is rail then page; gate closed means no banner in either form.
- **Done when:** the tests pass and at least one full row of covers is visible at 960×411.
- **Done in code 2026-12-31 (`6d64f85`):** as specified. Two things the task did not name: `BannerAdView` now asks for an ad as
  wide as its room, because beside the rail an ad of the window's width would never show; and the grid keeps the search box's
  item, empty, so that a turn finds the same comic. `HomeScreenContent` reads `LocalWindowLayout` itself, because a sixth
  parameter fails detekt. Not run on a device: `theComicsOfAPageAreShown` sideways waits for T22.

### T12 - Scan strip in the page flow, messages as snackbars

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one strip, one host, specified.
- **Fallback:** `Gemini 3.2 Pro High` - equal on layout.
- **Fallback notes:** read `HOME/widgets/ScanBanner.kt`, `HOME/home/HomeScanObserver.kt`, `HomeScreenWiring.kt`; invariant: which result is shown and for how long; scope: position and controls; check: `ScanBannerResultTest`.
- **Depends on:** T03, T08, T11. **Audit rows:** S1.20, S1.21.
- **Files:** the three above, `HomeScreenContent.kt`, strings.
- **Today -> after:** the card floats over the page's top -> a strip in the scaffold's bottom area, above the bar or, sideways, at the foot of the page; the list shrinks and nothing is covered. Folded: one line, thin progress, expand button. Open: folder and file, both cut in the middle. Success closes after 4 seconds as today; a failure stays until OK.
- **Messages:** Home's toasts become snackbars in one host above the strip. Texts are unchanged. An indefinite one stays only where Retry is offered.
- **Layout:** 640 dp at most, centred from 600 dp.
- **Invariants:** the logic of `HomeScanObserver`; the strip never hides the bar's cutout or the ad.
- **Risks:** when the strip appears the list must not jump: the first visible comic stays.
- **Tests (regression):** search is clickable during a scan at 411×960 and 960×411; the first visible comic is the same before and after the strip; close after 4 seconds on success and not on failure; expand and OK are 48 dp; progress is announced politely.
- **Done when:** the tests pass and no `Toast` is left in `HOME`.
- **Done in code 2026-12-31:** as specified. Two things the task did not name: the scan reported no folder, so the worker now
  reports it (`KEY_CURRENT_FOLDER_NAME`, `LibraryScan.currentFolderName`); and `HomeEffect.ShowToast` is `ShowMessage`. A
  message waits behind an open load-failure snackbar, as one host shows one at a time. Not run on a device: T22.

### T13 - Comic menu by long press, category sheet

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified.
- **Fallback:** `Grok 4.5` - equal.
- **Fallback notes:** read `HOME/widgets/ComicMenu.kt`, `ComicCategoryDialog.kt`, `ComicOrganizing.kt`, `KI-09`; invariant: `KI-08` rule 14; scope: how the menu and the choice open; check: `ComicMenuTest`.
- **Depends on:** T08, T09. **Audit rows:** S1.16, S1.17.
- **Files:** the three above, `ComicListItem.kt`, `ComicCoverItem.kt`, `HorizontalComicsRow.kt`, strings.
- **Today -> after:** menu only by its button -> also by long press on the row or cover, with a short vibration and a named action for screen readers; the button stays. The category list is a dialog -> a bottom sheet below 840 dp and a dialog of at most 560 dp above it. The comic's title is its heading, "No category" comes first, and the current choice is ticked.
- **Layout:** the sheet scrolls and leaves room for the system bar; on a fold the dialog stays on one side.
- **Invariants:** choosing saves at once and closes; a failure shows the message of today.
- **Risks:** a long press must never also open the comic.
- **Tests (regression):** long press opens the menu and does not open the comic, in list, grid and shelf; tap still opens once; 30 categories: the last can be chosen; sheet at 411 dp, dialog at 1280 dp.
- **Done when:** the tests pass.
- **Done in code 2026-12-31:** as specified, with one choice the task left open: with a fold the choice is the dialog at
  every width, because a sheet lies across the hinge. `combinedClickable` gives the long press its vibration, so the app
  adds none. Not run on a device: T22.

### T14 - Reader controls: readable bars, page slider, awake screen

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified per element; gestures stay untouched.
- **Fallback:** `Gemini 3.2 Pro High` - equal on Compose layout.
- **Fallback notes:** read `VIEW/ViewerScreen.kt`, `VIEW/components/` `ViewerBars`, `ThumbnailNavBar`, `LightSystemBarIcons`, `EdgeGestureExclusion`; invariant: curl, zoom and tap zones; scope: bars and messages; check: dragging the slider loads nothing until release.
- **Depends on:** T01, T06, T08. **Audit rows:** S3.5 to S3.10, S3.18, N4.
- **Files:** the four above, `ViewerUIState.kt` (bars start visible), `ViewerEffect.kt`, strings.
- **Today -> after:** hidden bars at start -> visible when a comic opens; the first page turn hides them, and a middle tap toggles them as today. The title is one line with ellipsis, read whole. The dark surface also covers the status and navigation bars.
- **Slider:** above the thumbnails with "12 / 180" beside it. Dragging changes only the number; releasing sends one `GoToPage`. The thumbnails follow the page, not the finger. A one-page comic has no slider. In two-page mode a step is a spread, and the number is the range "12-13 / 180".
- **Thumbnails:** white 2 dp ring, "selected" for screen readers, at least 48 dp wide.
- **Screen on:** `keepScreenOn` while a comic is open and the reader is in front; released when leaving, on an open failure and in the background.
- **Messages:** snackbar above the bottom bar, in the reader's colours.
- **Layout:** content of the bars 840 dp at most; below 480 dp of height slider and thumbnails share a row; tabletop: page above the fold, controls always shown below it.
- **Invariants:** three-second dwell; edge gesture exclusion; system bars restored on leaving.
- **Risks:** a tap on a bar must not reach the page. Hiding on the first turn must not hide the open error's Back.
- **Tests (regression):** start visible -> turn hides -> middle tap shows; one `GoToPage` per drag; keep-on flag on and off in the four cases; ring contrast; long title at 200 %; tabletop layout with a given `WindowLayout`; `ViewerScreenSystemBarsTest` and `ViewerTopBarContrastTest` pass.
- **Done when:** the tests pass, and page 1 to page 180 takes one gesture.
- **Done in code 2026-12-31:** as specified, with these choices the task left open: a webtoon scroll the app makes is not
  a turn, so resuming leaves the bars up; a comic drawn again after a rotation keeps the bars as they were; the slider
  is the state-based one, the only one that lets its step dots go; `ViewerEffect` needed no change. Controls are
  described in `KI-12`. Page 1 to 180 in one gesture is pinned on the JVM. Not run on a device: T22.

### T15 - Reader: a page that fails says so and can be retried

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one map in state and one placeholder.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` - equal.
- **Fallback notes:** read `VIEW/ViewerViewModel.kt:388-450`, `PageWindow.kt`, `components/ZoomablePage.kt`, `PageArtwork.kt`, `WebtoonContent.kt:95-165`; invariant: which pages stay in memory; scope: failed pages; check: Retry loads that page only.
- **Depends on:** T02, T06. **Audit rows:** S3.12, S3.13.
- **Files:** the five above, `ViewerUIState.kt`, `ViewerIntent.kt`, strings, `KI-08` rule 10 wording, `KI-07`.
- **Today -> after:** a failure is only logged and the page shows its number -> `failedPages` in state; the placeholder says "This page could not be shown" with Retry. Retry sends `RetryPage(n)`, which removes it from the set and loads it; one attempt at a time per page. A page leaving the window is forgotten, so it is tried again when it comes back.
- **Two pages:** each half draws its art, spinner or failure on its own. Zoom uses whichever half has art; with none it stays off.
- **Webtoon:** a failed page takes the placeholder height (400 dp) and does not count as "image shown" for `KI-08` rule 10, so the end of the list is judged as today.
- **Layout:** text and button centred in the page or half.
- **Invariants:** a cancelled load is not a failure; decoded pages stay; the memory limit of `pagesToKeep`.
- **Risks:** Retry sits inside the curl's tap zones: its tap must be consumed, or it turns the page.
- **Tests (regression):** failing decoder -> state and text; Retry works and turns no page; cancellation leaves no failure; left half fails and the right one is shown; `ViewerViewModelMemoryTest`, `ViewerViewModelPageWindowTest`, `ZoomablePageBackgroundTest` pass.
- **Done when:** the tests pass.
- **Done in code 2026-12-31:** as specified, with `failedPages` as a set. Three things the task did not name: page
  loading moved to `PageLoader`, the view model being at its function limit; the curl's tap handler now leaves alone a
  press a control took, as it consumed Retry's tap before the button saw it; and only the item being read has the
  button, its neighbours lying over it. Not run on a device: T22.

### T16 - One reading mode: Page, Two pages, Automatic, Webtoon

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - layout changes while reading, with zoom, curl and progress alive.
- **Fallback:** `Grok 4.7` - same tier.
- **Fallback notes:** read `KI-08` rules 7, 10, 11, `KI-01`, `VIEW/ViewerViewModel.kt:110-160, 388-414`, `PageSpread.kt` from T02, `WebtoonContent.kt`; invariant: the page being read survives every change of mode or window; scope: mode and spread layout; check: mode-change tests at first, middle and last page.
- **Depends on:** T02, T08, T14, T15. **Audit rows:** S3.11, S3.16, S3.17, S3.19, S5.10.
- **Files:** new `CORE/domain/model/ReadingMode.kt` (enum `SINGLE`, `DOUBLE`, `AUTOMATIC`, `WEBTOON`), `ViewerPreferences.kt`, `ViewerPreferencesRepository.kt`, `PreferencesKeys.kt`, `UpdateViewerPreferenceUseCase.kt`, `SET/components/ViewerSettingsSection.kt`, `SettingsIntent`, `SettingsUIState`, `VIEW/ViewerUIState.kt`, `ViewerViewModel.kt`, `ViewerBars.kt`, `CurlPages.kt`, `PageArtwork.kt`, `WebtoonContent.kt`, `PageWindow.kt`, strings, `KI-08`.
- **Today -> after:** two switches that can both be on -> one stored word, `SINGLE` by default and for an unknown value. The old keys are deleted (D15). The screen tells the ViewModel the resolved layout: Automatic gives two pages when the window is at least 840 dp wide and landscape, or in book posture, and one page otherwise.
- **Where:** Settings (four options with one line each) and the reader's menu, as a radio list. A change in the reader applies at once and is the same stored setting.
- **Hinge:** in book posture the left page ends and the right page starts at the hinge. Zoom treats the spread as one, as today; while zoomed the gap goes with it.
- **Webtoon:** no gap, width at most 720 dp, centred. The page rule of `KI-08` 10 is measured on the list, so it must be tested again without the gap.
- **Layout:** as above; a rotation in Automatic goes from one to two pages with the same page visible.
- **Invariants:** page, dwell clock and read state do not change because the layout did; one decoded copy per page.
- **Risks:** the curl's state is created per layout; if the old one answers late, it sends a page of the old layout. Reset zoom on a change of mode.
- **Tests (regression):** the resolution table (mode × width × orientation × fold); change of mode on page 0, 7 and last keeps the page and the read state; rotation in Automatic; a late event of the old layout is ignored; `WebtoonContentTest` with no gap, including a short last page; stored value unknown -> `SINGLE`.
- **Done when:** the tests pass and `isDoublePageMode`/`isWebtoonMode` exist only as the resolved layout, never as preferences.
- **Done in code 2026-12-31 (`5e50f26`):** as specified, with one difference: the screen tells the ViewModel whether its window
  has room for two pages (`WindowChanged`), and the ViewModel resolves the layout, so mode and window meet in one place
  (`PageLayout.kt`). Three things the task did not name: a comic finished in two pages stays finished in one
  (`hasSeenLastPage`); the menu and its saving are their own files (`ReaderMenu.kt`, `ReadingModeViewModel.kt`), and what a new
  layout resets is `PageArranger.kt`; and preferences that can no longer be read used to close the app, in the reader and in
  Settings. A page smaller than the window is now drawn as large as fits. Seen on the Moto G100 (build 875): the four modes,
  two pages meeting, a turn of the phone in Automatic. A hinge was only tested on the JVM.

### T17 - Page-turn sound, or no switch

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - both outcomes are specified.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` - equal for a change this small.
- **Fallback notes:** read `VIEW/components/CurlPages.kt:70-98`, the four strings and the tests named below; invariant: no switch without a sound; scope: this switch; check: a file and its licence text exist before any code.
- **Depends on:** T16. **Audit rows:** S3.20, S5.10.
- **First step, decides the rest:** get a recording that is in the public domain (CC0). Candidate to check: the "RPG Audio" pack by Kenney (`kenney.nl`), which should hold `bookFlip1` to `bookFlip3` in OGG. **This was written from memory: the page, the files and the licence were not opened, because this session has no web access.** The licence must be read in the pack itself. If it is not CC0, look for another recording that states CC0. Attribution, share-alike and non-commercial licences are not accepted.
- **If a file is found:** `feature-viewer/src/main/res/raw/page_flip.ogg`, under 50 KB and one second; its source, author and licence go in `README.md`. A small player class around `SoundPool` (usage "assistance sonification", one stream) is created with the reader and released with it. It plays when the curl reaches another page because the reader turned it: not on opening, not on a jump by slider or thumbnail, not in webtoon, and not in silent mode (the system does this for that usage; verify on the phone). Off stays the default.
- **If no file is found:** remove the switch, `isPageFlipSoundEnabled` in the three states, its key, intent and use, the two strings in four languages, and the tests' lines. Record it in the changelog.
- **Files:** `CurlPages.kt`, new `VIEW/PageTurnSound.kt`, `ViewerPreferences.kt`, `ViewerPreferencesRepository.kt`, `PreferencesKeys.kt`, `SettingsIntent.kt`, `SettingsUIState.kt`, `ViewerSettingsSection.kt`, strings, `README.md`, `KI-04` for a new log filter.
- **Today -> after:** a switch that does nothing -> one that works, or none. **Layout:** none.
- **Invariants:** turning pages never waits for the sound. A sound that fails to load is logged once and stays silent.
- **Risks:** the present code would play only on jumps, because a real turn moves the curl first; play from the curl's change instead.
- **Tests (regression):** with a fake player: one play per turn, none on opening, jump, mode change or webtoon, none when off; released on leaving. Or, if removed: `SettingsScreenContrastTest`, `SettingsViewModelTest`, `ViewerPreferencesRepositoryTest` and `ViewerViewModelTest` without it, and no string left over.
- **Done when:** one of the two outcomes is complete, and the report says which and why.
- **Done 2026-12-31:** the switch stays and works, with a volume (D21). No recording was downloaded: the Kenney pack's
  page states CC0, but the pack itself was not opened. The sound is synthesised by
  `tools/sound/generate_page_turn_sound.py` into `core/src/main/res/raw/page_flip.wav` (0.38 s, 17 KB), so it is in
  `core`, which Settings uses too to sound a new level. Not yet heard by the owner or tried on a phone, silent mode
  included (T22).

### T18 - Reader edges that match the page, off by default

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - one calculation off the main thread, specified.
- **Fallback:** `Grok 4.5` - equal.
- **Fallback notes:** read `VIEW/ViewerViewModel.kt:388-450`, `components/ZoomablePage.kt:45-95`, `PageArtwork.kt`; invariant: with the switch off nothing changes and nothing is calculated; scope: page and two-page modes; check: the pixel test for both states.
- **Depends on:** T15, T16. **Audit rows:** S3.21, S5.10.
- **Files:** new `VIEW/PageEdgeColor.kt`, `ViewerUIState.kt`, `ViewerViewModel.kt`, `ZoomablePage.kt`, `ViewerPreferences` and its repository and key, `ViewerSettingsSection.kt`, strings.
- **Today -> after:** always black -> with "Match the edges to the page" on, the sheet behind the art takes the page's own border colour.
- **Calculation:** after decoding, on the same background thread, read about 64 points along each of the four edges, take the median of each channel, and store one colour per page beside its bitmap. Transparent points count as `comicPagePaper`. In two pages use the average of both; while a page has no colour yet, black.
- **Layout:** bars, placeholders, webtoon and the open error stay as they are; the bars' contrast was calculated over white and black, so it holds over any colour between.
- **Invariants:** the sheet stays opaque, so a curl still covers the page below. Colours leave memory with their page.
- **Risks:** reading points of a hardware bitmap is not possible: read them before it is converted, or from the software copy. Flashing between very different pages is the reader's choice, which is why it is off.
- **Tests (regression):** white border, black border, mixed, transparent, 1×1 page; off: nothing calculated and black pixels; on: sheet pixel equals the expected colour; `ZoomablePageBackgroundTest` for both; a turned-off switch goes back to black at once.
- **Done when:** the tests pass.
- **Done 2026-12-31:** as specified, with two differences. The points are read by `viewer/data/PageEdgeSampler.kt`, because the
  decode runs in the data layer and no pixel can be read once the page is in graphics memory; `viewer/ui/PageEdgeColor.kt`
  keeps only the sheet's colour. A page on screen when the switch is turned on is decoded again for its colour. Also removed:
  the catch in the view model's decode, which only logged what both of its callers log, and three detekt baseline entries it
  no longer needs. Tests on the JVM; not yet seen on a phone (T22).

### T19 - Categories screen look

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - small and specified.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` - equal.
- **Fallback notes:** read `CAT/CategoriesScreen.kt`, `CAT/components/`; invariant: `CategoryDeleteQuestionTest`; scope: look, keyboard and empty state; check: the last row at 200 % text.
- **Depends on:** T05, T08. **Audit rows:** S4.3 to S4.8, N7, N8.
- **Files:** the four files above, `CategoriesEffect.kt`, strings.
- **Today -> after:** as the rows say. The delete dialog uses `ConfirmDialog` with "Delete" in the error colour; the edit dialog keeps its field, with text buttons "Cancel" and "Save". Keyboard Done goes through the same guarded save. Remaining toasts become snackbars.
- **Layout:** list 840 dp at most; 88 dp plus insets below the last row; dialogs scroll.
- **Invariants:** what deleting does to the comics, and the sentence that says so.
- **Risks:** Done plus the button in quick succession must save once.
- **Tests (regression):** last row's buttons are clickable above the round button; empty -> button opens the dialog; Done and Save together save once; error -> Retry -> list; 200 % text.
- **Done when:** the tests pass and the module has no `.scaled(` and no `Toast`.
- **Done 2026-12-31:** as specified. Every message the screen had is now a snackbar, the load failure's included, which
  also stays in the page with Retry. The dialog tests are not under native graphics: there Robolectric never comes to rest
  on a dialog that holds a text field, ours or a bare Material one. The instrumented test's lookups of the moved parts are
  by their words; it was compiled, not run (T22).

### T20 - Settings screen look and order

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - specified per section.
- **Fallback:** `Gemini 3.2 Pro High` - equal on layout.
- **Fallback notes:** read `SET/SettingsScreen.kt` and `SET/components/`; invariant: consent card, privacy defaults and every existing action; scope: order, look and texts; check: `SettingsPrivacyCardTest`, `PrivacySwitchesScreenTest`.
- **Depends on:** T04, T07, T08, T16, T17, T18. **Audit rows:** S5.3, S5.5 to S5.10, S5.12 to S5.14, N8.
- **Files:** all of the above, `SettingsViewModel.kt` (messages only), strings. Split `SettingsScreen.kt` (354 lines) if the order makes it grow: the list of sections in its own file.
- **Today -> after:** order Folders, Reading, Appearance, App start, Categories, Library data, Permissions, Privacy. All permissions granted: one line that opens to today's cards. Any not granted: the section is open, and a line at the top of the page points to it. No folders: "No folders yet. Use Add folder."
- **Stepper:** taps are applied one after another from the latest value, with no message on success and a snackbar on failure. The number is read with its label.
- **Confirmations:** `ConfirmDialog` with "Remove folder", "Clear library" (error colour) and "Scan again". The texts still say what happens to reading progress.
- **Messages:** snackbars. The ones of the consent card keep their texts and moments.
- **Layout:** 640 dp at most; rows 56 dp or more, tappable whole where there is a switch.
- **Invariants:** D5; privacy switches and defaults; guards of every row (`SettingsRowGuardTest`).
- **Risks:** the fold state of the permission section must not hide a refusal that happens while the page is open.
- **Tests (regression):** section order; permissions folded, and opened by a refusal after resume; empty folders text in four languages; five quick taps on plus give plus five, within the limits; danger colour only on "Clear library"; `SettingsScreenContrastTest` in both themes; 200 % text.
- **Done when:** the tests pass and the module has no `.scaled(`; `Toast` is left only if the consent card needs it, with the reason in a comment.
- **Done 2026-12-31:** as specified, and the list moved to `SettingsList.kt`, the previews to `SettingsScreenPreviews.kt`.
  Beyond the text above: the clear-library row and its done message now say "library", as its dialog does; a permission's
  status and button go under its name above 130 % text, where the name had 17 dp left; the stepper sends one step per tap
  and the view model counts them in turn. `Toast` is left in the consent card only, with the reason there. The device
  test's dialog lookups are by their words; it was compiled, not run, and no preview was rendered (T22, T24).

### T21 - Settings and Categories side by side on wide windows

- **Recommended:** `Claude Opus 5.5 · Think ON · Effort Extra High` - scene strategy, back stack and the restored screen cross here.
- **Fallback:** `Grok 4.7` - same tier.
- **Fallback notes:** read `APP/navigation/NavDisplay.kt`, `ComiquetaRoot.kt`, `CORE/navigation/`, the two documents named in section 10; invariant: the back stack is the same list as today; scope: these two destinations; check: Back from every width.
- **Depends on:** T19, T20. **Audit rows:** S4.8, S5.13, N11.
- **Files:** `gradle/libs.versions.toml`, `app/build.gradle.kts`, `NavDisplay.kt`, `ComiquetaRoot.kt`, `SettingsScreen.kt` and `CategoriesScreen.kt` (whether they show their own Back), `ARCHITECTURE.md`, `KI-11`.
- **Today -> after:** one screen at a time -> from 840 dp, Settings is the list pane and Categories the detail pane, through `ListDetailSceneStrategy`. Below that, and with no fold data, exactly today's behaviour. Settings alone on a wide window shows a quiet sentence in the detail pane, "Choose Categories to edit them here".
- **Layout:** list pane 360 to 480 dp; the split follows a separating vertical hinge; Categories hides its Back while Settings is beside it.
- **Invariants:** `LastScreen` saves the same screens; Home, Statistics and the reader keep the fade and the whole window.
- **Risks:** two Back handlers. The root one answers only with more than one entry; check that one Back removes one entry in both layouts. Opening Categories twice must not add a second entry.
- **Tests (regression):** 839 and 840 dp; open, Back, Back at both; resize from wide to narrow with Categories open leaves Categories on top; restore after process death; `ComiquetaRootBackTest`, `LastScreenTest`, `BackStackStateTest`.
- **Done when:** the tests pass.
- **Done 2026-12-31:** as specified. `ComiquetaRoot.kt` and `SettingsScreen.kt` needed no change: side by side Settings' own Back
  answers for both screens. Seen on the Moto G100, whose screen held sideways is 960 dp wide: both panes, one Back at a time, two
  quick Backs, and the phone turned with Categories open. A hinge was only tested on the computer. The full pass is T22.

### T22 - Rendered verification pass

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a written checklist and fixes.
- **Fallback:** `Gemini 3.2 Pro High` - equal on screenshot review.
- **Fallback notes:** read sections 6 to 11 and the device rules in `GRADLE_RULES.md` §27; invariant: nothing new is designed here; scope: differences between plan and screen; check: the table below, filled.
- **Depends on:** T01 to T21. **Audit rows:** all; N6.
- **Files:** whatever fails; deletes `CORE/ui/Scaling.kt`, `CORE/ui/Resolution.kt` and the scaled extensions once a search finds no use.
- **Steps:** ask the owner to confirm the phone before installing. Then, in both themes and both orientations: every row of section 6; font at 200 %; screen reader through Home, a comic and Settings; scan running; folder removed; a comic whose file is gone; a comic with one damaged page; turning pages with sound. Never keep a screenshot of the owner's private documents, and report counts and verdicts, not titles.
- **Optional:** a foldable and a tablet emulator, if they start on this computer; otherwise the posture tests stand and the report says so.
- **Today -> after:** predictions of this plan -> facts. **Layout:** all of section 10.
- **Invariants:** section 4's protected surfaces, compared before and after.
- **Risks:** the phone runs Android 12, so nothing newer is proven by it.
- **Tests (regression):** each defect found here gets one.
- **Done when:** the filled table is in the report, with the items not checked and why.

#### T22 results (2027-01-01)

Moto G100, Android 12. The owner's app was only updated over (`adb install -r`) and its library never cleared; everything
that destroys or changes data ran in temporary users with invented comics, removed afterwards. Sideways screens are a
sideways display size (`wm size`), because a temporary user's setup screens undo a real rotation. Both themes and both
orientations were looked at screen by screen, not every row in all four.

| Screen | Seen right on the phone | Not checked on the phone, and why |
|---|---|---|
| Home | S1.3 to S1.7, S1.9 to S1.24 | S1.1: a split second. S1.2: nothing there makes the first page fail. S1.8: the shelves show, the hint of more to scroll was not judged |
| Statistics | S2.2, S2.4 to S2.6 | S2.1: nothing there makes it fail. S2.3: covered by its unit test, not listened to |
| Reader | S3.1 to S3.13, S3.15, S3.16, S3.19 to S3.22 | S3.14: a split second. S3.17, S3.18: no foldable, the posture tests stand. S3.22: zoom and pan by the device test, tap zones by hand. S3.20: the sound's start read from Android's audio log, not heard, silent mode not tried |
| Categories | S4.1, S4.2, S4.4 to S4.8 | S4.3: nothing there makes it fail. S4.1: a write that fails was not provoked |
| Settings | S5.1, S5.4, S5.5, S5.7 to S5.14 | S5.2, S5.3, S5.6: Android 12 needs no permission from this list. S5.14: the consent card appears only where consent is required (AD-CONSENT T4). S5.1: the screen was rebuilt by a text-size change, not by rotating |

Also checked: text at 200 % (both orientations), screen-reader names on Home, the reader and Settings (speech not
listened to), a scan running, a folder removed, a missing file, a damaged page. Foldable and tablet emulators do not
start on this computer.

Found and fixed, each with a regression test:

| Commit | Row | Defect |
|---|---|---|
| `3722392` | S3.7 | The current thumbnail's ring vanished on a white page |
| `4b01f50` | S3.1 | Thumbnails were asked of a comic still opening: five errors and non-fatal reports at each open |
| `2d3f6de` | S1.15 | The progress bar vanished on a pale cover |
| `d4bde6a` | S5.13 | Settings opened scrolled down beside Categories |
| `df3733f` | S5.10 | A screen reader read each switch without its name |
| `a2b1a0f` | S3.15 | A transparent page made a black cover, and its art vanished in the thumbnails |

`40e3f89` also formats what `ktlintCheck` rejected. Left as they are, for the owner: a test banner smaller than its slot
leaves black round it (the ad's own view paints it); in two pages only one of the two thumbnails is ringed; a cover saved
black before `a2b1a0f` stays until the page is set as cover again.

Section 4's protected surfaces: all 18 guard tests pass. Those of the Home bar's geometry, zoom and pan, the page curl and
the reading dwell are unchanged since the plan began (`git log`); `PageTransformTest`, `WebtoonContentTest`, the page
window, memory, search field, ad banner, privacy and return tests changed in the commits of the tasks that changed those
behaviours.

### T23 - Gradle build validation

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - runs a fixed list and fixes causes, never symptoms.
- **Fallback:** `GPT-6 Luna · Think ON · Effort Extra High` - equal on build and test failures.
- **Fallback notes:** section 16 is the whole task; invariant: no suppression, baseline entry, skipped or weakened test.
- **Depends on:** T01 to T22. **Audit rows:** none. **Files:** causes of failures only.
- **Today -> after:** each task checked its own module -> the whole project is checked together. **Layout:** none.
- **Invariants and risks:** an existing failure is fixed or reported, never hidden.
- **Tests (regression):** all. **Done when:** the table of section 16 is filled and green.

### T24 - Visual inspection of every screen with previews

Asked for by the owner on 2026-12-26 as the task just before the last one. T22 looks at one real phone. This task looks at every
other type of device, in light and dark, without one: the Android CLI draws the previews to pictures, and each picture is looked at.

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the sizes, the states and the questions are fixed below; the work is adding previews, looking at each picture and fixing causes.
- **Fallback:** `Gemini 3.2 Pro High` - equal on screenshot review.
- **Fallback notes:** read sections 4, 8, 9 and 10, `PREVIEW_STANDARD.md` and this whole task; invariant: nothing new is designed here, a difference from the plan is fixed; scope: previews, and the cause of each defect; check: the table of pictures filled, each line from a picture that was opened, never from the list of files.
- **Depends on:** T01 to T23. **Audit rows:** all.
- **Files:** new `CORE/ui/preview/ScreenPreviews.kt` (the annotation below); `core/build.gradle.kts` (`ui-tooling-preview`, if T08 did not add it); the preview blocks of the screens, dialogs, sheets and menus below; `PREVIEW_STANDARD.md` §1.2, where this annotation takes the place of `@PreviewScreenSizes`, and the same rule in the two sibling projects in their own words (rule 20 of `AGENTS.md`); the cause of each defect; `CHANGELOG.md` for a fix the user can see.
- **Today -> after:** about 130 preview functions, most of them for a phone and a tablet held upright, with dark on some -> every screen seen in both themes on every type of device, and what is wrong is fixed.
- **Layout:** all of section 10.

**Devices.** One annotation, `@ComiquetaScreenPreviews`, holds the sixteen `@Preview` lines: eight sizes, each in light and in dark
(`UI_MODE_NIGHT_YES`), named "Device · Light" or "Device · Dark". The CLI has no option for theme or size, so what has no preview is not drawn.

| Device | Size in dp | Why this one |
|---|---|---|
| Small phone | 360×640 | The Home bar is 360 dp wide; least room of all |
| Phone | 411×891 | The usual case |
| Phone sideways | 891×411 | Rail, and height below 480 |
| Foldable open | 673×841 | 600 to 839 dp wide |
| Foldable open, sideways | 841×673 | Just past 840: two panes |
| Tablet | 800×1280 | Tall window; the Home bar stays (D1) |
| Tablet sideways | 1280×800 | 1200 to 1599 |
| Desktop | 1920×1080 | 1600 and more |

**What is drawn**

| Screen | On all eight sizes, both themes | On phone and tablet, both themes |
|---|---|---|
| Home | List; grid with shelves | First load, load error, empty library, no result, scan strip, comic menu, category sheet or dialog, long titles |
| Statistics | Content | Loading, error |
| Reader | One page with bars; two pages; webtoon | Bars hidden, comic that does not open, page that fails, spread with one half, long title, matching edges |
| Categories | Content | Empty, load error, add, edit, refused name, delete, long name |
| Settings | Content | All permissions allowed, permission refused, no folders, each confirmation, long folder name |
| Settings beside Categories (T21) | From 840 dp: both panes; Settings alone with its sentence | - |

- **Folds:** a preview has no hinge, so it receives a `WindowLayout`: book on 841×673 and tabletop on 673×841, both themes, for the reader and for the two panes, and book for Home.
- **Large text:** the content of each screen at 200 % on the phone, both themes.
- **Missing previews are created** beside the composable they show, with invented titles and drawn covers and pages. Never a picture from the internet, nor a file of the owner.

**Steps**

1. **Compare:** `android preview list <module>` for `feature-home`, `feature-viewer`, `feature-categories`, `feature-settings`, `core` and `app`; write down what the two tables above ask for and does not exist, and create it.
2. **Draw:** `android preview render <module> --fqn=<file class>.<function> --component-tree --output=<short temporary folder> -- --offline`, one module at a time, the pictures outside the repository. `--fqn` can be repeated. Count the pictures against the table: a preview that fails is a defect of the preview, not a picture to skip.
3. **Look** at every picture and answer the questions below. Pictures of one screen may be put side by side in one sheet if every text can still be read; a doubt is settled on the single picture.
4. **Measure** with a small script over the JSON files that `--component-tree` writes (bounds, touch areas, texts, actions): touch areas below 48 dp, controls that overlap, leave the window or cross the hinge, and a layout that differs between light and dark.
5. **Fix** the cause in the code, in both themes and at every size, then draw that screen again. A choice the plan does not settle goes to the owner with the picture.
6. **Validate again:** this task changes code after T23, so section 16 is run once more from the first command.

**Questions for each picture**

- Is the light theme light and the dark theme dark, with no colour left from the other one? Is every text and icon easy to read, also over a cover, a page, a selected row and a disabled control?
- Is anything cut, on top of something else, stretched, or outside the window? Can the last row be reached?
- Are the columns, margins, widths and panes those of section 10?
- Is the Home bar whole and unchanged in every window taller than wide, and the rail there in every window wider than tall?
- Can selected, disabled, error and dangerous be told apart without relying on colour?
- Does the picture show what the rows of section 6 promise for that screen?

- **What a preview cannot show, and T22 does:** touch, page curl in movement, animations, the status and navigation bars of a real phone, real covers and pages, a real hinge, speed. A preview that is right does not close a row of T22, nor the other way round.
- **Trial of 2026-12-26** (Android CLI 1.1, code of `5db3348`):
  - Categories, the reader at six sizes, the empty Home, one cover and Home's list by itself were drawn.
  - A dialog previewed alone comes out as an empty picture of 1×1; over its screen it is right. So every dialog, sheet and menu is previewed open, over its screen.
  - The whole Home with comics (`HomeScreenPreviews.kt`) was not drawn within 280 seconds; the cause is not known. Find it before step 2.
- **Invariants:** section 4's protected surfaces; previews stay `private` and never reach the released app's behaviour; `@Preview` states of the two fixed profiles stay as they are.
- **Risks:** many pictures looked at in a hurry - the table has one line per picture and names what was seen; pictures left in the repository - `git status` shows only code and documents.
- **Tests (regression):** each defect gets a test that fails before its fix, at the size and theme where it was seen (`regression-test` skill).
- **Done when:** the table screen × device × theme is filled with "right", "fixed" or "asked the owner"; no line is empty; section 16 is green again; and the report shows the owner one overview sheet per screen and theme.

#### T24 results (2027-01-01)

Drawn: 50 previews, 284 pictures, each looked at; bounds, touch areas and texts measured from the component trees. Light and
dark are laid out the same in every pair, so one word stands for both themes.

| Screen | Eight sizes | Book fold | Tabletop | Text at 200 % | States, phone and tablet |
|---|---|---|---|---|---|
| Home (list, grid with shelves) | right | asked the owner: the search box and the shelf covers cross the fold | not asked | fixed: the bottom bar cut "Favorites" | right (9 states) |
| Statistics | right | not asked | not asked | right | right (loading, error) |
| Reader (one page, two pages, webtoon) | right | right | right | right | right (7 states) |
| Categories | right | not asked | not asked | right | right (7 states) |
| Settings | right | not asked | not asked | right | right (6 states) |
| Settings beside Categories (from 840 dp) | right | right | right | not asked | not asked |

- **Fixed in the app:** the Home bar's labels (`FittedNavLabel.kt`, `HomeBottomAppBarLargeTextTest`, KI-06 rule 6).
- **Fixed in the previews only:** they lacked the root's background, and one pane preview hid Categories' Back.
- **Flagged by the measurement and accepted:** the header row, the switch rows and the comic card give their small icons a
  48 dp target; the overlaps are content under the bottom bar, the add button over a list that has room to scroll, menus and
  webtoon pages under the reader's bars; a thumbnail of the reader's scrolling strip can stand on the fold.
- **Preview artifact, left as is:** the open comic menu is drawn from a button of its own in the middle of the picture.
- Overview sheets, one per screen and theme, are made outside the repository.
- **Answered (2027-01-01):** the owner chose the shelves side by side and the search box before the fold. Shipped
  in `64dd6dc`, kept by `HomeBookFoldTest` and `HomeBookFoldLargeTextTest` (KI-11 rules 9 and 11). The sideways
  device test T11 asked for passed the same day, among Home's 19.

### T25 - Design system reference document

**Moved on 2026-12-31 to [design_system_reference_plan.md](design_system_reference_plan.md). Do not execute it from here:** the text below is kept
only as the record of what the owner asked for. The document's name and place are the ones in that plan.

Asked for by the owner on 2026-12-26 as the last task of this plan. It writes documentation only, so T24 stays the last task that
changes code.

- **Recommended:** `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the outline and the sources are fixed below; the work is reading the finished code and telling a decision in force from a replaced one.
- **Fallback:** `Gemini 3.2 Pro High` - equal on Compose code and long documents.
- **Fallback notes:** read the finished code first and this plan second; invariant: the document states what the app does, never what was planned; scope: the files below, no Kotlin and no resource; check: the searches under Tests.
- **Depends on:** T01 to T24. **Audit rows:** none.
- **Files:** new `conductor/rules/DESIGN_SYSTEM.md`; one row each in `conductor/rules/INDEX.md` (file table and topic lookup), the documentation map of `conductor/index.md`, the "Rules & Workflows" table of `AGENTS.md` and the document list of `README.md`; one line in `.agents/rules/compose-widgets.md`, so whoever edits a screen opens it; one line in `CHANGELOG.md`.
- **Name and place:** beside `ARCHITECTURE.md`, which does the same for the structure. `conductor/references/` holds only documents from outside the project (`DOC_GOVERNANCE.md` §16). Slotify keeps its own design system in the same folder.
- **Today -> after:** the decisions are spread over the theme files, five knowledge items, four rules files, archived plans and this plan -> one document says how the app looks and behaves, and why.
- **Layout:** the sections of the document, in this order:

| § | Section | What it records | Where to read it |
|---|---|---|---|
| 1 | Principles | What the app puts first (the comic, the page, few confirmations) and what it deliberately does not do | Sections 3, 8 and 13 |
| 2 | Colours | Every role in both themes with its value, use and lowest contrast; which surface goes on which; reader colours; why the theme is grey; no wallpaper colours; the theme choice and its default | `Color.kt`, `ReaderColors.kt`, `ComiquetaTheme.kt`; T06, T07 |
| 3 | Type | Family, weights, which style each kind of text uses, behaviour with large text | `Typo.kt`; section 8 |
| 4 | Spacing, sizes and shapes | Margins, gaps, widths, icon and target sizes, corners, borders; the Home bar's fixed drawing | `Dimen.kt`, `Shapes.kt`, `KI-06` |
| 5 | Icons and images | Icon set and size, covers (proportion, crop, badge, missing cover), page images | `core` drawables, T09, `KI-07` |
| 6 | Shared components | One row each: name, file, when to use it, when not to | `core/ui`, T08 |
| 7 | States and messages | Loading, empty, error and Retry, snackbar, confirmation, refused input, permission refused, scan running or failed | Section 8, T03, T04, T05, T12 |
| 8 | Navigation and placement | Destinations, what sits in each bar, Back, the return to the last screen, transitions | `NavDisplay.kt`, `ComiquetaRoot.kt`, T11, T21 |
| 9 | Behaviour of each screen | One subsection for each of S1 to S5: its purpose, the order of its content, its gestures, its defaults and its decisions | Section 6, `KI-06`, `KI-08`, `KI-10` |
| 10 | The reader | Tap zones, zoom and pan, page curl, reading modes, spreads, page slider, edges, sound, awake screen, when a page counts as read | `KI-01`, `KI-02`, `KI-08`; T01, T02, T14 to T18 |
| 11 | Adaptive layouts | Width, height and posture tables, one or two panes | Section 10, T08, T11, T21 |
| 12 | Input and accessibility | One action per tap, 48 dp, texts for a screen reader, never by colour alone, contrast floors, large text | `KI-09`, `UI_RULES.md` §19, `COMPOSE_RULES.md` §11 |
| 13 | Words | Languages, tone, verbs on buttons, how errors are written, names of tabs and settings | `UI_RULES.md` §10, string files |
| 14 | Privacy and ads on screen | The choices offered, their defaults, where the banner sits and when it may appear | The archived consent plans, D5 |
| 15 | Decision log | Every UI and UX decision in force: what, why, who took it, date, where it is in the code | D1 to D20, the archived plans, the knowledge items, `CHANGELOG.md` |
| 16 | How to change it | Steps to add or change a colour, size, component or pattern, and the tests that must pass | Section 9, the theme tests |

- **The implemented code decides what the rules are** (owner, 2026-12-26). No section is written from this plan or from a knowledge item alone. In this order:
  1. **Read the code:** the theme files, every shared component of `core/ui`, and for each of S1 to S5 its screen, components, state, view model, strings and tests.
  2. **Write the rule the code follows.** A choice repeated in two or more screens is a rule of the app. A choice made in one place is written as that screen's own decision in §9 or §10.
  3. **Look for the reason** in the sources of the last column, the archived plans and the lines of `CHANGELOG.md` that a user can see. With none, the row says "in the code, no written reason"; a reason is never invented.
  4. **Compare back:** a written decision that the code does not follow is not a rule of the app. It is left out and listed in the report. A replaced decision is named only when it explains the present one.
  5. **Where two screens differ** with no reason found, the document says what each one does and the report asks the owner which is right. The executor does not choose, and changes no code.
  6. Every decision found gets one row in §15.
- **Where a rules file disagrees with the code:** the document describes the code, and the report lists the difference for the owner; the rules file is not changed. Known today: `COMPOSE_RULES.md` §17 asks for shimmer skeletons and three transitions, and the app uses neither.
- **Invariants:** the code is the source of truth for values, and each table names its file. A rule owned by `COMPOSE_RULES.md`, `UI_RULES.md` or `PREVIEW_STANDARD.md` is linked by its §, not copied. English, LF, present tense. No link to an ignored file (`DOC_GOVERNANCE.md` §26), no path of this computer (§16.2), under 30 KB (§17.2): if it does not fit, §15 moves to `DESIGN_DECISIONS.md` beside it.
- **Risks:** a copied value grows old - `KI` and theme changes update the document in the same turn (§16 says so); a planned idea is written as if it existed - every name is searched in the code.
- **Tests (regression):** no code changes, so no unit test. A search proves that every file, component, token, string and test named in the document exists; every colour and size equals the code; every link opens; every decision D1 to D20 and every row S1 to S5 is covered or listed as left out, with the reason.
- **Done when:** the document exists and is linked from the places under Files, the searches above are clean, and the report lists the disagreements, the differences between screens and the decisions found only in the code.

## 13. Out of scope

| Item | Why |
|---|---|
| Right-to-left (manga) reading | The state exists and has no screen. It turns the curl, tap zones, spreads and slider around, so it needs its own plan |
| Consent flow #36, ad placement, new ad types | D5 |
| Unused destinations and ad components (N13) | Removing them changes no screen |
| Pull-to-refresh | D18 |
| Wallpaper colours | D7 fixes the greys |
| Bookmarks, notes, purchases | They do not exist |
| New transitions, predictive-back animation | No usability gain was shown; the fade stays |
| Database schema, search meaning, scan logic | Not a matter of the interface |
| Shape and size of the Home bar | D1 |

## 14. Risks and how they are caught

| Risk | Caught by |
|---|---|
| Light and dark swap, and a colour that was right by accident becomes wrong | T06's search and both-theme pixel tests; T22 |
| Sizes change when `.scaled()` goes | Each task chooses sizes again; T22 compares on the phone |
| A screen is wrong only in one theme or at one size that nobody opened | T24 looks at every combination |
| Reading progress lost or a comic wrongly read | T02 and T16 tests at first, middle and last page |
| A stale answer of an old filter or old layout | T03 and T16 tests with delayed answers |
| Two tasks editing one file | The "one at a time" list of section 2 |
| Experimental side-by-side API changes | One use, in `:app`, with the single pane as fallback |
| A sound of unknown licence enters the app | T17 decides on the licence text before any code |
| Memory with larger covers and pages | T09 asks for the cell's size; `ViewerViewModelMemoryTest` |

## 15. Self-check of this plan

- [x] Every audit row S1.1 to S5.14 and N1 to N14 names a task, or says "No change" with a reason.
- [x] Every task names its rows, and every row named by a task exists.
- [x] The routing in section 2 and at the head of each task is the same text, from the pool of 2026-10-30.
- [x] The six decisions of 2026-12-25 and the six of 2026-12-26 are in section 3, each with its task.
- [x] The contrast values of section 9 were calculated again from the table as written.
- [x] Dependencies have no circle. T24, added by the owner, can change code after the build validation (T23), so it ends by running section 16 again. T25, also added by the owner, only writes documentation.
- [ ] Rendered evidence of the new look: none exists until T22 and T24.

## 16. Gradle build validation (T23, and again at the end of T24)

One command at a time, daemon on, in this order. No `@Suppress`, no baseline entry, no disabled test.

| # | Command | Passes when | Result | Time |
|---|---|---|---|---|
| 1 | `./gradlew detekt --continue` | clean, including `checkModuleGraph` | passed; run again after T24, passed | 1m09s; 31s |
| 2 | `./gradlew lint` | no new warning; read the report with string values blanked | passed, no issue; again after T24, 0 issues in seven modules | 2m42s; 4m08s |
| 3 | `./gradlew test` | all pass; count the tests, and compare with the count before T01 | passed; 1006 tests after T24, none failed or skipped | 7m29s; 5m18s |
| 4 | `./gradlew assembleDebug` | builds | passed; again after T24 | 2m24s; 1m32s |
| 5 | `./gradlew :app:minifyReleaseWithR8 -x :app:uploadCrashlyticsMappingFileRelease` | shrinks with no missing-class error, and nothing is uploaded | passed, no missing class; again after T24 | 7m55s; 6m14s |
| 6 | `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` | all pass on the phone the owner confirmed; the exclusion keeps the installed app and its data | passed on the Moto G100, 59 tests, none failed or skipped; `:app` left out, the installed app unchanged | 6m58s |

A command that did not run is reported as "not run", with the reason. A test that was already failing before this plan is named, with
its cause.
