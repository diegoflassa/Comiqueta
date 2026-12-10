package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import javax.inject.Inject

/**
 * Makes the image at `coverPath` the cover of the comic at `filePath`. Only the cover changes in its row.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class UpdateComicCoverUseCase @Inject constructor(
    private val comicsRepository: IComicsRepository
) {
    suspend operator fun invoke(filePath: String, coverPath: String) =
        comicsRepository.updateComicCover(filePath, coverPath)
}
