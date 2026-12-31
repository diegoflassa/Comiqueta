package dev.diegoflassa.comiqueta.viewer.data

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import android.graphics.Color as AndroidColor

private const val SAMPLES_PER_EDGE = 64
private const val OPAQUE = 255

/**
 * The colour of a page's border: the median, channel by channel, of points spread along its four edges, so that a
 * frame number or a torn corner does not tint it. What is transparent counts as the paper drawn under the page.
 * [page] has to be readable, so not yet in graphics memory.
 */
internal fun edgeColorOf(page: Bitmap): Color {
    val right = page.width - 1
    val bottom = page.height - 1
    val paper = ReaderColors.comicPagePaper.toArgb()
    val points = (0 until SAMPLES_PER_EDGE).flatMap { step ->
        val x = right * step / (SAMPLES_PER_EDGE - 1)
        val y = bottom * step / (SAMPLES_PER_EDGE - 1)
        listOf(page.getPixel(x, 0), page.getPixel(x, bottom), page.getPixel(0, y), page.getPixel(right, y))
    }.map { it.over(paper) }

    fun median(channel: (Int) -> Int) = points.map(channel).sorted()[points.size / 2]
    return Color(median(AndroidColor::red), median(AndroidColor::green), median(AndroidColor::blue))
}

/** This colour as it shows on [paper]. */
private fun Int.over(paper: Int): Int {
    val alpha = AndroidColor.alpha(this)
    if (alpha == OPAQUE) return this
    fun mix(channel: (Int) -> Int) = (channel(this) * alpha + channel(paper) * (OPAQUE - alpha)) / OPAQUE
    return AndroidColor.rgb(mix(AndroidColor::red), mix(AndroidColor::green), mix(AndroidColor::blue))
}
