package dev.diegoflassa.comiqueta.viewer.data

import android.net.Uri
import dagger.hilt.android.scopes.ViewModelScoped
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocument
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The comic one viewer has open. Its page list, its pages and its thumbnails are all read from the same
 * [ComicDocument], so a RAR or a 7z, which has to be copied to be read, is copied once and not once per page.
 *
 * Pages are decoded several at a time and a decode cannot be interrupted, so a comic that is left is closed by its last
 * reader: none finds its file gone half way.
 */
@ViewModelScoped
class OpenComic internal constructor(
    private val comicReader: ComicDocumentReader,
    private val ioDispatcher: CoroutineDispatcher,
) {
    @Inject
    constructor(comicReader: ComicDocumentReader) : this(comicReader, Dispatchers.IO)

    private class Held(val document: ComicDocument) {
        var readers = 0
        var isLeft = false
        val isDone get() = isLeft && readers == 0
    }

    private val lock = Any()
    private var current: Held? = null

    /** Reads the comic at [uri] from the start: it becomes the open one, in place of any other. Blocks on I/O. */
    fun <T> open(uri: Uri, read: (ComicDocument) -> T): T {
        val opened = Held(comicReader.open(uri))
        val previous = synchronized(lock) {
            opened.readers++
            current.also { current = opened }
        }
        if (previous != null && leave(previous)) previous.document.close()
        return use(opened, read)
    }

    /**
     * Reads more of the comic at [uri]. With none open - the viewer left it and came back - it is opened again. A late
     * read of a comic that was replaced opens and closes its own, and leaves the open one alone. Blocks on I/O.
     */
    fun <T> read(uri: Uri, read: (ComicDocument) -> T): T {
        val shared = synchronized(lock) {
            val held = current ?: Held(comicReader.open(uri)).also { current = it }
            held.takeIf { it.document.uri == uri }?.also { it.readers++ }
        }
        return if (shared == null) comicReader.open(uri).use(read) else use(shared, read)
    }

    /** The viewer left the comic. Deleting its copy is disk work, so it is done off the calling thread. */
    fun release() {
        val left = synchronized(lock) { current.also { current = null } } ?: return
        if (leave(left)) CoroutineScope(ioDispatcher).launch { left.document.close() }
    }

    private fun <T> use(held: Held, read: (ComicDocument) -> T): T = try {
        read(held.document)
    } finally {
        val isLast = synchronized(lock) {
            held.readers--
            held.isDone
        }
        if (isLast) held.document.close()
    }

    /** Marks [held] as left, and answers whether nobody is reading it, so it is the caller's to close. */
    private fun leave(held: Held): Boolean = synchronized(lock) {
        held.isLeft = true
        held.isDone
    }
}
