package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import javax.inject.Inject

/**
 * Saves whether the app comes back to the screen it was on after Android closed it in the background.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class SetReturnToLastScreenUseCase @Inject constructor(
    private val appPreferencesRepository: IAppPreferencesRepository
) {
    suspend operator fun invoke(returns: Boolean) = appPreferencesRepository.setReturnToLastScreen(returns)
}
