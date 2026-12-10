package dev.diegoflassa.comiqueta.core.data.repository
import androidx.paging.PagingData
import dev.diegoflassa.comiqueta.core.data.enums.ComicFlags
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import kotlinx.coroutines.flow.Flow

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

    suspend fun deleteComicByFilePath(filePath: String)

    suspend fun clearAllComics()

    suspend fun updateComicCover(filePath: String, coverPath: String)

    fun getCollectionStats(): Flow<CollectionStats>
}
