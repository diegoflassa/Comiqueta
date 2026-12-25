package dev.diegoflassa.comiqueta.core.data.archive

import android.content.Context
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.io.File

/**
 * The directory of the comics' local copies. A process killed while a comic is open leaves its copy, as large as the
 * comic, and nothing else would ever delete it.
 */
class ComicCopiesTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val context: Context = mock()

    @Before
    fun setUp() {
        whenever(context.cacheDir).thenReturn(temp.root)
    }

    @Test
    fun `the copies an earlier run left are deleted, and nothing else in the cache is`() {
        val left = File(temp.root, ComicCopies.DIRECTORY_NAME).apply { mkdirs() }.resolve("comic_1.tmp")
        left.writeText("a whole comic")
        val other = temp.newFile("image_cache.bin")

        ComicCopies(context).directory

        assertThat(left.exists()).isFalse()
        assertThat(other.exists()).isTrue()
    }

    @Test
    fun `a copy this run made survives the directory being asked for again`() {
        val copies = ComicCopies(context)
        val source = ComicSource(copies.directory) { "comic".byteInputStream() }
        val copy = source.localFile()

        assertThat(copies.directory.listFiles()).asList().containsExactly(copy)
        source.close()
        assertThat(copies.directory.listFiles()).isEmpty()
    }

    @Test
    fun `a copy Android cleared from the cache is made again`() {
        val source = ComicSource(ComicCopies(context).directory) { "comic".byteInputStream() }
        source.localFile()
        temp.root.listFiles().orEmpty().forEach { it.deleteRecursively() }

        assertThat(source.localFile().readText()).isEqualTo("comic")
    }
}
