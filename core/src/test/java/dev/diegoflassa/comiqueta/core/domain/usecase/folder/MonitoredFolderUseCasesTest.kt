package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * The folder use cases hand the folder's URI string to the repository as they got it, and answer what it answered:
 * the domain never parses a URI (ARCHITECTURE.md, folder URIs cross the domain as `String`). Removing a folder
 * releases the access first and hides the folder's comics only when the release succeeded (KI-08).
 */
class MonitoredFolderUseCasesTest {

    private val repository: IComicsFolderRepository = mock()
    private val comics: IComicsRepository = mock()

    @Test
    fun `adding a folder keeps the access on exactly that URI`() {
        whenever(repository.takePersistablePermission(FOLDER)).thenReturn(true)

        val added = AddMonitoredFolderUseCase(repository)(FOLDER)

        assertThat(added).isEqualTo(AddFolderResult.ADDED)
        verify(repository).takePersistablePermission(FOLDER)
    }

    @Test
    fun `a refused access is reported as not added`() {
        whenever(repository.takePersistablePermission(FOLDER)).thenReturn(false)

        assertThat(AddMonitoredFolderUseCase(repository)(FOLDER)).isEqualTo(AddFolderResult.REFUSED)
    }

    @Test
    fun `a folder inside a monitored one is not added, and its access is not kept`() {
        whenever(repository.isInsideMonitoredFolder(FOLDER)).thenReturn(true)

        assertThat(AddMonitoredFolderUseCase(repository)(FOLDER)).isEqualTo(AddFolderResult.ALREADY_INCLUDED)
        verify(repository, never()).takePersistablePermission(FOLDER)
    }

    @Test
    fun `removing a folder releases the access on exactly that URI`() = runTest {
        whenever(repository.releasePersistablePermission(FOLDER)).thenReturn(true)

        val removed = RemoveMonitoredFolderUseCase(repository, comics)(FOLDER)

        assertThat(removed).isTrue()
        verify(repository).releasePersistablePermission(FOLDER)
    }

    @Test
    fun `removing a folder hides the comics of exactly that folder`() = runTest {
        whenever(repository.releasePersistablePermission(FOLDER)).thenReturn(true)
        whenever(comics.hideComicsOfFolder(FOLDER)).thenReturn(3)

        RemoveMonitoredFolderUseCase(repository, comics)(FOLDER)

        verify(comics).hideComicsOfFolder(FOLDER)
    }

    @Test
    fun `a failed release is reported as not removed`() = runTest {
        whenever(repository.releasePersistablePermission(FOLDER)).thenReturn(false)

        assertThat(RemoveMonitoredFolderUseCase(repository, comics)(FOLDER)).isFalse()
    }

    @Test
    fun `a failed release hides nothing`() = runTest {
        whenever(repository.releasePersistablePermission(FOLDER)).thenReturn(false)

        RemoveMonitoredFolderUseCase(repository, comics)(FOLDER)

        verify(comics, never()).hideComicsOfFolder(FOLDER)
    }

    @Test
    fun `a hide that fails is not swallowed`() = runTest {
        whenever(repository.releasePersistablePermission(FOLDER)).thenReturn(true)
        whenever(comics.hideComicsOfFolder(FOLDER)).thenThrow(IllegalStateException("disk full"))

        val failure = runCatching { RemoveMonitoredFolderUseCase(repository, comics)(FOLDER) }.exceptionOrNull()

        assertThat(failure).isInstanceOf(IllegalStateException::class.java)
    }

    @Test
    fun `the monitored folders are the ones the repository holds`() = runTest {
        val held = listOf(FOLDER, OTHER_FOLDER)
        whenever(repository.getPersistedPermissionsFlow()).thenReturn(MutableStateFlow(held))

        assertThat(GetMonitoredFoldersUseCase(repository)().first()).containsExactlyElementsIn(held).inOrder()
    }

    private companion object {
        const val FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"
        const val OTHER_FOLDER = "content://com.android.externalstorage.documents/tree/primary%3ADownload%2FManga"
    }
}
