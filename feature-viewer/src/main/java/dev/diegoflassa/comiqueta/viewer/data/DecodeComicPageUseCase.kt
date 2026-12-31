package dev.diegoflassa.comiqueta.viewer.data

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.viewer.model.DecodedPage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * One page as a bitmap, read by the same [ComicDocumentReader] as the page list and the library cover. In the viewer's
 * data layer, not a domain package: it reads the file through the platform and answers a Compose bitmap.
 */
class DecodeComicPageUseCase @Inject constructor(
    private val comicReader: ComicDocumentReader,
    private val openComic: OpenComic,
) {

    /**
     * Decodes one page of the comic at [comicUri].
     *
     * @param pageIndex The page's 0-based index (used for PDFs).
     * @param pageIdentifier The page's unique identifier, such as its file name inside an archive.
     * @param fileType The comic's [ComicFileType].
     * @param thumbnailWidth About how wide the page is wanted; null for a page to read.
     * @return The page, or null if it could not be read or decoded.
     */
    suspend operator fun invoke(
        pageIndex: Int,
        pageIdentifier: String,
        comicUri: Uri,
        fileType: ComicFileType,
        thumbnailWidth: Int? = null
    ): ImageBitmap? = onDisk(pageIndex) {
        read(pageIndex, pageIdentifier, comicUri, fileType, thumbnailWidth)
            ?.let { if (thumbnailWidth == null) it.inGraphicsMemory() else it }
            ?.asImageBitmap()
    }

    /**
     * A page to read, with the colour of its border, which is read on the way: once the page is in graphics memory
     * no pixel of it can be.
     */
    suspend fun withEdgeColor(
        pageIndex: Int,
        pageIdentifier: String,
        comicUri: Uri,
        fileType: ComicFileType
    ): DecodedPage? = onDisk(pageIndex) {
        read(pageIndex, pageIdentifier, comicUri, fileType, thumbnailWidth = null)?.let { page ->
            val edgeColor = edgeColorOf(page)
            DecodedPage(page.inGraphicsMemory().asImageBitmap(), edgeColor)
        }
    }

    private fun read(
        pageIndex: Int,
        pageIdentifier: String,
        comicUri: Uri,
        fileType: ComicFileType,
        thumbnailWidth: Int?
    ): Bitmap? {
        TimberLogger.logI(
            TAG,
            "[Comiqueta][DecodeComicPage] Decoding page index: $pageIndex, identifier: '${LogRedaction.fileName(pageIdentifier)}' for $fileType from ${LogRedaction.uri(comicUri)} (thumb: $thumbnailWidth)"
        )
        return openComic.read(comicUri) { document ->
            comicReader.decodePage(document, fileType, pageIdentifier, pageIndex, thumbnailWidth)
        }
    }

    /** Runs [decode] off the main thread; a page that cannot be had is null, never the end of the app. */
    private suspend fun <T> onDisk(pageIndex: Int, decode: () -> T?): T? = withContext(Dispatchers.IO) {
        try {
            decode()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            TimberLogger.logE(TAG, "[Comiqueta][DecodeComicPage] Error decoding page: ${e.message}", e)
            null
        } catch (e: OutOfMemoryError) {
            // One page asked for more than was free: its place stays empty, and the comic stays open
            TimberLogger.logE(TAG, "[Comiqueta][DecodeComicPage] No memory for page index: $pageIndex", e)
            null
        }
    }

    /** No page of the comic is wanted for now, so the local copy its pages were read from can go. */
    fun releaseComic() = openComic.release()

    /**
     * This page in graphics memory alone. A page drawn from ordinary memory is held twice, there and as the texture it
     * is drawn from. One too long to be a single texture, such as a webtoon's strip, stays as it is, and so does one the
     * device will not take.
     */
    private fun Bitmap.inGraphicsMemory(): Bitmap {
        if (maxOf(width, height) > MAX_TEXTURE_SIDE) return this
        return copy(Bitmap.Config.HARDWARE, false)?.also { recycle() } ?: this
    }

    private companion object {
        const val TAG = "DecodeComicPageUseCase"

        /** The longest side every device that runs the app can hold as one texture. */
        const val MAX_TEXTURE_SIDE = 4096
    }
}
