# KI-11: Adaptive Layouts - One Window Model, and the Shared State and Dialog Views

**Scope:** `core/.../core/ui/adaptive/`, `core/.../core/ui/widgets/`, and every screen that lays itself out by the
window. Statistics was the first one, then Home's page of comics and its landscape form.
**Last verified:** 2027-01-01

## Problem

A screen that lays itself out from the phone's size or orientation is wrong on a tablet, in a resized window and on a
foldable, and screens that each read the window their own way disagree with each other. Screens that each draw their
own loading, error and confirmation views differ too, and some had an error with no way out.

## Root Cause / Rules

1. **One model, `WindowLayout`:** width class, height class, `isLandscape` and the fold. `windowLayoutOf` decides it
   from a size and the fold features; `rememberWindowLayout` only collects them. `ComiquetaRoot` computes it once and
   offers it as `LocalWindowLayout`. A screen takes it as a parameter whose default is that local, so a test or a
   preview hands in any window. Where nothing gives one, it is a portrait phone with no fold. `HomeScreenContent` reads
   the local itself and hands it to its parts; a test or a preview provides the local around it.
2. **Width classes start at** 600 (`MEDIUM`), 840 (`EXPANDED`), 1200 (`LARGE`) and 1600 dp (`EXTRA_LARGE`); below 600
   is `COMPACT`. **Height classes start at** 480 (`MEDIUM`) and 900 dp (`EXPANDED`). Landscape is wider than tall,
   from the window and never from how the device is held; equal sides are portrait.
3. **Fold:** a hinge running down the window is `Book` when it separates the window or is half open. A hinge running
   across it is `Tabletop` only when half open. Anything else, and a device with no fold sensor, is `None`: one pane.
4. **Margins and widths:** the side margin is 16 dp, 24 from 600 dp (`WindowLayout.sideMargin`). `ReadableWidth` holds
   content to 640 dp for text and forms, 840 for lists and 1200 for grids and statistics.
5. **Statistics** shows its cards in reading order in rows of one column, two from 600 dp and three from 1200. With a
   `Book` fold it has two, one on each side of the hinge and the side margin clear of it, wherever the hinge is.
6. **State views and the question:** when `LoadingState`, `EmptyState`, `ErrorState` and `ConfirmDialog` are used, and
   what each says, is [KI-13](KI-13-DESIGN-SYSTEM.md) sections 8 to 10. The state views fill the area given to them and
   do not scroll by themselves, so that they can sit inside a list. A `ConfirmDialog`'s text scrolls in a short window.
   Their action buttons are behind a `BounceGuard` named by the caller (KI-09); Cancel is not, being idempotent.
7. **A failed load can be run again.** A screen with Retry cancels the collection before it starts another, so that
   there is never more than one, and a failure never ends the ability to load.

8. **Home's page is one `LazyVerticalGrid`** (`ComicsContent`) that holds everything on it, in the order of
   [KI-13](KI-13-DESIGN-SYSTEM.md) section 11. A list is the same grid with one comic to a row, so changing the view keeps the same items in
   the same order. Comics are keyed by file path. There is never a second vertical container, which would break paging.
9. **`ComicColumns` places them.** Covers stand as many as fit at 112 dp or more and never fewer than three (104 dp
   each on a 360 dp phone), 1200 dp of them at most, in the middle. A `Book` hinge splits the room, each side the side
   margin clear of it, and a list then has a comic on each side. The chips, the shelves and the state views
   reach past the margins, because they keep a side padding of their own or scroll from edge to edge; the search box
   and the section headers stand between the margins. With a `Book` fold the two shelves stand side by side, Latest
   comics before the hinge and Favorites after it, each keeping its side when the other is empty, and the search box
   ends before the hinge (`PageFold.kt`, `ComicShelf.kt`). What the list says in place of its comics and the scan
   strip keep before the hinge too. A hinge that leaves a side no room changes nothing. The chips and the ad banner
   are not split.
10. **Covers are whole, and read at the size shown.** `ComicArt` fits the art in its cell (`ContentScale.Fit`) on
    `surfaceContainerHighest`; a cover cell is 2:3 with the title under it in two lines, a list row has a 48 x 72 cover
    and two lines of title. A shelf's covers are 112 dp wide, 128 from 600 dp, and the mark under a shelf is drawn only
    when the row can scroll.
11. **In a window wider than tall Home has a rail and one row on top** in place of the bottom bar and the title bar, and
    the search box moves from the grid to that row ([KI-06](KI-06-HOME-BOTTOM-BAR.md) rules 9 to 12). Its item in the
    grid stays, empty, so that the comics keep their numbers and a turn finds the same place. With a `Book` fold the
    title and the search box end before the hinge and the two actions stay at the far end; the title is left out where
    the box would get under 208 dp, too narrow for the longest of its hints.
12. **A folder scan is a strip with room of its own** (`ScanBanner`) at the foot of the page: above the bar, or, sideways,
    on the system bar's inset. The page shrinks above it, so nothing is covered and the first comic shown stays. It is
    640 dp at most, centred, before the hinge with a `Book` fold. Open it names the folder and the file, each cut in its middle; folded it is one line and
    the progress. Home's messages are snackbars in one host above it, never toasts.
13. **The category choice is a bottom sheet below 840 dp and a dialog from there, 560 dp at most.** With any fold it is
    the dialog at every width, as a sheet lies across the middle of the window: it keeps to the start side of an upright
    hinge and above a level one. The dialog's window opens centred, so `KeepBesideFold` sets its gravity.
14. **The reader's controls follow the window too:** one row where the height is compact, below the fold on a
    half-open one, their content 840 dp wide at most (KI-12). Its automatic reading mode shows two pages in a window wider
    than tall from 840 dp, or with a `Book` fold, whose hinge the two pages keep clear of (KI-12 rules 12 and 14).
15. **Categories** is a list 840 dp wide at most, with 88 dp under its last row so that the round button covers none. A
    name takes two lines, then an ellipsis. It uses the three state views, its empty list offering to create the first
    category; its delete question is a `ConfirmDialog`, its edit dialog scrolls in a short window, and what it has to
    say comes as a snackbar.
16. **Settings** is a list 640 dp wide at most (`ReadableWidths.text`) with the side margin, its sections in the order
    of [KI-13](KI-13-DESIGN-SYSTEM.md) section 11. Permissions that
    are all allowed are one line that opens to their rows. While one is not allowed, the rows show and a line at the top
    of the list scrolls to them. A permission's status and button take a line of their own when its name would get
    under 160 dp. Its questions and messages follow [KI-13](KI-13-DESIGN-SYSTEM.md) sections 9 and 10.
17. **Settings and Categories share the window from 840 dp** (`SettingsPanes.kt`, Navigation 3's
    `ListDetailSceneStrategy`). Settings is at the start, 360 dp wide, 420 from 1200 and 480 from 1600; Categories, once
    opened, has the rest, and until then one sentence there says how to open it. Narrower, each has the window to
    itself. `WindowLayout` decides, not the library's own reading of the window: never more than two panes, and a `Book`
    hinge is where they meet but does not make two by itself. The back stack is the same list at every width, so one back
    leaves one screen and a restored app shows the same screens. Side by side only Settings has a back (KI-09 rule 4).
    Each pane leaves out the system bars and the camera of the side where the other pane is (`meetingOtherPaneAt`): a
    `Scaffold` takes those of both sides, wherever it stands.
18. **Each pane has a focus target at its top.** As the two panes appear, the scaffold asks for the keyboard focus on
    the one it shows, and in touch mode a button takes none. Settings' title is therefore focusable: without it the
    focus went down to the page sound's volume slider, and the list scrolled there.
19. **An on-off setting is one control** (`SwitchRow`). The row is `toggleable` with the switch role, and the switch
    drawn in it takes no tap and has no semantics, so a screen reader stops once and says the name, the description
    and on or off. The one tag on the drawn switch is for measuring its colours.

## Affected Files

| File | Role |
|---|---|
| `core/.../core/ui/adaptive/WindowLayout.kt` | The model, the decision and the collecting composable |
| `core/.../core/ui/widgets/ReadableWidth.kt`, `ReadableWidths.kt` | The container and the widest each kind of content gets |
| `core/.../core/ui/widgets/StateViews.kt`, `StateAction.kt` | Loading, empty and error views |
| `core/.../core/ui/widgets/ConfirmDialog.kt`, `ConfirmQuestion.kt` | The confirmation |
| `app/.../ComiquetaRoot.kt` | Provides `LocalWindowLayout` |
| `app/.../navigation/SettingsPanes.kt`, `NavDisplay.kt` | Settings and Categories side by side: widths, hinge, insets, and which screen is which pane |
| `feature-settings/.../ui/components/SettingsDetailPlaceholder.kt` | What stands beside Settings until Categories is opened |
| `feature-home/.../ui/widgets/StatisticsContent.kt`, `StatisticsSections.kt` | The columns, the hinge and the cards |
| `feature-home/.../ui/widgets/ComicsContent.kt`, `AllComicsSection.kt`, `ComicColumns.kt` | Home's one grid, what stands under its category tabs and where its columns stand |
| `feature-home/.../ui/widgets/ComicShelf.kt`, `PageFold.kt` | The shelves, and where a `Book` hinge parts Home |
| `feature-home/.../ui/widgets/ComicCoverItem.kt`, `ComicListItem.kt`, `ComicArt.kt`, `HorizontalComicsRow.kt` | The cover cell, the list row, the art and the shelf |
| `feature-home/.../ui/home/HomeScreenContent.kt`, `ui/widgets/HomeNavigationRail.kt`, `HomeTopBar.kt` | Home's two forms |
| `feature-home/.../ui/widgets/ComicCategoryDialog.kt` | The category sheet and dialog, and the side of a fold |
| `feature-home/.../ui/stats/StatisticsViewModel.kt` | Retry |
| `feature-settings/.../ui/SettingsList.kt`, `components/PermissionsSection.kt`, `components/PermissionItem.kt` | Settings' order, width, fold and rows |

**Tests:** `WindowLayoutTest` (each boundary and each fold), `RememberWindowLayoutTest` (a fold published to the
running window), `StateViewsTest`, `ConfirmDialogTest`, `StatisticsScreenLayoutTest`, `StatisticsViewModelTest`,
`HomeBookFoldTest`, `HomeBookFoldLargeTextTest` (nothing of Home across a hinge),
`ComicColumnsTest`, `ComicsContentGridTest` (columns at 360 to 1280 dp, the place kept when the view changes),
`HorizontalComicsRowTest`, `ComicTitleTest`, `ComicCoverImageTest` (the size asked for, the marks' contrast),
`HomeBottomAppBarLandscapeTest`, `HomeNavigationRailTest`, `HomeScreenLandscapeTest`, `HomeScanStripTest`,
`HomeMessagesTest`, `ComicCategoryChoiceTest` (sheet or dialog, and both folds), `SettingsScreenOrderTest` (order,
the attention line, 200 % text), `SettingsPanesTest` (the real screens at 839 and 840 dp, one back at a time, each edge's insets, the list at its top
with the page sound on), `SettingsSwitchRowTest` (one control, named, with its state) and
`SettingsPanesLayoutTest` (the widths, the hinge, the insets, a window that changes under the running app).
