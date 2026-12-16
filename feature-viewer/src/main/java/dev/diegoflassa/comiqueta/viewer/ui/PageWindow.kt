package dev.diegoflassa.comiqueta.viewer.ui

/**
 * The pages the viewer keeps decoded: what is on screen and the page the reader is on, each with [preload] pages either
 * side, in the order they are worth decoding.
 *
 * What is on screen follows the layout: [webtoonPages] in a webtoon, null until its list reports them; both pages of
 * the spread holding [currentPage] in double-page mode; otherwise that page alone.
 */
internal fun pagesToKeep(state: ViewerUIState, currentPage: Int, webtoonPages: IntRange?, preload: Int): Set<Int> {
    val current = currentPage..currentPage
    val onScreen = when {
        state.isWebtoonMode -> webtoonPages ?: current
        state.isDoublePageMode -> (currentPage - currentPage % 2).let { left -> left..left + 1 }
        else -> current
    }
    val pages = linkedSetOf(currentPage)
    pages.addAll(onScreen)
    for (offset in 1..preload) {
        pages.add(currentPage - offset)
        pages.add(currentPage + offset)
        pages.add(onScreen.first - offset)
        pages.add(onScreen.last + offset)
    }
    return pages.filterTo(linkedSetOf()) { it in 0 until state.pageCount }
}
