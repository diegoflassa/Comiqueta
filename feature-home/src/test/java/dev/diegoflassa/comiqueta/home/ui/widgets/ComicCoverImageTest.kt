package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import coil3.EventListener
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.imageDecoderEnabled
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * A comic's cover is drawn from the file the scan saved. When the image loader cannot read the cover's address the
 * placeholder is shown and nothing fails, so the cover's own colour is looked for on the screen.
 *
 * The loader is Coil's own, held to what Robolectric can do: `ImageDecoder` does not run there on Windows, so
 * `BitmapFactory` reads the file, and an image kept in graphics memory could not be drawn into the picture taken here.
 */
@OptIn(DelicateCoilApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComicCoverImageTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Volatile
    private var loadError: Throwable? = null

    @Before
    fun setUp() {
        val errors = object : EventListener() {
            override fun onError(request: ImageRequest, result: ErrorResult) {
                loadError = result.throwable
            }
        }
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context).imageDecoderEnabled(false).allowHardware(false).eventListener(errors).build()
        )
    }

    @After
    fun tearDown() {
        SingletonImageLoader.reset()
    }

    @Test
    fun `the grid shows the cover the scan saved`() = assertCoverIsShown { ComicCoverItem(comic = it) }

    @Test
    fun `the list shows the cover the scan saved`() = assertCoverIsShown { ComicListItem(comic = it) }

    private fun assertCoverIsShown(item: @Composable (Comic) -> Unit) {
        val comic = Comic(title = "Akira", coverPath = savedCover())
        composeRule.setContent { ComiquetaThemeContent { item(comic) } }

        // Read on a background thread; fails after the limit when only the placeholder is ever drawn
        composeRule.waitUntil(LIMIT_MS) { loadError != null || countOfCoverPixels() > ENOUGH_PIXELS }
        assertWithMessage("the error of loading the cover").that(loadError).isNull()
    }

    /** The address as `CoverUtils` writes it: that of a file in the app's own folder. */
    private fun savedCover(): String {
        val file = File(context.filesDir, "cover_Akira_01.cbz_1.png")
        val cover = Bitmap.createBitmap(200, 300, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.MAGENTA) }
        file.outputStream().use { cover.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file.toUri().toString()
    }

    private fun countOfCoverPixels(): Int {
        val map = composeRule.onRoot().captureToImage().toPixelMap()
        return (0 until map.height step 4).sumOf { y -> (0 until map.width step 4).count { x -> map[x, y] == Color.Magenta } }
    }

    private companion object {
        const val LIMIT_MS = 10_000L
        const val ENOUGH_PIXELS = 50
    }
}
