package dev.diegoflassa.comiqueta.core.domain.usecase.folder

import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsFolderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * The folder use cases hand the folder's URI string to the repository as they got it, and answer what it answered:
 * the domain never parses a URI (ARCHITECTURE.md, folder URIs cross the domain as `String`).
 */
class MonitoredFolderUseCasesTest {

    private val repository: IComicsFolderRepository = mock()

    @Test
    fun `adding a folder keeps the access on exactly that URI`() {
        whenever(repository.takePersistablePermission(FOLDER)).thenReturn(true)

        val added = AddMonitoredFolderUseCase(repository)(FOLDER)

        assertThat(added).isTrue()
        verify(repository).takePersistablePermission(FOLDER)
    }

    @Test
    fun `a refused access is reported as not added`() {
        whenever(repository.takePersistablePermission(FOLDER)).thenReturn(false)

        assertThat(AddMonitoredFolderUseCase(repository)(FOLDER)).isFalse()
    }

    @Test
    fun `removing a folder releases the access on exactly that URI`() {
        whenever(repository.releasePersistablePermission(FOLDER)).thenReturn(true)

        val removed = RemoveMonitoredFolderUseCase(repository)(FOLDER)

        assertThat(removed).isTrue()
        verify(repository).releasePersistablePermission(FOLDER)
    }

    @Test
    fun `a failed release is reported as not removed`() {
        whenever(repository.releasePersistablePermission(FOLDER)).thenReturn(false)

        assertThat(RemoveMonitoredFolderUseCase(repository)(FOLDER)).isFalse()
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
