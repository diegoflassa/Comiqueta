package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions

/** Clearing the library empties it through the repository and does nothing else to it. */
class ClearLibraryUseCaseTest {

    private val repository: IComicsRepository = mock()

    @Test
    fun `clearing the library clears every comic`() = runTest {
        ClearLibraryUseCase(repository)()

        verify(repository).clearAllComics()
        verifyNoMoreInteractions(repository)
    }
}
