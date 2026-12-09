package dev.diegoflassa.comiqueta.core.data.archive

import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.InputStream

/**
 * One comic file as the readers see it: a stream that can be opened again for every pass, and, for the formats
 * that need random access (RAR and 7z), a local copy made the first time one is asked for and deleted on
 * [close]. One source serves every read of one operation, so the library scan copies a RAR or a 7z once for
 * both its listing and its cover.
 *
 * @param tempDir where the local copy is written - the app's cache directory.
 * @param openStream opens the comic from its first byte, or answers null when it cannot be opened.
 */
class ComicSource(
    private val tempDir: File,
    private val openStream: () -> InputStream?,
) : Closeable {

    private var localCopy: File? = null

    /** The comic from its first byte. */
    fun open(): InputStream = openStream() ?: throw IOException("The comic's stream could not be opened")

    /** A local copy of the comic, made on the first call and reused until [close]. */
    fun localFile(): File {
        localCopy?.let { return it }
        val copy = File.createTempFile("comic_", ".tmp", tempDir)
        localCopy = copy
        open().use { input -> copy.outputStream().use { output -> input.copyTo(output) } }
        return copy
    }

    override fun close() {
        val copy = localCopy ?: return
        localCopy = null
        if (copy.exists() && !copy.delete()) {
            TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] a temporary copy of a comic could not be deleted, size=${copy.length()}")
        }
    }

    private companion object {
        const val TAG = "ComicSource"
    }
}
