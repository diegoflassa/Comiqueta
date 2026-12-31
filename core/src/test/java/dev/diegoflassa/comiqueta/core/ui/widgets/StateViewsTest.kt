package dev.diegoflassa.comiqueta.core.ui.widgets

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.R
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The shared empty and error views say what happened, and their button fires once per deliberate tap. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StateViewsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `two quick taps on Retry retry once`() {
        var retries = 0
        composeRule.setContent {
            ComiquetaThemeContent { ErrorState("It failed.", "[Comiqueta][Test] Retry", { retries++ }) }
        }
        composeRule.onNodeWithText("It failed.").assertIsDisplayed()

        tapTwice(context.getString(R.string.common_retry))

        assertThat(retries).isEqualTo(1)
    }

    @Test
    fun `an empty view shows its words and its button fires once`() {
        var adds = 0
        composeRule.setContent {
            ComiquetaThemeContent {
                EmptyState("Nothing here", "Add a folder.", action = StateAction("Add", "[Comiqueta][Test] Add") { adds++ })
            }
        }
        composeRule.onNodeWithText("Nothing here").assertIsDisplayed()
        composeRule.onNodeWithText("Add a folder.").assertIsDisplayed()

        tapTwice("Add")

        assertThat(adds).isEqualTo(1)
    }

    private fun tapTwice(label: String) {
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(label).performTouchInput {
            click()
            click()
        }
    }
}
