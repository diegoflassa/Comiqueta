package dev.diegoflassa.comiqueta.viewer.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Makes a page the comic's cover file and removes the file it replaces. Compressing the page and touching the covers
 * directory are disk work, so they run off the main thread.
 *
 * The order is what keeps the comic with a cover: the new file is written, then recorded by the caller, and only then
 * is the old one deleted. A failed write, a refused record or a cancellation at any step leaves the old cover in place.
 */
class ReplaceComicCoverUseCase internal constructor(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context, Dispatchers.IO)

    /**
     * @param oldCoverPath The cover the comic points at now, deleted when it is a file of the covers directory.
     * @param bitmap The page to save.
     * @param title Names the new file.
     * @param record Points the comic at the new file. The old one survives if this does not complete.
     * @return The new cover file, or null if it could not be written; nothing is then recorded or deleted.
     */
    suspend operator fun invoke(
        oldCoverPath: String?,
        bitmap: Bitmap,
        title: String,
        record: suspend (Uri) -> Unit
    ): Uri? {
        val newCover = withContext(ioDispatcher) { CoverUtils.saveBitmapToCache(context, bitmap, title) } ?: return null
        record(newCover)
        withContext(ioDispatcher) { CoverUtils.deleteOldCover(context, oldCoverPath?.toUri()) }
        return newCover
    }

    companion object {
        const val THUMBNAIL_WIDTH = CoverUtils.THUMBNAIL_WIDTH
    }
}
