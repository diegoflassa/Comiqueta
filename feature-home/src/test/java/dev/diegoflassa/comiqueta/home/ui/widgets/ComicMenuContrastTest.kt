package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The comic's menu and the choice of its category were once unreadable in the dark theme, dark grey on near-black.
 * Each part is measured from its own pixels, the commonest one being what it stands on, in both themes, against WCAG
 * AA: 4.5:1 for text, 3:1 for an icon.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ComicMenuContrastTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the menu reads in the dark theme`() = assertMenuReads(darkTheme = true)

    @Test
    fun `the menu reads in the light theme`() = assertMenuReads(darkTheme = false)

    @Test
    fun `the choice of a category reads in the dark theme`() = assertChoiceReads(darkTheme = true)

    @Test
    fun `the choice of a category reads in the light theme`() = assertChoiceReads(darkTheme = false)

    @Test
    fun `the message with no category reads in the dark theme`() = assertMessageReads(darkTheme = true)

    @Test
    fun `the message with no category reads in the light theme`() = assertMessageReads(darkTheme = false)

    private fun assertMenuReads(darkTheme: Boolean) {
        show(darkTheme) { ComicMenu(comic = Comic(title = "Akira"), state = ComicMenuState(), onIntent = {}) }
        composeRule.onNodeWithTag(ComicMenuTestTags.BUTTON).performClick()

        listOf(ComicMenuTestTags.FAVORITE, ComicMenuTestTags.CATEGORY).forEach { entry ->
            assertStartAndRestRead(entry, composeRule.onNodeWithTag(entry).captureToImage())
        }
    }

    private fun assertChoiceReads(darkTheme: Boolean) {
        show(darkTheme) {
            ComicCategoryDialog(Comic(categoryId = 2), listOf(Category(2, "Manga", 0), Category(3, "Classics", 0)), {})
        }

        listOf("Manga", "Classics").forEach { name ->
            val row = composeRule.onNodeWithText(name).captureToImage()
            assertWithMessage("$name: text").that(row.contrast(0, row.width - row.height)).isAtLeast(AA_TEXT)
        }
        // Manga is the comic's, and its tick stands at the end of the row
        val chosen = composeRule.onNodeWithText("Manga").captureToImage()
        assertWithMessage("tick").that(chosen.contrast(chosen.width - chosen.height, chosen.width)).isAtLeast(AA_ICON)
    }

    private fun assertMessageReads(darkTheme: Boolean) {
        show(darkTheme) { ComicCategoryDialog(Comic(), emptyList(), {}) }

        val message = composeRule.onNodeWithText(context.getString(R.string.home_widgets_no_categories)).captureToImage()
        assertWithMessage("message").that(message.contrast(0, message.width)).isAtLeast(AA_TEXT)
    }

    /** A menu entry starts with its icon, which takes the first part of its width; the text is the rest. */
    private fun assertStartAndRestRead(name: String, row: ImageBitmap) {
        val end = row.height
        assertWithMessage("$name: icon").that(row.contrast(0, end)).isAtLeast(AA_ICON)
        assertWithMessage("$name: text").that(row.contrast(end, row.width)).isAtLeast(AA_TEXT)
    }

    private fun ImageBitmap.contrast(from: Int, to: Int): Double {
        val map = toPixelMap()
        val pixels = (0 until height).flatMap { y -> (from until to).map { x -> map[x, y] } }
        val background = pixels.groupingBy { it }.eachCount().maxBy { it.value }.key
        return pixels.maxOf { ratio(it, background) }
    }

    private fun ratio(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
        val darker = minOf(a.luminance(), b.luminance()).toDouble()
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun show(darkTheme: Boolean, content: @Composable () -> Unit) =
        composeRule.setContent { ComiquetaThemeContent(darkTheme = darkTheme) { content() } }

    private companion object {
        const val AA_TEXT = 4.5
        const val AA_ICON = 3.0
    }
}
