package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A phone on its side: the bar keeps the size it has upright. Sized by the window's width it took 187 dp of a 411 dp
 * tall screen, and the library showed no comics.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w960dp-h411dp-land-420dpi")
class HomeBottomAppBarLandscapeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `in a landscape window the bar is as tall as it is upright and still full width`() {
        composeRule.setContent { ComiquetaThemeContent { HomeBottomAppBar() } }

        val body = composeRule.onNodeWithTag(HomeBottomAppBarTestTags.BODY, useUnmergedTree = true)
        body.assertWidthIsEqualTo(960.dp)
        body.assertHeightIsEqualTo((56f * 411f / 360f).dp)
        composeRule.onNodeWithTag(HomeBottomAppBarTestTags.ACTION)
            .assertWidthIsEqualTo((52f * 411f / 360f).dp)
    }
}
