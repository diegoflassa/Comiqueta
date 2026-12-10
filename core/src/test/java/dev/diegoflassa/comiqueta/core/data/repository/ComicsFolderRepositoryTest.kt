package dev.diegoflassa.comiqueta.core.data.repository

import android.content.Context
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The seam where folder URIs stop being strings (ARCHITECTURE.md, Q3 of the modularity audit): the repository keeps
 * the system's access on the `Uri` the string names, read and write as the folder picker grants it, and answers with
 * the same strings. Robolectric's content resolver records persisted permissions the way the system does.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ComicsFolderRepositoryTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `taking a folder keeps read and write access on that URI and lists it`() {
        val repository = ComicsFolderRepository(context)

        assertThat(repository.takePersistablePermission(FOLDER)).isTrue()

        val held = context.contentResolver.persistedUriPermissions.single()
        assertThat(held.uri).isEqualTo(FOLDER.toUri())
        assertThat(held.isReadPermission).isTrue()
        assertThat(held.isWritePermission).isTrue()
        assertThat(repository.getPersistedPermissions()).containsExactly(FOLDER)
        assertThat(repository.getPersistedPermissionsFlow().value).containsExactly(FOLDER)
    }

    @Test
    fun `releasing a folder gives its access up and drops it from the list`() {
        val repository = ComicsFolderRepository(context)
        repository.takePersistablePermission(FOLDER)

        assertThat(repository.releasePersistablePermission(FOLDER)).isTrue()

        assertThat(context.contentResolver.persistedUriPermissions).isEmpty()
        assertThat(repository.getPersistedPermissions()).isEmpty()
    }

    @Test
    fun `folders already held when the app starts are listed as their URI strings`() {
        ComicsFolderRepository(context).takePersistablePermission(FOLDER)

        assertThat(ComicsFolderRepository(context).getPersistedPermissions()).containsExactly(FOLDER)
    }

    private companion object {
        const val FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"
    }
}
