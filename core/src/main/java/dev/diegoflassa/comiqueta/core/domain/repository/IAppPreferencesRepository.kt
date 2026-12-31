package dev.diegoflassa.comiqueta.core.domain.repository

import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * How the user likes the app itself to behave, outside the viewer, kept by `AppPreferencesRepository` in `core/data` on
 * DataStore. An interface because the domain cannot name DataStore (CORE_RULES §5.4).
 */
interface IAppPreferencesRepository {

    /** Whether Home lays the library out as a grid, now and on every change. False, a list, until they choose. */
    fun observeComicsShownAsGrid(): Flow<Boolean>

    suspend fun setComicsShownAsGrid(asGrid: Boolean)

    /**
     * Whether the app comes back to the screen it was on after Android closed it in the background, now and on every
     * change. True until they choose.
     */
    fun observeReturnToLastScreen(): Flow<Boolean>

    suspend fun setReturnToLastScreen(returns: Boolean)

    /** The theme the app is drawn in, now and on every change. [AppThemeMode.SYSTEM] until they choose. */
    fun observeAppTheme(): Flow<AppThemeMode>

    suspend fun setAppTheme(mode: AppThemeMode)
}
