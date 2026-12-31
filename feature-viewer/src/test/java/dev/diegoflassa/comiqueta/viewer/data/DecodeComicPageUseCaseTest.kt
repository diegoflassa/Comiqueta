package dev.diegoflassa.comiqueta.viewer.data

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.graphics.createBitmap
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.wheneverBlocking
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/**
 * A page that cannot be shown is one empty page, never the end of the app. One that can is held once: a page to read in
 * graphics memory only (KI-TBD #70).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DecodeComicPageUseCaseTest {

    @Test
    fun `a page there is no memory for is left empty`() = runTest {
        assertThat(pageWhen(OutOfMemoryError("Failed to allocate"))).isNull()
    }

    @Test
    fun `a page that cannot be read is left empty`() = runTest {
        assertThat(pageWhen(IOException("card removed"))).isNull()
    }

    @Test
    fun `a page to read is held in graphics memory only`() = runTest {
        val decoded = createBitmap(1080, 1600)

        val page = decode(decoded, thumbnailWidth = null)

        assertThat(page.config).isEqualTo(Bitmap.Config.HARDWARE)
        assertThat(page.width to page.height).isEqualTo(1080 to 1600)
        assertThat(decoded.isRecycled).isTrue()
    }

    @Test
    fun `a thumbnail, which may be saved as the cover, and a strip too long for a texture stay readable`() = runTest {
        listOf(createBitmap(200, 300) to 200, createBitmap(800, 9000) to null).forEach { (decoded, thumbnailWidth) ->
            assertThat(decode(decoded, thumbnailWidth)).isSameInstanceAs(decoded)
            assertThat(decoded.isRecycled).isFalse()
        }
    }

    @Test
    fun `a page asked for with its border colour has it read before the page goes to graphics memory`() = runTest {
        val decoded = createBitmap(1080, 1600).apply { eraseColor(android.graphics.Color.RED) }
        val comic = mock<OpenComic>()
        wheneverBlocking { comic.read<Any>(any(), any()) } doReturn decoded

        val page = DecodeComicPageUseCase(mock(), comic)
            .withEdgeColor(0, "001.jpg", Uri.parse("content://lib/akira"), ComicFileType.CBZ)!!

        assertThat(page.edgeColor).isEqualTo(Color.Red)
        assertThat(page.bitmap.asAndroidBitmap().config).isEqualTo(Bitmap.Config.HARDWARE)
        assertThat(decoded.isRecycled).isTrue()
    }

    private suspend fun decode(decoded: Bitmap, thumbnailWidth: Int?): Bitmap {
        val comic = mock<OpenComic>()
        wheneverBlocking { comic.read<Any>(any(), any()) } doReturn decoded
        return DecodeComicPageUseCase(mock(), comic)
            .invoke(0, "001.jpg", Uri.parse("content://lib/akira"), ComicFileType.CBZ, thumbnailWidth)!!
            .asAndroidBitmap()
    }

    private suspend fun pageWhen(failure: Throwable) = DecodeComicPageUseCase(mock(), comicFailingWith(failure))
        .invoke(0, "001.jpg", Uri.parse("content://lib/akira"), ComicFileType.CBZ)

    private fun comicFailingWith(failure: Throwable): OpenComic {
        val comic = mock<OpenComic>()
        wheneverBlocking { comic.read<Any>(any(), any()) } doThrow failure
        return comic
    }
}
