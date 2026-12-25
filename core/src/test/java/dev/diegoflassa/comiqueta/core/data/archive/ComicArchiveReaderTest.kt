package dev.diegoflassa.comiqueta.core.data.archive

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import org.apache.commons.compress.archivers.sevenz.SevenZArchiveEntry
import org.apache.commons.compress.archivers.sevenz.SevenZOutputFile
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.kxml2.io.KXmlParser
import java.io.File
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.channels.SeekableByteChannel
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.random.Random

/**
 * Pins the one archive reader the library scan and the viewer share (PLAN_45 C1), in every format the library
 * indexes since the owner's 2026-12-09 answer to Q2: CBZ, CBR, CB7 and CBT, plain or compressed.
 *
 * Every archive holds the same entries in the same order: five pages, ComicInfo.xml and a text file. ZIP, TAR and
 * 7z are written here. RAR is `resources/archive/pages.cbr`, because no Java library writes RAR. It is built by the
 * `generate_pages_cbr.py` beside it.
 */
class ComicArchiveReaderTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val pageNames = listOf("Cover.jpg", "a01.jpg", "a10.png", "a2.webp", "000.bmp")
    private val entries: List<Pair<String, ByteArray>> =
        pageNames.map { it to "page:$it".toByteArray() } +
            listOf("ComicInfo.xml" to COMIC_INFO.toByteArray(), "notes.txt" to "not a page".toByteArray())

    /** The viewer's order: digits before letters, case ignored, digit runs by value, `.bmp` a page. */
    private val readingOrder = listOf("000.bmp", "a01.jpg", "a2.webp", "a10.png", "Cover.jpg")

    private class Format(val name: String, val reader: ComicArchiveReader, val file: File, val isSeekable: Boolean = false)

    private fun formats(): List<Format> = listOf(
        Format("CBZ", reader(ComicFileType.CBZ), zip("c.cbz", entries)),
        Format("CBZ by its index", reader(ComicFileType.CBZ), zip("i.cbz", entries), isSeekable = true),
        Format("CBR", reader(ComicFileType.CBR), rarFixture()),
        Format("CB7", reader(ComicFileType.CB7), sevenZip()),
        Format("CBT", reader(ComicFileType.CBT), tar("c.cbt") { it }),
        Format("CBT gzip", reader(ComicFileType.CBT), tar("c-gz.cbt") { GzipCompressorOutputStream(it) }),
        Format("CBT bzip2", reader(ComicFileType.CBT), tar("c-bz2.cbt") { BZip2CompressorOutputStream(it) }),
    )

    @Test
    fun `every format lists the pages alone, in the viewer's order`() {
        formats().forEach { format ->
            val contents = source(format).use { format.reader.readContents(it) }

            assertWithMessage(format.name).that(contents.pageNames).containsExactlyElementsIn(readingOrder).inOrder()
        }
    }

    @Test
    fun `every format reads ComicInfo xml, which only CBZ had in the library before`() {
        formats().forEach { format ->
            val xml = source(format).use { format.reader.readContents(it) }.comicInfoXml

            assertWithMessage(format.name).that(xml).isNotNull()
            assertWithMessage(format.name).that(ComicInfoParser.parse(xml!!, KXmlParser()))
                .isEqualTo(ComicInfoMetadata("O Quadrinho", "Ana Autora", "2", "7", 1999))
        }
    }

    @Test
    fun `the library cover is the viewer's page 1, not the scanner's old pick`() {
        formats().forEach { format ->
            source(format).use { source ->
                val contents = format.reader.readContents(source)
                val cover = ComicArchiveReader.coverPageName(contents)

                // The old scanner sorted case-sensitively and skipped .bmp, so it took Cover.jpg.
                assertWithMessage(format.name).that(cover).isEqualTo(contents.pageNames.first())
                assertWithMessage(format.name).that(cover).isEqualTo("000.bmp")
                assertWithMessage(format.name).that(format.reader.readPage(source, cover!!) { it.readBytes() })
                    .isEqualTo("page:000.bmp".toByteArray())
            }
        }
    }

    @Test
    fun `every page reads back its own bytes`() {
        formats().forEach { format ->
            pageNames.forEach { page ->
                val bytes = source(format).use { format.reader.readPage(it, page) { stream -> stream.readBytes() } }

                assertWithMessage("${format.name} $page").that(bytes).isEqualTo("page:$page".toByteArray())
            }
        }
    }

    @Test
    fun `a page the archive does not hold reads as null`() {
        formats().forEach { format ->
            val bytes = source(format).use { format.reader.readPage(it, "missing.jpg") { stream -> stream.readBytes() } }

            assertWithMessage(format.name).that(bytes).isNull()
        }
    }

    @Test
    fun `an oversized ComicInfo xml is not read, and the pages still are`() {
        val huge = "<ComicInfo><Title>${"x".repeat(ComicArchiveReader.MAX_COMIC_INFO_BYTES)}</Title></ComicInfo>"
        val file = zip("huge.cbz", listOf("ComicInfo.xml" to huge.toByteArray(), "p1.jpg" to byteArrayOf(1)))

        val contents = source(file).use { ZipComicArchiveReader.readContents(it) }

        assertThat(contents.comicInfoXml).isNull()
        assertThat(contents.pageNames).containsExactly("p1.jpg")
    }

    @Test
    fun `a RAR or a 7z is copied once for its listing and its cover, and the copy is deleted on close`() {
        listOf(reader(ComicFileType.CBR) to rarFixture(), reader(ComicFileType.CB7) to sevenZip()).forEach { (reader, file) ->
            var opens = 0
            val source = ComicSource(temp.root) { opens++; file.inputStream() }
            val copy = source.use {
                val contents = reader.readContents(it)
                reader.readPage(it, ComicArchiveReader.coverPageName(contents)!!) { stream -> stream.readBytes() }
                it.localFile()
            }

            assertThat(opens).isEqualTo(1)
            assertThat(copy.exists()).isFalse()
        }
    }

    @Test
    fun `each archive format has its reader, and a PDF or a single image has none`() {
        ComicFileType.entries.forEach { type ->
            val archive = type in setOf(ComicFileType.CBZ, ComicFileType.CBR, ComicFileType.CB7, ComicFileType.CBT)

            assertWithMessage(type.name).that(ComicArchiveReader.forType(type) != null).isEqualTo(archive)
        }
    }

    @Test
    fun `the last page of a CBZ is read without the pages before it`() {
        val pages = (1..20).map { "p%02d.jpg".format(it) to Random(it).nextBytes(PAGE_BYTES) }
        val file = zip("long.cbz", pages)
        var bytesRead = 0L
        val source = ComicSource(temp.root, openChannel = { counting(file.inputStream().channel) { bytesRead += it } }) {
            error("read from the start")
        }

        val last = source.use { ZipComicArchiveReader.readPage(it, "p20.jpg") { page -> page.readBytes() } }

        assertThat(last).isEqualTo(pages.last().second)
        assertThat(bytesRead).isLessThan(2L * PAGE_BYTES)
    }

    @Test
    fun `a CBZ whose index cannot be found is still read, from its start`() {
        val whole = zip("whole.cbz", listOf("p1.jpg" to byteArrayOf(1), "p2.jpg" to byteArrayOf(2)))
        // The last record says where the index is: its size and its offset, 10 bytes before the end, are lost
        val bytes = whole.readBytes().also { it.fill(1, it.size - INDEX_ADDRESS_BYTES, it.size - 2) }
        val damaged = temp.newFile("damaged.cbz").apply { writeBytes(bytes) }
        val source = ComicSource(temp.root, openChannel = { damaged.inputStream().channel }) { damaged.inputStream() }

        source.use {
            assertThat(ZipComicArchiveReader.readContents(it).pageNames).containsExactly("p1.jpg", "p2.jpg").inOrder()
            assertThat(ZipComicArchiveReader.readPage(it, "p2.jpg") { page -> page.readBytes() }).isEqualTo(byteArrayOf(2))
        }
    }

    private fun counting(channel: SeekableByteChannel, onRead: (Int) -> Unit) = object : SeekableByteChannel by channel {
        override fun read(dst: ByteBuffer): Int = channel.read(dst).also { if (it > 0) onRead(it) }
    }

    private fun reader(type: ComicFileType) = ComicArchiveReader.forType(type)!!

    private fun source(file: File) = ComicSource(temp.root) { file.inputStream() }

    private fun source(format: Format) = if (format.isSeekable) seekable(format.file) else source(format.file)

    private fun seekable(file: File) =
        ComicSource(temp.root, openChannel = { file.inputStream().channel }) { error("read from the start") }

    private fun zip(name: String, content: List<Pair<String, ByteArray>>): File = temp.newFile(name).also { file ->
        ZipOutputStream(file.outputStream()).use { zip ->
            content.forEach { (entry, bytes) ->
                zip.putNextEntry(ZipEntry(entry))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
    }

    private fun tar(name: String, compress: (OutputStream) -> OutputStream): File = temp.newFile(name).also { file ->
        TarArchiveOutputStream(compress(file.outputStream())).use { tar ->
            entries.forEach { (entry, bytes) ->
                tar.putArchiveEntry(TarArchiveEntry(entry).apply { size = bytes.size.toLong() })
                tar.write(bytes)
                tar.closeArchiveEntry()
            }
        }
    }

    private fun sevenZip(): File = File(temp.root, "c-${System.nanoTime()}.cb7").also { file ->
        SevenZOutputFile(file).use { sevenZ ->
            entries.forEach { (entry, bytes) ->
                sevenZ.putArchiveEntry(SevenZArchiveEntry().apply { this.name = entry })
                sevenZ.write(bytes)
                sevenZ.closeArchiveEntry()
            }
        }
    }

    private fun rarFixture(): File = File(temp.root, "c-${System.nanoTime()}.cbr").also { file ->
        val fixture = requireNotNull(javaClass.getResourceAsStream("/archive/pages.cbr")) { "pages.cbr is missing" }
        fixture.use { input -> file.outputStream().use { input.copyTo(it) } }
    }

    private companion object {
        const val PAGE_BYTES = 50_000
        const val INDEX_ADDRESS_BYTES = 10
        const val COMIC_INFO = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
            "<ComicInfo><Title>O Quadrinho</Title><Writer>Ana Autora</Writer>" +
            "<Volume>2</Volume><Number>7</Number><Year>1999</Year></ComicInfo>"
    }
}
