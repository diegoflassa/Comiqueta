package dev.diegoflassa.comiqueta.core.data.database.entity

import android.net.Uri
import androidx.room.ColumnInfo
import dev.diegoflassa.comiqueta.core.data.database.SortKey

/**
 * The columns of a `comics` row that the library scan owns, written by a partial update (KI-08). The reader owns
 * the rest - the last page, read, favourite, category and reading direction - and a scan never writes them, so a scan
 * running while the user reads cannot put back a page it read before the user turned it. `is_hidden` is the scan's as well: a
 * comic the scan has just read exists, so it is always written false. So is `title_sort`: it is derived from the title
 * and follows every title the scan reads.
 */
data class ComicScanFields(
    @ColumnInfo(name = "file_path")
    val filePath: Uri,

    @ColumnInfo(name = "folder_path")
    val folderPath: Uri,

    @ColumnInfo(name = "file_name")
    val fileName: String?,

    @ColumnInfo(name = "cover_path")
    val coverPath: Uri?,

    @ColumnInfo(name = "title")
    val title: String?,

    @ColumnInfo(name = "author")
    val author: String?,

    @ColumnInfo(name = "volume")
    val volume: String?,

    @ColumnInfo(name = "number")
    val number: String?,

    @ColumnInfo(name = "year")
    val year: Int?,

    @ColumnInfo(name = "page_count")
    val pageCount: Int,

    @ColumnInfo(name = "last_modified")
    val lastModified: Long,

    @ColumnInfo(name = "is_hidden")
    val isHidden: Boolean,

    @ColumnInfo(name = "title_sort")
    val titleSort: String?,
)

/** The scan-owned half of this row. */
fun ComicEntity.scanFields(): ComicScanFields = ComicScanFields(
    filePath = filePath,
    folderPath = folderPath,
    fileName = fileName,
    coverPath = coverPath,
    title = title,
    author = author,
    volume = volume,
    number = number,
    year = year,
    pageCount = pageCount,
    lastModified = lastModified,
    // a comic the scan has just read exists: its copy may carry the true the last scan left
    isHidden = false,
    // computed again, never copied: the scan builds known comics with copy(title = ...), which keeps the old key
    titleSort = title?.let(SortKey::of),
)
