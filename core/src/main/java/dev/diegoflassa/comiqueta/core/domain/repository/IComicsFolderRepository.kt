package dev.diegoflassa.comiqueta.core.domain.repository

import kotlinx.coroutines.flow.StateFlow

/**
 * The folders the library is read from: the tree URIs the app holds a persistable permission on.
 *
 * Folder URIs cross the domain as `String`, the way `Comic` carries its paths; `ComicsFolderRepository` in
 * `core/data` converts them at that seam and decides the permission flags (`ARCHITECTURE.md`). It does not touch the
 * database.
 */
interface IComicsFolderRepository {
    /**
     * The folders held now, then again each time this repository takes or releases one.
     */
    fun getPersistedPermissionsFlow(): StateFlow<List<String>>

    /**
     * The folders held now, as a snapshot. For updates use [getPersistedPermissionsFlow].
     */
    fun getPersistedPermissions(): List<String>

    /** Whether [folderUri] lies inside a folder held now, whose scan reads it already. */
    fun isInsideMonitoredFolder(folderUri: String): Boolean

    /**
     * Keeps access to [folderUri] across restarts, read and write, as the folder picker granted it.
     *
     * @return false when the system refuses, so the folder is not monitored.
     */
    fun takePersistablePermission(folderUri: String): Boolean

    /**
     * Gives up the access [takePersistablePermission] kept on [folderUri].
     *
     * @return false when the system refuses or the app held no permission on it.
     */
    fun releasePersistablePermission(folderUri: String): Boolean
}
