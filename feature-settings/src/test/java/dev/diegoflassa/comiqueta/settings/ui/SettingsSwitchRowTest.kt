package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.components.SwitchRow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A screen reader stops once on an on/off setting and says what it sets and whether it is on. The switch used to be a
 * second stop of its own, which said only on or off.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsSwitchRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `an on-off setting is one control that says what it sets and whether it is on`() {
        val changes = mutableListOf<Boolean>()
        composeRule.setContent {
            ComiquetaThemeContent {
                SwitchRow(
                    title = R.string.settings_match_edges_title,
                    description = R.string.settings_match_edges_desc,
                    checked = true,
                    guardName = "[Comiqueta][Test] Switch row",
                ) { changes += it }
            }
        }

        composeRule.onAllNodes(hasClickAction()).assertCountEquals(1)
        composeRule.onNode(isToggleable())
            .assertIsOn()
            .assert(hasText(context.getString(R.string.settings_match_edges_title)))
            .assert(hasText(context.getString(R.string.settings_match_edges_desc)))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .performClick()
        composeRule.waitForIdle()

        assertThat(changes).containsExactly(false)
    }
}
