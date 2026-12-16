package dev.diegoflassa.comiqueta.core.data.util

import android.content.Context
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.OutputStream

/**
 * A cover is only a cover once the whole image is on disk. `Bitmap.compress` reports a failure as `false`, not as an
 * exception, after it may already have written part of the file.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CoverUtilsTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val coversDir = File(context.filesDir, CoverUtils.COVERS_DIR_NAME)

    @Test
    fun `a compressed page is saved in the covers directory`() {
        val saved = CoverUtils.saveBitmapToCache(context, Bitmap.createBitmap(4, 6, Bitmap.Config.ARGB_8888), "Akira")

        val file = File(requireNotNull(saved?.path))
        assertThat(file.exists()).isTrue()
        assertThat(file.parentFile).isEqualTo(coversDir)
    }

    @Test
    fun `a page that cannot be compressed is not a cover and leaves no partial file`() {
        val halfWritten: Bitmap = mock {
            on { compress(any(), any(), any()) } doAnswer { call ->
                call.getArgument<OutputStream>(2).write(byteArrayOf(1, 2, 3))
                false
            }
        }

        val saved = CoverUtils.saveBitmapToCache(context, halfWritten, "Akira")

        assertThat(saved).isNull()
        assertThat(coversDir.listFiles().orEmpty()).isEmpty()
    }
}
