package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.ui.graphics.Color

/**
 * The reader's colours, the same in both themes: a page is read on black whatever the rest of the app is drawn on.
 * The last three are for what is drawn over a cover, which can be any colour. ReaderColorsContrastTest measures them.
 */
object ReaderColors {
    private const val BAR_ALPHA = 0.88f
    private const val COVER_SCRIM_ALPHA = 0.72f

    /** Under a page drawn on a transparent background. */
    val comicPagePaper = Color(Tones.WHITE)

    /** Round the page. */
    val viewerBackdrop = Color(Tones.BLACK)

    /** Both bars, and the menu that opens from them. */
    val viewerBarSurface = Color(Tones.GREY_6).copy(alpha = BAR_ALPHA)
    val viewerBarText = Color(Tones.GREY_95)
    val viewerBarTextSecondary = Color(Tones.GREY_80_VARIANT)

    /** What is left of the page slider's track, ahead of its thumb. */
    val viewerSliderRest = Color(Tones.GREY_60)

    /** Round the thumbnail of the page being read. */
    val viewerThumbnailRing = Color(Tones.WHITE)

    /** Where a page's artwork is not there. */
    val viewerPlaceholder = Color(Tones.GREY_12)
    val onViewerPlaceholder = Color(Tones.GREY_85)

    /** Why a comic did not open, on the backdrop. */
    val viewerErrorOnBlack = Color(Tones.RED_80)

    /** The ground of what is drawn over a cover, what stands on it, and the tick of a comic that was read. */
    val coverScrim = Color(Tones.BLACK).copy(alpha = COVER_SCRIM_ALPHA)
    val onCoverScrim = Color(Tones.WHITE)
    val coverReadTint = Color(Tones.GREEN_80)
}
