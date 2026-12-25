package dev.diegoflassa.comiqueta.viewer.data

import android.net.Uri
import androidx.core.net.toUri
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocument
import dev.diegoflassa.comiqueta.core.data.archive.ComicDocumentReader
import dev.diegoflassa.comiqueta.core.data.archive.ComicSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException
import kotlin.coroutines.CoroutineContext

/**
 * One local copy per open comic (KI-07). A RAR or a 7z is copied whole before it can be read, and when each page made its
 * own copy a 101 MB comic took 6 to 9 s to show the first. The copy goes when the comic is left, but never from under a page
 * still being decoded.
 *
 * Every read here asks for the local copy, as the RAR and 7z readers do. Runs under Robolectric for a real [Uri].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OpenComicTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val copied = mutableListOf<Uri>()
    private val reader: ComicDocumentReader = mock()
    private val disk = QueuedDispatcher()
    private val openComic = OpenComic(reader, disk)

    @Before
    fun setUp() {
        whenever(reader.open(any())).thenAnswer { call ->
            val uri = call.getArgument<Uri>(0)
            ComicDocument(
                uri,
                ComicSource(temp.root) {
                    copied += uri
                    uri.toString().byteInputStream()
                }
            )
        }
    }

    @Test
    fun `the page list, the pages and the thumbnails share one copy`() {
        openComic.open(AKIRA) { it.source.localFile() }
        repeat(5) { openComic.read(AKIRA) { document -> document.source.localFile() } }

        assertThat(copied).containsExactly(AKIRA)
        assertThat(copiesOnDisk()).isEqualTo(1)
    }

    @Test
    fun `leaving the comic deletes its copy, off the calling thread`() {
        openComic.open(AKIRA) { it.source.localFile() }

        openComic.release()

        assertThat(copiesOnDisk()).isEqualTo(1)
        disk.runQueued()
        assertThat(copiesOnDisk()).isEqualTo(0)
    }

    @Test
    fun `a page being decoded when the comic is left keeps its file until it is done`() {
        openComic.open(AKIRA) { it.source.localFile() }

        openComic.read(AKIRA) { document ->
            val copy = document.source.localFile()
            openComic.release()
            disk.runQueued()
            assertThat(copy.readText()).isEqualTo(AKIRA.toString())
        }

        assertThat(copiesOnDisk()).isEqualTo(0)
    }

    @Test
    fun `another comic replaces the open one and its copy`() {
        openComic.open(AKIRA) { it.source.localFile() }

        val text = openComic.open(BONE) { it.source.localFile().readText() }

        assertThat(text).isEqualTo(BONE.toString())
        assertThat(copiesOnDisk()).isEqualTo(1)
    }

    @Test
    fun `a late read of a comic that was replaced leaves the open one and no copy behind`() {
        openComic.open(AKIRA) { it.source.localFile() }
        openComic.open(BONE) { it.source.localFile() }

        val late = openComic.read(AKIRA) { it.source.localFile().readText() }
        openComic.read(BONE) { it.source.localFile() }

        assertThat(late).isEqualTo(AKIRA.toString())
        assertThat(copied).containsExactly(AKIRA, BONE, AKIRA).inOrder()
        assertThat(copiesOnDisk()).isEqualTo(1)
    }

    @Test
    fun `a comic come back to is copied once more, not once per page`() {
        openComic.open(AKIRA) { it.source.localFile() }
        openComic.release()
        disk.runQueued()

        repeat(3) { openComic.read(AKIRA) { document -> document.source.localFile() } }

        assertThat(copied).containsExactly(AKIRA, AKIRA)
    }

    @Test
    fun `a read that fails still lets the copy go`() {
        assertThrows(IOException::class.java) {
            openComic.open(AKIRA) { document ->
                document.source.localFile()
                throw IOException("A damaged archive")
            }
        }

        openComic.release()
        disk.runQueued()

        assertThat(copiesOnDisk()).isEqualTo(0)
    }

    private fun copiesOnDisk() = temp.root.listFiles().orEmpty().size

    /** Holds what it is given until [runQueued], so a test sees what was put off. */
    private class QueuedDispatcher : CoroutineDispatcher() {
        private val queued = ArrayDeque<Runnable>()
        override fun dispatch(context: CoroutineContext, block: Runnable) {
            queued += block
        }

        fun runQueued() {
            while (queued.isNotEmpty()) queued.removeFirst().run()
        }
    }

    private companion object {
        val AKIRA = "content://comics/akira.cbr".toUri()
        val BONE = "content://comics/bone.cb7".toUri()
    }
}
