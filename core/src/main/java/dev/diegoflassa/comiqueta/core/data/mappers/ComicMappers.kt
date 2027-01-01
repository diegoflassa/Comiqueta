package dev.diegoflassa.comiqueta.core.data.mappers

import android.net.Uri
import dev.diegoflassa.comiqueta.core.data.database.entity.ComicEntity
import dev.diegoflassa.comiqueta.core.domain.model.Comic

/**
 * Converts a database [ComicEntity] to a domain [Comic] model.
 */
fun ComicEntity.asExternalModel(): Comic = Comic(
    filePath = this.filePath.toString(),
    categoryId = this.comicCategoryId,
    coverPath = (this.coverPath ?: Uri.EMPTY).toString(),
    title = this.title ?: "Untitled",
    author = this.author,
    isFavorite = this.isFavorite,
    isNew = isNew(daysConsideredNew = 7),
    hasBeenRead = this.read,
    lastPageRead = this.lastPage,
    lastModified = this.lastModified,
    created = this.created,
    pageCount = this.pageCount,
    readingDirection = this.readingDirection,
)
