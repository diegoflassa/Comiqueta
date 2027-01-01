package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferencesKeys {
    val VIEWER_PAGES_TO_PRELOAD_AHEAD =
        intPreferencesKey(UserPreferencesKeys.COMIC_VIEWER_PRELOAD_PAGES_AHEAD)

    val READING_DIRECTION = stringPreferencesKey(UserPreferencesKeys.READING_DIRECTION)

    val READING_MODE = stringPreferencesKey(UserPreferencesKeys.READING_MODE)

    val PAGE_FLIP_SOUND_ENABLED = booleanPreferencesKey(UserPreferencesKeys.PAGE_FLIP_SOUND_ENABLED)
    val PAGE_FLIP_SOUND_VOLUME = intPreferencesKey(UserPreferencesKeys.PAGE_FLIP_SOUND_VOLUME)
    val EDGE_MATCHING_ENABLED = booleanPreferencesKey(UserPreferencesKeys.EDGE_MATCHING_ENABLED)

    val SESSION_RECORDING_ALLOWED = booleanPreferencesKey(UserPreferencesKeys.SESSION_RECORDING_ALLOWED)

    val USAGE_DATA_ALLOWED = booleanPreferencesKey(UserPreferencesKeys.USAGE_DATA_ALLOWED)

    val CRASH_REPORTS_ALLOWED = booleanPreferencesKey(UserPreferencesKeys.CRASH_REPORTS_ALLOWED)

    val COMICS_SHOWN_AS_GRID = booleanPreferencesKey(UserPreferencesKeys.COMICS_SHOWN_AS_GRID)

    val RETURN_TO_LAST_SCREEN = booleanPreferencesKey(UserPreferencesKeys.RETURN_TO_LAST_SCREEN)

    val APP_THEME = stringPreferencesKey(UserPreferencesKeys.APP_THEME)

    val LAST_SCAN_TOTAL_FILES = intPreferencesKey(UserPreferencesKeys.LAST_SCAN_TOTAL_FILES)
    val LAST_SCAN_PROCESSED_COMICS = intPreferencesKey(UserPreferencesKeys.LAST_SCAN_PROCESSED_COMICS)
}
