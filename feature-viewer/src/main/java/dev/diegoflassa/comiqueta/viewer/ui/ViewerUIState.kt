package dev.diegoflassa.comiqueta.viewer.ui

import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.model.ComicFileType

/**
 * Represents the state of the Comic Viewer screen.
 */
data class ViewerUIState(
    val comicTitle: String = "",
    val comicPath: Uri = Uri.EMPTY,
    val loadedPages: Map<Int, ImageBitmap?> = emptyMap(),
    val currentPage: Int = 0,
    val pageCount: Int = 0,
    val fileType: ComicFileType? = null,
    // Shown when a comic opens, so that the way back is found; the first page turn puts them away.
    val isUiVisible: Boolean = true,
    // Why the comic did not open. It stays until the comic is tried again or another one is opened.
    val openError: String? = null,
    val pagesToPreloadLogic: Int = DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD,
    val isLoadingPage: Set<Int> = emptySet(),
    // Pages that could not be had. Each says so and offers Retry, until it leaves the pages in hand.
    val failedPages: Set<Int> = emptySet(),
    // What the user chose for this comic, null until they do
    val chosenDirection: ReadingDirection? = null,
    // The comic's own ComicInfo.xml says it is read from right to left
    val isFileRightToLeft: Boolean = false,
    // Settings', for a comic with neither
    val defaultDirection: ReadingDirection = ReadingDirection.LEFT_TO_RIGHT,
    val readingMode: ReadingMode = ReadingMode.SINGLE,
    // Of the window the reader is in, for the automatic mode
    val hasRoomForTwoPages: Boolean = false,
    // The comic's last page was on screen when the layout changed: it stays read until the reader goes to another page.
    val hasSeenLastPage: Boolean = false,
    val isPageFlipSoundEnabled: Boolean = false,
    val pageFlipSoundVolume: Int = ViewerPreferences.DEFAULT_PAGE_FLIP_SOUND_VOLUME,
    // "Match the edges to the page", as chosen in Settings
    val isEdgeMatchingEnabled: Boolean = false,
    // The border colour of each decoded page that was read with the switch on
    val pageEdgeColors: Map<Int, Color> = emptyMap(),
    val loadedThumbnails: Map<Int, ImageBitmap?> = emptyMap(),
    val isLoadingThumbnail: Set<Int> = emptySet(),
    // Set as cover is in flight: the menu item is disabled until the write ends (UI_RULES §19).
    val isSettingCover: Boolean = false,
    // Zoom state - persisted in ViewModel for robustness
    val zoomScale: Float = 1f,
    val zoomOffsetX: Float = 0f,
    val zoomOffsetY: Float = 0f
) {
    /** Which way the open comic is read: what was chosen for it, else what its file says, else the default. */
    val readingDirection: ReadingDirection
        get() = chosenDirection ?: if (isFileRightToLeft) ReadingDirection.RIGHT_TO_LEFT else defaultDirection

    val pageLayout: PageLayout get() = readingMode.layoutIn(hasRoomForTwoPages)
    val isDoublePageMode: Boolean get() = pageLayout == PageLayout.DOUBLE
    val isWebtoonMode: Boolean get() = pageLayout == PageLayout.WEBTOON
    /** Whether the sheet behind a page takes the page's border colour: in the paged layouts only. */
    val matchesEdges: Boolean get() = isEdgeMatchingEnabled && !isWebtoonMode

    /** The pages on screen now: both of a spread in the two-page layout. */
    val pagesOnScreen: List<Int>
        get() = if (isDoublePageMode) pagesOfSpread(spreadOf(currentPage), pageCount) else listOf(currentPage)

    companion object {
        const val DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD = 1
    }
}
