package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import javax.inject.Inject

/** Marks the comic at `filePath` as a favourite or takes the mark off. False when there is no such comic. */
class SetComicFavoriteUseCase @Inject constructor(
    private val comicsRepository: IComicsRepository
) {
    suspend operator fun invoke(filePath: String, isFavorite: Boolean): Boolean =
        comicsRepository.setFavorite(filePath, isFavorite)
}
