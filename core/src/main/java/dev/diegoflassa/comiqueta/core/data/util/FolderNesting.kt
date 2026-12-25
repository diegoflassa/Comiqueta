package dev.diegoflassa.comiqueta.core.data.util

import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.net.toUri

/**
 * Which monitored folders lie inside which. A comic's path carries the folder it was found through, so a file reached
 * through two folders would be two comics. It is read through one: the picker's inner folder when that was added first,
 * and an inner folder is not added at all once the outer one is monitored.
 *
 * Told from the ids of the storage provider, which are paths (`primary:Comics/Marvel`). A provider whose ids are not
 * paths never matches, so its folders are read as they always were.
 */
internal object FolderNesting {

    /** Whether the tree [inner] is a folder somewhere under the tree [outer]. A folder is not inside itself. */
    fun isInside(inner: Uri, outer: Uri): Boolean {
        if (!DocumentsContract.isTreeUri(inner) || !DocumentsContract.isTreeUri(outer)) return false
        val innerId = DocumentsContract.getTreeDocumentId(inner)
        val outerId = DocumentsContract.getTreeDocumentId(outer)
        // The root of a storage is `primary:`, which its folders follow with no slash between
        val start = if (outerId.endsWith(':')) outerId else "$outerId/"
        return inner.authority == outer.authority && innerId.length > start.length && innerId.startsWith(start)
    }

    /** The document ids of the folders of [monitored] that lie inside [folder]. */
    fun idsInside(folder: Uri, monitored: List<String>): Set<String> =
        monitored.map { it.toUri() }
            .filter { isInside(it, folder) }
            .mapTo(HashSet()) { DocumentsContract.getTreeDocumentId(it) }

    /** Whether the document at [uri] is one of the folders [folderIds]. */
    fun isOneOf(uri: Uri, folderIds: Set<String>): Boolean =
        folderIds.isNotEmpty() && DocumentsContract.getDocumentId(uri) in folderIds

    /** Whether the document at [uri] lies somewhere under one of the folders [folderIds]. */
    fun isUnder(uri: Uri, folderIds: Set<String>): Boolean {
        if (folderIds.isEmpty()) return false
        val id = DocumentsContract.getDocumentId(uri)
        return folderIds.any { id.startsWith("$it/") }
    }
}
