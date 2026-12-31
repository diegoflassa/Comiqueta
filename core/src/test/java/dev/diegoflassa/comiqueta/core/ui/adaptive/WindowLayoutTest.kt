package dev.diegoflassa.comiqueta.core.ui.adaptive

import android.graphics.Rect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.FoldingFeature.Orientation
import androidx.window.layout.FoldingFeature.State
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** What a window of a given size and fold is taken for, at each boundary. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WindowLayoutTest {

    @Test
    fun `each width class starts at its boundary`() {
        val classes = listOf(599, 600, 839, 840, 1199, 1200, 1599, 1600)
            .map { windowLayoutOf(it.dp, 800.dp).widthClass }

        assertThat(classes).containsExactly(
            WidthClass.COMPACT, WidthClass.MEDIUM, WidthClass.MEDIUM, WidthClass.EXPANDED,
            WidthClass.EXPANDED, WidthClass.LARGE, WidthClass.LARGE, WidthClass.EXTRA_LARGE
        ).inOrder()
    }

    @Test
    fun `each height class starts at its boundary`() {
        val classes = listOf(479, 480, 899, 900).map { windowLayoutOf(400.dp, it.dp).heightClass }

        assertThat(classes).containsExactly(
            HeightClass.COMPACT, HeightClass.MEDIUM, HeightClass.MEDIUM, HeightClass.EXPANDED
        ).inOrder()
    }

    @Test
    fun `landscape is wider than tall, and equal sides are portrait`() {
        assertThat(windowLayoutOf(801.dp, 800.dp).isLandscape).isTrue()
        assertThat(windowLayoutOf(800.dp, 800.dp).isLandscape).isFalse()
        assertThat(windowLayoutOf(800.dp, 801.dp).isLandscape).isFalse()
    }

    @Test
    fun `the side margin grows from 600 dp`() {
        assertThat(windowLayoutOf(599.dp, 800.dp).sideMargin).isEqualTo(16.dp)
        assertThat(windowLayoutOf(600.dp, 800.dp).sideMargin).isEqualTo(24.dp)
    }

    @Test
    fun `without a fold there is one pane`() {
        assertThat(windowLayoutOf(700.dp, 800.dp).fold).isEqualTo(Fold.None)
        assertThat(foldOf(Orientation.VERTICAL, State.FLAT, separates = false)).isEqualTo(Fold.None)
    }

    @Test
    fun `a hinge running down the window makes a book when it separates or is half open`() {
        assertThat(foldOf(Orientation.VERTICAL, State.FLAT, separates = true)).isEqualTo(Fold.Book(hinge))
        assertThat(foldOf(Orientation.VERTICAL, State.HALF_OPENED, separates = false)).isEqualTo(Fold.Book(hinge))
    }

    @Test
    fun `a hinge running across the window makes a tabletop only when half open`() {
        assertThat(foldOf(Orientation.HORIZONTAL, State.HALF_OPENED, separates = true)).isEqualTo(Fold.Tabletop(hinge))
        assertThat(foldOf(Orientation.HORIZONTAL, State.FLAT, separates = true)).isEqualTo(Fold.None)
    }

    private val hinge = IntRect(400, 0, 440, 800)

    private fun foldOf(orientation: Orientation, state: State, separates: Boolean): Fold {
        val feature: FoldingFeature = mock {
            on { this.bounds } doReturn Rect(400, 0, 440, 800)
            on { this.orientation } doReturn orientation
            on { this.state } doReturn state
            on { isSeparating } doReturn separates
        }
        return windowLayoutOf(840.dp, 800.dp, listOf(feature)).fold
    }
}
