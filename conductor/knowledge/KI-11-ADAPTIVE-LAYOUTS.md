# KI-11: Adaptive Layouts - One Window Model, and the Shared State and Dialog Views

**Scope:** `core/.../core/ui/adaptive/`, `core/.../core/ui/widgets/`, and every screen that lays itself out by the
window. Statistics is the first one.
**Last verified:** 2026-12-31

## Problem

A screen that lays itself out from the phone's size or orientation is wrong on a tablet, in a resized window and on a
foldable, and screens that each read the window their own way disagree with each other. Screens that each draw their
own loading, error and confirmation views differ too, and some had an error with no way out.

## Root Cause / Rules

1. **One model, `WindowLayout`:** width class, height class, `isLandscape` and the fold. `windowLayoutOf` decides it
   from a size and the fold features; `rememberWindowLayout` only collects them. `ComiquetaRoot` computes it once and
   offers it as `LocalWindowLayout`. A screen takes it as a parameter whose default is that local, so a test or a
   preview hands in any window. Where nothing gives one, it is a portrait phone with no fold.
2. **Width classes start at** 600 (`MEDIUM`), 840 (`EXPANDED`), 1200 (`LARGE`) and 1600 dp (`EXTRA_LARGE`); below 600
   is `COMPACT`. **Height classes start at** 480 (`MEDIUM`) and 900 dp (`EXPANDED`). Landscape is wider than tall,
   from the window and never from how the device is held; equal sides are portrait.
3. **Fold:** a hinge running down the window is `Book` when it separates the window or is half open. A hinge running
   across it is `Tabletop` only when half open. Anything else, and a device with no fold sensor, is `None`: one pane.
4. **Margins and widths:** the side margin is 16 dp, 24 from 600 dp (`WindowLayout.sideMargin`). `ReadableWidth` holds
   content to 640 dp for text and forms, 840 for lists and 1200 for grids and statistics.
5. **Statistics** shows its cards in reading order in rows of one column, two from 600 dp and three from 1200. With a
   `Book` fold it has two, one on each side of the hinge and the side margin clear of it, wherever the hinge is.
6. **State views:** `LoadingState`, `EmptyState` (icon, title, one sentence, an optional button) and `ErrorState` (what
   failed, then Retry). They fill the area given to them and do not scroll by themselves, so that they can sit inside a
   list. **`ConfirmDialog`** is for what cannot be undone: the title asks, the text says the result and scrolls in a
   short window, the button carries the verb, in the error colour when it is dangerous. Their buttons are behind a
   `BounceGuard` named by the caller (KI-09); Cancel is not, being idempotent.
7. **A failed load can be run again.** A screen with Retry cancels the collection before it starts another, so that
   there is never more than one, and a failure never ends the ability to load.

## Affected Files

| File | Role |
|---|---|
| `core/.../core/ui/adaptive/WindowLayout.kt` | The model, the decision and the collecting composable |
| `core/.../core/ui/widgets/ReadableWidth.kt`, `ReadableWidths.kt` | The container and the widest each kind of content gets |
| `core/.../core/ui/widgets/StateViews.kt`, `StateAction.kt` | Loading, empty and error views |
| `core/.../core/ui/widgets/ConfirmDialog.kt`, `ConfirmQuestion.kt` | The confirmation |
| `app/.../ComiquetaRoot.kt` | Provides `LocalWindowLayout` |
| `feature-home/.../ui/widgets/StatisticsContent.kt`, `StatisticsSections.kt` | The columns, the hinge and the cards |
| `feature-home/.../ui/stats/StatisticsViewModel.kt` | Retry |

**Tests:** `WindowLayoutTest` (each boundary and each fold), `RememberWindowLayoutTest` (a fold published to the
running window), `StateViewsTest`, `ConfirmDialogTest`, `StatisticsScreenLayoutTest`, `StatisticsViewModelTest`.
