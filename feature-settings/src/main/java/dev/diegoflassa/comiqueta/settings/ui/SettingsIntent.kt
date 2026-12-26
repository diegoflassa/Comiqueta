package dev.diegoflassa.comiqueta.settings.ui

import android.app.Activity
import android.net.Uri
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

sealed interface SettingsIntent {
    data object LoadInitialData : SettingsIntent
    data class RefreshPermissionStatuses(val activity: Activity) : SettingsIntent
    data class RequestPermission(val permission: String) : SettingsIntent
    data class PermissionResults(
        val results: Map<String, PermissionDisplayStatus>,
        val activity: Activity
    ) : SettingsIntent

    data class RemoveFolderClicked(val folderUri: Uri) : SettingsIntent
    data class ConfirmRemoveFolder(val folderUri: Uri) : SettingsIntent
    data object OpenAppSettingsClicked : SettingsIntent
    data object AddFolderClicked : SettingsIntent
    data class FolderSelected(val uri: Uri) : SettingsIntent
    data object FolderPickerCancelled : SettingsIntent
    data class OpenFolder(val uri: Uri) : SettingsIntent
    data object NavigateToCategoriesClicked : SettingsIntent
    data class UpdateViewerPagesToPreloadAhead(val count: Int) : SettingsIntent
    data object ClearLocalDatabaseClicked : SettingsIntent
    data object ConfirmClearLocalDatabase : SettingsIntent
    data object RescanComicFoldersClicked : SettingsIntent
    data object ConfirmRescanComicFolders : SettingsIntent
    data class UpdateWebtoonMode(val enabled: Boolean) : SettingsIntent
    data class UpdateDoublePageView(val enabled: Boolean) : SettingsIntent
    data class UpdatePageFlipSoundEnabled(val enabled: Boolean) : SettingsIntent
}
