package dev.diegoflassa.comiqueta.core.data.archive

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * The local copy of a RAR or a 7z. The viewer decodes a page, its neighbours and its thumbnails at once from one source,
 * so the copy is made once however many ask, and a copy that failed is never handed out as the comic.
 */
class ComicSourceTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun `readers that ask at once share one whole copy`() {
        val opens = AtomicInteger()
        val source = ComicSource(temp.root) {
            opens.incrementAndGet()
            slow(COMIC)
        }
        val pool = Executors.newFixedThreadPool(READERS)
        val start = CountDownLatch(1)

        val read = try {
            val readers = (1..READERS).map {
                pool.submit(
                    Callable {
                        start.await()
                        source.localFile().readBytes().size
                    }
                )
            }
            start.countDown()
            readers.map { it.get(10, TimeUnit.SECONDS) }
        } finally {
            pool.shutdownNow()
        }

        assertThat(opens.get()).isEqualTo(1)
        assertThat(read.toSet()).containsExactly(COMIC.size)
        source.close()
        assertThat(temp.root.listFiles()).isEmpty()
    }

    @Test
    fun `a copy that fails half way is deleted, and the next reader copies again`() {
        var fails = true
        val source = ComicSource(temp.root) { if (fails) broken(COMIC) else COMIC.inputStream() }

        assertThrows(IOException::class.java) { source.localFile() }
        assertThat(temp.root.listFiles()).isEmpty()

        fails = false
        assertThat(source.localFile().readBytes()).isEqualTo(COMIC)
        source.close()
    }

    /** Hands out the bytes in small pieces with a pause, so the readers overlap the copy. */
    private fun slow(bytes: ByteArray): InputStream = object : InputStream() {
        private val whole = bytes.inputStream()
        override fun read(): Int = whole.read()
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            Thread.sleep(5)
            return whole.read(b, off, minOf(len, PIECE))
        }
    }

    /** Fails after the first piece, as a cloud provider that drops the connection does. */
    private fun broken(bytes: ByteArray): InputStream = object : InputStream() {
        private val whole = bytes.inputStream()
        private var pieces = 0
        override fun read(): Int = whole.read()
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (pieces++ > 0) throw IOException("The connection dropped")
            return whole.read(b, off, minOf(len, PIECE))
        }
    }

    private companion object {
        const val READERS = 6
        const val PIECE = 256
        val COMIC = ByteArray(4096) { (it % 251).toByte() }
    }
}
