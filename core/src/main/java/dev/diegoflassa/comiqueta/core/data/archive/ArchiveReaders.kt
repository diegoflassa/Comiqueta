package dev.diegoflassa.comiqueta.core.data.archive

import dev.diegoflassa.comiqueta.core.data.archive.ComicArchiveReader.Companion.MAX_COMIC_INFO_BYTES
import dev.diegoflassa.comiqueta.core.data.archive.ComicArchiveReader.Companion.listStreamed
import dev.diegoflassa.comiqueta.core.data.archive.ComicArchiveReader.Companion.readComicInfo
import dev.diegoflassa.comiqueta.core.data.archive.ComicArchiveReader.Companion.seekTo
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import org.apache.commons.compress.archivers.sevenz.SevenZFile
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream
import org.apache.commons.compress.archivers.zip.ZipFile
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import com.github.junrar.Archive as RarArchive
import com.github.junrar.rarfile.FileHeader as RarFileHeader

/**
 * CBZ: read through the index at its end, which says where each page is, so the last page is as quick as the first and
 * listing reads no page. A comic that can only be streamed, or whose index is damaged, is read from its start: one pass
 * to list and one to reach a page. Neither needs a copy.
 */
internal object ZipComicArchiveReader : ComicArchiveReader {

    private const val TAG = "ZipComicArchiveReader"

    override fun readContents(source: ComicSource): ArchiveContents =
        openIndexed(source)?.use(::listIndexed)
            ?: source.open().use { raw -> zip(raw).use { listStreamed(it) } }

    override fun <T> readPage(source: ComicSource, pageName: String, read: (InputStream) -> T): T? {
        openIndexed(source)?.use { zip ->
            val entry = zip.getEntry(pageName)?.takeUnless { it.isDirectory }
            return entry?.let { zip.getInputStream(it).use(read) }
        }
        return source.open().use { raw -> zip(raw).use { stream -> if (seekTo(stream, pageName)) read(stream) else null } }
    }

    /** The archive read through its index, or null when only a stream of it can be read. */
    private fun openIndexed(source: ComicSource): ZipFile? {
        val channel = source.openSeekable() ?: return null
        return try {
            ZipFile.builder().setSeekableByteChannel(channel).setCharset(Charsets.UTF_8).setUseUnicodeExtraFields(true).get()
        } catch (e: IOException) {
            TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] the index of a CBZ could not be read, so it is streamed", e)
            channel.close()
            null
        }
    }

    private fun listIndexed(zip: ZipFile): ArchiveContents {
        val files = zip.entries.asSequence().filterNot { it.isDirectory }.toList()
        val comicInfo = files.lastOrNull { ComicInfoParser.isComicInfo(it.name) }
        return ArchiveContents(
            pageNames = ComicPageOrder.sorted(files.map { it.name }.filter(ComicPageOrder::isPage)),
            comicInfoXml = comicInfo?.let { entry -> zip.getInputStream(entry).use(::readComicInfo) }
        )
    }

    /**
     * UTF-8 names with the Unicode extra field honoured, as before. A stored entry written with a data
     * descriptor, which a streaming zipper produces, is read rather than refused.
     */
    private fun zip(raw: InputStream) = ZipArchiveInputStream(BufferedInputStream(raw), "UTF8", true, true)
}

/** CBT: a TAR read as a stream. One compressed with gzip or bzip2 is recognised by its first bytes and read too. */
internal object TarComicArchiveReader : ComicArchiveReader {

    private const val SIGNATURE_LENGTH = 3

    override fun readContents(source: ComicSource): ArchiveContents =
        source.open().use { raw -> tar(raw).use { listStreamed(it) } }

    override fun <T> readPage(source: ComicSource, pageName: String, read: (InputStream) -> T): T? =
        source.open().use { raw -> tar(raw).use { stream -> if (seekTo(stream, pageName)) read(stream) else null } }

    private fun tar(raw: InputStream): TarArchiveInputStream {
        val buffered = BufferedInputStream(raw)
        buffered.mark(SIGNATURE_LENGTH)
        val signature = ByteArray(SIGNATURE_LENGTH)
        var length = 0
        while (length < SIGNATURE_LENGTH) {
            val count = buffered.read(signature, length, SIGNATURE_LENGTH - length)
            if (count < 0) break
            length += count
        }
        buffered.reset()
        val payload = when {
            GzipCompressorInputStream.matches(signature, length) -> GzipCompressorInputStream(buffered)
            BZip2CompressorInputStream.matches(signature, length) -> BZip2CompressorInputStream(buffered)
            else -> buffered
        }
        return TarArchiveInputStream(payload)
    }
}

/** CB7: 7z needs random access, so it is read from the source's local copy. */
internal object SevenZipComicArchiveReader : ComicArchiveReader {

    override fun readContents(source: ComicSource): ArchiveContents = open(source).use { archive ->
        val pages = mutableListOf<String>()
        var comicInfo: ByteArray? = null
        while (true) {
            val entry = archive.nextEntry ?: break
            if (entry.isDirectory) continue
            when {
                ComicPageOrder.isPage(entry.name) -> pages += entry.name
                ComicInfoParser.isComicInfo(entry.name) -> comicInfo = readComicInfo(archive.currentEntry())
            }
        }
        ArchiveContents(ComicPageOrder.sorted(pages), comicInfo)
    }

    override fun <T> readPage(source: ComicSource, pageName: String, read: (InputStream) -> T): T? =
        open(source).use { archive ->
            var found = false
            while (!found) {
                val entry = archive.nextEntry ?: break
                found = !entry.isDirectory && entry.name == pageName
            }
            if (found) read(archive.currentEntry()) else null
        }

    private fun open(source: ComicSource): SevenZFile = SevenZFile.Builder().setFile(source.localFile()).get()

    /** The entry [SevenZFile.getNextEntry] stopped at, as a stream. Closing it closes nothing. */
    private fun SevenZFile.currentEntry(): InputStream {
        val archive = this
        return object : InputStream() {
            override fun read(): Int = archive.read()
            override fun read(b: ByteArray, off: Int, len: Int): Int = archive.read(b, off, len)
        }
    }
}

/** CBR: junrar reads RAR 1.5 to 4.x from the source's local copy. RAR 5 is not supported by the library. */
internal object RarComicArchiveReader : ComicArchiveReader {

    private const val TAG = "RarComicArchiveReader"

    override fun readContents(source: ComicSource): ArchiveContents = RarArchive(source.localFile()).use { archive ->
        val pages = mutableListOf<String>()
        var comicInfo: ByteArray? = null
        for (header in archive.fileHeaders) {
            if (header.isDirectory) continue
            val name = header.fileName
            when {
                ComicPageOrder.isPage(name) -> pages += name
                ComicInfoParser.isComicInfo(name) -> comicInfo = comicInfoOf(archive, header)
            }
        }
        ArchiveContents(ComicPageOrder.sorted(pages), comicInfo)
    }

    override fun <T> readPage(source: ComicSource, pageName: String, read: (InputStream) -> T): T? =
        RarArchive(source.localFile()).use { archive ->
            val header = archive.fileHeaders.firstOrNull { !it.isDirectory && it.fileName == pageName }
            if (header == null) null else read(ByteArrayInputStream(extract(archive, header)))
        }

    private fun comicInfoOf(archive: RarArchive, header: RarFileHeader): ByteArray? {
        if (header.fullUnpackSize > MAX_COMIC_INFO_BYTES) {
            TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] ComicInfo.xml is over $MAX_COMIC_INFO_BYTES bytes, not read")
            return null
        }
        return extract(archive, header)
    }

    private fun extract(archive: RarArchive, header: RarFileHeader): ByteArray =
        ByteArrayOutputStream().also { archive.extractFile(header, it) }.toByteArray()
}
