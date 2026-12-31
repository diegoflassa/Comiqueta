package dev.diegoflassa.comiqueta.viewer.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.createBitmap
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.graphics.Color as AndroidColor

/** The colour taken for a page's border: of its edges only, the one most of them have. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PageEdgeSamplerTest {

    @Test
    fun `a white border and a black one are read whatever is drawn inside them`() {
        assertThat(edgeColorOf(page(border = AndroidColor.WHITE, inside = AndroidColor.RED))).isEqualTo(Color.White)
        assertThat(edgeColorOf(page(border = AndroidColor.BLACK, inside = AndroidColor.RED))).isEqualTo(Color.Black)
    }

    @Test
    fun `where the edges differ, what most of the border is wins`() {
        val page = page(border = AndroidColor.RED, inside = AndroidColor.RED)
        Canvas(page).drawRect(0f, 0f, WIDTH.toFloat(), MARGIN, paint(AndroidColor.BLUE))

        assertThat(edgeColorOf(page)).isEqualTo(Color.Red)
    }

    @Test
    fun `a border drawn on nothing is the paper under it`() {
        assertThat(edgeColorOf(page(border = AndroidColor.TRANSPARENT, inside = AndroidColor.RED))).isEqualTo(Color.White)
    }

    @Test
    fun `a border half seen through is mixed with the paper`() {
        val halfBlack = AndroidColor.argb(HALF, 0, 0, 0)

        val edge = edgeColorOf(page(border = halfBlack, inside = halfBlack))

        assertThat(edge.red).isWithin(TOLERANCE).of(0.5f)
        assertThat(edge.green).isEqualTo(edge.red)
        assertThat(edge.blue).isEqualTo(edge.red)
    }

    @Test
    fun `a page of one pixel is its own border`() {
        val page = createBitmap(1, 1).apply { eraseColor(AndroidColor.GREEN) }

        assertThat(edgeColorOf(page)).isEqualTo(Color.Green)
    }

    private fun page(border: Int, inside: Int): Bitmap = createBitmap(WIDTH, HEIGHT).apply {
        eraseColor(border)
        Canvas(this).drawRect(MARGIN, MARGIN, WIDTH - MARGIN, HEIGHT - MARGIN, paint(inside))
    }

    private fun paint(color: Int) = Paint().apply { this.color = color }

    private companion object {
        const val WIDTH = 200
        const val HEIGHT = 300
        const val MARGIN = 10f
        const val HALF = 128
        const val TOLERANCE = 0.01f
    }
}
