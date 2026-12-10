package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import javax.inject.Inject

/**
 * Removes every comic from the library, with its search entries. The files and the monitored folders stay; the next
 * scan indexes them again.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class ClearLibraryUseCase @Inject constructor(
    private val comicsRepository: IComicsRepository
) {
    suspend operator fun invoke() = comicsRepository.clearAllComics()
}
