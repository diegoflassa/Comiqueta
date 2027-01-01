package dev.diegoflassa.comiqueta.core.data.database.entity

import android.net.Uri
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import dev.diegoflassa.comiqueta.core.data.database.SortKey
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection

@Entity(
    tableName = "comics",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["comic_category_id"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["comic_category_id"]),
        Index(value = ["file_name"]),
        Index(value = ["last_modified"]),
        Index(value = ["title"])
    ]
)
data class ComicEntity(
    @PrimaryKey
    @ColumnInfo(name = "file_path")
    val filePath: Uri = Uri.EMPTY,

    @ColumnInfo(name = "folder_path")
    val folderPath: Uri = Uri.EMPTY,

    @ColumnInfo(name = "file_name")
    val fileName: String? = null,

    @ColumnInfo(name = "comic_category_id")
    val comicCategoryId: Long? = null,

    @ColumnInfo(name = "cover_path")
    val coverPath: Uri? = null,

    @ColumnInfo(name = "title")
    val title: String? = null,

    @ColumnInfo(name = "author")
    val author: String? = null,

    @ColumnInfo(name = "volume")
    val volume: String? = null,

    @ColumnInfo(name = "number")
    val number: String? = null,

    @ColumnInfo(name = "year")
    val year: Int? = null,

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "was_read")
    val read: Boolean = false,

    /** The 0-based index of the page the reader last stayed on (KI-08). */
    @ColumnInfo(name = "last_page")
    val lastPage: Int = 0,

    /** Which way the user chose to read this comic, null until they choose. The user's column: no scan writes it. */
    @ColumnInfo(name = "reading_direction")
    val readingDirection: ReadingDirection? = null,

    /** How many pages the comic has, in the reader's order; 0 until the scan or the viewer has counted them. */
    @ColumnInfo(name = "page_count", defaultValue = "0")
    val pageCount: Int = 0,

    @ColumnInfo(name = "last_modified")
    val lastModified: Long = 0,

    @ColumnInfo(name = "created", defaultValue = "0")
    val created: Long = System.currentTimeMillis(),

    /**
     * True while the comic's file cannot be found: the library leaves the entry out of every list, count and
     * statistic, and keeps the row, so the reading progress, the favourite and the category are still there when
     * the file returns (KI-08). The scan writes it false whenever it sees the file; the scan's reconciliation and
     * the removal of a monitored folder write it true. The reader never writes it.
     */
    @ColumnInfo(name = "is_hidden", defaultValue = "0")
    val isHidden: Boolean = false,

    /**
     * The key the library page is ordered by: [title] with every number written by its value (`SortKey`, KI-08), so
     * "Issue 10" follows "Issue 2". Derived from [title] and written by the scan on every pass. `copy(title = ...)` keeps
     * the old value, so a changed title reaches the table through `scanFields()`, never by copying this field.
     */
    @ColumnInfo(name = "title_sort")
    val titleSort: String? = title?.let(SortKey::of)
) {
    /**
     * Checks if the comic is considered new based on its creation date.
     * @param daysConsideredNew The number of days within which a comic is considered new. Defaults to 7 days.
     * @return True if the comic was created within the specified number of days, false otherwise.
     */
    fun isNew(daysConsideredNew: Int = 7): Boolean {
        val currentTimeMillis = System.currentTimeMillis()
        // Convert days to milliseconds: days * hours/day * minutes/hour * seconds/minute * milliseconds/second
        val daysInMillis = daysConsideredNew * 24 * 60 * 60 * 1000L
        val thresholdMillis = currentTimeMillis - daysInMillis
        return this.created >= thresholdMillis
    }
}
