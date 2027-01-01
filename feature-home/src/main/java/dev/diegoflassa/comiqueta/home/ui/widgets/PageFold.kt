package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout

/** Where a hinge running down the window parts an area: the area's width before it, and the hinge's own. */
internal data class PageFold(val before: Dp, val hinge: Dp)

/**
 * The hinge of a window folded like a book, as it crosses an area that starts [areaLeft] pixels into the window; null
 * when there is no such fold, or when a side of it has no room for more than its margins.
 */
@Composable
internal fun pageFold(windowLayout: WindowLayout, areaLeft: Int): PageFold? {
    val hinge = (windowLayout.fold as? Fold.Book)?.hinge ?: return null
    val windowWidth = LocalWindowInfo.current.containerSize.width
    return with(LocalDensity.current) {
        val margins = windowLayout.sideMargin.roundToPx() * 2
        val before = hinge.left - areaLeft
        val hasRoom = before > margins && windowWidth - hinge.right > margins
        if (hasRoom) PageFold(before = before.toDp(), hinge = hinge.width.toDp()) else null
    }
}

/**
 * In a window folded like a book, starts where the area does and ends [margin] before the hinge. What holds this fixes
 * its width, which wrapContentWidth lets go of.
 */
internal fun Modifier.endingBefore(fold: PageFold?, margin: Dp): Modifier =
    if (fold == null) this else wrapContentWidth(Alignment.Start).width(fold.before - margin * 2)
