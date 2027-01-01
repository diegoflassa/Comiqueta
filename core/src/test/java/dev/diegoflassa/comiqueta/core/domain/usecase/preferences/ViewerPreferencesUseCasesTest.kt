package dev.diegoflassa.comiqueta.core.domain.usecase.preferences

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.repository.IViewerPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * Covers the two viewer-preference use cases against a hand-written repository: reading follows every change the
 * repository publishes, and a save reaches it once, unchanged.
 */
class ViewerPreferencesUseCasesTest {

    private val repository = FakeViewerPreferencesRepository()

    @Test
    fun `the preferences are read as the repository publishes them`() = runTest {
        val preferences = GetViewerPreferencesUseCase(repository)()
        assertThat(preferences.first()).isEqualTo(ViewerPreferences())

        val changed = ViewerPreferences(pagesToPreloadAhead = 3, readingDirection = ReadingDirection.RIGHT_TO_LEFT)
        repository.published.value = changed

        assertThat(preferences.first()).isEqualTo(changed)
    }

    @Test
    fun `a save reaches the repository once, as it was asked`() = runTest {
        UpdateViewerPreferenceUseCase(repository)(ViewerPreferenceUpdate.Reading(ReadingMode.DOUBLE))

        assertThat(repository.saved).containsExactly(ViewerPreferenceUpdate.Reading(ReadingMode.DOUBLE))
    }

    private class FakeViewerPreferencesRepository : IViewerPreferencesRepository {
        val published = MutableStateFlow(ViewerPreferences())
        val saved = mutableListOf<ViewerPreferenceUpdate>()

        override fun observe(): Flow<ViewerPreferences> = published

        override suspend fun update(update: ViewerPreferenceUpdate) {
            saved += update
        }
    }
}
