package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.repository.IPrivacyPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Whether the user lets the app send reports of its failures, now and on every change, for `CrashReports`, which obeys it,
 * and the Settings switch that shows it.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class ObserveCrashReportsAllowedUseCase @Inject constructor(
    private val privacyPreferencesRepository: IPrivacyPreferencesRepository
) {
    operator fun invoke(): Flow<Boolean> = privacyPreferencesRepository.observeCrashReportsAllowed()
}
