package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.repository.IViewerPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Keeps the viewer's reading preferences in the app's DataStore, under the [PreferencesKeys] the viewer and Settings
 * read and wrote directly before. A key never written reads as the [ViewerPreferences] default.
 */
class ViewerPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : IViewerPreferencesRepository {

    override fun observe(): Flow<ViewerPreferences> = dataStore.data.map { preferences ->
        ViewerPreferences(
            pagesToPreloadAhead = preferences[PreferencesKeys.VIEWER_PAGES_TO_PRELOAD_AHEAD]
                ?: ViewerPreferences.DEFAULT_PAGES_TO_PRELOAD_AHEAD,
            isMangaMode = preferences[PreferencesKeys.MANGA_MODE] ?: false,
            isWebtoonMode = preferences[PreferencesKeys.WEBTOON_MODE] ?: false,
            isDoublePageMode = preferences[PreferencesKeys.DOUBLE_PAGE_MODE] ?: false,
            isPageFlipSoundEnabled = preferences[PreferencesKeys.PAGE_FLIP_SOUND_ENABLED] ?: false,
        )
    }

    override suspend fun update(update: ViewerPreferenceUpdate) {
        dataStore.edit { preferences ->
            when (update) {
                is ViewerPreferenceUpdate.PagesToPreloadAhead ->
                    preferences[PreferencesKeys.VIEWER_PAGES_TO_PRELOAD_AHEAD] = update.count.coerceAtLeast(0)
                is ViewerPreferenceUpdate.WebtoonMode -> preferences[PreferencesKeys.WEBTOON_MODE] = update.enabled
                is ViewerPreferenceUpdate.DoublePageMode -> preferences[PreferencesKeys.DOUBLE_PAGE_MODE] = update.enabled
                is ViewerPreferenceUpdate.PageFlipSound -> preferences[PreferencesKeys.PAGE_FLIP_SOUND_ENABLED] = update.enabled
            }
        }
    }
}
