package dev.diegoflassa.comiqueta.core.data.preferences

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveSessionRecordingAllowedUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetSessionRecordingAllowedUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * The user's answer to having the app's screens recorded, through the use cases that read and save it. The store is
 * held in memory, for the reason [ViewerPreferencesRepositoryTest] gives.
 */
class PrivacyPreferencesRepositoryTest {

    private val repository = PrivacyPreferencesRepository(InMemoryPreferencesDataStore())
    private val isAllowed = ObserveSessionRecordingAllowedUseCase(repository)
    private val setAllowed = SetSessionRecordingAllowedUseCase(repository)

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
}
