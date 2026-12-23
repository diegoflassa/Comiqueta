package dev.diegoflassa.comiqueta.core.data.worker

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document

/**
 * A folder tree the way a storage provider answers it, for tests that run the real `DocumentFile` against it: the
 * library asks the provider with `ContentResolver.query`, so whatever this tree answers is what the scan reads, and
 * `DocumentFile`'s own habit of reporting a failed query as an empty answer is part of what is tested.
 *
 * Documents are named by id, as `primary:Comics/Sub/Saga.cbz`; the parent of an id is what precedes its last `/`.
 * The tree starts empty: add its root first. State lives here, not in the provider, so a test changes it between scans
 * and, through a hook, in the middle of one.
 */
internal class FakeDocumentTree(private val authority: String, private val rootId: String) {

    private class Node(val name: String, val isDirectory: Boolean, val lastModified: Long)

    private val nodes = linkedMapOf<String, Node>()

    /** Documents that answer every query but are left out of their folder's listing, as a partial listing does. */
    val unlisted = mutableSetOf<String>()

    /** Documents that answer every query except a bare existence check, which fails as a provider's can. */
    val failingExistence = mutableSetOf<String>()

    /** False makes every query answer nothing, as a dead provider or a pulled card does. */
    var answering = true

    /** The picker's address of the tree: what the library monitors. */
    val treeUri: Uri get() = DocumentsContract.buildTreeDocumentUri(authority, rootId)

    /** The address `DocumentFile` gives the document [id] under this tree: a comic's `file_path`. */
    fun documentUri(id: String): Uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id)

    fun addDirectory(id: String) {
        nodes[id] = Node(id.substringAfterLast('/').substringAfterLast(':'), true, 0L)
    }

    fun addFile(id: String, lastModified: Long = FILE_MODIFIED) {
        nodes[id] = Node(id.substringAfterLast('/'), false, lastModified)
    }

    /** Deletes the document [id], as the user does: it is in no listing and answers nothing. */
    fun remove(id: String) {
        nodes.remove(id)
    }

    /** What the provider answers for [uri], read as `tree/<tree id>/document/<document id>[/children]`. */
    fun answer(uri: Uri, columns: Array<String>): Cursor? {
        val segments = uri.pathSegments
        val isTreeDocument = segments.size >= MIN_SEGMENTS && segments[0] == "tree" && segments[2] == "document"
        return if (answering && isTreeDocument) {
            val documentId = segments[DOCUMENT_ID_SEGMENT]
            if (segments.size == CHILDREN_SEGMENTS && segments[CHILDREN_SEGMENTS - 1] == "children") {
                children(documentId, columns)
            } else {
                document(documentId, columns)
            }
        } else {
            null
        }
    }

    private fun children(parentId: String, columns: Array<String>): Cursor? {
        if (nodes[parentId]?.isDirectory != true) return null
        val cursor = MatrixCursor(columns)
        nodes.keys
            .filter { it.substringBeforeLast('/', "") == parentId && it !in unlisted }
            .forEach { cursor.addRow(row(it, columns)) }
        return cursor
    }

    private fun document(id: String, columns: Array<String>): Cursor? {
        val bareExistence = columns.size == 1 && columns[0] == Document.COLUMN_DOCUMENT_ID
        if (nodes[id] == null || (bareExistence && id in failingExistence)) return null
        return MatrixCursor(columns).also { it.addRow(row(id, columns)) }
    }

    private fun row(id: String, columns: Array<String>): List<Any?> {
        val node = nodes.getValue(id)
        return columns.map { column ->
            when (column) {
                Document.COLUMN_DOCUMENT_ID -> id
                Document.COLUMN_DISPLAY_NAME -> node.name
                Document.COLUMN_MIME_TYPE -> if (node.isDirectory) Document.MIME_TYPE_DIR else FILE_MIME_TYPE
                Document.COLUMN_LAST_MODIFIED -> node.lastModified
                Document.COLUMN_FLAGS -> 0
                Document.COLUMN_SIZE -> FILE_SIZE
                else -> null
            }
        }
    }

    companion object {
        const val FILE_MODIFIED = 1_700_000_000_000L
        private const val FILE_MIME_TYPE = "application/octet-stream"
        private const val FILE_SIZE = 1_024L
        private const val MIN_SEGMENTS = 4
        private const val DOCUMENT_ID_SEGMENT = 3
        private const val CHILDREN_SEGMENTS = 5
    }
}

/**
 * The provider that answers [FakeDocumentTree] to the content resolver. Robolectric builds it with no arguments, so
 * the tree it serves is the one [FakeDocumentTree] was last [serve]d to.
 */
internal class FakeDocumentTreeProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? = served?.answer(uri, projection ?: arrayOf(Document.COLUMN_DOCUMENT_ID))

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?): Int = 0

    companion object {
        private var served: FakeDocumentTree? = null

        /** Makes the provider answer [tree]; `null` once the test is over. */
        fun serve(tree: FakeDocumentTree?) {
            served = tree
        }
    }
}
