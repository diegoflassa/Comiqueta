package dev.diegoflassa.comiqueta.core.data.archive

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.nio.channels.SeekableByteChannel
import javax.inject.Inject

/** One comic opened for reading: its address, and the [ComicSource] every read of it shares until [close]. */
class ComicDocument(val uri: Uri, val source: ComicSource) : Closeable by source

/** One comic's pages in reading order - archive entry names, or `"0"`, `"1"`... for a PDF - and its ComicInfo.xml. */
data class ComicContents(
    val pageIdentifiers: List<String>,
    val comicInfo: ComicInfoMetadata?,
)

/**
 * What the library scan keeps of a comic: its cover - page 1 at thumbnail size -, its ComicInfo.xml, and how many
 * pages the viewer will show, counted in the same reading order (KI-08).
 */
class ScannedComic(
    val cover: Bitmap?,
    val comicInfo: ComicInfoMetadata?,
    val pageCount: Int,
)

/**
 * Reads every comic the app opens, for the library scan and the viewer alike: the formats, the page filter, the
 * reading order, the ComicInfo.xml parser and the downsampling rule are each decided once, here and in
 * [ComicArchiveReader] (PLAN_45 C1). Every call blocks on I/O; callers run it on `Dispatchers.IO`.
 */
class ComicDocumentReader @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val copies: ComicCopies,
) {

    /** The comic at [uri], for as many reads as the caller makes before closing it. Nothing is read yet. */
    fun open(uri: Uri): ComicDocument =
        ComicDocument(
            uri,
            ComicSource(copies.directory, openChannel = { openChannel(uri) }) { context.contentResolver.openInputStream(uri) }
        )

    /** The pages of [document], in reading order, and its ComicInfo.xml when the format carries one. */
    fun readContents(document: ComicDocument, type: ComicFileType, fileName: String): ComicContents {
        val reader = ComicArchiveReader.forType(type)
        return when {
            reader != null -> {
                val contents = reader.readContents(document.source)
                ComicContents(contents.pageNames, contents.comicInfoXml?.let { ComicInfoParser.parse(it) })
            }
            type == ComicFileType.PDF -> ComicContents(List(pdfPageCount(document.uri)) { it.toString() }, null)
            else -> ComicContents(listOf(fileName), null)
        }
    }

    /**
     * One page, about [targetWidth] wide when given and it is wider, or else no larger than reading it on this screen
     * needs (both by [PageSampling]); null when the comic holds no such page or its bytes are not an image. A PDF page is addressed
     * by [pageIdentifier] as a number, or by [pageIndex] when the identifier is not one.
     */
    fun decodePage(
        document: ComicDocument,
        type: ComicFileType,
        pageIdentifier: String,
        pageIndex: Int,
        targetWidth: Int?,
    ): Bitmap? {
        val reader = ComicArchiveReader.forType(type)
        return when {
            reader != null -> reader.readPage(document.source, pageIdentifier) { decodePage(it, targetWidth) }
            type == ComicFileType.PDF ->
                renderPdfPage(document.uri, pageIdentifier.toIntOrNull() ?: pageIndex, targetWidth)
            else -> document.source.open().use { decodePage(it, targetWidth) }
        }
    }

    /**
     * The cover and ComicInfo.xml of the comic at [uri], read through one source, so an archive that needs a
     * local copy is copied once. The cover is page 1 of the reading order - the page the viewer opens on. A cover
     * that cannot be decoded is logged and left null, and the ComicInfo.xml already read is kept.
     */
    fun readForLibrary(uri: Uri, type: ComicFileType, fileName: String): ScannedComic {
        val reader = ComicArchiveReader.forType(type)
        return when {
            reader != null -> open(uri).use { document ->
                val contents = reader.readContents(document.source)
                val comicInfo = contents.comicInfoXml?.let { ComicInfoParser.parse(it) }
                val coverPage = ComicArchiveReader.coverPageName(contents)
                val cover = if (coverPage == null) {
                    TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] no page in file=${LogRedaction.fileName(fileName)}, so no cover")
                    null
                } else {
                    coverOrNull(fileName) { reader.readPage(document.source, coverPage, ::decodeThumbnail) }
                }
                ScannedComic(cover, comicInfo, contents.pageNames.size)
            }
            type == ComicFileType.PDF -> renderPdfForLibrary(uri)
            else -> ScannedComic(coverOrNull(fileName) { openStream(uri).use(::decodeThumbnail) }, null, pageCount = 1)
        }
    }

    private fun coverOrNull(fileName: String, decode: () -> Bitmap?): Bitmap? {
        val cover = try {
            decode()
        } catch (e: Exception) {
            TimberLogger.logE(TAG, "[Comiqueta][ComicArchive] page 1 could not be read for a cover, file=${LogRedaction.fileName(fileName)}", e)
            return null
        }
        if (cover == null) {
            TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] page 1 is not a decodable image, so no cover, file=${LogRedaction.fileName(fileName)}")
        }
        return cover
    }

    /**
     * The comic at [uri] for reading at any position, or null when its provider hands out no plain file. One that hands
     * out a pipe is found out by the reader, which cannot position it.
     */
    private fun openChannel(uri: Uri): SeekableByteChannel? {
        val descriptor = try {
            context.contentResolver.openFileDescriptor(uri, "r")
        } catch (e: IOException) {
            TimberLogger.logD(TAG, "[Comiqueta][ComicArchive] a comic can only be streamed: ${e.message}")
            null
        }
        return descriptor?.let { ParcelFileDescriptor.AutoCloseInputStream(it).channel }
    }

    private fun openStream(uri: Uri): InputStream =
        context.contentResolver.openInputStream(uri) ?: throw IOException("The comic's stream could not be opened")

    private fun decodePage(input: InputStream, targetWidth: Int?): Bitmap? {
        val options = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
        val bytes = input.readBytes()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        val size = PageSampling.imageSize(options.outWidth, options.outHeight, screenWidth(), targetWidth)
        if (targetWidth == null && size.width < options.outWidth) {
            TimberLogger.logI(TAG, "[Comiqueta][ComicArchive] page decoded smaller: ${options.outWidth}x${options.outHeight}, $size")
        }
        options.inSampleSize = size.sample
        if (size.width < size.sampledWidth) {
            // The decoder scales by the ratio of two densities, so it scales to any width
            options.inDensity = size.sampledWidth
            options.inTargetDensity = size.width
        }
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            ?.apply { density = context.resources.displayMetrics.densityDpi }
    }

    /** The screen's shorter side: how wide it is held upright, however it is held now. */
    private fun screenWidth(): Int = context.resources.displayMetrics.run { minOf(widthPixels, heightPixels) }

    /** A page downsampled toward the library's thumbnail size, then scaled to exactly that size. */
    private fun decodeThumbnail(input: InputStream): Bitmap? {
        val bytes = input.readBytes()
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        options.inSampleSize = PageSampling.inSampleSize(
            options.outWidth,
            options.outHeight,
            CoverUtils.THUMBNAIL_WIDTH,
            CoverUtils.THUMBNAIL_HEIGHT,
        )
        options.inJustDecodeBounds = false
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        val thumbnail = decoded.scale(CoverUtils.THUMBNAIL_WIDTH, CoverUtils.THUMBNAIL_HEIGHT)
        if (thumbnail !== decoded) decoded.recycle()
        return thumbnail
    }

    private fun openPdf(uri: Uri) =
        context.contentResolver.openFileDescriptor(uri, "r") ?: throw IOException("The PDF could not be opened")

    private fun pdfPageCount(uri: Uri): Int = openPdf(uri).use { descriptor ->
        PdfRenderer(descriptor).use { it.pageCount }
    }

    private fun renderPdfPage(uri: Uri, index: Int, targetWidth: Int?): Bitmap = openPdf(uri).use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            if (index < 0 || index >= renderer.pageCount) {
                throw IOException("Page index out of bounds for PDF. Index: $index, Count: ${renderer.pageCount}")
            }
            renderer.openPage(index).use { page ->
                val (width, height) = PageSampling.pdfPageSize(page.width, page.height, screenWidth(), targetWidth)
                render(page, width, height)
            }
        }
    }

    /** The PDF's cover and page count, read through one renderer. */
    private fun renderPdfForLibrary(uri: Uri): ScannedComic = openPdf(uri).use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            val cover = if (renderer.pageCount == 0) {
                TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] a PDF with no page has no cover")
                null
            } else {
                renderer.openPage(0).use { render(it, CoverUtils.THUMBNAIL_WIDTH, CoverUtils.THUMBNAIL_HEIGHT) }
            }
            ScannedComic(cover, comicInfo = null, pageCount = renderer.pageCount)
        }
    }

    /** PdfRenderer draws only the page's content, so the paper is painted white first. */
    private fun render(page: PdfRenderer.Page, width: Int, height: Int): Bitmap =
        createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        }

    private companion object {
        const val TAG = "ComicDocumentReader"
    }
}
