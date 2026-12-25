package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.repository.IPrivacyPreferencesRepository
import javax.inject.Inject

/**
 * Saves the user's answer to sending data about the app's use; the collectors pick it up through
 * [ObserveUsageDataAllowedUseCase].
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class SetUsageDataAllowedUseCase @Inject constructor(
    private val privacyPreferencesRepository: IPrivacyPreferencesRepository
) {
    suspend operator fun invoke(allowed: Boolean) = privacyPreferencesRepository.setUsageDataAllowed(allowed)
}
