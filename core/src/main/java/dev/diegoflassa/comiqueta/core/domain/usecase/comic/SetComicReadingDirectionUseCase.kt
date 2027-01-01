package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import javax.inject.Inject

/** Stores which way the comic at `filePath` is read. False when there is no such comic. */
class SetComicReadingDirectionUseCase @Inject constructor(
    private val comicsRepository: IComicsRepository
) {
    suspend operator fun invoke(filePath: String, direction: ReadingDirection): Boolean =
        comicsRepository.setReadingDirection(filePath, direction)
}
