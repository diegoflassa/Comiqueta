package dev.diegoflassa.comiqueta.viewer.data

import android.net.Uri
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.model.ComicFileType
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.wheneverBlocking
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

/** A page that cannot be shown is one empty page, never the end of the app. */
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

    private suspend fun pageWhen(failure: Throwable) = DecodeComicPageUseCase(mock(), comicFailingWith(failure))
        .invoke(0, "001.jpg", Uri.parse("content://lib/akira"), ComicFileType.CBZ)

    private fun comicFailingWith(failure: Throwable): OpenComic {
        val comic = mock<OpenComic>()
        wheneverBlocking { comic.read<Any>(any(), any()) } doThrow failure
        return comic
    }
}
