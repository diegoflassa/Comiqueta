package dev.diegoflassa.comiqueta.settings.ui

import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle

private const val KEY_CONFIRMATION = "settings_confirmation_kind"
private const val KEY_CONFIRMATION_FOLDER = "settings_confirmation_folder"
private const val KEY_REFUSED_PERMISSIONS = "settings_refused_permissions"

/** What Settings keeps across process death: the question on screen, and the permissions refused for good. */
internal class SettingsSavedState(private val handle: SavedStateHandle) {

    var pendingConfirmation: PendingConfirmation?
        get() {
            val name = handle.get<String>(KEY_CONFIRMATION) ?: return null
            return when (ConfirmationKind.entries.firstOrNull { it.name == name }) {
                ConfirmationKind.REMOVE_FOLDER -> handle.get<String>(KEY_CONFIRMATION_FOLDER)
                    ?.let { PendingConfirmation.RemoveFolder(it.toUri()) }

                ConfirmationKind.CLEAR_LIBRARY -> PendingConfirmation.ClearLibrary
                ConfirmationKind.RESCAN_FOLDERS -> PendingConfirmation.RescanFolders
                null -> null
            }
        }
        set(value) {
            handle[KEY_CONFIRMATION] = value?.kind?.name
            handle[KEY_CONFIRMATION_FOLDER] = (value as? PendingConfirmation.RemoveFolder)?.folder?.toString()
        }

    var refusedPermissions: Set<String>
        get() = handle.get<ArrayList<String>>(KEY_REFUSED_PERMISSIONS)?.toSet().orEmpty()
        set(value) {
            handle[KEY_REFUSED_PERMISSIONS] = ArrayList(value)
        }
}
