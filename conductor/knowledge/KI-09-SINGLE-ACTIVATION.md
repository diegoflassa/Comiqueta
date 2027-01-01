# KI-09: Single Activation - the Core Guards and Every Screen's Controls

**Scope:** `core/.../core/ui/guard/` (`BounceGuard`, `ActionGuard`) and the tappable controls of every screen - the
viewer, Home, Statistics, Settings and Categories
**Last verified:** 2027-01-01
**Reflects code:** `14fce4a`, which carried §19 to Home, Statistics, Settings and Categories, with rule 8 as of the
commit after `f46d8a9` (the Settings question held in the screen's state) and the Categories part of rules 9 and 10 as of
the commit after `f60526c`, and the Settings parts of rules 8 and 10 as of the commit after `dfd9d8a`

## Problem

UI_RULES §19 asks every control to fire its action once per deliberate activation. Until the core guards came in each
screen had to build its own: Home had an inline bounce lock in `BottomNavItem` and a ViewModel claim in
`HomeAddFolderGuard`, and the other screens had nothing. A double tap on a back arrow - or the arrow and the system back
together - popped two screens, a double tap on "Set as cover" wrote the cover twice, and on Settings and Categories a
double tap could remove a folder, clear the library, save a category or delete one twice.

## Root Cause / Rules

1. **Two guards, picked by the shape of the action (§19's table), both in `core/ui/guard/`.**
   - `BounceGuard` is for an action that completes synchronously - navigation, opening a menu or a dialog, a toggle.
     `run` executes the first activation and locks; an activation while locked is dropped. `rememberBounceGuard(name)`
     keeps one for the composition and unlocks it `BOUNCE_WINDOW_MILLIS` (350 ms) after each activation.
   - `ActionGuard` is for an action with an outcome - a write. The ViewModel holds it, claims it by compare-and-set
     before anything suspends, and releases it by compare-and-set in a `finally`. It is in memory only (§19.7).
   The shared views of KI-11 carry their own `BounceGuard`, named by the caller: Retry, an empty view's button and a
   confirmation's verb.
2. **The phase drives `enabled` (§19.3).** A control behind a `BounceGuard` reads `!guard.isLocked`; a control behind
   an `ActionGuard` reads a flag the ViewModel mirrors into its UI state.
3. **Both edges are logged at `logI`, which survives release (§19.9, LOGGING_RULES §8.6).** `BounceGuard` logs
   `<name> bounce claimed`, `... blocked` and `... released` itself, with the caller's filter carried in `name`
   (KI-04). `ActionGuard` returns whether a call changed it, and the caller logs the edge under its own filter: Home,
   Settings and Categories log `<action> claimed`, `<action> blocked` and `<action> released` under
   `[Comiqueta][Home]`, `[Comiqueta][Settings]` and `[Comiqueta][Categories]`. A release of a guard nobody took logs
   nothing.
4. **Back is one action per screen.** On the viewer, Statistics, Settings and Categories the top bar's arrow and the
   system back share one `BounceGuard` (§19.6). Statistics and Categories had no `BackHandler` of their own, so the
   system back went straight to `MainActivity`'s and was never guarded; each has one now. The `BackHandler` stays
   enabled while the guard is locked: disabled, the press would fall through to the app's handler and pop a second
   screen, so the guard drops it instead. A screen reached after start-up registers its handler after the app's, so the
   screen's answers first - and so does the screen composed in the first frame after the Activity is recreated (a
   rotation, a theme or a locale change), which `ComiquetaRootBackTest` pins on the real root (`ComiquetaRoot`, which
   `MainActivity` composes) and the app's `NavDisplay`. The app's handler is off on the first screen, so the system back
   there leaves the app; it used to catch that press and emit a message nothing showed, so back on Home did nothing.
   Side by side with Settings ([KI-11](KI-11-ADAPTIVE-LAYOUTS.md) rule 17) Categories has no arrow and its `BackHandler`
   is off: Settings' guard answers for both, and `goBack` leaves the last screen opened, which is Categories. With a guard
   each, the arrow and the system back in one gesture would leave both screens. The side-by-side scene has a back handler
   of its own, which stays off while `rememberSettingsPanes` keeps the library's default `backNavigationBehavior`: with
   `PopLatest` it would answer above Settings, unguarded, in a window that widened with Settings already open.
5. **The viewer.** The overflow menu opens behind its own `BounceGuard`. "Set as cover" is guarded in `ViewerViewModel`
   by an `ActionGuard`, mirrored into `ViewerUIState.isSettingCover`, which disables the menu item while a cover is
   written. The write is `ReplaceComicCoverUseCase` (`viewer/data/`): off the main thread, the new file written and
   recorded before the old one is deleted, so leaving the viewer mid-write or a failed write keeps a cover that exists.
6. **Home.** Statistics and Settings in the top bar each have a `BounceGuard`, as do the scan strip's fold button
   and every bottom-bar item (the former inline lock, same window). A section header's row and its arrow are one toggle
   and share one. Opening a comic is one action whichever comic is tapped - list, grid or either of Home's shelves - so
   `ComicsContent` holds one guard for all of them and `ComicListItem`, `ComicCoverItem` and `HorizontalComicsRow` take
   `enabled` from it. Add folder is `HomeViewModel`'s `ActionGuard` (the former `HomeAddFolderGuard`, deleted), held
   from the tap through the permission hand-over and the picker until a folder is saved, the picker is cancelled or the
   permission is refused, and mirrored into `isAddFolderInFlight`; the add FAB's early return on that flag is its
   `enabled`, because the M3 FAB has none.
7. **Statistics.** Only back, as rule 4.
8. **Settings.** `SettingsViewModel` holds a `GuardedFlag` (an `ActionGuard` with its state flag) for Add folder and
   one for clearing the library, mirrored into `isAddFolderInFlight` and `isClearingLibrary`. Add folder is held until the picker answers: a folder saved, or
   `SettingsIntent.FolderPickerCancelled`, which the screen sends when the picker returns nothing. Removing a folder and
   a rescan have no ViewModel guard - each returns at once without suspending, so a guard would be given back before a
   second tap could reach it. Both are held by the question instead. It is state (`SettingsUIState.pendingConfirmation`,
   kept in the `SavedStateHandle`, so it outlives rotation and process death), and `SettingsIntent.ConfirmPending`
   takes it atomically (`ConfirmationHolder`) before acting, so a second Confirm finds nothing to do (rule 10). The remove buttons, which open that question, share
   one `BounceGuard`. The controls repeated on every row - opening a folder, removing one, Grant, App settings - share one guard per
   action, created in `SettingsList.kt` because a `LazyListScope` section cannot remember one. Manage
   categories and the privacy card each have one, and each on-off setting has one: its row is its switch, one control
   (KI-11 rule 19).
9. **Categories.** `CategoriesViewModel` holds `saveGuard` and `deleteGuard` - one action whether a category is deleted
   by itself or by id - mirrored into `isSaving` and `isDeleting`; Save and every delete button read them. The keyboard's Done
   is a second way to Save, off when the button is and held by the same guard. The delete runs from
   the question's Delete button (`ConfirmDialog`, with a `BounceGuard` of its own), which closes the question as it claims
   the guard. Closing the
   dialog, by Cancel, a tap outside or a save, closes it and stays on the list. It used to leave the screen as well, so
   adding two categories took two trips through Settings. While a name is written, Save and Cancel are off and
   `DismissDialog` is ignored, so Back and a tap outside wait for the write.
10. **Declared exemptions (§19, "an exemption is opt-in and declared in a comment at the control").** Each carries its
    reason at the control:
    - Viewer: the paged tap zones (a second tap is a second page), the centre and webtoon taps (show or hide the bars
      on every tap), a thumbnail (a repeat lands where the first did), the page slider (a release goes to its page, and a
      second release there asks for nothing), a reading mode in the menu (it is set, not switched), a failed page's Retry (the first tap takes the page out of the failed ones),
      the error text (clearing it is idempotent).
    - Home: the scan result's OK (idempotent, and it leaves with the result), the search field (accumulates) and its
      clear button (clearing an empty box changes nothing), the category chips (picking one again re-reads the same
      list), the list and grid segments (each does nothing when its mode is already current), a comic's menu button and
      long press (the menu then covers what opened it), the category choice and its Close (the first choice takes the
      comic waiting in the ViewModel, so a second finds none).
    - Settings: a reading mode (picking the one in use saves nothing), the dialog's Confirm (the first one takes the pending question, so a second does nothing -
      `SettingsScreenGuardTest` pins it) and its Cancel (idempotent, and it leaves with the dialog), the Clear and
      Rescan entries (asking again shows the same confirmation; Clear is off while a clear runs), the preload stepper
      (accumulates, the view model counting each tap from the value the one before it saved, and each end turns its own
      button off), the line that says a permission is not allowed (it only scrolls) and the line that opens the allowed
      permissions (opening and closing commits nothing).
    - Categories: the add button, the edit icon and the bin (each opens the same dialog again), the name field
      (accumulates), the Cancel of both dialogs. Retry after a failed load and the empty list's button are those of the shared
      state views, each behind a `BounceGuard`.

## Fix / Implementation

| File | Role |
|---|---|
| `core/.../core/ui/guard/BounceGuard.kt` | `BounceGuard`, `rememberBounceGuard`, `BOUNCE_WINDOW_MILLIS` |
| `core/.../core/ui/guard/ActionGuard.kt` | The compare-and-set claim for an action with an outcome |
| `feature-viewer/.../viewer/ui/ViewerScreen.kt` | The shared back guard |
| `feature-viewer/.../viewer/ui/components/ReaderMenu.kt` | The overflow guard, the reading modes' exemption, Set as cover's `enabled` |
| `feature-viewer/.../viewer/ui/components/CurlPages.kt`, `ViewerBody.kt` | The tap-zone and error-text exemptions |
| `feature-viewer/.../viewer/ui/ViewerViewModel.kt` | `setAsCoverGuard`, claimed in `handleSetAsCover`, released in its `finally` |
| `feature-viewer/.../viewer/ui/ViewerUIState.kt` | `isSettingCover` |
| `feature-viewer/.../viewer/ui/components/PageSlider.kt` | The slider's exemption |
| `feature-viewer/.../viewer/ui/components/PageArtwork.kt`, `viewer/ui/PageLoader.kt` | Retry's exemption, and what makes a second tap nothing |
| `feature-viewer/.../viewer/ui/components/ThumbnailNavBar.kt`, `WebtoonContent.kt` | The thumbnail and webtoon exemptions |
| `feature-home/.../home/ui/home/HomeViewModel.kt` | `addFolderGuard`, released on a saved folder, a cancelled picker or a refused permission |
| `feature-home/.../home/ui/widgets/HomeTopBar.kt` | The Statistics and Settings guards |
| `feature-home/.../home/ui/widgets/ScanBanner.kt` | The scan strip's fold guard; the scan result's exemption |
| `feature-home/.../home/ui/widgets/ComicsContent.kt` | The one open-comic guard for the list, the grid and both shelves |
| `feature-home/.../home/ui/widgets/ComicSearchField.kt` | The search field's and its clear button's exemptions |
| `feature-home/.../home/ui/widgets/EmptyStateContent.kt`, `NoResultsContent.kt` | The guards of the empty and no-result buttons, which the shared state view applies |
| `feature-home/.../home/ui/widgets/ComicListItem.kt`, `ComicCoverItem.kt`, `HorizontalComicsRow.kt` | `enabled` / `itemsEnabled`, read from the open-comic guard |
| `feature-home/.../home/ui/widgets/SectionHeader.kt` | The toggle guard shared by the row and the arrow |
| `feature-home/.../home/ui/widgets/ViewModeToggle.kt` | The view-mode exemption |
| `feature-home/.../home/ui/widgets/BottomNavItem.kt` | The `BounceGuard` of a destination, in the bottom bar and in the rail |
| `feature-home/.../home/ui/widgets/CategoriesSection.kt` | The category chips' exemption |
| `feature-home/.../home/ui/stats/StatisticsScreen.kt` | The back guard and its `BackHandler` |
| `feature-settings/.../settings/ui/SettingsViewModel.kt` | `addingFolder` and `clearingLibrary`, the two `GuardedFlag`s of `GuardedFlag.kt`; why removing a folder and a rescan have none |
| `app/.../ComiquetaRoot.kt` | The app's own back, off on the first screen and answering only on a screen with no back of its own |
| `feature-settings/.../settings/ui/SettingsScreen.kt` | The back guard |
| `feature-settings/.../settings/ui/SettingsList.kt` | The row guards it hands to the sections, and the attention line's exemption |
| `feature-settings/.../settings/ui/SettingsScreenWiring.kt` | `FolderPickerCancelled` |
| `feature-settings/.../settings/ui/components/SettingsConfirmation.kt` | Confirm's and Cancel's exemptions |
| `feature-settings/.../settings/ui/components/*.kt` | The add / remove / open-folder controls, Grant and App settings, the category and privacy cards, the viewer-setting guards, the exemptions |
| `feature-categories/.../categories/ui/CategoriesViewModel.kt` | `saveGuard`, `deleteGuard`; `DismissDialog` and a save no longer leave the screen |
| `feature-categories/.../categories/ui/CategoriesScreen.kt` | The back guard and its `BackHandler`, both off beside Settings; the add button's exemption |
| `feature-categories/.../categories/ui/components/CategoriesContent.kt` | The delete buttons' `enabled`, the edit icon's exemption, the guard names of Retry and Create category |
| `feature-categories/.../categories/ui/components/CategoryEditDialog.kt` | Save's `enabled`, for the button and the keyboard's Done, the name field's and Cancel's exemptions |
| `feature-categories/.../categories/ui/components/CategoryDeleteDialog.kt` | The delete question, with the guard name of its Delete |

## Validation

- [x] JVM `BounceGuardTest` - claim, drop and release, and the log line for each edge (`:core:testDebugUnitTest`)
- [x] JVM `ActionGuardTest` - one claim wins until released; each call reports whether it changed the guard
- [x] Robolectric `ViewerViewModelCoverTest` - a double "Set as cover" writes one cover; `isSettingCover` is set
  before the write and cleared after it, and the next request writes again (`:feature-viewer:testDebugUnitTest`)
- [x] Robolectric `ViewerScreenGuardTest` - a double tap on the arrow pops one screen; the arrow is off while locked
  and pops again after the window; the arrow and the system back in one window pop one screen; the menu item is off
  while a cover is written and sends one request when it is not
- [x] JVM `HomeViewModelTest` - Add folder claims the guard and a second click is ignored (`:feature-home:testDebugUnitTest`)
- [x] Robolectric `HomeScreenGuardTest` - Statistics, Settings and the scan strip's fold button each fire once for two quick taps
- [x] Robolectric `HomeWidgetGuardTest` - a section header's row and arrow toggle once; a bottom-bar item navigates
  once; two comics tapped inside one window open one
- [x] Robolectric `StatisticsScreenGuardTest` - a double tap on the arrow, and the arrow with the system back, pop one
  screen
- [x] Robolectric `ComiquetaRootBackTest` - after the Activity is recreated, two quick system backs pop one screen;
  back on a screen with no handler of its own goes back one screen; on the first screen back is left to the system
  (`:app:testDebugUnitTest`)
- [x] Robolectric `SettingsPanesTest` - with Settings and Categories side by side, one arrow, and the arrow with the
  system back, leave one screen; so do two quick system backs after the Activity is recreated
- [x] Robolectric `SettingsViewModelGuardTest` - a second Add folder opens no second picker; cancelling the picker
  gives it back, and so does a picked folder once it is saved; a second confirmed clear reaches its use case once
  (`:feature-settings:testDebugUnitTest`)
- [x] Robolectric `SettingsScreenGuardTest` - back pops one screen either way; Manage categories and the privacy card
  open once; the clear entry is off while clearing; two taps on Confirm start one rescan
- [x] Robolectric `SettingsRowGuardTest` - two folders tapped in one window open one, and two remove buttons ask
  about one; the add button is off until the picker answers; two Grant buttons ask once; App settings opens once; a setting's row and switch change it once
- [x] JVM `CategoriesViewModelGuardTest` - a second Save or delete in flight reaches nothing, by category or by id; the
  dialog closes and the screen stays on Cancel and on a save (`:feature-categories:testDebugUnitTest`)
- [x] Robolectric `CategoriesScreenGuardTest` - back pops one screen either way; Save and every delete button are off
  while their write runs
