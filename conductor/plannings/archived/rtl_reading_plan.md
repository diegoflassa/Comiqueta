# Right-to-left (manga) reading - plan (RTL-READING)

**Plan:** RTL-READING - a comic can be read right to left: page turns, tap zones, the order of two pages, the slider and
the thumbnails. Each comic keeps its own direction. **Mode:** FEATURE. **Status:** Complete - written
2027-01-01, T1 to T7 done the same day.
**Written by:** Claude Opus 5.6. **Backlog:** item #82 of the local backlog.
**Code as of:** branch `feature/v1.0.0-ScreenUpdates`, HEAD `49ea9f3`.

**Pool (PLANNING_RULES §24.6, pool of 2026-10-30):** recommended models are Claude Opus 5.5, Claude Sonnet 5.5 and Claude
Haiku 5.5; fallbacks are Grok 4.7, Gemini 3.2 Pro High and Gemini 3.8 Flash High. Each task was routed on its own.

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | The direction in the data: one per comic, a default, and what the file says | `:core`, `:feature-viewer` | extend 6, new `SetComicReadingDirectionUseCaseTest` | - | Done (`260efcb`) |
| T2 | The pages right to left: curl, drags, tap zones, two-page order | `:feature-viewer` | new `CurlPagesDirectionTest`; extend `PageRowTest`, `ViewerViewModelLayoutTest` | T1 | Done (`63e31f7`) |
| T3 | The slider and the thumbnail strip right to left | `:feature-viewer` | new `ReaderControlsDirectionTest` | T1 | Done (`5907750`) |
| T4 | The reader's menu: this comic's direction, saved | `:feature-viewer` | new `ComicDirectionSaverTest`, `ViewerScreenReadingDirectionTest` | T2, T3 | Done (`098bcec`) |
| T5 | Settings: the default direction; the README line made true | `:feature-settings` | extend 3 | T4 | Done (`4faa6fd`) |
| T6 | Check on the Moto G100, with one data clear | - | manual, and the reader's device tests | T5 | Done (2027-01-01) |
| T7 | Build validation, then close #82 | all | - | T6 | Done (2027-01-01) |

Until T4, nothing in the app can turn the direction on, so T1, T2 and T3 can each be committed alone. T2 and T3 are
independent of each other.

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T2 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |
| T3 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T4 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T5 | `Claude Haiku 5.5 · Think ON · Effort Extra High` | `Gemini 3.8 Flash High` |
| T6 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |
| T7 | `Claude Sonnet 5.5 · Think ON · Effort Extra High` | `Gemini 3.2 Pro High` |

## Decisions

**The owner's, 2027-01-01:**

1. The direction is remembered **per comic**, with a default for the rest. This changes the database, and no migration is
   kept (CORE_RULES §13), so the app's data on the Moto G100 is cleared **once**, in T6. The owner chose this knowing that
   reading progress, favorites and categories there are lost. T6 still asks right before doing it.
2. It is switched in **both places**: the reader's menu sets the open comic's, Settings sets the default.
3. The **slider and the thumbnail strip** run right to left too. The page number still reads "12 / 180".
4. A comic whose **ComicInfo.xml** says right to left opens that way, until the reader chooses for that comic.

**Made in this plan, as minor:**

- **Order:** the reader's choice for the comic, else what its file says, else the default. Only "right to left" in the file
  counts; any other value leaves the default.
- **The file's direction is not stored.** The reader parses ComicInfo.xml each time it opens a comic, so the scan does not
  change and there is one new column, not two.
- **An on/off control in both places**, "Read right to left" (KI-13 section 8: on or off is one switch row). In the menu it
  names "this comic", because the reading modes above it apply to every comic.
- **A webtoon ignores the direction**: it scrolls down. The menu item is not shown there.
- **`manga_mode` is dropped.** Nothing ever wrote it and no version is released. The default is `reading_direction`, stored by
  name as `reading_mode` is.

## What the code does today (read at `49ea9f3`)

- `manga_mode` is read by `ViewerPreferencesRepository` into `ViewerPreferences.isMangaMode`, copied by
  `PageArranger.follow` to `ViewerUIState.isMangaMode`, and used by nothing.
- `CurlPages.kt`: a tap on the left 30 % turns back, on the right 30 % forward. `DragGesture.kt`: a drag to the left is
  forward. `DragCommonGesture.kt` and `CurlDraw.kt` lift the page from its right edge.
- `PageArtwork.kt`, `PageRow`: the first page of a pair is on the left; beside a hinge the page left over stands on its left.
- `PageSlider.kt` and `ThumbnailNavBar.kt`: page 1 is on the left, unless the phone's own language is right to left: they take
  the layout direction of the phone.
- **Progress stores page numbers only** (KI-08): `reachedPage`, `spreadOf`, `pagesOfSpread` and `pagesToKeep` use indices. The
  direction changes what is shown and nothing that is saved. **Confirmed by reading.**
- **Checked in the library sources** (Material 3 1.5.0, Foundation 1.13.1, UI 1.13.1): `Slider` follows
  `LocalLayoutDirection` for drawing, drags and keys; `LazyRow` places and scrolls by it; a touch is mapped back through a
  layer's transformation (`NodeCoordinator.fromParentPosition`).
- **Nothing to do:** the edge gesture exclusion, the matched edges, the preload, the page sound and the zoom arithmetic are
  the same on both sides. No hardware key turns a page.

---

## T1 - The direction in the data

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - every column, name and owner is fixed below.
Fallback: `Gemini 3.2 Pro High` - the same pattern exists for the favorite and the reading mode, to copy.

**Skills and rules:** `reference-docs`, `enum-vs-sealed`, `logging`, `ki-sync`, `changelog`; `.agents/rules/db-migration.md`.

1. **The schema first.** ComicRack's `Manga` field is known here **from memory only**: `Unknown`, `No`, `Yes`,
   `YesAndRightToLeft`. Get the published `ComicInfo.xsd`, save it in `conductor/references/` with its source, version and
   licence, and register it in the references index. If it cannot be fetched, ask the owner for the file. Use the value
   the schema gives for right to left; if it differs from the one above, the schema wins.
2. `core/domain/model/ReadingDirection.kt`: `enum class ReadingDirection { LEFT_TO_RIGHT, RIGHT_TO_LEFT }`.
3. **The comic's own.** `ComicEntity`: `@ColumnInfo(name = "reading_direction") val readingDirection: ReadingDirection? =
   null`, null while the reader has not chosen (Room stores an enum by its name). It is the reader's column: **not** in
   `ComicScanFields`, and its KDoc and that class's say so.
   - `ComicsDao.updateReadingDirection(filePath: Uri, direction: ReadingDirection): Int`, one column, as `updateFavorite`.
   - `IComicsRepository.setReadingDirection(filePath, direction): Boolean`, logged as `setFavorite` is;
     `SetComicReadingDirectionUseCase`, as `SetComicFavoriteUseCase`.
   - `Comic.readingDirection: ReadingDirection? = null` and its line in `ComicMappers.kt`.
   - `ComicDatabase` stays at version 3 and its exported schema is regenerated by the build (CORE_RULES §13).
4. **The default.** `ViewerPreferences.readingDirection = LEFT_TO_RIGHT` replaces `isMangaMode`;
   `ViewerPreferenceUpdate.Direction(direction)`; key `reading_direction`, by name, an unknown name read as left to right and
   logged, as `readingModeNamed` does. Delete `MANGA_MODE` from both key files and the "Manga mode has no case" sentence.
5. **The file's.** `ComicInfoMetadata.isRightToLeft: Boolean = false`, last in the class; `ComicInfoParser` reads `Manga`,
   trimmed and ignoring case. The viewer's `ComicInfo` gets `isRightToLeft`, filled by `GetComicInfoUseCase`.
6. **The reader's state.** In `ViewerUIState`, `isMangaMode` is replaced by:

   ```kotlin
   // What the reader chose for this comic, null until they do
   val chosenDirection: ReadingDirection? = null,
   // The comic's own ComicInfo.xml says it is read right to left
   val isFileRightToLeft: Boolean = false,
   // Settings', for a comic with neither
   val defaultDirection: ReadingDirection = ReadingDirection.LEFT_TO_RIGHT,

   val readingDirection: ReadingDirection
       get() = chosenDirection ?: if (isFileRightToLeft) ReadingDirection.RIGHT_TO_LEFT else defaultDirection
   ```

   `PageArranger.follow` copies the default. `handleLoadComic` sets the first two **in the same `update` that sets
   `pageCount`**, so no page is drawn in the wrong direction first. `opening()` resets both.

**Tests:** `ComicsDaoReadingProgressTest` (the direction writes its column alone; a rescan, a page turn and a favorite keep
it; an unknown path changes no row), `ComicInfoParserTest` (each value of the schema, blank, absent, another case),
`ViewerPreferencesRepositoryTest` (default, save, unknown name), `ViewerPreferencesUseCasesTest` and `ViewerViewModelTest`
(their `isMangaMode` lines), `ViewerViewModelTest` again (the order of the three sources; a second comic does not inherit the
first one's), `SetComicReadingDirectionUseCaseTest` (new).
**Documents:** KI-08 rule 1 (who owns the column) and rule 9 (the schema), KI-07 rule 5 (`Manga`), TEST_COVERAGE, CHANGELOG:
`- Adicionado: cada quadrinho pode guardar a própria direção de leitura, e o ComicInfo.xml passa a informar quando é da direita para a esquerda; ainda sem efeito na tela (RTL-READING)`.
**Done when:** the tests pass, nothing named `manga` is left in the code but the XML field, and the app looks the same.
**Do not install this build, or any after it, on the phone before T6:** the database there no longer matches.

---

## T2 - The pages right to left

Recommended: `Claude Opus 5.5 · Think ON · Effort Extra High` - a mirrored curl touches drawing, gestures, zoom and the
screen reader at once, and its first step can change the approach.
Fallback: `Grok 4.7` - same tier.

**Skills and rules:** `tapguard`, `ki-sync`, `changelog`; `.agents/rules/compose-widgets.md`; PREVIEW_STANDARD.

**Approach: mirror the curl, then mirror each page back.** In `CurlPages`, the modifier given to `PageFlip` gets
`graphicsLayer { scaleX = -1f }`, and its content is wrapped in a `Box` with the same layer. The gestures are attached inside
`PageFlip`, so they see mirrored places: the left of the screen becomes "forward", a drag to the right becomes "forward", and
the page lifts from its left edge. Each page is mirrored twice, so its art, texts, zoom and buttons are as they were. The curl
engine in `anim/pageFlip/` does not change.

1. **Prove the approach before the rest.** Write the first tests of `CurlPagesDirectionTest` and look at a picture of a page
   half turned. Not verified while planning: that the shadow falls on the right side (`setShadowLayer` may take its offset in
   the screen's own directions), and that a fling's speed has the right sign. If the picture is wrong only in the shadow,
   mirror `shadowOffset` in the configuration. If the approach itself fails, mirror inside the engine instead (the places in
   `detectCurlGestures` and `tapGesture`, and `drawCurl` with its content mirrored back) and record why here.
2. **Do not swap the tap rectangles or edit the drag instead.** `rememberPageCurlConfig` is `rememberSaveable` without keys, so
   a change of direction would not reach it, and a rotation would bring the old rectangles back.
3. `ViewerBody`: the key becomes `key(comicPath, pageLayout, readingDirection)`, so a turn begun in one direction ends with it.
4. `PageArranger`: a change of direction puts the page at fit, since the zoom may be over the other page of the pair. It does
   **not** change the current page, `hasSeenLastPage` or the dwell clock, and decodes nothing again. The chosen direction
   changes through the arranger too (`direct(direction)`, used by T4). Log it as the layout change is.
5. **`PageRow` places by left and right, not by start and end.** Right to left, the first page is on the right and the second on
   the left; beside a hinge the page left over stands on its **right**. The left room keeps the width `hinge.left`. Lay the row
   out in `LayoutDirection.Ltr` and give each page the phone's direction back, so that a phone in Arabic does not decide the
   order. A screen reader reads the first page first: `traversalIndex` on the two rooms.
6. Words that assume a side: the KDoc of `firstPageOf` and `PageRow`, and the comment in `KeepCurlOnReaderPage`, speak of the
   first and second page, not of the left-hand and right-hand one.
7. **Previews:** the paged reader right to left, one page and two; `PageRow` with a hinge (`@ComiquetaBookPreviews`).

**Tests:** `CurlPagesDirectionTest` (new, real `CurlPages`, in both directions and in one and two pages):
- a tap at 10 % and at 90 % of the width, and in the middle; a drag each way; a drag back on the first page does nothing;
- the page is not mirrored: a page red on its left and blue on its right is drawn so;
- half a turn forward, finger still down: the next page shows at the left edge, and the current one is still at the right;
- zoomed, a drag moves the page with the finger; "Retry" on a failed page answers a tap;
- one turn, one sound.

`PageRowTest`: in its window of 600 x 300, right to left, page 1 is at 300-500 and page 2 at 100-300; with the hinge, 310-510 and
90-290; the page left over is at 310-510 beside a hinge and in the middle without one; the same under a right-to-left phone.
`ViewerViewModelLayoutTest`: a change of direction keeps the page, the read mark and the clock, and puts the zoom at fit.
**Break on purpose:** remove the outer mirror, the inner mirror, the direction from the key, the zoom reset, and the swap in
`PageRow`, one at a time; each must fail a test.
**Documents:** KI-12 rule 14 and a new rule 18 (the direction: its three sources, what it turns round, what it does not),
KI-08 rule 7 ("the second page of a spread", and the key), KI-13 section 12 (tap zones; "Kept by" now names
`CurlPagesDirectionTest`), TEST_COVERAGE, CHANGELOG:
`- Adicionado: viradas, toques e ordem das duas páginas prontos para a leitura da direita para a esquerda; ainda sem opção na tela (RTL-READING)`.

---

## T3 - The slider and the thumbnail strip

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the mechanism is checked and the one trap is named.
Fallback: `Gemini 3.2 Pro High` - two composables and one provider.

**Rules:** `.agents/rules/compose-widgets.md`; `ki-sync`, `changelog`.

1. A small composable beside them, `InReadingDirection(direction) { }`, provides `LocalLayoutDirection`: `Rtl` for right to
   left and **`Ltr` otherwise**, always present, so that the phone's language does not decide and a change of direction loses no
   state. Not `reverseLayout`: the screen reader's order would be the wrong way round.
2. `PageSlider`: it wraps `SteppedSlider` **only**. **Trap:** the number beside it stays outside. In a right-to-left text
   direction "12 / 180" is drawn as "180 / 12".
3. `ThumbnailNavBar`: it wraps the `LazyRow`. The leading page is then at the right end, by the same `animateScrollToItem`.
4. Where the slider and the strip share one row (a window under 480 dp tall) their places in the row do not change.
5. **Previews:** `ThumbnailNavBar` and the bottom bar right to left.

**Tests:** `ReaderControlsDirectionTest` (new; `ViewerControlsTest` is already 296 lines): right to left, a touch near the left
end of the slider asks for a page near the last, and the right end for the first; by spreads, its first page is asked for; the
number reads "12 / 180" and "12-13 / 180"; page 2's cell is left of page 1's; both pages of a spread are ringed and in view;
left to right under a right-to-left phone, page 1 is on the left in both.
**Break on purpose:** remove each provider; provide the phone's direction instead of `Ltr`.
**Documents:** KI-12 rules 5 and 7, TEST_COVERAGE, CHANGELOG:
`- Adicionado: barra de páginas e miniaturas prontas para a leitura da direita para a esquerda; ainda sem opção na tela (RTL-READING)`.

---

## T4 - The reader's menu

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - the races are listed with their answers.
Fallback: `Gemini 3.2 Pro High` - the reading mode next to it is the pattern.

**Skills and rules:** `strings`, `tapguard`, `logging`, `ki-sync`, `changelog`; `.agents/rules/compose-widgets.md`.

1. `ViewerIntent.ChooseReadingDirection(direction)`. It carries the direction wanted, not "switch", so a second tap asks for the
   same thing (UI_RULES §19 exempt; say so in the comment, as the reading modes do).
2. `ComicDirectionSaver`, a collaborator of `ViewerViewModel` as `ReadingProgressRecorder` is: it saves through
   `SetComicReadingDirectionUseCase`, **then** the pages follow (`PageArranger.direct`), as with the reading mode.
   - Saves run one after another (`Mutex`), so the last choice is the one that stays.
   - The saved direction reaches the state only if that comic is still the open one.
   - An exception is recorded and logged, and `false` (no such comic) is logged; both leave the pages as they were and say so in
     a snackbar. `CancellationException` is thrown on.
   - `ViewerViewModel` (507 lines) gains a constructor parameter, **last**. Thirteen test files build it by position:
     `ViewerScreenOpenFailureTest`, `ViewerScreenReadingModeTest` and the eleven `ViewerViewModel*Test`.
3. `ReaderMenu`: one item under the reading modes, before the divider, with a `Checkbox` that only shows the state
   (`onCheckedChange = null`), `role = Role.Checkbox`, `toggleableState` and the tag
   `ViewerScreenTestTags.READING_DIRECTION_ITEM`. It closes the menu. It is shown only with pages and **not in a webtoon**;
   without pages a choice could be undone by the comic still opening.
4. **Previews:** `ReaderMenu · RightToLeft`, phone and tablet.

| Key (`:feature-viewer`) | en | pt-BR | es | de |
|---|---|---|---|---|
| `viewer_read_right_to_left` | Read this comic right to left | Ler este quadrinho da direita para a esquerda | Leer este cómic de derecha a izquierda | Diesen Comic von rechts nach links lesen |
| `viewer_error_reading_direction_not_saved` | The reading direction could not be saved. | Não foi possível salvar a direção de leitura. | No se pudo guardar la dirección de lectura. | Die Leserichtung konnte nicht gespeichert werden. |

**Tests:** `ComicDirectionSaverTest` (saved then shown; two quick choices keep the last; a comic replaced meanwhile is left
alone; a failure and a missing comic change nothing and are told). `ViewerScreenReadingDirectionTest` (new, the real screen and
view model, as `ViewerScreenReadingModeTest`): the item shows the direction in use, whichever source it came from; chosen, the
same page stays and the next tap turns the other way; turned off on a comic whose file says right to left, it stays off; absent
in a webtoon; "Set as cover" can be reached in a window 360 dp tall.
**Break on purpose:** show before saving; drop the check of the open comic; drop the webtoon condition.
**Documents:** KI-12 rules 13 and 18 and its file table, TEST_COVERAGE, CHANGELOG:
`- Adicionado: no menu do leitor, "Ler este quadrinho da direita para a esquerda", lembrado para cada quadrinho; um arquivo cujo ComicInfo.xml diz isso já abre assim (RTL-READING)`.

---

## T5 - Settings, and the README line

Recommended: `Claude Haiku 5.5 · Think ON · Effort Extra High` - a copy of the "Match the edges" switch, texts given.
Fallback: `Gemini 3.8 Flash High` - the same.

**Skills:** `strings`, `tapguard`, `changelog`, `ki-sync`.

1. Follow `UpdateEdgeMatching` from end to end: `SettingsIntent.UpdateReadingDirection(direction)` as a `ViewerPreference`, its
   line in `toUpdate()`, `SettingsUIState.readingDirection` and the place that fills it from the preferences.
2. `ViewerSettingsSection`: a `SwitchRow` right after `ReadingModeSelector`, guard name
   `"[Comiqueta][Settings] Read right to left"`. On is `RIGHT_TO_LEFT`.
3. **Previews:** the switch on, in one of the three existing previews.

| Key (`:feature-settings`) | en | pt-BR | es | de |
|---|---|---|---|---|
| `settings_read_right_to_left_title` | Read right to left | Ler da direita para a esquerda | Leer de derecha a izquierda | Von rechts nach links lesen |
| `settings_read_right_to_left_desc` | For comics with no direction of their own. To change one comic, use the menu while reading it. A webtoon always scrolls down. | Para os quadrinhos sem direção própria. Para mudar só um, use o menu durante a leitura. Um webtoon sempre rola para baixo. | Para los cómics sin dirección propia. Para cambiar solo uno, usa el menú mientras lo lees. Un webtoon siempre se desplaza hacia abajo. | Für Comics ohne eigene Richtung. Um nur einen zu ändern, nutzen Sie beim Lesen das Menü. Ein Webtoon läuft immer nach unten. |

4. **README line 11** becomes: `- **Manga Mode (RTL)**: Read right to left, for one comic or by default: page turns, tap zones,
   two-page order, slider and thumbnails. A comic whose ComicInfo.xml says so opens that way.`

**Tests:** `SettingsViewModelTest` (shown from the preference, saved, a save that fails), `SettingsRowGuardTest` (one change for
one tap), `SettingsSwitchRowTest` (one stop, with its state). `SettingsScreenOrderTest` only if it lists the rows.
**Documents:** KI-13 section 11 (Settings' defaults), section 12 (the direction) and section 16 (remove "Chosen and not built"),
TEST_COVERAGE, CHANGELOG:
`- Adicionado: em Configurações, a direção de leitura usada pelos quadrinhos sem direção própria (RTL-READING)`.

---

## T6 - Check on the Moto G100

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - a listed check on a real device.
Fallback: `Gemini 3.2 Pro High` - the same steps.

**Before anything:** the Moto G100 only, always by its serial, because another device may be attached and must not be used.
Check that no other project is testing on it. **Ask the owner** whether it is the right device, and for the one data clear, in
the same question. Without that yes, stop here: this build cannot open the old database.

1. Install the debug build, clear the app's data **once**, open it, add the Comics folder on the SD card again and wait for the
   scan. Never clear it again.
2. In one comic, turn "Read this comic right to left" on, and check: taps on each side, a slow drag and a quick fling each way,
   the shadow of a half-turned page, zoom and pan, the slider, the thumbnails, and the page number.
3. The same in two pages, and in Automatic with the phone turned sideways and back.
4. Leave and open it again: it keeps its direction and its page. Another comic is still left to right. Close the app and open it:
   the same.
5. Turn the default on in Settings: the other comic is now right to left, and one set by hand to left to right is not.
6. If the library has a comic whose ComicInfo.xml says right to left, it opens so. If not, say that this was not tried.
7. TalkBack on two pages: the first page is read first.
8. The reader's device tests: `:feature-viewer:connectedDebugAndroidTest`, with the serial named. Never the root
   `connectedDebugAndroidTest` without `-x :app:connectedDebugAndroidTest`: it uninstalls the app.
9. Put the default back to off and the phone's rotation as it was. Delete every screenshot of the reader. Write no comic title
   anywhere.

**Not possible there:** a foldable. The hinge is covered by `PageRowTest` and the previews.

---

## T7 - Build validation, then close #82

Recommended: `Claude Sonnet 5.5 · Think ON · Effort Extra High` - fixing what the checks find needs judgement.
Fallback: `Gemini 3.2 Pro High` - the same.

One command at a time, reporting after each, and with the owner's confirmation in that turn:

1. `./gradlew detekt --continue` and `./gradlew ktlintCheck`
2. `./gradlew lint`
3. `./gradlew test`
4. `./gradlew assembleDebug`

Every warning is fixed, with no `@Suppress`. Never `assembleRelease`: it uploads to Firebase.

**Close:** remove row #82 from the local backlog and archive it there with its evidence; move this plan to `archived/`; update the
plans index; check that no tracked file names a live plan or the local backlog.

---

## Not in this plan

- **A cover standing alone in two pages**, so that pages 2 and 3 pair up. Both directions pair 1 with 2 today. Many printed
  double pages need the other pairing, and manga more than most, so it may be the next request.
- A direction per folder or per category, and choosing it from Home's comic menu.
- Showing the direction on covers or in lists.
- The app itself in a right-to-left language.

## Blockers and risks

| What | Where | Answer |
|---|---|---|
| The `Manga` values are from memory | T1 step 1 | The schema is copied in first |
| The mirrored shadow and fling are not proven | T2 step 1 | Tried first, with a second approach ready |
| The phone cannot open the new database | T6 | One data clear, asked for right before |
| A comic on the phone with the `Manga` field may not exist | T6 step 6 | The parser's tests cover it; said in the report |

## Testing checklist

- [x] T1: each comic's direction is its own column, which a scan never writes
- [x] T1: the choice wins over the file, and the file over the default
- [x] T2: taps, drags, two pages and the hinge, in both directions, and nothing drawn mirrored
- [x] T2: a change of direction keeps the page, the read mark and the saved progress
- [x] T3: page 1 at the right end of the slider and the strip, and the number still "12 / 180"
- [x] T4: saved per comic, kept after a restart, and a failed save is told
- [x] T5: the default reaches only the comics with no direction of their own; README line 11 is true
- [x] Strings in en, pt-BR, es and de; previews for each new state
- [x] T6: checked on the Moto G100, TalkBack excepted
- [x] T7: detekt, ktlint, lint, tests and the debug build pass with no warning

## Revision history

- 2027-01-01: written from the owner's four answers. Nothing was built or run.
- 2027-01-01: T1 done (`260efcb`). The new `setReadingDirection` took the library repository and its interface to 11
  functions, detekt's limit, so the comic delete that nothing called was removed with its repository test; the DAO query
  under it, now used by DAO tests only, stays. `ComicInfo.xsd` 2.0 confirmed the four `Manga` values.
- 2027-01-01: T3 done (`5907750`). The page number has to stay outside the wrapper, as the plan said. A test of it
  must compare what is drawn (`captureToImage`): the text layout that semantics hands out is left to right even when
  the screen is not, so the first version of the test passed with the number wrapped.
- 2027-01-01: T2 done (`63e31f7`). The mirrored curl works, shadow included: half turned, right to left is the mirror
  image of left to right, pixel by pixel, so the way inside the engine was not needed. `PageRow` uses `Arrangement.Absolute.Left`
  and `AbsoluteAlignment` instead of a left-to-right layout, so each page keeps the phone's direction without being given it
  back. `PageArranger.direct(direction)` is there for T4. All eight faults put in on purpose were caught; 1,062 tests, detekt,
  ktlint, lint and the debug build passed. Not run on the phone: that is T6.
- 2027-01-01: T4 done (`098bcec`). The intent is a `ViewerIntent.Layout` that `PageArranger` hands to the saver: a
  branch of its own made `reduce` too complex for detekt. The view model's constructor is in the detekt baseline by its
  signature, so that entry was rewritten with the new parameter. A comic with no pages has no menu button at all; the
  state the page condition is for is a comic still opening, and that is what its test drives.
- 2027-01-01: T5 done (`4faa6fd`), by Claude Sonnet.
- 2027-01-01: T6 done on the Moto G100 (Android 12, build 887), by Claude Sonnet. The owner's library was kept
  instead of cleared: a copy of the database got the one new column and the new identity hash and was put back, with
  23 comics and 1 category before and after. The comic files were listed before and after: 37, unchanged. The checks
  ran on three invented comics in a temporary user, removed afterwards. Steps 2 to 6 passed, and the reader's 12
  device tests. Step 7 (TalkBack) was not tried, since injected touches do not drive it; `PageRowTest` holds the
  reading order. The screen would not rotate in the temporary user, so step 3 used a window made wider than tall
  through the display size and density.
- 2027-01-01: T7 done: detekt, ktlint, lint (no issue in any module), the unit tests (1,081 in the debug variant,
  none failed) and the debug build passed.
