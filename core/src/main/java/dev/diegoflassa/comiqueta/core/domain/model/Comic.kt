package dev.diegoflassa.comiqueta.core.domain.model

data class Comic(
    val filePath: String = "",
    val title: String? = null,
    val coverPath: String = "",
    val author: String? = null,
    val categoryId: Long? = null,
    val isFavorite: Boolean = false,
    val isNew: Boolean = true,
    val hasBeenRead: Boolean = false,
    /** The 0-based index of the page the reader last stayed on; the page number shown is this plus one. */
    val lastPageRead: Int = 0,
    val lastModified: Long = 0,
    val created: Long = 0,
    /** How many pages the comic has; 0 while not counted yet. */
    val pageCount: Int = 0,
    /** Which way the user chose to read it, null until they choose. */
    val readingDirection: ReadingDirection? = null,
)
