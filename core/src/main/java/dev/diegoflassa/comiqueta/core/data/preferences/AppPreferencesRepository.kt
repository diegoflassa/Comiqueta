package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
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
}
