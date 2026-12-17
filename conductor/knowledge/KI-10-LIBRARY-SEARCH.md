# KI-10: Library Search - What the Typed Text Means and What It Matches

**Scope:** `core/data/repository/ComicsRepository.kt` (the query), `core/data/database/dao/ComicsDao.kt` and
`core/data/database/entity/ComicFtsEntity.kt` (`comics_fts`), the Home search box in `feature-home`
(`ui/widgets/ComicSearchField.kt`, `HomeUIState.searchField`, `HomeViewModel`)
**Last verified:** 2026-12-17
**Reflects code:** `299d624` (2026-12-17)

## Problem

The library search runs an FTS4 `MATCH`, and its query syntax is not plain text: a hyphen excludes the word after
it, `OR` and `NEAR` are operators, and a lone quote is a malformed expression. Text handed over as typed lists
"Spider Gwen" and not "Spider-Man" for `Spider-Man`.

## Root Cause / Rules

1. **Typed text is words, never query syntax.** `ComicsRepository` splits it on every ASCII character that is not a
   letter or a digit - what the `simple` tokenizer splits on, so a non-ASCII letter stays inside its word.
2. **Every word must be there, and the last may be unfinished.** Each word is quoted and the last one takes `*`:
   `Spider-Man` becomes `"Spider" "Man*"`. Quoted words with an implicit AND mean the same in both of SQLite's FTS
   query syntaxes, so the result does not depend on how the device's SQLite was compiled.
3. **Blank text does not filter. Text with no word in it** - a hyphen, a quote - **matches nothing.**
4. **The text is the user's**, so a release log carries it redacted (`LogRedaction.text`).
5. **What is matched:** `comics_fts` holds `file_path`, `title`, `author` and `file_name`, one row per comic (KI-08).
   All four are indexed, the path included, so a word of the folder's URI (`tree`, `an`) matches every comic - a
   known fault, KI-TBD #32.
6. **The box's text never makes a round trip.** Its `TextFieldState` is `HomeUIState.searchField`: the box edits it,
   `HomeViewModel` reads it to search, and clears it when another list or category is chosen or the search is
   cleared. Writing it back from `searchQuery` would let a late echo overwrite what was typed since.
7. **The box is lower than Material's text field.** `ComicSearchField` is a state-based `OutlinedTextField` with no
   padding above or below the text and `inputHeight` as its minimum height, so a large font grows it. The icon's
   48 dp minimum is off, for the height's sake, so the icon takes its 48 dp of width as padding and the text starts
   4 dp after that: where Material puts both.

## Fix / Implementation

`ftsQueryFor` in `ComicsRepository`'s companion object builds the query; both the paging source and the count take
its answer. The count runs in a coroutine with no error handler, so a query must never be malformed.

`HomeViewModel` collects the box's text with `snapshotFlow` from `init` and sends it as `HomeIntent.SearchComics`.

## Validation

- [x] `ComicsRepositorySearchTest` (`:core`, Room on Robolectric, FTS4 included): a hyphenated name, quotes,
      brackets and operator words, every word with the last by its start (accented letters included), text with no
      word, blank text
- [x] Moto G100, 2026-12-17: the release build lists both comics that carry the searched word
- [x] `ComicSearchFieldTest` (`:feature-home`, Compose on Robolectric, native graphics): the typed text and the
      placeholder show whole on a small phone and in half a split screen, a large font grows the box, the icon and
      the text keep their places, and what is typed reaches the state
- [x] `HomeViewModelTest`: what is typed searches, and each way of leaving a search empties the box
- [x] Moto G100, 2026-12-17: the text is whole at 411 × 923, 360 × 640, 411 × 486 and 800 × 1280 dp (display
      overrides); a bottom-bar tap empties the box, and 36 characters typed at once arrive intact
