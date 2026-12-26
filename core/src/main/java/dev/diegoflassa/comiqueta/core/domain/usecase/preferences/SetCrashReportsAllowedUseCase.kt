package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.repository.IPrivacyPreferencesRepository
import javax.inject.Inject

/**
 * Saves the user's answer to sending reports of the app's failures; `CrashReports` picks it up through
 * [ObserveCrashReportsAllowedUseCase].
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class SetCrashReportsAllowedUseCase @Inject constructor(
    private val privacyPreferencesRepository: IPrivacyPreferencesRepository
) {
    suspend operator fun invoke(allowed: Boolean) = privacyPreferencesRepository.setCrashReportsAllowed(allowed)
}
