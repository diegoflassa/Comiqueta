# KI-10: Library Search - What the Typed Text Means and What It Matches

**Scope:** `core/data/repository/ComicsRepository.kt` (the query), `core/data/database/dao/ComicsDao.kt` and
`core/data/database/entity/ComicFtsEntity.kt` (`comics_fts`), the Home search box in `feature-home`
(`ui/widgets/ComicSearchField.kt`, `HomeUIState.searchField`, `HomeViewModel`)
**Last verified:** 2026-12-31
**Reflects code:** `e4fee8d` (2026-12-30)

## Problem

The library search runs an FTS4 `MATCH`, and its query syntax is not plain text: a hyphen excludes the word after
it, `OR` and `NEAR` are operators, and a lone quote is a malformed expression. Text handed over as typed lists
"Spider Gwen" and not "Spider-Man" for `Spider-Man`.

What the query runs on matters as much as its syntax: `MATCH` searches `comics_fts`, and a word the table holds is a
word the search can find. It holds the title and the author of each comic, so no word of the folder's address and no
file extension is a match (rule 5).

## Root Cause / Rules

1. **Typed text is words, never query syntax.** `ComicsRepository` splits it where the table's `unicode61` tokenizer does:
   on whatever is not a letter, an accent or a digit of any script. That tokenizer also folds case and accents in every
   script, so `AÇÃO`, `ação` and `acao` find each other. FTS4's default one folds ASCII only.
2. **Every word must be there, and the last may be unfinished.** Each word is quoted and the last one takes `*`:
   `Spider-Man` becomes `"Spider" "Man*"`. Quoted words with an implicit AND mean the same in both of SQLite's FTS
   query syntaxes, so the result does not depend on how the device's SQLite was compiled.
3. **Blank text does not filter. Text with no word in it** - a hyphen, a quote - **matches nothing.**
4. **The text is the user's**, so a release log carries it redacted (`LogRedaction.text`).
5. **What is matched: the title and the author, nothing else.** `comics_fts` is an FTS4 table with one row per comic
   (KI-08): `title` and `author` are indexed, and `file_path` is stored and declared not indexed
   (`@Fts4(notIndexed = ["file_path"], tokenizer = unicode61)`), so it only links a row back to its comic and no word of the folder's URI
   (`tree`, `an`, `primary`) matches. The file name is not in the table: it is the title plus the extension, and the
   extension (`cbz`, `pdf`) would match every comic of its type.
   - Typing a whole file name with its extension (`Spider-Man 01.cbz`) finds nothing; the file name without its
     extension is the title, and the title is found.
   - Room's identity hash covers the declaration of `comics_fts`, and the database is at version 3 with no
     `Migration` (none is kept while no version is released, CORE_RULES §13). A database created by a build that
     declared the table differently fails to open until the app's data is cleared; a fresh one is made from the
     entities.
6. **The box's text never makes a round trip.** Its `TextFieldState` is `HomeUIState.searchField`: the box edits it,
   `HomeViewModel` reads it to search, and clears it when another list or category is chosen or the search is
   cleared. Writing it back from `searchQuery` would let a late echo overwrite what was typed since.
7. **The box is Material's text field.** `ComicSearchField` is a state-based `OutlinedTextField` at its own 56 dp
   minimum, so it is a target a finger can hit, a line of text shows whole in any window and a large font grows it.
   From 600 dp of width it is at most 640 dp wide, in the middle. While it holds text a trailing button clears it: it
   sends `ClearSearch`, so the ViewModel empties the box (rule 6), and the box keeps the focus. The keyboard's Search
   key puts the keyboard away; the search itself runs as the text is typed.
8. **A hidden comic is not a result** (KI-08 rule 12). The query selects from `comics`, and both the page and the count
   require `is_hidden = 0`, so a hidden comic matches nothing and is not counted. It keeps its `comics_fts` row - the
   index is neither read nor written for it - so showing it again re-indexes nothing.
9. **What was asked for comes first.** `ComicsContent` shows the two shelves only on Home and with no search: over a search
   or on Read, New or Favorites they would push the list below the fold. The list's title is "Results", the category's
   name or the tab's name. A chosen category keeps the shelves, because its chips stand under them and would jump away.
   - **The tab and the category narrow the list together.** Choosing one keeps the other, and either empties the search.
     "All" is a choice that narrows nothing (`HomeUIState.chosenCategory`), so the list keeps the tab's name under it.
   - A category renamed in Categories stays chosen under its new name, and a deleted one is let go: the list would
     otherwise stay narrowed by a category that no chip shows as chosen.
   - A category with nothing in the open tab says so and offers "All categories". A search that finds nothing, inside a
     category or not, speaks of the search and offers "Clear search".
   - **The list says only what the library has answered** (`HomeListState`): loading, a failure with Retry, an empty
     library, an empty tab, no results, or its comics. It is read from the page source's own state, never from a flag
     set beside it, and it stands under the chips, so the search and the categories stay in reach.
   - Every filter has pages of its own (`ComicsPages`), which start as loading. A plain `PagingData.empty()` in a
     `StateFlow` counts as an answer already given, and said "Nothing here yet!" over a full library. The late answer of
     another filter neither shows nor ends the loading.
   - Comics already listed stay while they are read again, and a failure is then a message with Retry. After a change of
     filter the comics before it stay for at most 300 ms, so that typing does not blink.
   - A query's failure to start is caught before `cachedIn`: past it, the failure belongs to the cache's scope and closes
     the app.
10. **How the user laid Home out is kept.** The list or grid choice is a preference (`HomeLayoutViewModel`,
    `comics_shown_as_grid`), so it outlives the app. Which sections are folded is saved with the screen: opening a comic and
    coming back, or a rotation, leaves them folded.

## Fix / Implementation

`ftsQueryFor` in `ComicsRepository`'s companion object builds the query; both the paging source and the count take
its answer. The count runs in a coroutine with no error handler, so a query must never be malformed.

`HomeViewModel` collects the box's text with `snapshotFlow` from `init` and sends it as `HomeIntent.SearchComics`.

## Validation

- [x] `ComicsRepositorySearchTest` (`:core`, Room on Robolectric, FTS4 included): a hyphenated name, quotes,
      brackets and operator words, every word with the last by its start (accented letters included), text with no
      word, blank text; an accented capital finds the small letter and the plain one, and back
- [x] `ComicSearchIndexTest` (`:core`, Room on Robolectric, FTS4 included, addresses of the system picker's shape): no
      word of the folder's address and no file extension matches a comic, and a title or an author still finds its
      comic through the `file_path` the search row keeps. Indexing `file_path` again fails the address and the
      extension cases; indexing the file name again fails the extension case
- [x] Moto G100, 2026-12-17: the release build lists both comics that carry the searched word
- [x] `ComicSearchFieldTest` (`:feature-home`, Compose on Robolectric, native graphics): 56 dp, with the typed text and
      the placeholder whole on a small phone and in half a split screen, 640 dp at most in a wide window, a large font
      grows the box, what is typed reaches the state, clearing sends `ClearSearch` and keeps the focus, and the
      keyboard's Search key puts the keyboard away
- [x] `CategoriesSectionTest`: 20 categories with long names are each reached and chosen one at a time, "All" first, the
      chosen chip scrolled into view, a long name cut at 200 dp
- [x] `HomeViewModelTest`: clearing reloads without the term, and text the search has not yet seen is never searched
- [x] `HomeViewModelTest`: what is typed searches, and each way of leaving a search empties the box; a category narrows
      the open tab, another tab keeps the category, and a renamed or deleted category is followed
- [x] `HomeNoResultsTest` (`:feature-home`, Compose on Robolectric): an empty category in a tab leads back to all
      categories, a search inside it speaks of the search, and "All" filters nothing
- [x] `HomeListStateTest` and `HomeScreenListStateTest` (`:feature-home`): what the list says for each answer, and the whole
      screen over a library that is slow, empty, or fails and works after Retry
- [x] Moto G100, 2026-12-17: a bottom-bar tap empties the box, and 36 characters typed at once arrive intact
- [x] `HiddenComicsTest` (`:core`, Room on Robolectric, FTS4 included): a hidden comic's title searched lists nothing and
      counts 0, the same title lists it before it is hidden, and another comic's search is unaffected
- [x] On the Moto G100 (Android 12), 2026-12-25: a word with an accent in two titles finds the same two comics typed
      without it, in capitals, and in capitals with it.
