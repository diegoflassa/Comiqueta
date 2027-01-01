package dev.diegoflassa.comiqueta.core.data.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.net.Uri
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ReaderColors
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object CoverUtils {
    const val THUMBNAIL_WIDTH = 300
    const val THUMBNAIL_HEIGHT = 450
    const val COVERS_DIR_NAME = "covers"
    private const val TAG = "CoverUtils"

    /** The file the page was saved as, or null - with nothing left on disk - when it could not be saved whole. */
    fun saveBitmapToCache(context: Context, bitmap: Bitmap, originalFileName: String): Uri? {
        val coversDir = File(context.filesDir, COVERS_DIR_NAME)
        if (!coversDir.exists() && !coversDir.mkdirs()) {
            TimberLogger.logE(
                TAG, "[Comiqueta][CoverUtils] Failed to create covers directory: ${coversDir.absolutePath}"
            )
            return null
        }
        val safeOriginalName = originalFileName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        val coverFileName = "cover_${safeOriginalName}_${System.currentTimeMillis()}.jpg"
        val imageFile = File(coversDir, coverFileName)

        try {
            // compress reports most failures, a full disk included, by returning false rather than by throwing
            val isSaved = FileOutputStream(imageFile).use { fos ->
                onPaper(bitmap).compress(Bitmap.CompressFormat.JPEG, 85, fos)
            }
            if (isSaved) {
                TimberLogger.logD(TAG, "[Comiqueta][CoverUtils] Saved cover to: ${imageFile.absolutePath}")
                return imageFile.toUri()
            }
            TimberLogger.logE(TAG, "[Comiqueta][CoverUtils] The cover could not be compressed")
        } catch (ioe: IOException) {
            TimberLogger.logE(
                TAG, "[Comiqueta][CoverUtils] Error saving bitmap to cache: ${ioe.message}", ioe
            )
        }
        if (imageFile.exists() && !imageFile.delete()) {
            TimberLogger.logW(TAG, "[Comiqueta][CoverUtils] Failed to delete a partly written cover")
        }
        return null
    }

    /** JPEG keeps no transparency and saves it as black, so a page that has any is laid on the reader's white paper. */
    private fun onPaper(page: Bitmap): Bitmap {
        if (!page.hasAlpha()) return page
        return createBitmap(page.width, page.height).also { paper ->
            val canvas = Canvas(paper)
            canvas.drawColor(ReaderColors.comicPagePaper.toArgb())
            canvas.drawBitmap(page, null, Rect(0, 0, page.width, page.height), null)
        }
    }

    /** Every cover on disk, whichever comic it belongs to. */
    fun coverFiles(context: Context): List<File> =
        File(context.filesDir, COVERS_DIR_NAME).listFiles().orEmpty().filter { it.isFile }

    fun deleteOldCover(context: Context, coverUri: Uri?) {
        if (coverUri == null || coverUri == Uri.EMPTY) return
        try {
            val path = coverUri.path ?: return
            val file = File(path)
            if (file.exists() && file.parentFile?.name == COVERS_DIR_NAME) {
                file.delete()
                TimberLogger.logD(TAG, "[Comiqueta][CoverUtils] deleted old cover path=${LogRedaction.path(path)}")
            }
        } catch (e: Exception) {
            TimberLogger.logE(TAG, "[Comiqueta][CoverUtils] Error deleting old cover: ${e.message}", e)
        }
    }
}
