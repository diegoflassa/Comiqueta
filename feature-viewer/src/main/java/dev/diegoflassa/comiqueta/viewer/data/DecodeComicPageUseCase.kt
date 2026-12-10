package dev.diegoflassa.comiqueta.viewer.data

import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.model.ComicFileType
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
) : IDecodeComicPageUseCase {

    override suspend operator fun invoke(
        pageIndex: Int,
        pageIdentifier: String,
        comicUri: Uri,
        fileType: ComicFileType,
        thumbnailWidth: Int?
    ): ImageBitmap? {
        return withContext(Dispatchers.IO) {
            TimberLogger.logI(
                TAG,
                "[Comiqueta][DecodeComicPage] Decoding page index: $pageIndex, identifier: '${LogRedaction.fileName(pageIdentifier)}' for $fileType from ${LogRedaction.uri(comicUri)} (thumb: $thumbnailWidth)"
            )
            try {
                comicReader.decodePage(comicUri, fileType, pageIdentifier, pageIndex, thumbnailWidth)?.asImageBitmap()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                TimberLogger.logE(TAG, "[Comiqueta][DecodeComicPage] Error decoding page: ${e.message}", e)
                null
            }
        }
    }

    private companion object {
        const val TAG = "DecodeComicPageUseCase"
    }
}
