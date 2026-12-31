package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * The theme the user chose for the app, now and on every change.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class ObserveAppThemeUseCase @Inject constructor(
    private val appPreferencesRepository: IAppPreferencesRepository
) {
    operator fun invoke(): Flow<AppThemeMode> = appPreferencesRepository.observeAppTheme()
}
