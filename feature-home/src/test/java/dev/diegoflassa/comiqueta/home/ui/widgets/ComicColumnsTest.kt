package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** Where the comics stand across Home's grid, in pixels, at a density of one so that they read as dp. */
class ComicColumnsTest {

    private val density = Density(1f)

    @Test
    fun `covers never come below three to a row`() {
        assertThat(cells(grid(), width = 328)).containsExactly(0 to 104, 112 to 104, 224 to 104).inOrder()
    }

    @Test
    fun `the pixels that do not divide go to the first covers`() {
        assertThat(cells(grid(), width = 380).map { it.second }).containsExactly(122, 121, 121).inOrder()
    }

    @Test
    fun `covers take 1200 at most, in the middle`() {
        val cells = cells(grid(), width = 1232)

        assertThat(cells).hasSize(10)
        assertThat(cells.first().first).isEqualTo(16)
        assertThat(cells.last().first + cells.last().second).isEqualTo(1216)
    }

    @Test
    fun `a list is one row across`() {
        assertThat(cells(ComicColumns(isList = true, hingeMargin = 16.dp), width = 379)).containsExactly(0 to 379)
    }

    @Test
    fun `nothing lies across a hinge`() {
        val hinge = IntRect(left = 390, top = 0, right = 410, bottom = 600)

        val cells = cells(grid(hinge), width = 800)

        assertThat(cells.filter { (start, width) -> start < 410 + 16 && start + width > 390 - 16 }).isEmpty()
        assertThat(cells.first().first).isEqualTo(0)
        assertThat(cells.last().first + cells.last().second).isEqualTo(800)
    }

    @Test
    fun `a list takes each side of a hinge`() {
        val hinge = IntRect(left = 400, top = 0, right = 400, bottom = 600)

        val cells = cells(ComicColumns(isList = true, hingeMargin = 16.dp, hinge = hinge), width = 800)

        assertThat(cells).containsExactly(0 to 384, 416 to 384).inOrder()
    }

    @Test
    fun `a hinge at the edge of the room is left out of account`() {
        val hinge = IntRect(left = 0, top = 0, right = 8, bottom = 600)

        assertThat(cells(grid(hinge), width = 328)).hasSize(3)
    }

    private fun grid(hinge: IntRect? = null) = ComicColumns(isList = false, hingeMargin = 16.dp, hinge = hinge)

    /** Each cell's start and width, as the grid asks for them. */
    private fun cells(columns: ComicColumns, width: Int): List<Pair<Int, Int>> = with(columns) {
        with(density) {
            val sizes = calculateCrossAxisCellSizes(width, spacing.roundToPx()).toIntArray()
            val positions = IntArray(sizes.size)
            arrange(width, sizes, LayoutDirection.Ltr, positions)
            positions.zip(sizes)
        }
    }
}
