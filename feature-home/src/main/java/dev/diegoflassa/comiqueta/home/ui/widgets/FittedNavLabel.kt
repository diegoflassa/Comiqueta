package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp

/** A shrunk size is measured again, because a smaller `sp` is not scaled by exactly the same factor. */
private const val FITTING_TRIES = 3

/**
 * [style] at the size where the longest of the bar's names fits [room] on one line: one size for all four, and never
 * larger than the reader's font size asks for. At a large font size a name would otherwise break in two, and the bar
 * would cut the second half off.
 */
@Composable
internal fun fittedToOneLine(style: TextStyle, room: Dp): TextStyle {
    val names = HomeDestination.entries.map { stringResource(it.label) }
    val measurer = rememberTextMeasurer()
    val roomPx = with(LocalDensity.current) { room.toPx() }

    var fitted = style
    repeat(FITTING_TRIES) {
        // The open destination's name is bold, which is the widest any name gets
        val widest = names.maxOf { name ->
            measurer.measure(
                text = name,
                style = fitted.copy(fontWeight = FontWeight.Bold),
                softWrap = false,
                maxLines = 1
            ).size.width
        }
        if (widest <= roomPx) return fitted
        val shrink = roomPx / widest
        fitted = fitted.copy(fontSize = fitted.fontSize * shrink, lineHeight = fitted.lineHeight * shrink)
    }
    return fitted
}
