package dev.diegoflassa.comiqueta.core.ui.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import dev.diegoflassa.comiqueta.core.ui.extensions.findActivity
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map

/** The room the window has side to side, by where it starts: below 600 dp, then 600, 840, 1200 and 1600. */
enum class WidthClass { COMPACT, MEDIUM, EXPANDED, LARGE, EXTRA_LARGE }

/** The room the window has top to bottom, by where it starts: below 480 dp, then 480 and 900. */
enum class HeightClass { COMPACT, MEDIUM, EXPANDED }

/** A fold or hinge the layout keeps clear of, with where it is in the window, in pixels. */
sealed interface Fold {
    data object None : Fold

    /** The hinge runs top to bottom: a part on each side. */
    data class Book(val hinge: IntRect) : Fold

    /** The hinge runs side to side and the device is half open: a part above, a part below. */
    data class Tabletop(val hinge: IntRect) : Fold
}

/**
 * The window the app is in. Screens take it as a parameter, so that a test or a preview can hand in any window. With no
 * fold data there is no fold, and everything is one pane.
 */
data class WindowLayout(
    val widthClass: WidthClass,
    val heightClass: HeightClass,
    /** Wider than tall. From the window, never from how the device is held. */
    val isLandscape: Boolean,
    val fold: Fold = Fold.None,
) {
    /** Between the content and the sides of the window. */
    val sideMargin: Dp get() = if (widthClass == WidthClass.COMPACT) 16.dp else 24.dp
}

/** A portrait phone where nothing gives an answer. */
val LocalWindowLayout = compositionLocalOf { WindowLayout(WidthClass.COMPACT, HeightClass.MEDIUM, isLandscape = false) }

/** The window as it is now. It only collects: [windowLayoutOf] decides. */
@Composable
fun rememberWindowLayout(): WindowLayout {
    val activity = LocalContext.current.findActivity()
    val folding = remember(activity) {
        activity?.let { window ->
            WindowInfoTracker.getOrCreate(window).windowLayoutInfo(window)
                .map { info -> info.displayFeatures.filterIsInstance<FoldingFeature>() }
        } ?: emptyFlow()
    }
    val folds by folding.collectAsStateWithLifecycle(emptyList())
    val size = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) { windowLayoutOf(size.width.toDp(), size.height.toDp(), folds) }
}

internal fun windowLayoutOf(width: Dp, height: Dp, folds: List<FoldingFeature> = emptyList()) = WindowLayout(
    widthClass = when {
        width >= 1600.dp -> WidthClass.EXTRA_LARGE
        width >= 1200.dp -> WidthClass.LARGE
        width >= 840.dp -> WidthClass.EXPANDED
        width >= 600.dp -> WidthClass.MEDIUM
        else -> WidthClass.COMPACT
    },
    heightClass = when {
        height >= 900.dp -> HeightClass.EXPANDED
        height >= 480.dp -> HeightClass.MEDIUM
        else -> HeightClass.COMPACT
    },
    isLandscape = width > height,
    fold = folds.map { it.toFold() }.firstOrNull { it != Fold.None } ?: Fold.None,
)

/** A flat hinge that does not separate the window asks for nothing. */
private fun FoldingFeature.toFold(): Fold {
    val hinge = IntRect(bounds.left, bounds.top, bounds.right, bounds.bottom)
    val isHalfOpen = state == FoldingFeature.State.HALF_OPENED
    return when {
        orientation == FoldingFeature.Orientation.VERTICAL && (isHalfOpen || isSeparating) -> Fold.Book(hinge)
        orientation == FoldingFeature.Orientation.HORIZONTAL && isHalfOpen -> Fold.Tabletop(hinge)
        else -> Fold.None
    }
}
