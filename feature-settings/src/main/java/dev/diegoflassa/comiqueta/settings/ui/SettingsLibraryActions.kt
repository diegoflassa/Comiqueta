package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import android.net.Uri
import androidx.core.net.toUri
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.ClearLibraryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.GetMonitoredFoldersUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.RemoveMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.ui.extensions.folderLabel
import dev.diegoflassa.comiqueta.settings.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import dev.diegoflassa.comiqueta.core.R as CoreR

/**
 * What the Settings screen does to the monitored folders and to the library. Each action answers with the message for
 * the user, so the ViewModel only has to show it.
 */
class SettingsLibraryActions @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getMonitoredFoldersUseCase: GetMonitoredFoldersUseCase,
    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase,
    private val removeMonitoredFolderUseCase: RemoveMonitoredFolderUseCase,
    private val clearLibraryUseCase: ClearLibraryUseCase,
    private val enqueueSafFolderScanWorkerUseCase: IEnqueueSafFolderScanWorkerUseCase
) {
    /** The monitored folders, as stored now. */
    suspend fun folders(): List<Uri> = getMonitoredFoldersUseCase().first().map { it.toUri() }

    suspend fun add(uri: Uri): String = try {
        val result = addMonitoredFolderUseCase(uri.toString())
        TimberLogger.logI("SettingsLibraryActions", "[Comiqueta][Settings] add folder result=$result uri=${LogRedaction.uri(uri)}")
        when (result) {
            AddFolderResult.ADDED -> context.getString(R.string.folder_added, context.folderLabel(uri))
            AddFolderResult.ALREADY_INCLUDED -> context.getString(CoreR.string.common_folder_already_included)
            AddFolderResult.REFUSED -> context.getString(R.string.folder_add_failed, context.folderLabel(uri))
        }
    } catch (cex: CancellationException) {
        throw cex
    } catch (ex: Exception) {
        report("error adding folder uri=${LogRedaction.uri(uri)}", ex)
        context.getString(R.string.error_adding_folder)
    }

    suspend fun remove(folder: Uri): String = try {
        if (removeMonitoredFolderUseCase(folder.toString())) {
            TimberLogger.logD("SettingsLibraryActions", "[Comiqueta][Settings] Removed folder: $folder")
            context.getString(R.string.folder_access_removed, context.folderLabel(folder))
        } else {
            TimberLogger.logW("SettingsLibraryActions", "[Comiqueta][Settings] Failed to remove folder: ${LogRedaction.uri(folder)}")
            context.getString(R.string.folder_access_remove_failed, context.folderLabel(folder))
        }
    } catch (cex: CancellationException) {
        throw cex
    } catch (ex: Exception) {
        report("Error removing folder ${LogRedaction.uri(folder)}", ex)
        context.getString(R.string.error_removing_folder)
    }

    suspend fun clear(): String {
        clearLibraryUseCase()
        TimberLogger.logI("SettingsLibraryActions", "[Comiqueta][Settings] Database cleared by user confirmation")
        return context.getString(R.string.database_cleared)
    }

    suspend fun rescan(): String = try {
        enqueueSafFolderScanWorkerUseCase.invoke(null)
        TimberLogger.logI("SettingsLibraryActions", "[Comiqueta][Settings] Folder rescan started by user confirmation")
        context.getString(R.string.rescan_started)
    } catch (cex: CancellationException) {
        throw cex
    } catch (ex: Exception) {
        report("Failed to enqueue general folder scan worker", ex)
        context.getString(R.string.error_starting_scan)
    }

    private fun report(what: String, ex: Exception) {
        FirebaseCrashlytics.getInstance().recordException(ex)
        TimberLogger.logE("SettingsLibraryActions", "[Comiqueta][Settings] $what", ex)
    }
}
