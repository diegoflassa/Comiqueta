# KI-12: Reader Controls - the Bars, the Page Slider, the Reading Mode and the Screen Kept On

**Scope:** `feature-viewer/.../viewer/ui/` - `ViewerScreen.kt`, `components/ReaderLayout.kt`, `ViewerBars.kt`,
`PageSlider.kt`, `ThumbnailNavBar.kt`, `InReadingDirection.kt`, `CurlPages.kt`, `ReaderMenu.kt`, what `ViewerViewModel`
does with the bars' visibility, and the reading mode: `core/.../domain/model/ReadingMode.kt`, `PageLayout.kt`, `PageArranger.kt`
**Last verified:** 2027-01-01
**Reflects code:** `25cf88d`, with the thumbnail rings and the reading direction of the commits after it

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
   the number is the pair. A comic of one step has no slider. In a right-to-left comic the slider starts at the right
   end. Only the slider is inside `InReadingDirection`: the number stays outside it, because a right-to-left text
   direction draws "12 / 180" as "180 / 12".
6. **The slider uses the state-based `Slider`**, the only one that takes a track: the track draws no step dots and no
   end mark, while `steps` still gives a screen reader and the keys one stop to a page.
7. **Thumbnails** ring the pages on screen in white, both of a spread in the two-page layout, and the strip leads with
   the first of them. The ring is 2 dp, 2 dp clear of the page so that a white page cannot hide it. They say
   "selected" to a screen reader, and are 48 dp wide at least. None is read for a comic that has no pages yet: the view
   model is the activity's, so a reader just opened still draws the bar of the comic left before for a frame.
   The strip runs the way the comic is read, page 1 at the right end of a right-to-left comic. Neither it nor the slider
   follows the direction of the phone's own language.
8. **The screen stays on** while a comic has pages, did not fail to open and the reader is at least started. It is
   let go on leaving, on an open failure and when the reader is no longer in front.
9. **Messages are snackbars in the reader's colours**, above the bottom bar, or clear of the navigation bar when there is
   none.
10. **The window.** Where the height is compact (below 480 dp) the slider and the thumbnails share one row. Half open
    with the hinge across (`Fold.Tabletop`) the page is above the fold and the controls are always shown below it,
    whether or not the top bar is.
11. **One reading mode of four** (`ReadingMode`): one page, two pages, automatic or webtoon. It used to be two switches,
    which could both be on. It is one preference stored by name (`reading_mode`), one page until chosen; a name this
    version does not know reads as one page and is logged. Settings and the reader's menu show and save the same one.
12. **The mode is what is chosen, `PageLayout` is what is drawn.** Only `ReadingMode.layoutIn` goes from one to the other:
    automatic is two pages in a window folded like a book, or wider than tall from 840 dp, and one page in any other. The
    screen tells the view model whether the window has that room (`ViewerIntent.WindowChanged`) before it opens the comic.
13. **A mode chosen in the menu applies at once**, on the page being read and at fit (KI-08 rules 4, 5 and 7).
    `ReadingModeViewModel` only saves it, and the pages follow what is saved: a mode that could not be saved leaves them as
    they were and says so in a snackbar. The comic's direction, chosen there too, works the same way (rule 18).
14. **Two pages meet** in the middle of the window, or stop at the hinge of one folded like a book with nothing drawn on
    it. The first is on the side the comic is read from, and a screen reader reads it first on either side. The page left
    over at the end is in the middle, or beside a hinge where the first of two stands. A page is drawn as large as fits, with
    white paper only behind the art, for pages with transparent parts (`PageRow`, `PageArtwork`); the thumbnail strip
    puts the same paper behind its pictures (`ThumbnailNavBar`).
15. **A webtoon is one strip**: no space between two pages, however short one is, and 720 dp wide at most, centred.
16. **Edges that match the page** (`edge_matching_enabled`, off until turned on in Settings). The sheet behind a page takes
    the colour of the page's own border: the median, channel by channel, of 64 points along each edge, what is
    transparent counting as white paper (`edgeColorOf`). Two pages take half of each. It is black while a page has no
    colour, in a webtoon, and as soon as the switch is off; the bars, the placeholders and the open error do not change.
    - The colour is read as the page is decoded, before it goes to graphics memory (KI-07 rule 14), and only while the
      switch is on in a paged layout. It is kept and let go with its page (`ViewerUIState.pageEdgeColors`).
    - A page already on screen when the switch is turned on is decoded again for its colour and stays on screen
      meanwhile; if that fails it is not a failed page.
17. **The page sound** (`page_flip_sound_enabled`, off until turned on; `page_flip_sound_volume`, 10 to 100 percent of the
    phone's system volume, 50 at first). It plays once when the curl reaches another page because the reader turned it:
    not on opening, not on a jump by slider or thumbnail, not on a change of layout, not in a webtoon.
    - It plays as an interface sound (`USAGE_ASSISTANCE_SONIFICATION`), which the phone's silent mode mutes, and turning a
      page never waits for it. A recording that does not load is logged and the turns stay silent.
    - The player is held only while the sound is on and the paged reader, or the Settings row, is on screen.
    - Letting go of the volume slider in Settings saves the level and plays the sound at it. A level that cannot be saved
      goes back to the saved one.
    - `core/src/main/res/raw/page_flip.wav` is synthesised by `tools/sound/generate_page_turn_sound.py`, so it carries no
      third-party licence. A recording that replaces it needs a CC0 or public-domain licence.
18. **The reading direction** (`ViewerUIState.readingDirection`) is the one chosen for the comic, else right to left when its
    `ComicInfo.xml` says so (KI-07 rule 5), else the default (`reading_direction`, left to right until Settings says
    otherwise).
    - **The reader's menu sets the open comic's** ("Read this comic right to left"), and the item shows the direction in
      use, whichever of the three it came from. `ComicDirectionSaver` saves the choice and only then turns the pages round:
      one save after another, so that the last choice is the one that stays, and only while that comic is still the open one.
      A direction that could not be saved leaves the pages as they were and says so in a snackbar. The item is not there in
      a webtoon, nor while a comic has no pages, when the comic still opening could undo the choice.
    - **Right to left turns round** the page curl with its tap zones and its drags, the places of two pages (rule 14), the
      slider and the thumbnails (rules 5 and 7).
    - **It does not touch** the page numbers, what is saved (KI-08), what is drawn on a page, the zoom, the edges, the sound
      or a webtoon, which scrolls down. The direction of the phone's own language never decides it.
    - **How the curl turns round:** `CurlPages` mirrors the whole of `PageFlip`, gestures included, and mirrors each page back.
      The tap rectangles are not swapped: the curl's configuration is saved over a rotation, which would bring the old ones
      back.
    - **A change of direction** is another curl (KI-08 rule 7) on the same page and at fit. It decodes nothing again.

## Fix / Implementation

| File | Role |
|---|---|
| `viewer/ui/ViewerScreen.kt` | The tabletop split, the effects that become snackbars |
| `viewer/ui/components/ReaderLayout.kt` | Keep-screen-on, the snackbar host, the foot of the page and the part below a fold |
| `viewer/ui/components/ViewerBars.kt` | Both bars and `ViewerControls` |
| `viewer/ui/components/ReaderMenu.kt` | The menu: the reading modes, the comic's direction, then Set as cover |
| `viewer/ui/ComicDirectionSaver.kt` | Saves the direction chosen in the menu, then turns the pages round |
| `viewer/ui/PageLayout.kt` | From the mode and the window to the layout |
| `viewer/ui/PageArranger.kt` | What a change of layout or of direction resets and keeps |
| `viewer/ui/ReadingModeViewModel.kt` | Saves the mode chosen in the menu |
| `viewer/ui/components/PageArtwork.kt` | `PageRow`: where the pages stand |
| `viewer/data/PageEdgeSampler.kt`, `viewer/ui/PageEdgeColor.kt` | The colour of a page's border, and of the sheet |
| `feature-settings/.../ui/components/ReadingModeSelector.kt` | The four options in Settings |
| `viewer/ui/components/PageSlider.kt` | The slider and the page number |
| `viewer/ui/components/InReadingDirection.kt` | The slider and the thumbnails run the way the comic is read |
| `viewer/ui/components/CurlPages.kt` | The tap zones, the curl mirrored for right to left, and where a turn sounds |
| `core/.../core/ui/sound/PageTurnSound.kt` | The sound and its volume |
| `feature-settings/.../ui/components/PageSoundVolumeRow.kt` | The volume slider in Settings |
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
- [x] `ThumbnailNavBarCurrentPageTest` - the ring stands apart from a white page
- [x] `ReaderControlsDirectionTest` - the slider and the strip start on the right in a right-to-left comic, on the left
  in a left-to-right one on a right-to-left phone, and the page number is drawn alike both ways
- [x] `CurlPagesDirectionTest` - the shares of the tap zones, the drags, the edge the page lifts from, the zoomed page, Retry and
  the sound, in both directions; half turned, right to left is the exact mirror image of left to right, shadow included
- [x] `ViewerViewModelLoadFailureTest` - no thumbnail is read, and nothing reported, for a comic still opening
- [x] `PageEdgeSamplerTest`, `PageEdgeColorTest`, `ViewerViewModelEdgeColorTest`, `DecodeComicPageUseCaseTest` and
  `ZoomablePageBackgroundTest` - the matched edges: white, black, mixed, transparent and 1x1 borders, nothing worked out
  with the switch off, the sheet's pixel on and off
- [x] `CurlPagesSoundTest` (one sound a turn, forward and back; none on opening, a jump or with the sound off),
  `PageTurnSoundTest` (the chosen volume; the recording under one second and 50 KB), `PageSoundVolumeRowTest`,
  `ViewerPreferencesRepositoryTest` and `SettingsViewModelTest` (start value, range, a save that fails)
- [x] `PageLayoutTest` (every mode in every kind of window), `ReadingModeViewModelTest`, `ViewerScreenReadingModeTest` (the
  menu on the real screen and view models), `PageRowTest` (the pages' places to the pixel, the hinge included),
  `WebtoonContentTest` (no space, the strip's width), `ViewerPreferencesRepositoryTest`, and in Settings
  `SettingsRowGuardTest` and `SettingsViewModelTest`
- [x] The reading modes on the Moto G100 (Android 12), 2026-12-31, build 875: each one chosen in the reader's menu applies at
  once on the page being read and is the one Settings marks; two pages meet in the middle, and a tap turns two; automatic goes
  from page 2 upright to pages 1-2 sideways and back to page 2; the mode is kept when the app is started again. Not tried
  there: a foldable
- [ ] On a device: from the first page to the last in one gesture, the screen stays on while reading, and matched edges
  over real pages, a turn of the curl included
- [x] `ComicDirectionSaverTest` (saved before shown, the last of two choices stays, a comic replaced meanwhile left alone,
  a failure or a comic not in the library told) and `ViewerScreenReadingDirectionTest` (the menu on the real screen and view
  model: the item for each source of the direction, the taps turned round at once, a choice kept over what the file says,
  no item in a webtoon or while a comic opens, Set as cover still reached in a window 360 dp tall)
- [x] The default direction in Settings: `SettingsViewModelTest` (shown, saved, a save that fails), `SettingsSwitchRowTest`
  and `SettingsRowGuardTest`
- [x] A right-to-left comic on the Moto G100 (Android 12), 2027-01-01, build 887: taps, drags and flings each way, a
  half-turned page, pinch and drag, the slider and the thumbnails; two pages, and Automatic in a window wider than tall;
  direction and page kept after leaving and after closing the app; the default, a comic set by hand and one marked in
  ComicInfo.xml. Not tried there: TalkBack (`PageRowTest` holds the reading order), a foldable, the phone turned by hand
- [ ] On a device: the page sound by ear at the lowest, first and highest volume, and quiet in silent mode
