package dev.diegoflassa.comiqueta.viewer.ui

import androidx.compose.ui.graphics.ImageBitmap
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Each decode holds a whole page's file in memory, so the thumbnails are decoded a few at a time (KI-TBD #70). */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThumbnailLoaderTest {

    @Test
    fun `three thumbnails are decoded at a time, and the next starts when one ends`() = runTest {
        // A comic of ten pages: the loader loads only what the open comic has
        val uiState = MutableStateFlow(ViewerUIState(pageCount = 10))
        val decoding = mutableMapOf<Int, CompletableDeferred<ImageBitmap>>()
        val thumbnails = ThumbnailLoader(backgroundScope, uiState) { page ->
            CompletableDeferred<ImageBitmap>().also { decoding[page] = it }.await()
        }

        repeat(10) { thumbnails.load(it) }
        runCurrent()
        assertThat(decoding.keys).containsExactly(0, 1, 2)

        decoding.getValue(1).complete(mock())
        runCurrent()
        assertThat(decoding.keys).containsExactly(0, 1, 2, 3)
        assertThat(uiState.value.loadedThumbnails.keys).containsExactly(1)
    }
}
