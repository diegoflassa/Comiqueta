package dev.diegoflassa.comiqueta.settings.ui

import android.net.Uri

/**
 * Represents one-time side effects triggered by the ViewModel, to be handled by the View.
 */
sealed interface SettingsEffect {
    data class LaunchPermissionRequest(val permissionsToRequest: List<String>) : SettingsEffect
    data object NavigateToAppSettingsScreen : SettingsEffect
    data class ShowMessage(val message: String) : SettingsEffect
    data object LaunchFolderPicker : SettingsEffect
    data class LaunchViewFolderIntent(val folderUri: Uri) : SettingsEffect
    data object NavigateToCategoriesScreen : SettingsEffect // Added this line
}
