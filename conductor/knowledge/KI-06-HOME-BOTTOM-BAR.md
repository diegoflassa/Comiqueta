# KI-06: Home Bottom Bar Proportional Geometry, and the Rail That Replaces It Sideways

**Scope:** Home bottom bar, circular add-folder action, and cutout — `feature-home` widgets and `core` theme shape; the
navigation rail and the one-row top bar of a window wider than tall
**Last verified:** 2027-01-01
**Reflects code:** `b12b9b1` (2026-12-17)

## Problem

The Home bar must keep the 360 × 56 design proportions at every window width, at the size it has with the window held upright. A scale taken from the window's height or area deforms the bar on windows of equal width and different height (tablets included), squeezes the cutout and leaves the plus button out of its notch.

## Root Cause / Rules

1. Body width `W` is the bar's local max width in dp, taken from Compose constraints before horizontal safe-area padding. Split-screen `W` is the app window, not the display. The upright width `U` is the smaller of `W` and the window's shorter side, so a window on its side gives the bar the size it has upright.
2. Scale `s = U / 360`. Body height is `56 * s`. Circle diameter `D = 52 * s`, center X is `W / 2`, center Y is `12 * s` from the body top, protrusion is `14 * s`. Occupied height is body + protrusion. `D` and center Y stay provisional until a vector or visual calibration replaces them; changing them updates tokens and tests together.
3. One uniform `s` applies to X and Y. The window's shorter side is the one window measure in it: do not size this geometry by window height as such, by the window's area or by device-name branches. The app has no global scaling of `dp` or `sp`.
4. The background path reuses the original 360-wide curve (cutout from 131.79 to 228.84, source body ~55.7), extends the flat bottom to 56, and takes its scale from the body's height. `ComiquetaShapes.bottomBarShape` is that path, centred: the bar is full window width, and in a window wider than `U` only its flat ends grow while the cut-out keeps its size. The destinations share the room on each side of the cut-out.
5. `HomeBottomAppBar` owns the background and the circular action. There is no separate Scaffold FAB, `2.2f` offset, or preview-only FAB. Banner height and system insets are not part of `s`. The Scaffold `bottomBar` slot consumes the occupied height once; list tail spacers do not add another whole bar. The app draws edge to edge: under the body the bar adds a strip of its own colour, as tall as the navigation bar inset, and `MainActivity` turns the system's scrim off. The ad banner shows below the Scaffold when an ad unit is set and the consent gate is open (`HomeScreenContent` reads `LocalAdConsentState`); then the banner takes that inset and `HomeScreenContent` consumes it for the bar. The banner is as tall as the adaptive ad it asks for (`BannerAdView` sets no height), and the Scaffold gets what is left.
6. Navigation labels use bar-local `sp * s` once and still honor Android `fontScale`; where the widest name would no longer fit its place on one line, all four shrink together until it does, and never grow past what was asked (`FittedNavLabel.kt`, measured bold). Hardcoded `contentDescription`s are forbidden; destinations use the existing `bottom_nav_*` strings. The four are Home, Read (the comics read to the end), New (added in the last 7 days) and Favorites; with no comic, all but Home say what they show and offer no folder (`EmptyStateContent`).
7. Add-folder is a lifecycle-bound guard - `HomeViewModel`'s core `ActionGuard` (KI-09): claim with compare-and-set, hold through the picker, release on select or cancel. Destination taps use the core `BounceGuard`, with the same 350 ms window the former inline lock had.
8. Colours are roles of the scheme, read directly. The body, the strip under the system's navigation and the ad's place are `surfaceContainerHighest`: on `surface` the bar was 1.03:1 against the page and the cut-out vanished. The destination shown is `primary` with a filled icon and a bold label, so it is not told by colour alone; the others are `onSurfaceVariant`; the round button is `primary`. `ComiquetaColorSchemeContrastTest` (`:core`) measures them in both schemes.

9. **A window wider than tall has no bar** (`WindowLayout.isLandscape`, KI-11; equal sides keep it). With the title bar it took most of a phone held sideways, and no comic showed. `HomeNavigationRail` holds the same four destinations and the same button on the start side, and `HomeTopBar` holds the title, the search box and the two actions in one row. Both forms draw `HomeDestination.entries` and `AddFolderButton`, so they cannot differ in what they offer, and use the same test tags. The bar's geometry keeps its landscape case, which only a bar drawn by itself reaches.
10. **The rail** is Material's `NavigationRail` in the bar's own colour, with `BottomNavItem`s 80 dp wide and 56 dp high or more. The button stays at the head; the destinations scroll under it when they do not fit, and the rail widens for a large font. It keeps clear of the system bars and of a camera on its side (`NavigationRailDefaults.windowInsets`), and the page beside it consumes that side. It is read before the page: each is a traversal group.
11. **The page has one place in the composition in both forms**: `HomeScreenContent` is one `Row`, with or without the rail, and the grid keeps the search box's item, empty, while the box is on top. Without either, what is saved on a turn is not found, or the list comes back one comic off. The tab, the search and the category are the ViewModel's and survive by themselves.
12. **The banner beside the rail** stays at the foot of the page behind the same gate. `BannerAdView` asks for an ad as wide as the room it is given, never the window's width: AdMob shows no ad wider than its slot.

## Fix / Implementation

| File | Role |
|---|---|
| `feature-home/.../ui/widgets/HomeBottomBarGeometry.kt` | Scalar contract from `W` and the window's shorter side |
| `feature-home/.../ui/widgets/HomeBottomAppBar.kt` | Full-width bar + circular action |
| `feature-home/.../ui/widgets/FittedNavLabel.kt` | The bar's label size at a large font |
| `feature-home/.../ui/widgets/HomeNavigationRail.kt` | The rail of a window wider than tall |
| `feature-home/.../ui/widgets/HomeDestination.kt` | The four destinations, for the bar and the rail |
| `feature-home/.../ui/widgets/AddFolderButton.kt` | The circular action, for both |
| `feature-home/.../ui/widgets/HomeTopBar.kt` | Title and actions, and the search box between them in a window wider than tall |
| `feature-ads/.../BannerAdView.kt` | The banner, as wide as its room |
| `feature-home/.../ui/widgets/HomeBottomAppBarTestTags.kt` | The bar's test tags |
| `core/.../theme/Shapes.kt` | `bottomBarShape`: the 360 × 56 design centred, its flat ends stretched |
| `feature-home/.../ui/home/HomeScreen.kt` | Route and state collection |
| `feature-home/.../ui/home/HomeScreenWiring.kt` | Launchers and effects |
| `feature-home/.../ui/home/HomeScreenContent.kt` | The layout the app, the previews and `HomeScreenTest` all draw |
| `feature-home/.../ui/home/HomeScreenPreviews.kt` | The screen's `@Preview`s with comics, and their sample data |
| `feature-home/.../ui/home/HomeScreenStatePreviews.kt` | The loading, empty and scan `@Preview`s |
| `feature-home/.../ui/home/PreviewPagingItems.kt` | Paged items over a plain list, for previews and tests |
| `feature-home/.../ui/widgets/ComicsContent.kt` | Runtime list/grid |
| `feature-home/.../ui/home/HomeViewModel.kt` | In-memory add-folder claim/release (`addFolderGuard`) |
| `feature-home/.../ui/widgets/BottomNavItem.kt` | A destination tap behind its `BounceGuard`, and how the one shown differs |

Expected body heights in an upright window: 320 → 49.778; 360 → 56; 411 → 63.933; 600 → 93.333; 800 → 124.444. A 960 × 411 window gives 63.933, as 411 upright does.

## Validation

- [x] JVM `HomeBottomBarGeometryTest` — scalars at 320/360/411/600/800 and in a window wider than it is tall (`:feature-home:testDebugUnitTest`)
- [x] JVM `HomeBottomAppBarLandscapeTest` — 960 × 411 and 1280 × 800 have the rail and no bar, 800 × 800 and 800 × 1280 the bar and no rail; `BottomBarShapeTest` (`:core`) — the cut-out keeps its size and stays centred in a wider bar
- [x] JVM `HomeBottomAppBarLargeTextTest` — at a 2x font the four names stay on one line at 360 and 411 dp, in German and on a tablet; at 1x they keep their size
- [x] JVM `HomeNavigationRailTest` — one tab per tap, the button and its guard, reading order, a 280 dp tall window, 200 % text, a camera on its side, the one row on top; `HomeScreenLandscapeTest` — a whole row of covers at 960 × 411 before anything is scrolled; `HomeScreenListStateTest` — the tab, the search and the place in the list after turning there and back
- [x] Instrumented `HomeBottomAppBarTest` — all six geometry tests green on Moto G100 (`0075942121`, Android 12)
- [x] Instrumented `HomeScreenTest` — one integrated action, 56 dp body at 360 (same device)
- [x] `HomeViewModelTest` add-folder guard — second click ignored until cancel
- [ ] Pixel-perfect silhouette still needs original vector or visual approval; D/center Y remain raster-provisional
- [ ] Extremely narrow windows where five non-overlapping 48 dp targets cannot fit are unsupported until a design decision
- [x] Moto G100, 2026-12-17: intact above three-button navigation, in split screen (a 411 × 486 dp window) and with
      the display overridden to 800 × 1280 dp (about 124 dp tall) and to 360 × 640 dp
- [ ] Never seen on tablet hardware; the tablet figure above is a display override on a phone
- [x] Moto G100, 2027-01-01: the rail and the one-row top bar, with comics in sight, on a display set wider than tall
