package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import android.graphics.Rect as AndroidRect

// The excluded strip on each side edge is one input wide and this many inputs tall
private const val EXCLUSION_HEIGHT_IN_INPUTS = 5

/**
 * Keeps the system's back gesture off the middle of both side edges, where a page is dragged from. Returns what to call
 * with the screen's coordinates.
 */
@Composable
internal fun rememberEdgeGestureExclusion(): (LayoutCoordinates) -> Unit {
    val density = LocalDensity.current
    val view = LocalView.current
    var exclusionRects by retain { mutableStateOf<List<AndroidRect>>(emptyList()) }

    val exclusionWidthPx = with(density) { ComiquetaTheme.dimen.inputHeight.roundToPx() }
    val exclusionHeightPx = with(density) { (ComiquetaTheme.dimen.inputHeight * EXCLUSION_HEIGHT_IN_INPUTS).roundToPx() }

    DisposableEffect(exclusionRects) {
        view.systemGestureExclusionRects = exclusionRects
        onDispose {
            view.systemGestureExclusionRects = emptyList()
        }
    }

    return { coordinates ->
        val bounds = coordinates.boundsInWindow()

        val centerY = (bounds.top + bounds.bottom) / 2
        val halfHeight = (exclusionHeightPx / 2).toFloat()

        val top = (centerY - halfHeight).coerceAtLeast(bounds.top).toInt()
        val bottom = (centerY + halfHeight).coerceAtMost(bounds.bottom).toInt()

        val leftStrip = AndroidRect(
            bounds.left.toInt(),
            top,
            (bounds.left + exclusionWidthPx).toInt(),
            bottom
        )
        val rightStrip = AndroidRect(
            (bounds.right - exclusionWidthPx).toInt(),
            top,
            bounds.right.toInt(),
            bottom
        )
        exclusionRects = listOf(leftStrip, rightStrip)
    }
}
