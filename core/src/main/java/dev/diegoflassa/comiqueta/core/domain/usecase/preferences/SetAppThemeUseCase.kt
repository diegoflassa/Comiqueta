package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import javax.inject.Inject

/**
 * Saves the theme the user chose for the app.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class SetAppThemeUseCase @Inject constructor(
    private val appPreferencesRepository: IAppPreferencesRepository
) {
    suspend operator fun invoke(mode: AppThemeMode) = appPreferencesRepository.setAppTheme(mode)
}
