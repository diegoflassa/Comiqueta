package dev.diegoflassa.comiqueta.viewer.ui

private const val PAGES_PER_SPREAD = 2

/** The spread that holds [page], both 0-based: pages 6 and 7 are spread 3. */
internal fun spreadOf(page: Int): Int = page / PAGES_PER_SPREAD

/** The left-hand page of [spread]. */
internal fun firstPageOf(spread: Int): Int = spread * PAGES_PER_SPREAD

/** The pages of [spread]: two, or the one left over at the end of an odd comic. */
internal fun pagesOfSpread(spread: Int, pageCount: Int): List<Int> {
    val left = firstPageOf(spread)
    return listOfNotNull(left, (left + 1).takeIf { it < pageCount })
}

/** How many spreads [pageCount] pages take. The last page of an odd comic has a spread to itself. */
internal fun spreadCount(pageCount: Int): Int = (pageCount + PAGES_PER_SPREAD - 1) / PAGES_PER_SPREAD

/**
 * The page the reader got to, as saved (KI-08). It is the current page, except on the spread that shows the comic's last
 * page: the current page may be the one beside it, and the comic would never count as read.
 */
internal fun ViewerUIState.reachedPage(): Int {
    val isTwoPages = isDoublePageMode && !isWebtoonMode
    val lastPage = pageCount - 1
    return if (isTwoPages && pageCount > 0 && spreadOf(currentPage) == spreadOf(lastPage)) lastPage else currentPage
}
