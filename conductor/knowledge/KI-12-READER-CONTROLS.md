# KI-12: Reader Controls - the Bars, the Page Slider and the Screen Kept On

**Scope:** `feature-viewer/.../viewer/ui/` - `ViewerScreen.kt`, `components/ReaderLayout.kt`, `ViewerBars.kt`,
`PageSlider.kt`, `ThumbnailNavBar.kt`, and what `ViewerViewModel` does with the bars' visibility
**Last verified:** 2026-12-31
**Reflects code:** `57c19f0`, with the reader controls of the commit after it

## Problem

The reader is one full screen over a page. When the bars show, how a reader moves across a long comic and what the
device does while they read are decided in several files, and each has a condition that is easy to break.

## Root Cause / Rules

1. **The bars show when a comic opens, and the first turn of a page puts them away.** After that only the middle tap
   moves them. A turn is `GoToPage(byTurningThePage = true)` - the curl, or a webtoon scroll the reader started with a
   drag - or the next and previous intents. A page chosen on the bars keeps them up. A comic drawn again after a
   rotation keeps them as they were; one opened again after it was left shows them again.
2. **A scroll the app makes is not a turn.** `WebtoonContent` counts a page as turned by the reader only after a
   `DragInteraction`, so resuming at the saved page leaves the bars up.
3. **The title is one line with an ellipsis.** A screen reader still reads all of it.
4. **The dark surface of each bar reaches under the system bar beside it**, and the content keeps clear of it. A tap on
   a bar's surface does not reach the page. On a wide window the surface spans it and the content stops at 840 dp.
5. **The page slider** stands over the thumbnails with "12 / 180" beside it. Dragging changes the number only, and the
   release sends one `GoToPage`; the thumbnails follow the page, not the finger. In two-page mode a step is a spread and
   the number is the pair. A comic of one step has no slider.
6. **The slider uses the state-based `Slider`**, the only one that takes a track: the track draws no step dots and no
   end mark, while `steps` still gives a screen reader and the keys one stop to a page.
7. **Thumbnails** ring the page being read in white, 2 dp, say "selected" to a screen reader, and are 48 dp wide at
   least.
8. **The screen stays on** while a comic has pages, did not fail to open and the reader is at least started. It is
   let go on leaving, on an open failure and when the reader is no longer in front.
9. **Messages are snackbars in the reader's colours**, above the bottom bar, or clear of the navigation bar when there is
   none.
10. **The window.** Where the height is compact (below 480 dp) the slider and the thumbnails share one row. Half open
    with the hinge across (`Fold.Tabletop`) the page is above the fold and the controls are always shown below it,
    whether or not the top bar is.

## Fix / Implementation

| File | Role |
|---|---|
| `viewer/ui/ViewerScreen.kt` | The tabletop split, the effects that become snackbars |
| `viewer/ui/components/ReaderLayout.kt` | Keep-screen-on, the snackbar host, the foot of the page and the part below a fold |
| `viewer/ui/components/ViewerBars.kt` | Both bars and `ViewerControls` |
| `viewer/ui/components/PageSlider.kt` | The slider and the page number |
| `viewer/ui/components/ThumbnailNavBar.kt` | The thumbnails |
| `viewer/ui/ViewerViewModel.kt` | When the bars are put away (`dispatchLoadPages`) and brought back (`handleLoadComic`) |
| `core/.../core/theme/ReaderColors.kt` | The reader's colours, both themes |

## Validation

- [x] Robolectric `ViewerViewModelBarsTest` - bars up on open, away on the first turn, up after a tap, unchanged by a
  rotation
- [x] Robolectric `ViewerControlsTest` - one page asked for per drag, the two-page range, no slider for one page, the
  title at twice the font size, the screen kept on and let go, a tap on the bar, the snackbar's place, tabletop, one
  row, the navigation bar inset
- [x] Robolectric `WebtoonContentTest` - a drag is a turn by the reader, a scroll by the app is not
- [x] `ReaderColorsContrastTest` - the ring and the rest of the slider's track over both bars
- [ ] On a device: from the first page to the last in one gesture, and the screen stays on while reading
