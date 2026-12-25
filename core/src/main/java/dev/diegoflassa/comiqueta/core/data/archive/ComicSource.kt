package dev.diegoflassa.comiqueta.core.data.archive

import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.nio.channels.SeekableByteChannel

/**
 * One comic file as the readers see it: a stream that can be opened again for every pass, and, for the formats
 * that need random access (RAR and 7z), a local copy made the first time one is asked for and deleted on
 * [close]. One source serves every read of one operation, so the library scan copies a RAR or a 7z once for
 * both its listing and its cover, and the viewer once for as long as the comic is open.
 *
 * Safe to read from several threads: those that need the copy while it is being made wait for it.
 *
 * @param tempDir where the local copy is written - [ComicCopies.directory].
 * @param openChannel opens the comic for reading at any position, or answers null when its provider can only stream it.
 * @param openStream opens the comic from its first byte, or answers null when it cannot be opened.
 */
class ComicSource(
    private val tempDir: File,
    private val openChannel: () -> SeekableByteChannel? = { null },
    private val openStream: () -> InputStream?,
) : Closeable {

    private var localCopy: File? = null

    /** The comic from its first byte. */
    fun open(): InputStream = openStream() ?: throw IOException("The comic's stream could not be opened")

    /** The comic open for reading at any position, or null when it can only be streamed. The caller closes it. */
    fun openSeekable(): SeekableByteChannel? = openChannel()

    /**
     * A local copy of the comic, made on the first call and reused until [close]. Android may empty the cache at any
     * time, so a copy that is gone is made again. One that fails half way is deleted: it is never handed out as whole.
     */
    @Synchronized
    fun localFile(): File {
        localCopy?.takeIf { it.exists() }?.let { return it }
        tempDir.mkdirs()
        val copy = File.createTempFile("comic_", ".tmp", tempDir)
        var isWhole = false
        try {
            open().use { input -> copy.outputStream().use { output -> input.copyTo(output) } }
            isWhole = true
        } finally {
            if (!isWhole) delete(copy)
        }
        localCopy = copy
        TimberLogger.logI(TAG, "[Comiqueta][ComicArchive] made a local copy of a comic, size=${copy.length()}")
        return copy
    }

    @Synchronized
    override fun close() {
        localCopy?.let(::delete)
        localCopy = null
    }

    private fun delete(copy: File) {
        if (copy.exists() && !copy.delete()) {
            TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] a temporary copy of a comic could not be deleted, size=${copy.length()}")
        }
    }

    private companion object {
        const val TAG = "ComicSource"
    }
}
