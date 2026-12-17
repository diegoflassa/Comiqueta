# KI-10: Library Search - What the Typed Text Means and What It Matches

**Scope:** `core/data/repository/ComicsRepository.kt` (the query), `core/data/database/dao/ComicsDao.kt` and
`core/data/database/entity/ComicFtsEntity.kt` (`comics_fts`), the Home search field in `feature-home`
**Last verified:** 2026-12-17
**Reflects code:** `b12b9b1`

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

## Fix / Implementation

`ftsQueryFor` in `ComicsRepository`'s companion object builds the query; both the paging source and the count take
its answer. The count runs in a coroutine with no error handler, so a query must never be malformed.

## Validation

- [x] `ComicsRepositorySearchTest` (`:core`, Room on Robolectric, FTS4 included): a hyphenated name, quotes,
      brackets and operator words, every word with the last by its start (accented letters included), text with no
      word, blank text
- [x] Moto G100, 2026-12-17: the release build lists both comics that carry the searched word
