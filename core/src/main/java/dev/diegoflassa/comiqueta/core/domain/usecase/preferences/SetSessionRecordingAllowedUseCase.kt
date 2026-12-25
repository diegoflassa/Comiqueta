package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.repository.IPrivacyPreferencesRepository
import javax.inject.Inject

/**
 * Saves the user's answer to having the app's screens recorded; the recorder picks it up through
 * [ObserveSessionRecordingAllowedUseCase].
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class SetSessionRecordingAllowedUseCase @Inject constructor(
    private val privacyPreferencesRepository: IPrivacyPreferencesRepository
) {
    suspend operator fun invoke(allowed: Boolean) = privacyPreferencesRepository.setSessionRecordingAllowed(allowed)
}
