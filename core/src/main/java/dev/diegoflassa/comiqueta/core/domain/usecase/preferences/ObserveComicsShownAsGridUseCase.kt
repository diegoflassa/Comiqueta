package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Whether Home lays the library out as a grid, now and on every change.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class ObserveComicsShownAsGridUseCase @Inject constructor(
    private val appPreferencesRepository: IAppPreferencesRepository
) {
    operator fun invoke(): Flow<Boolean> = appPreferencesRepository.observeComicsShownAsGrid()
}
