package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidths

/** Between one comic and the next, across the page and down it. */
internal val ComicGridGap = 8.dp
private val MinCoverWidth = 112.dp
private const val FEWEST_COVERS = 3

/**
 * Where the comics stand across Home's grid. Covers stand as many as fit at 112 dp or more, and never fewer than
 * three; a list is one row across. Together they are 1200 dp wide at most, in the middle. A [hinge] running down the
 * grid, given in the grid's own pixels, splits the room in two, and each side keeps [hingeMargin] clear of it.
 */
internal data class ComicColumns(
    private val isList: Boolean,
    private val hingeMargin: Dp,
    private val hinge: IntRect? = null,
) : GridCells, Arrangement.Horizontal {

    private data class Cell(val start: Int, val width: Int)

    override val spacing: Dp get() = ComicGridGap

    override fun Density.calculateCrossAxisCellSizes(availableSize: Int, spacing: Int): List<Int> =
        cells(availableSize, spacing).map { it.width }

    override fun Density.arrange(totalSize: Int, sizes: IntArray, layoutDirection: LayoutDirection, outPositions: IntArray) {
        cells(totalSize, spacing.roundToPx()).forEachIndexed { index, cell -> outPositions[index] = cell.start }
    }

    private fun Density.cells(width: Int, gap: Int): List<Cell> {
        val room = minOf(width, ReadableWidths.grid.roundToPx())
        val start = (width - room) / 2
        val end = start + room
        val clear = hingeMargin.roundToPx()
        val split = hinge?.takeIf { it.left - clear > start && it.right + clear < end }
            ?: return side(start, room, gap, fewest = FEWEST_COVERS)
        return side(start, split.left - clear - start, gap) + side(split.right + clear, end - split.right - clear, gap)
    }

    private fun Density.side(start: Int, width: Int, gap: Int, fewest: Int = 1): List<Cell> {
        val count = if (isList) 1 else maxOf((width + gap) / (MinCoverWidth.roundToPx() + gap), fewest)
        val shared = width - gap * (count - 1)
        var next = start
        return List(count) { index ->
            // The pixels that do not divide go one each to the first cells
            val cell = Cell(next, shared / count + if (index < shared % count) 1 else 0)
            next += cell.width + gap
            cell
        }
    }
}
