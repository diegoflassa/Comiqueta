package dev.diegoflassa.comiqueta.viewer.ui

import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode

/**
 * Represents user actions or events for the Comic Viewer screen,
 * to be processed by the ViewerViewModel.
 */
sealed interface ViewerIntent {
    /**
     * Intent to load a comic from the given URI string.
     * The ViewModel will handle conversion to Uri.
     * @param uriString The string representation of the comic file's URI.
     * @param screenId Which opening of the viewer asks. It is the one whose [ReleaseComic] counts.
     */
    data class LoadComic(val uriString: String, val screenId: String = "") : ViewerIntent

    /**
     * Intent to navigate to a specific page (0-indexed).
     * Corresponds to ViewerViewModel's GoToPage event.
     * @param pageNumber The 0-based index of the page to navigate to.
     * @param byTurningThePage The reader turned or scrolled the page itself, rather than choosing one on the bars.
     */
    data class GoToPage(val pageNumber: Int, val byTurningThePage: Boolean = false) : ViewerIntent

    /** The next page or the previous one: [by] is how far. */
    sealed interface PageTurn : ViewerIntent {
        val by: Int
    }

    /**
     * Intent to navigate to the next page.
     */
    data object NavigateNextPage : PageTurn {
        override val by = 1
    }

    /**
     * Intent to navigate to the previous page.
     */
    data object NavigatePreviousPage : PageTurn {
        override val by = -1
    }

    /**
     * Intent to try a page that could not be shown again. Only the first of several does anything.
     * @param pageNumber The 0-based index of the page.
     */
    data class RetryPage(val pageNumber: Int) : ViewerIntent

    /**
     * Intent to toggle the visibility of the viewer's UI controls.
     * Corresponds to ViewerViewModel's ToggleUiVisibility event.
     */
    data object ToggleUiVisibility : ViewerIntent

    /**
     * Intent to open again the comic that did not open. Only the first of several does anything.
     */
    data object RetryOpen : ViewerIntent

    /**
     * Intent to load a low-resolution thumbnail for a specific page.
     * @param pageNumber The 0-based index of the page.
     */
    data class LoadThumbnail(val pageNumber: Int) : ViewerIntent

    /**
     * Intent to update the current zoom state.
     * @param scale The zoom scale factor (1.0 = no zoom)
     * @param offsetX The horizontal pan offset
     * @param offsetY The vertical pan offset
     */
    data class UpdateZoom(val scale: Float, val offsetX: Float, val offsetY: Float) : ViewerIntent

    /**
     * Intent to set the current page as the comic's cover.
     */
    data object SetAsCover : ViewerIntent

    /**
     * The direction chosen in the reader's menu for the open comic, and saved for it alone. It carries the one wanted
     * rather than asking to switch, so a second tap asks for the same (UI_RULES §19 exempt).
     */
    data class ChooseReadingDirection(val direction: ReadingDirection) : Layout

    /**
     * The viewer left the screen. A page not yet stayed on long enough to be saved is not saved (KI-08).
     */
    data object ViewerClosed : ViewerIntent

    /**
     * The viewer closed for good, not to be drawn again at once as on a rotation: the comic's local copy and its images
     * can go. A viewer that opened since, over the closing one, keeps them.
     * @param screenId The closing screen's, as it gave in [LoadComic].
     */
    data class ReleaseComic(val screenId: String = "") : ViewerIntent

    /**
     * The app went to the background, or came back from it: out of sight, only the pages on screen are worth keeping.
     */
    data class InBackground(val isInBackground: Boolean) : ViewerIntent

    /** How the pages are laid out and read, and which of them that puts on screen. */
    sealed interface Layout : ViewerIntent

    /**
     * A webtoon put these pages on screen. Several can be there at once, so what to decode does not follow from the
     * current page alone. Said by a webtoon no longer shown, it does nothing.
     * @param pages The 0-based indices of the first and last page on screen.
     */
    data class PagesOnScreen(val pages: IntRange) : Layout

    /**
     * The window the reader is in, which the automatic reading mode goes by.
     * @param hasRoomForTwoPages Whether that mode shows two pages in it.
     */
    data class WindowChanged(val hasRoomForTwoPages: Boolean) : Layout

    /** The reading mode chosen in the reader's menu. [ReadingModeViewModel] saves it. */
    data class ChooseReadingMode(val mode: ReadingMode) : Layout
}
