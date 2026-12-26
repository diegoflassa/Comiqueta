package dev.diegoflassa.comiqueta.core.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * What the user allows the app to send about them, kept by `PrivacyPreferencesRepository` in `core/data` on DataStore.
 * An interface because the domain cannot name DataStore (CORE_RULES §5.4).
 */
interface IPrivacyPreferencesRepository {

    /** Whether the user lets the app record its screens, now and on every change. False until they say so. */
    fun observeSessionRecordingAllowed(): Flow<Boolean>

    suspend fun setSessionRecordingAllowed(allowed: Boolean)

    /** Whether the user lets the app send data about its use, now and on every change. False until they say so. */
    fun observeUsageDataAllowed(): Flow<Boolean>

    suspend fun setUsageDataAllowed(allowed: Boolean)

    /** Whether the user lets the app send reports of its failures, now and on every change. True until they say no. */
    fun observeCrashReportsAllowed(): Flow<Boolean>

    suspend fun setCrashReportsAllowed(allowed: Boolean)
}
