package dev.diegoflassa.comiqueta.viewer.data

import android.app.Application
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import dev.diegoflassa.comiqueta.viewer.model.ComicInfo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Collections
import javax.inject.Inject

/**
 * The page list the viewer reads, from the same [ComicDocumentReader] the library scan takes its cover from, so
 * the viewer's page 1 is the library's cover (PLAN_45 C1). The title is ComicInfo.xml's, or the file name's stem.
 * In the viewer's data layer, not a domain package: it opens the file through its content [Uri].
 */
class GetComicInfoUseCase @Inject constructor(
    private val application: Application,
    private val comicReader: ComicDocumentReader,
    private val openComic: OpenComic,
) {

    /**
     * The title, page list and file type of the comic at [uri], which becomes the [OpenComic] its pages are read from.
     *
     * @throws java.io.IOException if the file cannot be read or its type is not supported. Its message goes to release
     * logs and crash reports, so it names neither the file nor its address.
     */
    suspend operator fun invoke(uri: Uri): ComicInfo {
        return withContext(Dispatchers.IO) {
            val context = application.applicationContext
            val docFile = DocumentFile.fromSingleUri(context, uri)
                ?: throw IOException("Could not access the comic's document")
            val fileName = docFile.name ?: "Unknown"

            try {
                val mimeType = context.contentResolver.getType(uri)
                val fileExtension = fileName.substringAfterLast(".", "").takeIf { it.isNotEmpty() }
                val fileType = ComicFileType.fromMimeTypeOrExtension(mimeType, fileExtension)
                    ?: throw IOException("Unsupported comic type: mime=$mimeType extension=$fileExtension")

                val contents = openComic.open(uri) { comicReader.readContents(it, fileType, fileName) }
                ComicInfo(
                    title = contents.comicInfo?.title ?: fileName.substringBeforeLast("."),
                    pageCount = contents.pageIdentifiers.size,
                    pageIdentifiers = Collections.unmodifiableList(contents.pageIdentifiers.toList()),
                    fileType = fileType,
                    isRightToLeft = contents.comicInfo?.isRightToLeft == true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (ex: Exception) {
                TimberLogger.logE(TAG, "[Comiqueta][GetComicInfo] error getting comic info uri=${LogRedaction.uri(uri)}", ex)
                throw IOException("Failed to parse comic", ex)
            }
        }
    }

    private companion object {
        const val TAG = "GetComicInfoUseCase"
    }
}
