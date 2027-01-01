package dev.diegoflassa.comiqueta.core.ui.preview

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint

private const val PAGE_WIDTH = 400
private const val PAGE_HEIGHT = 600
private const val MARGIN = 0.06f
private const val FIRST_ROW_END = 0.38f
private const val SECOND_ROW_END = 0.68f
private const val SPLIT = 0.55f
private const val BALLOON_WIDTH = 0.5f
private const val BALLOON_HEIGHT = 0.12f

private const val PAPER = 0xFFF4EFE4
private const val BALLOON = 0xFFFFFFFF
private const val BLUE_INK = 0xFF2F5D8A
private const val RED_INK = 0xFF8A3B2F
private const val GREEN_INK = 0xFF3F7A4C
private const val PURPLE_INK = 0xFF6B4C8A
private const val OCHRE_INK = 0xFF8A6D2F

private val inks = listOf(BLUE_INK, RED_INK, GREEN_INK, PURPLE_INK, OCHRE_INK).map { Color(it) }

/**
 * A comic page or cover drawn in code, so that a preview needs no picture from anywhere. [number] picks the colours.
 */
fun previewArt(number: Int, width: Int = PAGE_WIDTH, height: Int = PAGE_HEIGHT): ImageBitmap {
    val art = ImageBitmap(width, height)
    val canvas = Canvas(art)
    val margin = width * MARGIN
    val right = width - margin
    val split = width * SPLIT
    val firstEnd = height * FIRST_ROW_END
    val secondEnd = height * SECOND_ROW_END

    fun fill(color: Color, area: Rect) = canvas.drawRect(area, Paint().apply { this.color = color })

    fill(Color(PAPER), Rect(0f, 0f, width.toFloat(), height.toFloat()))
    val panels = listOf(
        Rect(margin, margin, right, firstEnd),
        Rect(margin, firstEnd + margin, split, secondEnd),
        Rect(split + margin, firstEnd + margin, right, secondEnd),
        Rect(margin, secondEnd + margin, right, height - margin),
    )
    panels.forEachIndexed { index, panel -> fill(inks[(number + index).mod(inks.size)], panel) }
    fill(Color(BALLOON), Rect(margin * 2, margin * 2, width * BALLOON_WIDTH, margin * 2 + height * BALLOON_HEIGHT))
    return art
}
