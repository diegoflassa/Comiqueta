package dev.diegoflassa.comiqueta.core.domain.usecase.comic

import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions

/** A new cover is written for that comic only, and as nothing but its cover. */
class UpdateComicCoverUseCaseTest {

    private val repository: IComicsRepository = mock()

    @Test
    fun `the cover is saved for the comic it was picked in`() = runTest {
        UpdateComicCoverUseCase(repository)(COMIC, COVER)

        verify(repository).updateComicCover(COMIC, COVER)
        verifyNoMoreInteractions(repository)
    }

    private companion object {
        const val COMIC = "content://com.android.externalstorage.documents/document/primary%3AComics%2FSaga%20Vol.%201.cbz"
        const val COVER = "file:///data/user/0/dev.diegoflassa.comiqueta/cache/covers/saga_vol_1.png"
    }
}
