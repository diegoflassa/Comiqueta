package dev.diegoflassa.comiqueta.core.domain.repository

import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import kotlinx.coroutines.flow.Flow

/**
 * The viewer's reading preferences, kept by `ViewerPreferencesRepository` in `core/data` on DataStore. An interface
 * because the domain cannot name DataStore, and the use-case tests substitute a fake for it (CORE_RULES §5.4).
 */
interface IViewerPreferencesRepository {

    /** The preferences now and on every change. */
    fun observe(): Flow<ViewerPreferences>

    /** Writes one preference; the others are left as they are. */
    suspend fun update(update: ViewerPreferenceUpdate)
}
