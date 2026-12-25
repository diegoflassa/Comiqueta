package dev.diegoflassa.comiqueta.core.data.preferences

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveReturnToLastScreenUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetComicsShownAsGridUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.SetReturnToLastScreenUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

/**
 * The user's choices about the app itself, through the use cases that read and save them. The store is held in memory,
 * for the reason [ViewerPreferencesRepositoryTest] gives; a second repository on it stands for the app's next start.
 */
class AppPreferencesRepositoryTest {

    private val dataStore = InMemoryPreferencesDataStore()
    private val repository = AppPreferencesRepository(dataStore)

    @Test
    fun `the library is a list until the user chooses the grid, and the choice outlives the app`() = runTest {
        assertThat(ObserveComicsShownAsGridUseCase(repository)().first()).isFalse()

        SetComicsShownAsGridUseCase(repository)(true)

        assertThat(AppPreferencesRepository(dataStore).observeComicsShownAsGrid().first()).isTrue()
    }

    @Test
    fun `the app returns to the last screen until the user turns it off, and the choice outlives the app`() = runTest {
        assertThat(ObserveReturnToLastScreenUseCase(repository)().first()).isTrue()

        SetReturnToLastScreenUseCase(repository)(false)

        assertThat(AppPreferencesRepository(dataStore).observeReturnToLastScreen().first()).isFalse()
    }
}
