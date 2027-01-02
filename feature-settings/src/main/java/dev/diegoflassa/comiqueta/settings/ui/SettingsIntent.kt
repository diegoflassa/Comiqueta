package dev.diegoflassa.comiqueta.settings.ui

import android.app.Activity
import android.net.Uri
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus

sealed interface SettingsIntent {
    /** The OS permission rows. */
    sealed interface Permission : SettingsIntent

    /** A destructive action's question: asked, then confirmed or dismissed. */
    sealed interface Confirmation : SettingsIntent

    /** Adding a monitored folder, from the tap to the picker's answer. */
    sealed interface FolderPicker : SettingsIntent

    /** A change to one saved viewer setting. */
    sealed interface ViewerPreference : SettingsIntent

    data object LoadInitialData : SettingsIntent
    data object OpenAppSettingsClicked : SettingsIntent
    data class OpenFolder(val uri: Uri) : SettingsIntent
    data object NavigateToCategoriesClicked : SettingsIntent

    data class RefreshPermissionStatuses(val activity: Activity) : Permission
    data class RequestPermission(val permission: String) : Permission
    data class PermissionResults(
        val results: Map<String, PermissionDisplayStatus>,
        val activity: Activity
    ) : Permission

    data class RemoveFolderClicked(val folderUri: Uri) : Confirmation
    data object ClearLocalDatabaseClicked : Confirmation
    data object RescanComicFoldersClicked : Confirmation

    /** The user's yes to [SettingsUIState.pendingConfirmation]; it acts once, however often it is sent. */
    data object ConfirmPending : Confirmation
    data object DismissConfirmation : Confirmation

    data object AddFolderClicked : FolderPicker
    data class FolderSelected(val uri: Uri) : FolderPicker
    data object FolderPickerCancelled : FolderPicker

    data class UpdateReadingMode(val mode: ReadingMode) : ViewerPreference
    data class UpdateReadingDirection(val direction: ReadingDirection) : ViewerPreference
    data class UpdatePageFlipSoundEnabled(val enabled: Boolean) : ViewerPreference
    data class UpdatePageFlipSoundVolume(val percent: Int) : ViewerPreference
    data class UpdateEdgeMatching(val enabled: Boolean) : ViewerPreference

    /** One page more or fewer to preload, counted from the value the screen has when its turn comes. */
    data class StepViewerPagesToPreload(val step: Int) : SettingsIntent
}
