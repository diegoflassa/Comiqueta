package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * What a saved page means (KI-08): the 0-based index and the page count go through as they are, and only the
 * comic's last page marks it read - any other page, going back included, marks it unread.
 */
class UpdateComicProgressUseCaseTest {

    private val repository: IComicsRepository = mock()
    private val useCase = UpdateComicProgressUseCase(repository)

    @Test
    fun `a page before the last saves its index and leaves the comic unread`() = runTest {
        stubSaved(true)

        val saved = useCase(PATH, pageIndex = 10, pageCount = 22)

        assertThat(saved).isTrue()
        verify(repository).updateReadingProgress(PATH, 10, 22, false)
    }

    @Test
    fun `the last page marks the comic read`() = runTest {
        stubSaved(true)

        useCase(PATH, pageIndex = 21, pageCount = 22)

        verify(repository).updateReadingProgress(PATH, 21, 22, true)
    }

    @Test
    fun `going back from the last page marks the comic unread again`() = runTest {
        stubSaved(true)

        useCase(PATH, pageIndex = 20, pageCount = 22)

        verify(repository).updateReadingProgress(PATH, 20, 22, false)
    }

    @Test
    fun `a comic whose pages are not counted is never marked read`() = runTest {
        stubSaved(true)

        useCase(PATH, pageIndex = 0, pageCount = 0)

        verify(repository).updateReadingProgress(PATH, 0, 0, false)
    }

    @Test
    fun `a comic the library does not hold reports nothing saved`() = runTest {
        stubSaved(false)

        assertThat(useCase(PATH, pageIndex = 3, pageCount = 10)).isFalse()
    }

    private suspend fun stubSaved(saved: Boolean) {
        whenever(repository.updateReadingProgress(eq(PATH), any(), any(), any())).thenReturn(saved)
    }

    private companion object {
        const val PATH = "content://comics/akira.cbz"
    }
}
