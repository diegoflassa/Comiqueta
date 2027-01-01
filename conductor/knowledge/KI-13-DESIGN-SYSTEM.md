# KI-13: Design System - Every UI and UX Decision the App Uses

**Scope:** `core/.../core/theme/`, `core/.../core/ui/`, every screen of `feature-home`, `feature-viewer`,
`feature-settings` and `feature-categories`, the ad banner of `feature-ads`, and start-up and navigation in `app`
**Last verified:** 2027-01-01
**Reflects code:** `64dd6dc` (2027-01-01)

## Problem

A screen drawn without these decisions reads part of the app and invents the rest. This is what the app does, why,
where it is in the code, and which test fails when it changes. The mechanics of one piece stay in its own knowledge
item and are linked from here. Each value is written in one document only.

**Why** is the recorded reason, or *reason not recorded*. **Kept by** is a test, or *none*: nothing fails if it changes.

## How to use this

| You are adding | Read |
|---|---|
| A screen | 1, 6, 7, 9, 11, 14, then 17 |
| A list or a grid | 4, 7, 9 |
| A dialog or a question | 8, 10, 13 |
| A setting | 11 (Settings), 10, 13, 15 |
| A control in the reader | 12, 2 (reader colours), 14 |
| A colour, an icon, a text style | 2, 3, 5, 17 |

## 1. Principles

1. **The comic and its page come first.** Covers are shown whole. The reader is black and its controls leave at the
   first page turn ([KI-12](KI-12-READER-CONTROLS.md) rule 1).
2. **Only what cannot be undone is asked about.** The button names the action, because "Confirm" does not say what will
   happen. Everything else happens at once.
3. **The reader's files are never changed or deleted.** Removing a folder or clearing the library leaves them.
4. **One action per tap** ([KI-09](KI-09-SINGLE-ACTIVATION.md)).
5. **Nothing grows with the screen.** `dp` and `sp` are what they say; a wider window gets more columns or a second
   pane, never bigger things. Why: scaling multiplied every size by about 1.31 on a 411 x 960 dp phone.
6. **Nothing is told by colour alone** (section 14).
7. **What leaves the phone is off until allowed**, crash reports apart (section 15).

## 2. Colour

Two named schemes, `comiquetaLightColorScheme` and `comiquetaDarkColorScheme` (`Color.kt`), with every role set. Tones
are greys, greens and reds by CIE L* (`Tones.kt`). The theme is a warm grey; green means *read*; red means an error or
a dangerous action. A screen reads `ComiquetaTheme.colorScheme` roles and writes no literal colour.

- **Why** a really light light theme and a really dark dark one: the owner's decision. Why grey: reason not recorded.
- **No wallpaper (dynamic) colour.** `ComiquetaThemeContent` has it commented out; reason not recorded.
- **Theme choice:** System, Light or Dark, System until chosen (`ThemeSelector`, three segments, stacked radio rows
  past twice the font size). Until the choice is read no theme is drawn; after one second the phone's is
  (`AppTheme.kt`). Kept by `AppThemeTest`, `MainActivityThemeTest`.
- **Kept by** `ComiquetaColorSchemeContrastTest`: every value, 4.5:1 for text, 3:1 for outlines.

### 2.1 A colour and what is written on it

| Role / its content | Light | Dark | Drawn with it | Contrast light / dark |
|---|---|---|---|---|
| `primary` / `onPrimary` | #231F20 / #FFFFFF | #E8E4E3 / #1C1B1B | the add buttons of Home and Categories, filled buttons, switches, sliders, progress | 16.30 / 13.62 |
| `primaryContainer` / `onPrimaryContainer` | #E4E0DF / #1C1B1B | #383536 / #F4F0EF | nothing draws the pair | 13.12 / 10.72 |
| `secondary` / `onSecondary` | #524F4F / #FFFFFF | #CBC7C6 / #231F20 | nothing draws the pair | 8.11 / 9.72 |
| `secondaryContainer` / `onSecondaryContainer` | #E3E0DF / #1C1B1B | #333031 / #F4F0EF | scan strip, chosen chip and segment | 13.09 / 11.54 |
| `tertiary` / `onTertiary` | #1B6B3A / #FFFFFF | #7AD896 / #00391B | the *read* tick in a list row | 6.54 / 7.55 |
| `tertiaryContainer` / `onTertiaryContainer` | #B8F3C8 / #00210E | #00522A / #A6F5BC | nothing draws it | 13.64 / 7.32 |
| `error` / `onError` | #BA1A1A / #FFFFFF | #FFB4AB / #690005 | a dangerous button's word, a field's error | 6.46 / 7.72 |
| `errorContainer` / `onErrorContainer` | #FFDAD6 / #93000A | #93000A / #FFDAD6 | nothing draws it | 7.24 / 7.24 |
| `inverseSurface` / `inverseOnSurface` | #313030 / #F4F0EF | #E5E2E1 / #313030 | snackbars | 11.63 / 10.21 |
| `inversePrimary` on `inverseSurface` | #C8C6C5 | #5F5E5E | a snackbar's action | 7.73 / 5.02 |

### 2.2 Text and lines on any surface

The contrast is the lowest on the eight surfaces the test measures, which is on `surfaceContainerHighest`.

| Role | Light | Dark | Used for | Lowest light / dark |
|---|---|---|---|---|
| `onSurface`, `onBackground` | #1C1B1B | #F4F0EF | body text and titles | 12.63 / 10.72 |
| `onSurfaceVariant` | #494646 | #C9C5C4 | second lines, icons, destinations not shown | 6.86 / 7.09 |
| `primary` | #231F20 | #E8E4E3 | the destination shown, text buttons | 11.98 / 9.61 |
| `secondary` | #524F4F | #CBC7C6 | nothing draws it as text | 5.96 / 7.24 |
| `tertiary` | #1B6B3A | #7AD896 | *read* | 4.81 / 6.99 |
| `error` | #BA1A1A | #FFB4AB | error text | 4.75 / 7.15 |
| `outline` | #6E6B6B | #959090 | field, chip and segment outlines | 3.88 / 3.85 |
| `outlineVariant` | #C8C4C3 | #484546 | card borders and dividers, decoration only | not measured |

### 2.3 Surfaces: which goes on which

| Role | Light | Dark | What it is |
|---|---|---|---|
| `background` | #F7F5F4 | #121111 | the page of every screen; Home's top bar |
| `surface` | #FCF8F8 | #181717 | the top bar of Statistics, Settings and Categories |
| `surfaceContainerLow` | #F4F0EF | #1D1B1C | cards and the bottom sheet, on the page |
| `surfaceContainer` | #EFECEB | #231F20 | menus |
| `surfaceContainerHigh` | #E8E4E3 | #2D2A2B | dialogs |
| `surfaceContainerHighest` | #E0DCDB | #383536 | Home's bar and rail, behind a cover, a list row's progress track |
| `surfaceVariant` | #EAE6E5 | #2B2829 | the scan strip's progress track |
| `surfaceContainerLowest` | #FFFFFF | #0E0D0D | nothing draws it |
| `surfaceDim` / `surfaceBright` | #E0DCDB / #FCF8F8 | #121111 / #383536 | nothing draws them |
| `surfaceTint` | #231F20 | #E8E4E3 | Material's tint |
| `scrim` | #000000 | #000000 | behind dialogs and sheets |

A card's tone is almost the page's, so it always has a 1 dp `outlineVariant` border (`comiquetaCardColors`,
`comiquetaCardBorder` in `CardStyle.kt`).

The fixed roles are the same in both themes and nothing draws them: `primaryFixed` #E4E0DF, `primaryFixedDim` #C8C6C5,
`onPrimaryFixed` #1C1B1B, `onPrimaryFixedVariant` #494646; `secondaryFixed` #E3E0DF, `secondaryFixedDim` #CBC7C6,
`onSecondaryFixed` #1C1B1B, `onSecondaryFixedVariant` #494646; `tertiaryFixed` #A6F5BC, `tertiaryFixedDim` #7AD896,
`onTertiaryFixed` #00210E, `onTertiaryFixedVariant` #00522A.

### 2.4 The reader's and the covers' own colours

`ReaderColors` is the same in both themes. Why: a page is read on black, and theme colours made the error text and the
bars hard to read. A translucent ground is measured over a white page, its worst case. Kept by
`ReaderColorsContrastTest`.

| Name | Value | Used for | Lowest contrast |
|---|---|---|---|
| `comicPagePaper` | #FFFFFF | behind a page with transparent parts: reader, thumbnails, saved covers | - |
| `viewerBackdrop` | #000000 | the reader's ground | - |
| `viewerBarSurface` | #141313 at 88 % | both bars; opaque for its menu and snackbars | - |
| `viewerBarText` | #F4F0EF | titles, icons, button grounds | 11.79 on a bar |
| `viewerBarTextSecondary` | #C9C5C4 | the page number | 7.80 on a bar |
| `viewerSliderRest` | #959090 | the slider's rest, the menu's divider | 4.24 on a bar |
| `viewerThumbnailRing` | #FFFFFF | round the page being read | 13.35 on a bar |
| `viewerPlaceholder` / `onViewerPlaceholder` | #231F20 / #D8D4D3 | in place of a page | 11.08 |
| `viewerErrorOnBlack` | #FFB4AB | why a comic did not open | 12.37 on black |
| `coverScrim` / `onCoverScrim` | #000000 at 72 % / #FFFFFF | the marks and menu over a cover | 9.29 |
| `coverReadTint` | #7AD896 | the *read* tick on a cover | 5.35 |

Why paper behind transparent art: a cover is stored as JPEG, which turns what is clear into black, and dark art on a
black reader cannot be seen. Kept by `CoverUtilsTest`, `ThumbnailNavBarCurrentPageTest`, `PageRowTest`.

## 3. Type

Roboto, downloaded through Google Fonts at weights 400, 500 and 700 (`Typo.kt`), in Material 3's styles and sizes. Why
the three weights: a downloadable family holds only what is listed, and medium titles were drawn regular. Kept by
`DownloadableFontWeightsTest`, `FontProviderCertificatesTest`.

| Style | Used for |
|---|---|
| `headlineSmall` | why a comic did not open |
| `titleLarge` | top bar titles, Settings' section headings |
| `titleMedium` | Home's section headers, empty-state titles, Statistics' card titles |
| `titleSmall` | headings in the reader's menu and the scan strip |
| `bodyLarge` | names in rows (comic, category, setting), error text |
| `bodyMedium` | second lines, the sentence of an empty state, the page number |
| `bodySmall` | a title under a cover, folder paths, statuses |
| `labelMedium`, `labelSmall` | the rail's labels, thumbnail numbers |
| `bottomAppBarText` | the Home bar's labels only: 10 sp in the device's font ([KI-06](KI-06-HOME-BOTTOM-BAR.md) rule 6) |

**Large text:** every screen works at twice the font size. Text wraps or ends with an ellipsis, and a row that no
longer fits takes another line. Kept by `SettingsScreenOrderTest`, `HomeBottomAppBarLargeTextTest`,
`HomeNavigationRailTest`, `ViewerControlsTest`.

## 4. Space, size and shape

- **Tokens** (`ComiquetaDimen`, `Dimen.kt`): padding 4, 8, 12 and 16 dp; spacers 8
  and 16; `bottomAppBarIconSize` 20; `inputHeight` 40, used only by the reader's edge-gesture exclusion. A single
  layout may write a plain `dp` value ([COMPOSE_RULES.md](../rules/COMPOSE_RULES.md) section 7).
- **No scaling by screen size** (principle 5). Kept by `ThumbnailNavBarSizeTest`.
- **Side margins and the widest each kind of content gets:** [KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rule 4.
- **Corners:** comic cards 8 dp (`ComicCardShape`); the cover in a list row and a thumbnail 4 dp; the top of the scan
  strip 12 dp; round buttons and grounds over a cover are circles; everything else is Material's.
- **The Home bar's shape** (`ComiquetaShapes.bottomBarShape`): [KI-06](KI-06-HOME-BOTTOM-BAR.md).
- **Touch:** 48 x 48 dp at least (section 14).

## 5. Icons, covers and the mark

- **Icons** are Material's: filled for the destination shown and for most actions, outlined for a destination not
  shown, Home's two top actions, the search box and the empty states. The app draws `ic_grid`, `ic_list` and
  `ic_placeholder_comic` itself. 24 dp, 20 in the Home bar, 18 in a segmented control.
- **A label:** an icon-only control has a screen-reader name; a destination has its icon and its name.
- **A cover** is whole, never cropped, with its title under it. A comic with no art shows `ic_placeholder_comic`
  (`ComicArt`). The ground behind a cover and the cell, row and shelf sizes:
  [KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rules 9 and 10.
- **Marks on a cover** stand on `coverScrim`, so that no art hides them: a 4 dp progress bar, or a tick when read, and
  the menu button. What counts as read: [KI-08](KI-08-READING-PROGRESS.md). Kept by `ComicCoverImageTest`,
  `ComicMenuContrastTest`.
- **Thumbnails** are 80 x 104 dp (`ThumbnailNavBarSizeTest`).
- **Launcher icon:** adaptive, with a monochrome layer, on #1B1B1B. The splash screen uses the same mark and colour.

## 6. The screen's frame

- Every screen is a `Scaffold` with a top bar: a title and Back. **Home** has its own bars instead, and the **reader**
  has bars over the page that come and go. Home's title bar is on `background` and the other screens' bars are on
  `surface`: the owner chose to keep both.
- **Home** in a window upright: a title bar with Statistics and Settings, and the bottom bar with its cut-out. Wider
  than tall: a rail and one row on top ([KI-06](KI-06-HOME-BOTTOM-BAR.md)). The bar is not redesigned: the owner's
  decision, its shape unchanged in every upright window.
- **Add folder** is the round button in the bar's cut-out, or at the head of the rail.
- **The ad banner** is on Home only, at the foot, behind the consent gate ([KI-06](KI-06-HOME-BOTTOM-BAR.md) rules 5
  and 12). Kept by `HomeScreenAdBannerTest`, `BannerAdViewSizeTest`.
- **System bars:** drawn edge to edge; their icons follow the theme, and are light in the reader; the system's scrim
  under the navigation bar is off. The window's own ground is the theme's `background`.

## 7. Window sizes

- One model decides width, height, landscape and fold for every screen: [KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rules 1-3.
- Home's grid, Statistics' columns, the category sheet or dialog, Settings beside Categories and what a fold does are
  rules 5, 8-10, 13-18 there; the reader's rows and page pairs are [KI-12](KI-12-READER-CONTROLS.md) rules 10-14.
- A new screen takes `LocalWindowLayout`, keeps to its readable width and never reads the device's size or orientation.

## 8. Components

Shared pieces of `core/ui/widgets`. Use these before writing another; a piece goes there when two modules need it.

| Component | Use it for | Not for | States | Preview |
|---|---|---|---|---|
| `ConfirmDialog` with a `ConfirmQuestion` | a question before what cannot be undone | what can be done again | normal, dangerous (`error` button) | `ConfirmDialogPreview` |
| `LoadingState` | the first load of an area | reloading what is already shown | one | `LoadingStatePreview` |
| `EmptyState` | nothing to show: icon, title, one sentence | a failure | with or without a button | `EmptyStatePreview` |
| `ErrorState` | a load that failed, with Retry | a field's error | one | `ErrorStatePreview` |
| `StateAction` | the button of an empty or error view | - | - | in the above |
| `ReadableWidth`, `ReadableWidths` | holding content to its widest | - | - | `ReadableWidthPreview` |

The three state views are in `StateViews.kt`. Kept by `ConfirmDialogTest`, `StateViewsTest`. The rest of `core/ui`: `BounceGuard` and `ActionGuard`
([KI-09](KI-09-SINGLE-ACTIVATION.md)), `PageTurnSound` ([KI-12](KI-12-READER-CONTROLS.md) rule 17), `ReadingMode.label`
(one name per mode, in Settings and in the reader's menu) and `folderLabel` (a folder by its name and place, never its
address). `extensions/`, `hiltActivityViewModel` and `PreviewArt` (the covers a preview draws) hold no design
decision.

**Choices among Material's controls:** two or three exclusive choices shown at once are segments (list or grid, theme);
four with a sentence each are radio rows (reading mode); on or off is one switch row
([KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rule 19); categories on Home are filter chips; a message is a snackbar.

**Previews:** `ScreenPreview` with the `Comiqueta...Previews` annotations (`core/ui/preview/ScreenPreviews.kt`), by
[PREVIEW_STANDARD.md](../rules/PREVIEW_STANDARD.md).

## 9. States and messages

- **Loading, empty, nothing found, error** each have their own view. A view with nothing says what it would show, per
  tab; only an empty library offers "Add folder"; a search or category with no result says so.
- **A load that fails** with nothing on screen fills the area with its message and Retry. With content already there, a
  snackbar with Retry stays until it is used or dismissed (`LoadFailureMessage`). Kept by `HomeMessagesTest`.
- **A scan** is a strip at the foot of Home ([KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rule 12): success leaves by itself,
  failure says why and waits. Kept by `HomeScanStripTest`, `ScanBannerResultTest`.
- **Messages are snackbars**, one short sentence of what happened, in the app's own words: an error's number and a
  library's text go to the log. One that comes after its screen has gone, as the consent form's failure can, is a toast.
  A change seen on screen (the preload count) has no message.
- **A refused permission blocks nothing.** Settings shows "Not allowed yet", a line at the top leads to it, and after a
  refusal for good the button opens the system's settings.
- **The reader:** a comic that does not open fills the screen with why, Retry and Back; a page that does not load says
  so in its own half, with Retry ([KI-07](KI-07-COMIC-ARCHIVE-READER.md)).

## 10. Behaviour

- **Taps:** navigation and menus behind a `BounceGuard`, writes and scans behind an `ActionGuard`
  ([KI-09](KI-09-SINGLE-ACTIVATION.md)).
- **Asked first:** remove a folder, clear the library (dangerous), scan again, delete a category. Cancel costs nothing.
- **A field's error** is under the field, in `error`. The keyboard's Done is Save, and Save is off while the field is
  blank or saving. A category name may not be empty, "All" or one already used. Kept by
  `CategoriesViewModelReservedNameTest`, `CategoriesViewModelTakenNameTest`.
- **Back** leaves one screen. On the first screen it leaves the app, with the system's predictive animation. Beside
  Settings, Categories has no Back of its own. Kept by `ComiquetaRootBackTest`.
- **Returning:** "Return to Where You Left Off" is on until turned off, and acts only after Android closed the app in
  the background (`LastScreen.kt`). Kept by `LastScreenTest`, `MainActivityReturnTest`.
- **A turn or a resize keeps the place:** the list, the page, the reader's bars and an open question stay.

## 11. Each screen

### Home

- **For:** finding a comic and going on reading.
- **Order:** search box; the shelves "Latest comics" and "Your favorites"; category chips ("All" first); a section
  header with the list or grid control; the comics. One grid holds all of it (`ComicsContent`).
- **Folded like a book** (the owner's choice): "Latest comics" and the search box before the fold, "Your favorites"
  after it, so that no cover and no box lies across it ([KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rules 9 and 11). Where
  the title and the search box cannot both stand before the fold, the search box stays. What the list says in place of
  its comics and the scan strip keep before the fold too; the ad stays where it is. Kept by `HomeBookFoldTest`,
  `HomeBookFoldLargeTextTest`.
- **Destinations:** Home, Read (finished), New (added in the last 7 days), Favorites.
- **Gestures:** a tap opens; holding, or the menu button, offers favourite and category.
- **Defaults:** list view; sections open. **No pull to refresh:** it would start a long library scan, which has its own
  button.
- **Search:** [KI-10](KI-10-LIBRARY-SEARCH.md).

### Statistics

Read only: totals, formats with their share, the last scan, top authors, as cards. Each label is read with its figure.
Loading, empty and error states. Columns: [KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rule 5.

### Settings

- **Order:** folders, reader, appearance, app start, categories, library data, permissions, privacy
  ([KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rule 16). Each section is a card with a heading.
- **Defaults:** theme System; one page preloaded each way, 0 to 5 (`MAX_PRELOAD_PAGES`); return to where you left off
  on; reading mode, matched edges and page sound as [KI-12](KI-12-READER-CONTROLS.md) rules 11, 16 and 17; privacy in
  section 15.
- **Kept by** `SettingsScreenOrderTest`, `SettingsRowGuardTest`, `SettingsScreenContrastTest`.

### Categories

A list of the reader's own categories, each with edit and delete buttons that name it ("All" is built in and is not
listed). A round button adds; an empty list offers "Create category"; delete asks and says that the comics stay
([KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rule 15). Kept by `CategoriesScreenLookTest`, `CategoriesScreenActionsTest`,
`CategoryDeleteQuestionTest`.

## 12. The reader

- **Tap zones** (`CurlPages`): the 30 % on the side the comic is read from goes back, the 30 % on the other side forward,
  the middle shows or hides the bars. Kept by `CurlPagesDirectionTest`.
- **Reading direction:** right to left turns round the page curl, the tap zones, two pages, the slider and the thumbnails,
  and nothing that is drawn on them ([KI-12](KI-12-READER-CONTROLS.md) rule 18).
- **Zoom:** pinch, up to 5 times (`MAX_PAGE_SCALE`); one finger moves a zoomed page, within its borders
  ([KI-01](KI-01-VIEWER-PINCH-ZOOM-FIX.md), [KI-02](KI-02-VIEWER-PINCH-ZOOM-NAN-FIX.md)). Kept by `PageTransformTest`.
- **Turning:** a page curl; a webtoon scrolls.
- **Bars, title, slider, thumbnails, reading modes, edges, sound, screen kept on, snackbars, tabletop:**
  [KI-12](KI-12-READER-CONTROLS.md).
- **Where a comic resumes and when it counts as read:** [KI-08](KI-08-READING-PROGRESS.md).
- **Pages and their failures:** [KI-07](KI-07-COMIC-ARCHIVE-READER.md).

## 13. Words

- **Languages:** English, Portuguese (Brazil), Spanish and German; every one declares every key
  ([UI_RULES.md](../rules/UI_RULES.md) section 10).
- **Case:** titles, labels and buttons are in sentence case ("Add folder"); German keeps the capitals of its nouns. The
  back arrow is read as "Back" on every screen.
- **Tone:** short plain sentences that say what happened and what to do. Buttons are verbs: Delete, Remove folder, Clear
  library, Scan again, Retry. No technical text and no file address in a message.
- **Names:** Home, Read, New, Favorites; Statistics, Settings, Categories; the modes Page, Two pages, Automatic and
  Webtoon. American spelling. A comic with no title is "Unknown Title".
- **Errors:** "This comic could not be opened. Check that its file is still on the device or card." says what to check;
  several older ones only say "Error loading ...".

## 14. Accessibility and motion

- **Touch** is 48 x 48 dp at least ([COMPOSE_RULES.md](../rules/COMPOSE_RULES.md) section 11).
- **Screen reader:** every icon-only control has a name; a button in a list names its item ("Edit category Manga",
  "Options for ..."); a switch row is one stop with its state. Kept by `SettingsSwitchRowTest`.
- **Never colour alone:** the destination shown is filled and bold; *read* is a tick with its own name; the thumbnail
  of a page on screen has a ring and says "selected"; a permission's state is written; a chosen chip is ticked.
- **Contrast:** 4.5:1 for text, 3:1 for outlines and controls (section 2).
- **Motion:** screens cross-fade in 300 ms (`TWEEN_DURATION`); the reader's bars and the scan strip slide or fade in and
  out; a page curls. The app adds no other transition; Material's sheets, menus and dialogs move as it draws them.

## 15. Privacy and ads on screen

| Choice, in Settings | Until chosen | What it sends | Kept by |
|---|---|---|---|
| Send Crash Reports | on | what went wrong and the kind of device; turning it off deletes the unsent | `CrashReportsTest` |
| Share Usage Data | off | use and speed, no titles or pages | `UsageDataTest` |
| Help Improve the App | off | screen recordings, which can show titles and pages; never started until allowed | `SessionRecordingTest` |
| Privacy Settings (ads) | shown only where the consent form is required | the consent answer | `AdConsentGateTest`, `AdConsentTest` |

The banner is Home's only ad; the other formats in `feature-ads` are used by no screen. No ad is asked for until the
consent gate is open.

## 16. Decided against, and open points

**Decided against:** pull to refresh; scaling by screen size; a confirmation for what can be done again.

**Written as a rule and not followed:** [COMPOSE_RULES.md](../rules/COMPOSE_RULES.md) section 17 asks for shimmer
skeletons, an inline error banner and three transitions (fadeThrough, sharedAxisX, containerTransform). The app has a
spinner, an error view in the page and one cross-fade.

**Chosen and not finished:** right-to-left (manga) reading. A comic can hold its own direction, its `ComicInfo.xml` is read
for one and there is a default (`ReadingDirection`); the reader draws by it, and nothing on screen sets one.

## 17. How to change it

- **A colour:** add its tone to `Tones.kt`, set it in both schemes of `Color.kt` (or in `ReaderColors`), add its pair to
  the contrast test, then update section 2.
- **A component:** in `core/ui/widgets` once two modules need it, with a preview and a test; add its row to section 8.
- **A screen:** a `Screen` key and its `NavDisplay` entry; a `Scaffold` with a top bar; the four states; the window from
  `LocalWindowLayout`; strings in four languages; previews; tests; its part of section 11.
- **Tests that must pass:** `./gradlew detekt ktlintCheck`, `lint`, `test`.

## Validation

- [ ] Every value here equals the code: `ComiquetaColorSchemeContrastTest`, `ReaderColorsContrastTest`
- [ ] Every file, symbol, test and link named here exists
- [ ] A new screen can be drawn from this document and the items it links to
