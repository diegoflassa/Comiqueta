package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntRect
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.home.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Left of a fold the title and the search box share little room. The title gives way where the box would be too narrow
 * for its hint: on a foldable of the usual size, and at a large font.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w841dp-h673dp-land-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeBookFoldLargeTextTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val appName = ApplicationProvider.getApplicationContext<Context>().getString(R.string.app_name)

    @Test
    fun `on a foldable of the usual size the search box takes the side and shows its hint`() {
        showBarAt(fontScale = 1f, hinge = FOLDABLE_HINGE)

        composeRule.onNodeWithText(appName).assertDoesNotExist()
        assertSearchBoxFits(FOLDABLE_HINGE)
    }

    @Test
    fun `where there is room the title stands beside the search box`() {
        showBarAt(fontScale = 1f, hinge = ROOMY_HINGE)

        composeRule.onNodeWithText(appName).assertExists()
        assertSearchBoxFits(ROOMY_HINGE)
    }

    @Test
    fun `at twice the font size the same room goes to the search box alone`() {
        showBarAt(fontScale = 2f, hinge = ROOMY_HINGE)

        composeRule.onNodeWithText(appName).assertDoesNotExist()
        assertSearchBoxFits(ROOMY_HINGE)
    }

    private fun assertSearchBoxFits(hinge: Float) {
        val searchBox = searchBox()
        assertThat(searchBox.width).isAtLeast(MIN_SEARCH_WIDTH)
        assertThat(searchBox.right).isAtMost(hinge - MARGIN)
    }

    private fun showBarAt(fontScale: Float, hinge: Float) {
        RuntimeEnvironment.setFontScale(fontScale)
        val window = WindowLayout(
            widthClass = WidthClass.EXPANDED,
            heightClass = HeightClass.MEDIUM,
            isLandscape = true,
            fold = Fold.Book(IntRect(left = hinge.toInt(), top = 0, right = hinge.toInt(), bottom = 673))
        )
        composeRule.setContent {
            ComiquetaThemeContent { HomeTopBar(searchField = rememberTextFieldState(), windowLayout = window) }
        }
        composeRule.waitForIdle()
    }

    private fun searchBox() = composeRule.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot

    private companion object {
        // With no rail in this test, a hinge at 340 leaves the room a real foldable has beside its rail
        const val FOLDABLE_HINGE = 340f
        const val ROOMY_HINGE = 400f
        const val MARGIN = 24
        const val MIN_SEARCH_WIDTH = 208f
    }
}
