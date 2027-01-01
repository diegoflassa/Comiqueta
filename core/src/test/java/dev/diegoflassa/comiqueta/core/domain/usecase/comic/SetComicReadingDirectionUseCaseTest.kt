package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/** A reading direction reaches the repository for that comic as it was chosen, and its answer comes back. */
class SetComicReadingDirectionUseCaseTest {

    private val repository: IComicsRepository = mock()
    private val useCase = SetComicReadingDirectionUseCase(repository)

    @Test
    fun `the chosen direction is saved for that comic`() = runTest {
        whenever(repository.setReadingDirection(PATH, ReadingDirection.RIGHT_TO_LEFT)).thenReturn(true)

        val saved = useCase(PATH, ReadingDirection.RIGHT_TO_LEFT)

        assertThat(saved).isTrue()
        verify(repository).setReadingDirection(PATH, ReadingDirection.RIGHT_TO_LEFT)
    }

    @Test
    fun `a comic that is not there is reported as not saved`() = runTest {
        whenever(repository.setReadingDirection(PATH, ReadingDirection.LEFT_TO_RIGHT)).thenReturn(false)

        assertThat(useCase(PATH, ReadingDirection.LEFT_TO_RIGHT)).isFalse()
    }

    private companion object {
        const val PATH = "content://lib/akira"
    }
}
