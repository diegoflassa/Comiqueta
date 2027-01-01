package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import coil3.EventListener
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.imageDecoderEnabled
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Dimension
import coil3.size.Size
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.hypot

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

    @Volatile
    private var askedSize: Size? = null

    @Volatile
    private var isLoaded = false

    @Before
    fun setUp() {
        val listener = object : EventListener() {
            override fun resolveSizeEnd(request: ImageRequest, size: Size) {
                askedSize = size
            }

            override fun onSuccess(request: ImageRequest, result: SuccessResult) {
                isLoaded = true
            }

            override fun onError(request: ImageRequest, result: ErrorResult) {
                loadError = result.throwable
            }
        }
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context).imageDecoderEnabled(false).allowHardware(false).eventListener(listener).build()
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

    /** A cover's file is far larger than its cell, and is read at the cell's size. */
    @Test
    fun `a cover is read at the size it is shown at`() {
        show(Comic(title = "Akira", coverPath = savedCover(width = 1000, height = 1500)))

        val asked = checkNotNull(askedSize)
        assertThat((asked.width as Dimension.Pixels).px).isAtMost(CELL_WIDTH_PX)
        assertThat((asked.height as Dimension.Pixels).px).isAtMost(CELL_WIDTH_PX * 3 / 2)
    }

    @Test
    fun `the read tick and the menu read on a white cover`() = assertMarksRead(android.graphics.Color.WHITE)

    @Test
    fun `the read tick and the menu read on a black cover`() = assertMarksRead(android.graphics.Color.BLACK)

    @Test
    fun `the progress on a white cover stands on a dark ground`() {
        show(Comic(title = "Akira", lastPageRead = 5, pageCount = 10, coverPath = savedCover(color = android.graphics.Color.WHITE)))

        val map = composeRule.onRoot().captureToImage().toPixelMap()
        // The foot of the 2:3 art, a quarter across: the part of the bar that is read, and what is around it
        val artBottom = CELL_WIDTH_PX * 3 / 2
        val foot = (artBottom - FOOT_PX until artBottom).map { y -> map[CELL_WIDTH_PX / 4, y] }
        assertThat(foot).contains(Color.White)
        assertThat(foot.maxOf { ratio(it, Color.White) }).isAtLeast(GRAPHIC_CONTRAST)
    }

    /** Both stand on a dark ground of their own: 5.35 to 1 at the least, which eight-bit colour draws as 5.349. */
    private fun assertMarksRead(coverColor: Int) {
        show(Comic(title = "Akira", hasBeenRead = true, coverPath = savedCover(color = coverColor)))

        val tick = context.getString(R.string.home_widgets_read_badge_desc)
        val menu = context.getString(R.string.home_widgets_comic_menu_desc, "Akira")
        listOf(tick, menu).forEach { mark ->
            val drawn = composeRule.onNodeWithContentDescription(mark, useUnmergedTree = true).captureToImage()
            assertWithMessage(mark).that(drawn.contrastInTheMiddle()).isAtLeast(MARK_CONTRAST)
        }
    }

    private fun show(comic: Comic) {
        composeRule.setContent {
            ComiquetaThemeContent { ComicCoverItem(comic = comic, modifier = Modifier.width(112.dp), onIntent = {}) }
        }
        composeRule.waitUntil(LIMIT_MS) { loadError != null || isLoaded }
        composeRule.waitForIdle()
        assertWithMessage("the error of loading the cover").that(loadError).isNull()
    }

    /** The contrast inside the round ground, clear of its edge, between its commonest colour and the furthest one. */
    private fun ImageBitmap.contrastInTheMiddle(): Double {
        val map = toPixelMap()
        val reach = width * MIDDLE
        val pixels = (0 until height).flatMap { y ->
            (0 until width).filter { x -> hypot(x - width / 2f, y - height / 2f) < reach }.map { x -> map[x, y] }
        }
        val common = pixels.groupingBy { it }.eachCount().maxBy { it.value }.key
        return pixels.maxOf { ratio(it, common) }
    }

    private fun ratio(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
        val darker = minOf(a.luminance(), b.luminance()).toDouble()
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertCoverIsShown(item: @Composable (Comic) -> Unit) {
        val comic = Comic(title = "Akira", coverPath = savedCover())
        composeRule.setContent { ComiquetaThemeContent { item(comic) } }

        // Read on a background thread; fails after the limit when only the placeholder is ever drawn
        composeRule.waitUntil(LIMIT_MS) { loadError != null || countOfCoverPixels() > ENOUGH_PIXELS }
        assertWithMessage("the error of loading the cover").that(loadError).isNull()
    }

    /** The address as `CoverUtils` writes it: that of a file in the app's own folder. */
    private fun savedCover(color: Int = android.graphics.Color.MAGENTA, width: Int = 200, height: Int = 300): String {
        val file = File(context.filesDir, "cover_Akira_01.cbz_1.png")
        val cover = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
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
        const val CELL_WIDTH_PX = 224
        const val MARK_CONTRAST = 5.34
        const val MIDDLE = 0.4f
        const val FOOT_PX = 16
        const val GRAPHIC_CONTRAST = 3.0
    }
}
