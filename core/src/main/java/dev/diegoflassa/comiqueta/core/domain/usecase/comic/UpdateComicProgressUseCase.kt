package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UpdateComicProgressUseCase @Inject constructor(
    private val comicsRepository: IComicsRepository
) : IUpdateComicProgressUseCase {
    override suspend fun invoke(filePath: String, pageIndex: Int, pageCount: Int): Boolean =
        withContext(Dispatchers.IO) {
            comicsRepository.updateReadingProgress(
                filePath = filePath,
                lastPageRead = pageIndex,
                pageCount = pageCount,
                hasBeenRead = pageCount > 0 && pageIndex >= pageCount - 1
            )
        }
}
