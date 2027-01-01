package dev.diegoflassa.comiqueta.viewer.ui

import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode

object ViewerScreenTestTags {
    const val ROOT = "viewer_screen"
    const val TOP_BAR = "viewer_top_bar"
    const val BACK_BUTTON = "viewer_back_button"
    const val MENU_BUTTON = "viewer_menu_button"
    const val SET_AS_COVER_ITEM = "viewer_set_as_cover_item"
    const val READING_DIRECTION_ITEM = "viewer_reading_direction_item"
    const val LOADING = "viewer_loading"
    const val ERROR_TEXT = "viewer_error_text"
    const val RETRY_BUTTON = "viewer_retry_button"
    const val LEAVE_BUTTON = "viewer_leave_button"
    const val NO_COMIC = "viewer_no_comic"
    const val PAGE_AREA = "viewer_page_area"
    const val BOTTOM_BAR = "viewer_bottom_bar"
    const val PAGE_SLIDER = "viewer_page_slider"
    const val PAGE_NUMBER = "viewer_page_number"
    const val PAGE_RETRY_BUTTON = "viewer_page_retry_button"

    fun readingModeItem(mode: ReadingMode): String = "viewer_reading_mode_${mode.name.lowercase()}"
}
