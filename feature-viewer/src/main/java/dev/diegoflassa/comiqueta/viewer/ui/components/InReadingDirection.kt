package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection

/**
 * Lays [content] out the way the comic is read, whatever the phone's language: a slider and a lazy row follow the layout
 * direction, in what they draw, in how they are dragged and in the order a screen reader takes. It is there both ways, so
 * that a change of direction loses no state.
 */
@Composable
internal fun InReadingDirection(direction: ReadingDirection, content: @Composable () -> Unit) {
    val layoutDirection =
        if (direction == ReadingDirection.RIGHT_TO_LEFT) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection, content = content)
}
