package dev.diegoflassa.comiqueta.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dev.diegoflassa.comiqueta.core.domain.repository.IPrivacyPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Keeps the user's privacy choices in the app's DataStore. A choice never made reads as a no, but for the crash reports,
 * which are sent until the user says no.
 */
class PrivacyPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : IPrivacyPreferencesRepository {

    override fun observeSessionRecordingAllowed(): Flow<Boolean> =
        dataStore.data.map { it[PreferencesKeys.SESSION_RECORDING_ALLOWED] ?: false }.distinctUntilChanged()

    override suspend fun setSessionRecordingAllowed(allowed: Boolean) {
        dataStore.edit { it[PreferencesKeys.SESSION_RECORDING_ALLOWED] = allowed }
    }

    override fun observeUsageDataAllowed(): Flow<Boolean> =
        dataStore.data.map { it[PreferencesKeys.USAGE_DATA_ALLOWED] ?: false }.distinctUntilChanged()

    override suspend fun setUsageDataAllowed(allowed: Boolean) {
        dataStore.edit { it[PreferencesKeys.USAGE_DATA_ALLOWED] = allowed }
    }

    override fun observeCrashReportsAllowed(): Flow<Boolean> =
        dataStore.data.map { it[PreferencesKeys.CRASH_REPORTS_ALLOWED] ?: true }.distinctUntilChanged()

    override suspend fun setCrashReportsAllowed(allowed: Boolean) {
        dataStore.edit { it[PreferencesKeys.CRASH_REPORTS_ALLOWED] = allowed }
    }
}
