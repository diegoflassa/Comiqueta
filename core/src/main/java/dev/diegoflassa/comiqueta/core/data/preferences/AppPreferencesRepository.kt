package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.AppThemeMode
import dev.diegoflassa.comiqueta.core.domain.repository.IAppPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Keeps the user's choices about the app itself in its DataStore. */
class AppPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : IAppPreferencesRepository {

    override fun observeComicsShownAsGrid(): Flow<Boolean> =
        dataStore.data.map { it[PreferencesKeys.COMICS_SHOWN_AS_GRID] ?: false }.distinctUntilChanged()

    override suspend fun setComicsShownAsGrid(asGrid: Boolean) {
        dataStore.edit { it[PreferencesKeys.COMICS_SHOWN_AS_GRID] = asGrid }
    }

    override fun observeReturnToLastScreen(): Flow<Boolean> =
        dataStore.data.map { it[PreferencesKeys.RETURN_TO_LAST_SCREEN] ?: true }.distinctUntilChanged()

    override suspend fun setReturnToLastScreen(returns: Boolean) {
        dataStore.edit { it[PreferencesKeys.RETURN_TO_LAST_SCREEN] = returns }
    }

    override fun observeAppTheme(): Flow<AppThemeMode> =
        dataStore.data.map { themeNamed(it[PreferencesKeys.APP_THEME]) }.distinctUntilChanged()

    override suspend fun setAppTheme(mode: AppThemeMode) {
        dataStore.edit { it[PreferencesKeys.APP_THEME] = mode.name }
    }

    /** A word this version does not know reads as no choice. */
    private fun themeNamed(stored: String?): AppThemeMode {
        val mode = AppThemeMode.entries.firstOrNull { it.name == stored }
        if (mode == null && stored != null) {
            TimberLogger.logW(TAG, "[Comiqueta][Preferences] Unknown theme stored: $stored, following the phone")
        }
        return mode ?: AppThemeMode.SYSTEM
    }

    private companion object {
        const val TAG = "AppPreferencesRepository"
    }
}
