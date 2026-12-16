package dev.diegoflassa.comiqueta.viewer.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.util.CoverUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.coroutines.CoroutineContext

/**
 * Replacing a comic's cover. Compressing the page and touching the covers directory are disk work, so neither runs on
 * the thread that asked - "Set as cover" is asked from the main thread. The old file goes only once the new one is
 * recorded, so a failure or a cancellation at any step leaves the comic with a cover that exists.
 *
 * Runs under Robolectric for `filesDir` and a real `Bitmap`.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReplaceComicCoverUseCaseTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val page = Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888)

    @Test
    fun `the cover is written on the dispatcher it is given`() = runTest {
        val dispatcher = CountingDispatcher(StandardTestDispatcher(testScheduler))

        val cover = ReplaceComicCoverUseCase(context, dispatcher)(null, page, "Akira") {}

        assertThat(dispatcher.dispatches).isGreaterThan(0)
        val written = fileOf(requireNotNull(cover))
        assertThat(written.exists()).isTrue()
        assertThat(written.parentFile).isEqualTo(File(context.filesDir, CoverUtils.COVERS_DIR_NAME))
    }

    @Test
    fun `the injected use case does its disk work off the calling thread`() {
        var diskThread: Thread? = null
        val recording: Context = mock()
        whenever(recording.filesDir).thenAnswer {
            diskThread = Thread.currentThread()
            context.filesDir
        }

        runBlocking { ReplaceComicCoverUseCase(recording)(null, page, "Akira") {} }

        assertThat(diskThread).isNotNull()
        assertThat(diskThread).isNotEqualTo(Thread.currentThread())
    }

    @Test
    fun `the replaced cover is deleted only once the new one is recorded`() = runTest {
        val old = existingCover()
        var oldExistedWhenRecorded = false

        val cover = useCase()(old.toUri().toString(), page, "Akira") { oldExistedWhenRecorded = old.exists() }

        assertThat(oldExistedWhenRecorded).isTrue()
        assertThat(old.exists()).isFalse()
        assertThat(fileOf(requireNotNull(cover)).exists()).isTrue()
    }

    @Test
    fun `a cover that cannot be written keeps the old one and records nothing`() = runTest {
        val old = existingCover()
        // A plain file where the covers directory should be: nothing can be written inside it.
        val brokenFiles = File(context.cacheDir, "broken").apply { mkdirs() }
        File(brokenFiles, CoverUtils.COVERS_DIR_NAME).writeText("not a directory")
        val broken: Context = mock()
        whenever(broken.filesDir).thenReturn(brokenFiles)
        var recorded = false

        val cover = ReplaceComicCoverUseCase(broken, StandardTestDispatcher(testScheduler))(
            old.toUri().toString(),
            page,
            "Akira"
        ) { recorded = true }

        assertThat(cover).isNull()
        assertThat(recorded).isFalse()
        assertThat(old.exists()).isTrue()
    }

    @Test
    fun `a cover that cannot be recorded keeps the old one`() = runTest {
        val old = existingCover()

        val outcome = runCatching {
            useCase()(old.toUri().toString(), page, "Akira") { error("the library refused the write") }
        }

        assertThat(outcome.isFailure).isTrue()
        assertThat(old.exists()).isTrue()
    }

    private fun TestScope.useCase() = ReplaceComicCoverUseCase(context, StandardTestDispatcher(testScheduler))

    private fun existingCover(): File {
        val covers = File(context.filesDir, CoverUtils.COVERS_DIR_NAME).apply { mkdirs() }
        return File(covers, "cover_old.jpg").apply { writeText("old") }
    }

    private fun fileOf(uri: Uri) = File(requireNotNull(uri.path))

    private class CountingDispatcher(private val delegate: CoroutineDispatcher) : CoroutineDispatcher() {
        var dispatches = 0
            private set

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            dispatches++
            delegate.dispatch(context, block)
        }
    }
}
