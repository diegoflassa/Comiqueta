package dev.diegoflassa.comiqueta.core.data.archive

import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import org.apache.commons.compress.archivers.ArchiveInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream

/**
 * What the app reads from an image archive: its pages, filtered and in reading order ([ComicPageOrder]), and
 * the bytes of its `ComicInfo.xml` when it has one.
 */
class ArchiveContents(
    val pageNames: List<String>,
    val comicInfoXml: ByteArray?,
)

/**
 * Reads one image-archive format. Every format answers the same two questions in the same way - which pages,
 * in what order, and what one page holds - so the library scan and the viewer can no longer disagree on a
 * format, a filter or an order (PLAN_45 C1). There is one implementation per format family, picked by
 * [forType].
 */
interface ComicArchiveReader {

    /** Every page in reading order, and ComicInfo.xml's bytes. */
    fun readContents(source: ComicSource): ArchiveContents

    /** Hands the page named [pageName] to [read], or answers null when the archive holds no such entry. */
    fun <T> readPage(source: ComicSource, pageName: String, read: (InputStream) -> T): T?

    companion object {
        private const val TAG = "ComicArchiveReader"

        /** ComicInfo.xml is a few kilobytes. A larger entry is not read, so no archive can exhaust memory with it. */
        const val MAX_COMIC_INFO_BYTES = 1 shl 20

        /** The reader for an image-archive [type]; null for a PDF or a single image, which are not archives. */
        fun forType(type: ComicFileType): ComicArchiveReader? = when (type) {
            ComicFileType.CBZ -> ZipComicArchiveReader
            ComicFileType.CBR -> RarComicArchiveReader
            ComicFileType.CB7 -> SevenZipComicArchiveReader
            ComicFileType.CBT -> TarComicArchiveReader
            ComicFileType.PDF,
            ComicFileType.JPG,
            ComicFileType.JPEG,
            ComicFileType.PNG,
            ComicFileType.GIF,
            ComicFileType.WEBP -> null
        }

        /**
         * The page the library cover is made from: page 1 of the reading order, which is by construction the
         * page the viewer opens on. Null for an archive with no page.
         */
        fun coverPageName(contents: ArchiveContents): String? = contents.pageNames.firstOrNull()

        /** ComicInfo.xml's bytes from [stream], or null - logged - when it passes [MAX_COMIC_INFO_BYTES]. */
        internal fun readComicInfo(stream: InputStream): ByteArray? {
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8 * 1024)
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) return out.toByteArray()
                if (out.size() + count > MAX_COMIC_INFO_BYTES) {
                    TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] ComicInfo.xml is over $MAX_COMIC_INFO_BYTES bytes, not read")
                    return null
                }
                out.write(buffer, 0, count)
            }
        }

        /** Lists a streamed archive (ZIP, TAR) in one pass: its pages, and ComicInfo.xml's bytes. */
        internal fun listStreamed(stream: ArchiveInputStream<*>): ArchiveContents {
            val pages = mutableListOf<String>()
            var comicInfo: ByteArray? = null
            while (true) {
                val entry = stream.nextEntry ?: break
                if (entry.isDirectory) continue
                when {
                    ComicPageOrder.isPage(entry.name) -> pages += entry.name
                    ComicInfoParser.isComicInfo(entry.name) -> comicInfo = readComicInfo(stream)
                }
            }
            return ArchiveContents(ComicPageOrder.sorted(pages), comicInfo)
        }

        /** Moves a streamed archive to the file entry named [name]; false when it has none. */
        internal fun seekTo(stream: ArchiveInputStream<*>, name: String): Boolean {
            while (true) {
                val entry = stream.nextEntry ?: return false
                if (!entry.isDirectory && entry.name == name) return true
            }
        }
    }
}
