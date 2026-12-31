package dev.diegoflassa.comiqueta.core.ui.widgets

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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

/** The shared confirmation: the verb confirms once, Cancel dismisses, and a long text never hides the buttons. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ConfirmDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private var confirms = 0
    private var dismissals = 0

    @Test
    fun `two quick taps on the verb confirm once`() {
        show("The files stay.")
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText("Delete").performTouchInput {
            click()
            click()
        }

        assertThat(confirms).isEqualTo(1)
        assertThat(dismissals).isEqualTo(0)
    }

    @Test
    fun `Cancel dismisses and confirms nothing`() {
        show("The files stay.")

        composeRule.onNodeWithText(context.getString(R.string.common_cancel)).performClick()

        assertThat(dismissals).isEqualTo(1)
        assertThat(confirms).isEqualTo(0)
    }

    @Test
    @Config(qualifiers = "w640dp-h320dp-land")
    fun `in a short window a long text leaves the title and both buttons on screen`() {
        show("Every comic leaves the library. ".repeat(80))

        composeRule.onNodeWithText("Delete it?").assertIsDisplayed()
        composeRule.onNodeWithText("Delete").assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.common_cancel)).assertIsDisplayed()
    }

    private fun show(text: String) {
        val question = ConfirmQuestion("Delete it?", text, "Delete", "[Comiqueta][Test] Delete", isDangerous = true)
        composeRule.setContent {
            ComiquetaThemeContent { ConfirmDialog(question, onConfirm = { confirms++ }, onDismiss = { dismissals++ }) }
        }
    }
}
