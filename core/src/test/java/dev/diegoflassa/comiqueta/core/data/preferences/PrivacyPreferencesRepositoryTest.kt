package dev.diegoflassa.comiqueta.core.data.preferences

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveCrashReportsAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetCrashReportsAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetUsageDataAllowedUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * The user's answers to having the app's screens recorded, to sending data about its use and to sending reports of its
 * failures, through the use cases that read and save them. The store is held in memory, for the reason [ViewerPreferencesRepositoryTest] gives.
 */
class PrivacyPreferencesRepositoryTest {

    private val repository = PrivacyPreferencesRepository(InMemoryPreferencesDataStore())
    private val isAllowed = ObserveSessionRecordingAllowedUseCase(repository)
    private val setAllowed = SetSessionRecordingAllowedUseCase(repository)
    private val isUsageDataAllowed = ObserveUsageDataAllowedUseCase(repository)
    private val setUsageDataAllowed = SetUsageDataAllowedUseCase(repository)
    private val areCrashReportsAllowed = ObserveCrashReportsAllowedUseCase(repository)
    private val setCrashReportsAllowed = SetCrashReportsAllowedUseCase(repository)

    @Test
    fun `a user who was never asked has not said yes`() = runTest {
        assertThat(isAllowed().first()).isFalse()
    }

    @Test
    fun `the answer is kept, and can be taken back`() = runTest {
        setAllowed(true)
        assertThat(isAllowed().first()).isTrue()

        setAllowed(false)
        assertThat(isAllowed().first()).isFalse()
    }

    @Test
    fun `the answer about usage data is also a no until given, kept, and can be taken back`() = runTest {
        assertThat(isUsageDataAllowed().first()).isFalse()

        setUsageDataAllowed(true)
        assertThat(isUsageDataAllowed().first()).isTrue()

        setUsageDataAllowed(false)
        assertThat(isUsageDataAllowed().first()).isFalse()
    }

    @Test
    fun `crash reports are sent until the user says no, and the no is kept and can be taken back`() = runTest {
        assertThat(areCrashReportsAllowed().first()).isTrue()

        setCrashReportsAllowed(false)
        assertThat(areCrashReportsAllowed().first()).isFalse()

        setCrashReportsAllowed(true)
        assertThat(areCrashReportsAllowed().first()).isTrue()
        assertThat(isUsageDataAllowed().first()).isFalse()
    }

    @Test
    fun `a yes to one is not a yes to the other`() = runTest {
        setUsageDataAllowed(true)
        assertThat(isAllowed().first()).isFalse()

        setUsageDataAllowed(false)
        setAllowed(true)
        assertThat(isUsageDataAllowed().first()).isFalse()
    }
}
