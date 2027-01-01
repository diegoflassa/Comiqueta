package dev.diegoflassa.comiqueta.core.domain.repository

import androidx.paging.PagingData
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.ComicFlags
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import kotlinx.coroutines.flow.Flow

/**
 * The comic library, as the domain sees it; `ComicsRepository` in `core/data` is the implementation.
 *
 * `PagingData` is the one androidx type the domain may name: it comes from paging-common, which is plain Kotlin with
 * no Android framework type in it, and the detekt boundary guard allows exactly that import (`ARCHITECTURE.md`).
 */
interface IComicsRepository {
    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }

    fun getComicsPaginated(
        categoryId: Long? = 0,
        flags: Set<ComicFlags> = emptySet(),
        pageSize: Int = DEFAULT_PAGE_SIZE,
        searchQuery: String? = null
    ): Flow<PagingData<Comic>>

    suspend fun getComicByFilePath(filePath: String): Comic?

    /**
     * Stores where the reader is in the comic at [filePath] (KI-08) - only these three facts, nothing else of its
     * row. [lastPageRead] is the 0-based index of the page; [pageCount] how many pages the comic has.
     *
     * @return false when no comic has [filePath], so nothing was saved.
     */
    suspend fun updateReadingProgress(filePath: String, lastPageRead: Int, pageCount: Int, hasBeenRead: Boolean): Boolean

    /**
     * Marks the comic at [filePath] as a favourite, or takes the mark off.
     *
     * @return false when no comic has [filePath], so nothing was saved.
     */
    suspend fun setFavorite(filePath: String, isFavorite: Boolean): Boolean

    /**
     * Stores which way the comic at [filePath] is read, as the user chose it.
     *
     * @return false when no comic has [filePath], so nothing was saved.
     */
    suspend fun setReadingDirection(filePath: String, direction: ReadingDirection): Boolean

    /**
     * Puts the comic at [filePath] in the category [categoryId], out of any other; null takes it out of its category.
     *
     * @return false when no comic has [filePath], so nothing was saved.
     */
    suspend fun setCategory(filePath: String, categoryId: Long?): Boolean

    /**
     * Hides every comic the scan found through the monitored folder [folderUri] (a tree URI as text): the rows stay,
     * with their reading progress, favourite and category, and come back when a scan sees their files again (KI-08).
     *
     * @return how many comics were hidden.
     */
    suspend fun hideComicsOfFolder(folderUri: String): Int

    /** Empties the library, and deletes the covers made for it. */
    suspend fun clearAllComics()

    suspend fun updateComicCover(filePath: String, coverPath: String)

    fun getCollectionStats(): Flow<CollectionStats>
}
