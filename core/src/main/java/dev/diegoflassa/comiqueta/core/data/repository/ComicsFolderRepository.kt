package dev.diegoflassa.comiqueta.core.data.repository

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.util.FolderNesting
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Persistable URI permissions through the `ContentResolver`. The domain hands folder URIs over as strings; they become
 * `Uri`s here, and only here.
 */
@Singleton
class ComicsFolderRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : IComicsFolderRepository {

    private companion object {
        /** What the folder picker (`ACTION_OPEN_DOCUMENT_TREE`) grants, kept and released whole. */
        const val FOLDER_ACCESS_FLAGS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }

    private val contentResolver = context.contentResolver

    private val _persistedFoldersFlow = MutableStateFlow<List<String>>(emptyList())

    init {
        _persistedFoldersFlow.value = fetchCurrentPersistedPermissions()
    }

    /**
     * Fetches the current list of persisted URIs directly from the ContentResolver.
     */
    private fun fetchCurrentPersistedPermissions(): List<String> {
        return try {
            contentResolver.persistedUriPermissions.map { it.uri.toString() }.also {
                TimberLogger.logI(
                    "ComicsFolderRepository",
                    "[Comiqueta][ComicsFolder] persisted permissions read count=${it.size}",
                )
            }
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] Error retrieving persisted URI permissions",
                ex
            )
            emptyList()
        }
    }

    override fun getPersistedPermissionsFlow(): StateFlow<List<String>> {
        return _persistedFoldersFlow.asStateFlow()
    }

    override fun getPersistedPermissions(): List<String> {
        return _persistedFoldersFlow.value
    }

    override fun isInsideMonitoredFolder(folderUri: String): Boolean {
        val isInside = getPersistedPermissions().any { FolderNesting.isInside(folderUri.toUri(), it.toUri()) }
        if (isInside) {
            TimberLogger.logI(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] already inside a monitored folder uri=${LogRedaction.uri(folderUri.toUri())}"
            )
        }
        return isInside
    }

    override fun takePersistablePermission(folderUri: String): Boolean {
        val uri = folderUri.toUri()
        val flags = FOLDER_ACCESS_FLAGS
        return try {
            contentResolver.takePersistableUriPermission(uri, flags)
            _persistedFoldersFlow.value = fetchCurrentPersistedPermissions()
            TimberLogger.logI(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] took persistable permission uri=${LogRedaction.uri(uri)} " +
                    "flags=$flags folders=${_persistedFoldersFlow.value.size}",
            )
            true
        } catch (se: SecurityException) {
            FirebaseCrashlytics.getInstance().recordException(se)
            TimberLogger.logE(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] failed to take persistable permission " +
                    "uri=${LogRedaction.uri(uri)} flags=$flags",
                se
            )
            false
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] error taking permission uri=${LogRedaction.uri(uri)}",
                ex,
            )
            false
        }
    }

    override fun releasePersistablePermission(folderUri: String): Boolean {
        val uri = folderUri.toUri()
        val flags = FOLDER_ACCESS_FLAGS
        return try {
            contentResolver.releasePersistableUriPermission(uri, flags)
            _persistedFoldersFlow.value = fetchCurrentPersistedPermissions()
            TimberLogger.logI(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] released persistable permission uri=${LogRedaction.uri(uri)} " +
                    "flags=$flags folders=${_persistedFoldersFlow.value.size}",
            )
            true
        } catch (se: SecurityException) {
            FirebaseCrashlytics.getInstance().recordException(se)
            TimberLogger.logE(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] failed to release persistable permission " +
                    "uri=${LogRedaction.uri(uri)} flags=$flags",
                se
            )
            // If the permission was not granted or already released.
            false
        } catch (ex: Exception) {
            FirebaseCrashlytics.getInstance().recordException(ex)
            TimberLogger.logE(
                "ComicsFolderRepository",
                "[Comiqueta][ComicsFolder] error releasing permission uri=${LogRedaction.uri(uri)}",
                ex,
            )
            false
        }
    }
}
