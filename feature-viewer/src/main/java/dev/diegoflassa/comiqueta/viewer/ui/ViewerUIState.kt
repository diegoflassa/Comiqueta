package dev.diegoflassa.comiqueta.viewer.ui

import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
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
    val isMangaMode: Boolean = false,
    val isWebtoonMode: Boolean = false,
    val isDoublePageMode: Boolean = false,
    val isPageFlipSoundEnabled: Boolean = false,
    val loadedThumbnails: Map<Int, ImageBitmap?> = emptyMap(),
    val isLoadingThumbnail: Set<Int> = emptySet(),
    // Set as cover is in flight: the menu item is disabled until the write ends (UI_RULES §19).
    val isSettingCover: Boolean = false,
    // Zoom state - persisted in ViewModel for robustness
    val zoomScale: Float = 1f,
    val zoomOffsetX: Float = 0f,
    val zoomOffsetY: Float = 0f
) {
    companion object {
        const val DEFAULT_VIEWER_PAGES_TO_PRELOAD_AHEAD = 1
    }
}
