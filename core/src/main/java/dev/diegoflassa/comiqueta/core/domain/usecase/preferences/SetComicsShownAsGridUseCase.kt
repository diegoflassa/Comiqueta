package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import javax.inject.Inject

/**
 * Saves whether Home lays the library out as a grid; Home picks it up through [ObserveComicsShownAsGridUseCase].
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class SetComicsShownAsGridUseCase @Inject constructor(
    private val appPreferencesRepository: IAppPreferencesRepository
) {
    suspend operator fun invoke(asGrid: Boolean) = appPreferencesRepository.setComicsShownAsGrid(asGrid)
}
