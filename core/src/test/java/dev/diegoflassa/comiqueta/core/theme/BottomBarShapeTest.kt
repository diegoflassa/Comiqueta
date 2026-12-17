package dev.diegoflassa.comiqueta.core.theme

import android.graphics.Region
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// The design's 56 units at 3 px each, which makes the 360-unit design 1080 px wide.
private const val BODY_HEIGHT_PX = 168
private const val DESIGN_WIDTH_PX = 1080

/** The cut-out belongs to the action button: a bar wider than the design keeps it that size, in the middle. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BottomBarShapeTest {

    @Test
    fun `at the design's proportions the cut-out is in the middle`() {
        assertCutOutInTheMiddle(width = DESIGN_WIDTH_PX)
    }

    @Test
    fun `a wider bar keeps the cut-out's size and stretches only its flat ends`() {
        assertCutOutInTheMiddle(width = 2520)
    }

    private fun assertCutOutInTheMiddle(width: Int) {
        val body = bottomBar(width)
        val middle = width / 2

        assertFalse("the middle is cut out", body.contains(middle, 30))
        assertTrue("flat left of the cut-out", body.contains(middle - 200, 30))
        assertTrue("flat right of the cut-out", body.contains(middle + 200, 30))
        assertTrue("solid under the cut-out", body.contains(middle, 150))
        assertTrue("reaches the left edge", body.contains(5, 30))
        assertTrue("reaches the right edge", body.contains(width - 5, 30))
    }

    private fun bottomBar(width: Int): Region {
        val size = Size(width.toFloat(), BODY_HEIGHT_PX.toFloat())
        val outline = ComiquetaShapes().bottomBarShape
            .createOutline(size, LayoutDirection.Ltr, Density(3f)) as Outline.Generic
        return Region().apply {
            setPath(outline.path.asAndroidPath(), Region(0, 0, width, BODY_HEIGHT_PX))
        }
    }
}
