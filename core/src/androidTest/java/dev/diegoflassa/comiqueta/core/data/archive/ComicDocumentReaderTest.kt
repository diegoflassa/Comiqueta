package dev.diegoflassa.comiqueta.core.data.archive

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.graphics.createBitmap
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry
import org.apache.commons.compress.archivers.sevenz.SevenZOutputFile
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * The Android half of the one comic reader (PLAN_45 C1): PdfRenderer, BitmapFactory and the 7z coders on the
 * device's runtime. The JVM suite `ComicArchiveReaderTest` pins listing and reading; this pins decoding.
 */
@RunWith(AndroidJUnit4::class)
class ComicDocumentReaderTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val reader = ComicDocumentReader(context, ComicCopies(context))
    private val files = mutableListOf<File>()

    @Before
    fun clean() {
        files.clear()
    }

    @After
    fun delete() {
        files.forEach { it.delete() }
    }

    @Test
    fun aPdfListsOnePageIdentifierPerPage() {
        val contents = reader.readContents(reader.open(pdf()), ComicFileType.PDF, "three.pdf")

        assertEquals(listOf("0", "1", "2"), contents.pageIdentifiers)
        assertNull(contents.comicInfo)
    }

    @Test
    fun aPdfPageRendersAcrossTwoScreensOrDownToTheTargetWidth() {
        val uri = pdf()
        val metrics = context.resources.displayMetrics
        val expected = maxOf(600, 2 * minOf(metrics.widthPixels, metrics.heightPixels))

        val full = reader.decodePage(reader.open(uri), ComicFileType.PDF, "1", 1, null)!!
        val narrow = reader.decodePage(reader.open(uri), ComicFileType.PDF, "1", 1, 300)!!

        // The page is 600 x 900 points, which drawn as pixels is a blur on a phone
        assertEquals(expected, full.width)
        assertEquals(expected * 3 / 2, full.height)
        assertEquals(300 to 450, narrow.width to narrow.height)
    }

    @Test
    fun aPdfPageOnPaperWithNothingDrawnIsWhiteNotTransparent() {
        val uri = pdf()

        val page = reader.decodePage(reader.open(uri), ComicFileType.PDF, "0", 0, null)!!
        val cover = reader.readForLibrary(uri, ComicFileType.PDF, "three.pdf").cover!!

        assertEquals(Color.WHITE, page.getPixel(5, 5))
        assertEquals(Color.WHITE, cover.getPixel(2, 2))
    }

    @Test
    fun aPdfCoverIsItsFirstPageAtThumbnailSize() {
        val cover = reader.readForLibrary(pdf(), ComicFileType.PDF, "three.pdf").cover

        assertNotNull(cover)
        assertEquals(CoverUtils.THUMBNAIL_WIDTH to CoverUtils.THUMBNAIL_HEIGHT, cover!!.width to cover.height)
    }

    @Test
    fun aPdfCountsItsPagesForTheLibrary() {
        // The library shows "page X of Y" from this count (KI-08), read through the same renderer as the cover.
        assertEquals(3, reader.readForLibrary(pdf(), ComicFileType.PDF, "three.pdf").pageCount)
    }

    @Test
    fun aPageOutsideThePdfIsAnError() {
        val uri = pdf()

        assertThrows(IOException::class.java) { reader.decodePage(reader.open(uri), ComicFileType.PDF, "7", 7, null) }
    }

    @Test
    fun everyImageArchiveDecodesItsCoverFromPageOneAndItsPagesAtTheirSize() {
        mapOf(
            ComicFileType.CBZ to zip(),
            ComicFileType.CB7 to sevenZip(),
            ComicFileType.CBT to tar(),
        ).forEach { (type, uri) ->
            val scanned = reader.readForLibrary(uri, type, "comic.${type.extension}")
            val contents = reader.readContents(reader.open(uri), type, "comic.${type.extension}")
            val page = reader.decodePage(reader.open(uri), type, "002.png", 1, null)
            val narrow = reader.decodePage(reader.open(uri), type, "002.png", 1, 100)

            assertEquals(type.name, listOf("001.png", "002.png"), contents.pageIdentifiers)
            assertEquals(type.name, "Writer of $type", scanned.comicInfo?.writer)
            // ComicInfo.xml is metadata, not a page: the library counts the two images only.
            assertEquals(type.name, 2, scanned.pageCount)
            // Page 1 is red and page 2 blue, so the cover's colour says which page it was made from.
            assertEquals(type.name, Color.RED, scanned.cover!!.getPixel(150, 225))
            assertEquals(type.name, 400 to 600, page!!.width to page.height)
            assertEquals(type.name, Color.BLUE, page.getPixel(200, 300))
            // 400 wide toward 100: halving stops at a sample of 4, the last that keeps it at least 100 wide.
            assertEquals(type.name, 100 to 150, narrow!!.width to narrow.height)
        }
    }

    @Test
    fun aScanLargerThanTwoScreensIsDecodedAcrossTwoAndAThumbnailToItsWidth() {
        val screenWidth = context.resources.displayMetrics.run { minOf(widthPixels, heightPixels) }
        val image = File(context.cacheDir, "scan-${System.nanoTime()}.jpg").also { files += it }
        createBitmap(screenWidth * 3, screenWidth * 4, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
            .let { scan -> image.outputStream().use { scan.compress(Bitmap.CompressFormat.JPEG, 80, it) } }
        val uri = Uri.fromFile(image)

        val page = reader.decodePage(reader.open(uri), ComicFileType.JPG, image.name, 0, null)!!
        // Sampled by a power of two alone, this one would come out half as wide again as asked
        val thumbnailWidth = screenWidth / 4
        val thumbnail = reader.decodePage(reader.open(uri), ComicFileType.JPG, image.name, 0, thumbnailWidth)!!

        assertEquals(screenWidth * 2, page.width)
        assertEquals((screenWidth * 8 / 3).toFloat(), page.height.toFloat(), 2f)
        assertEquals(thumbnailWidth, thumbnail.width)
        // The density the decoder scaled by would make whoever draws it scale it again
        assertEquals(context.resources.displayMetrics.densityDpi, page.density)
        // JPEG does not keep a colour exactly
        val pixel = page.getPixel(9, 9)
        assertEquals(255f, Color.blue(pixel).toFloat(), 8f)
        assertEquals(0f, Color.red(pixel).toFloat(), 8f)
        assertEquals(0f, Color.green(pixel).toFloat(), 8f)
    }

    private fun pdf(): Uri {
        val file = File(context.cacheDir, "three-${System.nanoTime()}.pdf").also { files += it }
        val document = PdfDocument()
        repeat(3) { index ->
            val page = document.startPage(PdfDocument.PageInfo.Builder(600, 900, index + 1).create())
            // Something in the middle only: the corners show the paper.
            page.canvas.drawRect(200f, 300f, 400f, 600f, Paint().apply { color = Color.BLUE })
            document.finishPage(page)
        }
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return Uri.fromFile(file)
    }

    private fun png(color: Int): ByteArray {
        val bitmap = createBitmap(400, 600, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
        return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
    }

    private fun entries(type: String): List<Pair<String, ByteArray>> = listOf(
        "002.png" to png(Color.BLUE),
        "ComicInfo.xml" to "<ComicInfo><Writer>Writer of $type</Writer></ComicInfo>".toByteArray(),
        "001.png" to png(Color.RED),
    )

    private fun newFile(extension: String) =
        File(context.cacheDir, "comic-${System.nanoTime()}.$extension").also { files += it }

    private fun zip(): Uri = newFile("cbz").also { file ->
        ZipOutputStream(file.outputStream()).use { zip ->
            entries("CBZ").forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
    }.let(Uri::fromFile)

    private fun sevenZip(): Uri = newFile("cb7").also { file ->
        SevenZOutputFile(file).use { sevenZ ->
            entries("CB7").forEach { (name, bytes) ->
                sevenZ.putArchiveEntry(SevenZArchiveEntry().apply { this.name = name })
                sevenZ.write(bytes)
                sevenZ.closeArchiveEntry()
            }
        }
    }.let(Uri::fromFile)

    private fun tar(): Uri = newFile("cbt").also { file ->
        TarArchiveOutputStream(file.outputStream()).use { tar ->
            entries("CBT").forEach { (name, bytes) ->
                tar.putArchiveEntry(TarArchiveEntry(name).apply { size = bytes.size.toLong() })
                tar.write(bytes)
                tar.closeArchiveEntry()
            }
        }
    }.let(Uri::fromFile)
}
