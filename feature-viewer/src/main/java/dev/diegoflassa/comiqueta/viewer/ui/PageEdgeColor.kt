package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.ui.graphics.Color
import dev.diegoflassa.comiqueta.core.theme.ReaderColors

/**
 * The colour of the sheet behind [pages], the page or the two of a spread: their border colour, a spread's being half of
 * each, where the reader asked for it and every page has one; otherwise the reader's black. The sheet stays opaque, so
 * that a turning page still covers the one below.
 */
internal fun ViewerUIState.sheetColor(pages: List<Int>): Color {
    val colors = if (matchesEdges) pages.mapNotNull { pageEdgeColors[it] } else emptyList()
    if (colors.isEmpty() || colors.size < pages.size) return ReaderColors.viewerBackdrop
    return Color(
        red = colors.map { it.red }.average().toFloat(),
        green = colors.map { it.green }.average().toFloat(),
        blue = colors.map { it.blue }.average().toFloat()
    )
}
