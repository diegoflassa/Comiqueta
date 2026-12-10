package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.repository.IViewerPreferencesRepository
import javax.inject.Inject

/**
 * Saves one reading preference, as Settings changes it; the viewer picks it up through [GetViewerPreferencesUseCase].
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class UpdateViewerPreferenceUseCase @Inject constructor(
    private val viewerPreferencesRepository: IViewerPreferencesRepository
) {
    suspend operator fun invoke(update: ViewerPreferenceUpdate) = viewerPreferencesRepository.update(update)
}
