package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * In the dark theme the two view buttons once had each other's colours: the view in use was the pale one and the other
 * stood out. The view in use is filled, so its commonest colour is further from the page's than the other's. Measured
 * from the pixels, in both themes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SectionHeaderContrastTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `the list view is filled in the dark theme while the list is shown`() =
        assertFilled(darkTheme = true, shown = ViewMode.LIST)

    @Test
    fun `the grid view is filled in the dark theme while the grid is shown`() =
        assertFilled(darkTheme = true, shown = ViewMode.GRID)

    @Test
    fun `the list view is filled in the light theme while the list is shown`() =
        assertFilled(darkTheme = false, shown = ViewMode.LIST)

    @Test
    fun `the grid view is filled in the light theme while the grid is shown`() =
        assertFilled(darkTheme = false, shown = ViewMode.GRID)

    private fun assertFilled(darkTheme: Boolean, shown: ViewMode) {
        var page = Color.Unspecified
        composeRule.setContent {
            ComiquetaThemeContent(darkTheme = darkTheme) {
                page = ComiquetaTheme.colorScheme.background
                Surface(color = ComiquetaTheme.colorScheme.background) {
                    SectionHeader(
                        title = "All Comics",
                        isExpanded = true,
                        onHeaderClick = {},
                        viewModes = ViewModeChoice(shown)
                    )
                }
            }
        }

        val list = ratio(fill(R.string.view_as_list_description), page)
        val grid = ratio(fill(R.string.view_as_grid_description), page)
        if (shown == ViewMode.LIST) assertThat(list).isGreaterThan(grid) else assertThat(grid).isGreaterThan(list)
    }

    private fun fill(@StringRes view: Int): Color {
        val map = composeRule.onNodeWithContentDescription(context.getString(view)).captureToImage().toPixelMap()
        val pixels = (0 until map.height).flatMap { y -> (0 until map.width).map { x -> map[x, y] } }
        return pixels.groupingBy { it }.eachCount().maxBy { it.value }.key
    }

    private fun ratio(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
        val darker = minOf(a.luminance(), b.luminance()).toDouble()
        return (lighter + 0.05) / (darker + 0.05)
    }
}
