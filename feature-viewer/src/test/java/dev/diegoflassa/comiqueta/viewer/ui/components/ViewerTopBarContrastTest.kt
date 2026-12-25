package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.google.common.truth.Truth.assertWithMessage
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.ui.ViewerScreenTestTags
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The viewer's bar is near-black in the dark scheme, where Material's own colour for an action's icon is dark grey: on
 * the phone the menu's button could hardly be seen beside the white back button. Both are measured from their own
 * pixels, the commonest one being the bar, against WCAG AA for an icon.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ViewerTopBarContrastTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the bar's buttons are seen in the dark theme`() = assertButtonsAreSeen(darkTheme = true)

    @Test
    fun `the bar's buttons are seen in the light theme`() = assertButtonsAreSeen(darkTheme = false)

    private fun assertButtonsAreSeen(darkTheme: Boolean) {
        composeRule.setContent {
            ComiquetaThemeContent(darkTheme = darkTheme) {
                ViewerTopBar(
                    uiState = ViewerUIState(comicTitle = "Akira", isUiVisible = true),
                    isBackEnabled = true,
                    onBackClick = {},
                    onIntent = {}
                )
            }
        }

        listOf(ViewerScreenTestTags.BACK_BUTTON, ViewerScreenTestTags.MENU_BUTTON).forEach { button ->
            val image = composeRule.onNodeWithTag(button).captureToImage()
            assertWithMessage(button).that(image.contrast()).isAtLeast(AA_ICON)
        }
    }

    private fun ImageBitmap.contrast(): Double {
        val map = toPixelMap()
        val pixels = (0 until height).flatMap { y -> (0 until width).map { x -> map[x, y] } }
        val background = pixels.groupingBy { it }.eachCount().maxBy { it.value }.key
        return pixels.maxOf { ratio(it, background) }
    }

    private fun ratio(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
        val darker = minOf(a.luminance(), b.luminance()).toDouble()
        return (lighter + 0.05) / (darker + 0.05)
    }

    private companion object {
        const val AA_ICON = 3.0
    }
}
