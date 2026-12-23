package dev.diegoflassa.comiqueta.core.data.util

import android.net.Uri
import android.provider.DocumentsContract

/**
 * The start of the `file_path` of every comic the scan found through one monitored folder.
 *
 * `DocumentFile` builds a comic's path as `content://<authority>/tree/<tree id>/document/<document id>`, and the
 * monitored folder is the tree URI the picker granted. The prefix is rebuilt here from the folder's authority and
 * tree id with the framework's own builders, so it is in the same encoding as the paths even when the stored
 * folder text is not (`%3a` for `%3A`). The trailing `/document/` keeps `primary%3AComics` from matching
 * `primary%3AComicsExtra`.
 */
internal object FolderDocumentPrefix {

    /**
     * @param folder a tree URI, or a document URI under one: both give the same prefix.
     * @throws IllegalArgumentException when [folder] is not a tree URI.
     */
    fun of(folder: Uri): String {
        val authority = requireNotNull(folder.authority) { "Not a document tree URI: no authority" }
        val treeId = DocumentsContract.getTreeDocumentId(folder)
        return DocumentsContract.buildTreeDocumentUri(authority, treeId).toString() + "/document/"
    }
}
