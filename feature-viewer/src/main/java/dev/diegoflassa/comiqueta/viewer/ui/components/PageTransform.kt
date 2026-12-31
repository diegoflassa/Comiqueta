package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

/** The page at fit: the smallest scale, where one finger turns the page instead of panning. */
internal const val MIN_PAGE_SCALE = 1f

/** The furthest a pinch zooms in. */
internal const val MAX_PAGE_SCALE = 5f

/**
 * Above this scale the page counts as zoomed in: the page curl's navigation stays locked, and a page that becomes
 * current again is restored at the zoom the reader left it at.
 */
internal const val ZOOMED_IN_SCALE = 1.01f

/** Releasing the fingers at or below this scale drops the page back to fit (KI-02, part 3). */
internal const val SNAP_TO_FIT_SCALE = 1.05f

/**
 * The scale and translation of one page of the paged reader, and the arithmetic of the pinch-zoom and pan that move
 * it (KI-01 and KI-02 in `conductor/knowledge/`).
 *
 * Pure, so the JVM pins what used to be reachable only on a device. [ZoomablePage] reads the pointer events and
 * applies these functions; every decision about the numbers is made here.
 */
internal data class PageTransform(
    val scale: Float = MIN_PAGE_SCALE,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
) {

    /**
     * Whether the page's gesture handler takes this frame. Two fingers always do. One finger does only while the page
     * is zoomed in, or while a gesture the handler already owns goes on: at fit it falls through, unconsumed, so the
     * page curl turns the page.
     *
     * Written as the negation of the fall-through case, the form the handler has always tested, so a NaN scale is
     * handled exactly as before.
     */
    fun handlesFrame(pressedCount: Int, owningGesture: Boolean): Boolean =
        !(pressedCount < 2 && scale <= MIN_PAGE_SCALE && !owningGesture)

    /**
     * One frame of a gesture the handler owns.
     *
     * - [zoom] applies only while two or more fingers are pressed, and the scale stays within
     *   [MIN_PAGE_SCALE]..[MAX_PAGE_SCALE].
     * - At fit the page is centred. Zoomed in, it scales about [centroid], moves by [pan], and stops at its own edges:
     *   the page is fitted inside [viewport] by [contentAspectRatio], and an axis that still fits once scaled stays
     *   centred.
     * - **The centroid is used only while two or more fingers are pressed, and only when it is a number** (KI-02,
     *   part 1). A NaN centroid times a scale change of zero is still NaN, and one NaN offset poisons every later
     *   frame.
     *
     * [pan] is [Offset.Zero] on a frame where the set of fingers changed, so adding or lifting a finger never jumps
     * the page.
     */
    fun afterFrame(
        pressedCount: Int,
        zoom: Float,
        pan: Offset,
        centroid: Offset,
        viewport: Size,
        contentAspectRatio: Float,
    ): PageTransform {
        val zoomFactor = if (pressedCount >= 2) zoom else 1f
        val newScale = (scale * zoomFactor).coerceIn(MIN_PAGE_SCALE, MAX_PAGE_SCALE)
        // Not `newScale <= MIN_PAGE_SCALE`: a NaN scale centres the page, as it always has.
        if (!(newScale > MIN_PAGE_SCALE)) {
            return PageTransform(scale = newScale, offsetX = 0f, offsetY = 0f)
        }

        val fitted = fittedSize(viewport, contentAspectRatio)
        val maxTranslateX = (fitted.width * newScale - viewport.width).coerceAtLeast(0f) / 2f
        val maxTranslateY = (fitted.height * newScale - viewport.height).coerceAtLeast(0f) / 2f

        var x = offsetX
        var y = offsetY
        if (pressedCount >= 2 && !centroid.x.isNaN() && !centroid.y.isNaN()) {
            val scaleDelta = newScale / scale - 1
            x -= (centroid.x - x) * scaleDelta
            y -= (centroid.y - y) * scaleDelta
        }
        return PageTransform(
            scale = newScale,
            offsetX = (x + pan.x).coerceIn(-maxTranslateX, maxTranslateX),
            offsetY = (y + pan.y).coerceIn(-maxTranslateY, maxTranslateY),
        )
    }

    /**
     * Every finger is up. A residual zoom at or below [SNAP_TO_FIT_SCALE], or an offset that is not a number, drops
     * the page back to fit (KI-02, parts 2 and 3): the recovery for any NaN that got past [afterFrame]'s guard, which
     * would otherwise keep the page zoomed and the navigation locked for good.
     */
    fun settled(): PageTransform =
        if (scale <= SNAP_TO_FIT_SCALE || offsetX.isNaN() || offsetY.isNaN()) PageTransform() else this
}

/**
 * Width over height of what the page shows: one page, or two side by side at the first page's height, the way the
 * spread's row lays them out.
 */
internal fun spreadAspectRatio(primaryWidth: Int, primaryHeight: Int, secondaryWidth: Int?): Float {
    val width = primaryWidth.toFloat()
    val height = primaryHeight.toFloat()
    return if (secondaryWidth != null) (width + secondaryWidth.toFloat()) / height else width / height
}

/**
 * Width over height of a spread whose pages stand [gap] apart in [viewport]. [pagesRatio] is theirs when they touch: they
 * are fitted in the room the gap leaves, and the gap, which does not shrink with them, then counts as part of the spread.
 */
internal fun ratioAcrossGap(pagesRatio: Float, gap: Float, viewport: Size): Float {
    if (gap <= 0f) return pagesRatio
    val pages = fittedSize(Size(viewport.width - gap, viewport.height), pagesRatio)
    return (pages.width + gap) / pages.height
}

/** The size content of [contentAspectRatio] takes when fitted inside [viewport] - `ContentScale.Fit`. */
private fun fittedSize(viewport: Size, contentAspectRatio: Float): Size {
    val viewportAspectRatio = viewport.width / viewport.height
    return if (contentAspectRatio > viewportAspectRatio) {
        Size(viewport.width, viewport.width / contentAspectRatio)
    } else {
        Size(viewport.height * contentAspectRatio, viewport.height)
    }
}
