package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.repository.IViewerPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * The viewer's reading preferences, now and on every change, for the viewer that applies them and the Settings
 * screen that shows them.
 *
 * A class, not an interface: it has one implementation and lives in the domain a ViewModel may see (CORE_RULES §5.4).
 */
class GetViewerPreferencesUseCase @Inject constructor(
    private val viewerPreferencesRepository: IViewerPreferencesRepository
) {
    operator fun invoke(): Flow<ViewerPreferences> = viewerPreferencesRepository.observe()
}
