package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UpdateComicProgressUseCase @Inject constructor(
    private val comicsRepository: IComicsRepository
) {
    /**
     * Records that the reader stayed on page [pageIndex] (0-based) of the comic at [filePath], which has
     * [pageCount] pages (KI-08). Staying on the last page marks the comic read; any other page marks it unread.
     *
     * @return false when nothing was saved, because no comic has [filePath].
     */
    suspend operator fun invoke(filePath: String, pageIndex: Int, pageCount: Int): Boolean =
        withContext(Dispatchers.IO) {
            comicsRepository.updateReadingProgress(
                filePath = filePath,
                lastPageRead = pageIndex,
                pageCount = pageCount,
                hasBeenRead = pageCount > 0 && pageIndex >= pageCount - 1
            )
        }
}
