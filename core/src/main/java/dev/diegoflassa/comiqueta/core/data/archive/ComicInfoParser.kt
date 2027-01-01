package dev.diegoflassa.comiqueta.core.data.archive

import android.util.Xml
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.ByteArrayInputStream
import java.io.IOException

/** What the app reads from an archive's `ComicInfo.xml`. A field the file lacks, or leaves blank, is null. */
data class ComicInfoMetadata(
    val title: String? = null,
    val writer: String? = null,
    val volume: String? = null,
    val number: String? = null,
    val year: Int? = null,
    /** The file says the comic is read from right to left, as manga is. */
    val isRightToLeft: Boolean = false,
)

/**
 * The one `ComicInfo.xml` parser, for the library scan (writer, volume, number, year) and the viewer (title, reading
 * direction) alike, in every archive format that can carry the file.
 */
object ComicInfoParser {

    private const val TAG = "ComicInfoParser"

    /** The entry name, matched ignoring case and only at the archive's root, as both readers always have. */
    private const val FILE_NAME = "ComicInfo.xml"

    /**
     * The one value of `Manga` that says which way to read (`conductor/references/ComicInfo.xsd`): `Yes` alone only says
     * that the comic is a manga.
     */
    private const val RIGHT_TO_LEFT_VALUE = "YesAndRightToLeft"

    fun isComicInfo(entryName: String?): Boolean = entryName.equals(FILE_NAME, ignoreCase = true)

    /**
     * Parses [xml]. A malformed file is not an error the comic should fail on: whatever was read before the
     * fault is kept, and the fault is logged. `Writer` and the non-standard `Author` fill the same field, the
     * later one winning.
     *
     * @param parser the parser to read with - Android's own in the app, and kxml2's in a JVM test, where
     *   `android.jar` only stubs one.
     */
    fun parse(xml: ByteArray, parser: XmlPullParser = Xml.newPullParser()): ComicInfoMetadata {
        var title: String? = null
        var writer: String? = null
        var volume: String? = null
        var number: String? = null
        var year: Int? = null
        var isRightToLeft = false
        try {
            parser.setInput(ByteArrayInputStream(xml), null)
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG) {
                    when (parser.name) {
                        "Title" -> title = parser.nextText().cleaned()
                        "Writer", "Author" -> writer = parser.nextText().cleaned()
                        "Volume" -> volume = parser.nextText().cleaned()
                        "Number" -> number = parser.nextText().cleaned()
                        "Year" -> year = parser.nextText().cleaned()?.toIntOrNull()
                        "Manga" -> isRightToLeft = parser.nextText().cleaned().equals(RIGHT_TO_LEFT_VALUE, ignoreCase = true)
                    }
                }
                event = parser.next()
            }
        } catch (e: XmlPullParserException) {
            TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] ComicInfo.xml is malformed, keeping what was read before the fault", e)
        } catch (e: IOException) {
            TimberLogger.logW(TAG, "[Comiqueta][ComicArchive] ComicInfo.xml could not be read, keeping what was read before the fault", e)
        }
        return ComicInfoMetadata(title, writer, volume, number, year, isRightToLeft)
    }

    private fun String?.cleaned(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}
