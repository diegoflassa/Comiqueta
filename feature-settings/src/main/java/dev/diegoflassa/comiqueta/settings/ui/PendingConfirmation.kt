package dev.diegoflassa.comiqueta.settings.ui

import android.net.Uri
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update

/** The destructive action the Settings screen is asking about. */
sealed interface PendingConfirmation {
    val kind: ConfirmationKind

    data class RemoveFolder(val folder: Uri) : PendingConfirmation {
        override val kind: ConfirmationKind get() = ConfirmationKind.REMOVE_FOLDER
    }

    data object ClearLibrary : PendingConfirmation {
        override val kind: ConfirmationKind get() = ConfirmationKind.CLEAR_LIBRARY
    }

    data object RescanFolders : PendingConfirmation {
        override val kind: ConfirmationKind get() = ConfirmationKind.RESCAN_FOLDERS
    }
}

/** What a [PendingConfirmation] is called in saved state and in the logs. */
enum class ConfirmationKind { REMOVE_FOLDER, CLEAR_LIBRARY, RESCAN_FOLDERS }

/**
 * The one question the Settings screen is asking, kept in the state and in saved state together, so that it outlives
 * the process and is answered once.
 */
internal class ConfirmationHolder(
    private val savedState: SettingsSavedState,
    private val state: MutableStateFlow<SettingsUIState>
) {
    fun ask(confirmation: PendingConfirmation) {
        savedState.pendingConfirmation = confirmation
        state.update { it.copy(pendingConfirmation = confirmation) }
        TimberLogger.logI("ConfirmationHolder", "[Comiqueta][Settings] Asking: ${confirmation.kind}")
    }

    /** The user's yes: closes the question and hands it over, to one caller only. */
    fun confirm(): PendingConfirmation? {
        val confirmed = take()
        TimberLogger.logI(
            "ConfirmationHolder",
            "[Comiqueta][Settings] ${confirmed?.let { "Confirmed: ${it.kind}" } ?: "Confirm with nothing to confirm"}"
        )
        return confirmed
    }

    /** The user's no. */
    fun dismiss() {
        take()?.let { TimberLogger.logI("ConfirmationHolder", "[Comiqueta][Settings] Dismissed: ${it.kind}") }
    }

    /** A question about a folder that is no longer monitored, restored after process death, closes without acting. */
    fun dropIfFolderGone(folders: List<Uri>) {
        val asked = state.value.pendingConfirmation as? PendingConfirmation.RemoveFolder ?: return
        if (asked.folder in folders) return
        take()
        TimberLogger.logI("ConfirmationHolder", "[Comiqueta][Settings] Question closed: its folder is gone")
    }

    private fun take(): PendingConfirmation? {
        val taken = state.getAndUpdate { it.copy(pendingConfirmation = null) }.pendingConfirmation
        if (taken != null) savedState.pendingConfirmation = null
        return taken
    }
}
