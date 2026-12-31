package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** What WCAG 2 asks of text. */
internal const val AA_TEXT = 4.5

/** What WCAG 2 asks of an icon or a control's edge. */
internal const val AA_CONTROL = 3.0

/** WCAG 2's ratio between two opaque colours. */
internal fun contrastRatio(a: Color, b: Color): Double {
    val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
    val darker = minOf(a.luminance(), b.luminance()).toDouble()
    return (lighter + 0.05) / (darker + 0.05)
}
