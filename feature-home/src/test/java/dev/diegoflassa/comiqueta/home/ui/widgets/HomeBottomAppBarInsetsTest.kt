package dev.diegoflassa.comiqueta.home.ui.widgets

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val BAR = "bar"
private const val NAVIGATION_BAR_PX = 48

/**
 * The app draws edge to edge, so the home bottom bar has to keep its items clear of the system navigation bar itself:
 * its colour reaches the bottom edge and its body ends where the navigation bar begins.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeBottomAppBarInsetsTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `the bar's body ends above the system navigation bar`() {
        composeRule.setContent { ComiquetaThemeContent { HomeBottomAppBar(modifier = Modifier.testTag(BAR)) } }
        composeRule.runOnUiThread {
            val content = composeRule.activity.findViewById<ViewGroup>(android.R.id.content)
            ViewCompat.dispatchApplyWindowInsets(
                content.getChildAt(0),
                WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, NAVIGATION_BAR_PX))
                    .build()
            )
        }
        composeRule.waitForIdle()

        val bar = composeRule.onNodeWithTag(BAR).fetchSemanticsNode().boundsInRoot
        val body = composeRule.onNodeWithTag(HomeBottomAppBarTestTags.BODY, useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertThat(bar.bottom - body.bottom).isEqualTo(NAVIGATION_BAR_PX.toFloat())
    }
}
