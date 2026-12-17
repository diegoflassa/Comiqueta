package dev.diegoflassa.comiqueta.viewer.ui

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The reader is black in both themes, while the activity's `enableEdgeToEdge()` picks the system bar icons from the
 * theme: in a light one they would be dark on black. The reader asks for light icons while it is open.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ViewerScreenSystemBarsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val controller: WindowInsetsControllerCompat
        get() = composeRule.activity.window.let { WindowCompat.getInsetsController(it, it.decorView) }

    @Test
    fun `the reader has light system bar icons, and gives the theme's back on the way out`() {
        composeRule.runOnUiThread {
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
        }
        var isOpen by mutableStateOf(true)
        composeRule.setContent {
            ComiquetaThemeContent { if (isOpen) ViewerScreenContent(uiState = ViewerUIState(), onBack = {}) }
        }

        composeRule.runOnIdle {
            assertThat(controller.isAppearanceLightStatusBars).isFalse()
            assertThat(controller.isAppearanceLightNavigationBars).isFalse()
        }

        isOpen = false

        composeRule.runOnIdle {
            assertThat(controller.isAppearanceLightStatusBars).isTrue()
            assertThat(controller.isAppearanceLightNavigationBars).isTrue()
        }
    }
}
