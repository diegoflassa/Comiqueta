package dev.diegoflassa.comiqueta.settings.ui

import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode

object SettingsScreenTestTags {
    const val ROOT = "settings_screen"
    const val BACK_BUTTON = "settings_back_button"
    const val LIST = "settings_list"
    const val LOADING = "settings_loading"
    const val ADD_FOLDER_BUTTON = "settings_add_folder_button"
    const val FOLDER_ITEM = "settings_folder_item"
    const val CLEAR_LIBRARY_ENTRY = "settings_clear_library_entry"
    const val CONFIRM_DIALOG = "settings_confirm_dialog"
    const val CONFIRM_BUTTON = "settings_confirm_button"
    const val CANCEL_BUTTON = "settings_cancel_button"

    /** The option that chooses [mode]. */
    fun themeOption(mode: AppThemeMode): String = "SETTINGS_THEME_${mode.name}"

    /** The option that makes the reader lay pages out as [mode]. */
    fun readingModeOption(mode: ReadingMode): String = "settings_reading_mode_${mode.name.lowercase()}"
}
