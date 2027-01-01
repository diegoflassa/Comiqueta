package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.repository.IViewerPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Keeps the viewer's reading preferences in the app's DataStore. A key never written reads as the [ViewerPreferences]
 * default.
 */
class ViewerPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : IViewerPreferencesRepository {

    override fun observe(): Flow<ViewerPreferences> = dataStore.data.map { preferences ->
        ViewerPreferences(
            pagesToPreloadAhead = preferences[PreferencesKeys.VIEWER_PAGES_TO_PRELOAD_AHEAD]
                ?: ViewerPreferences.DEFAULT_PAGES_TO_PRELOAD_AHEAD,
            readingDirection = readingDirectionNamed(preferences[PreferencesKeys.READING_DIRECTION]),
            readingMode = readingModeNamed(preferences[PreferencesKeys.READING_MODE]),
            isPageFlipSoundEnabled = preferences[PreferencesKeys.PAGE_FLIP_SOUND_ENABLED] ?: false,
            pageFlipSoundVolume = withinVolumeRange(
                preferences[PreferencesKeys.PAGE_FLIP_SOUND_VOLUME] ?: ViewerPreferences.DEFAULT_PAGE_FLIP_SOUND_VOLUME
            ),
            isEdgeMatchingEnabled = preferences[PreferencesKeys.EDGE_MATCHING_ENABLED] ?: false,
        )
    }

    override suspend fun update(update: ViewerPreferenceUpdate) {
        dataStore.edit { preferences ->
            when (update) {
                is ViewerPreferenceUpdate.PagesToPreloadAhead ->
                    preferences[PreferencesKeys.VIEWER_PAGES_TO_PRELOAD_AHEAD] = update.count.coerceAtLeast(0)
                is ViewerPreferenceUpdate.Reading -> preferences[PreferencesKeys.READING_MODE] = update.mode.name
                is ViewerPreferenceUpdate.Direction ->
                    preferences[PreferencesKeys.READING_DIRECTION] = update.direction.name
                is ViewerPreferenceUpdate.PageFlipSound -> preferences[PreferencesKeys.PAGE_FLIP_SOUND_ENABLED] = update.enabled
                is ViewerPreferenceUpdate.PageFlipSoundVolume ->
                    preferences[PreferencesKeys.PAGE_FLIP_SOUND_VOLUME] = withinVolumeRange(update.percent)
                is ViewerPreferenceUpdate.EdgeMatching -> preferences[PreferencesKeys.EDGE_MATCHING_ENABLED] = update.enabled
            }
        }
    }

    private fun withinVolumeRange(percent: Int) =
        percent.coerceIn(ViewerPreferences.MIN_PAGE_FLIP_SOUND_VOLUME, ViewerPreferences.MAX_PAGE_FLIP_SOUND_VOLUME)

    /** A word this version does not know reads as no choice. */
    private fun readingModeNamed(stored: String?): ReadingMode {
        val mode = ReadingMode.entries.firstOrNull { it.name == stored }
        if (mode == null && stored != null) {
            TimberLogger.logW(TAG, "[Comiqueta][Preferences] Unknown reading mode stored: $stored, showing one page")
        }
        return mode ?: ReadingMode.SINGLE
    }

    /** A word this version does not know reads as no choice. */
    private fun readingDirectionNamed(stored: String?): ReadingDirection {
        val direction = ReadingDirection.entries.firstOrNull { it.name == stored }
        if (direction == null && stored != null) {
            TimberLogger.logW(TAG, "[Comiqueta][Preferences] Unknown reading direction stored: $stored, reading left to right")
        }
        return direction ?: ReadingDirection.LEFT_TO_RIGHT
    }

    private companion object {
        const val TAG = "ViewerPreferencesRepository"
    }
}
