package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.components.SwitchRow
import dev.diegoflassa.comiqueta.settings.ui.components.viewerSettingsSection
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

    @Test
    @Config(sdk = [36], qualifiers = "w400dp-h2000dp")
    fun `read right to left is on for that direction, and turning it off asks for left to right`() =
        assertDirectionSwitch(shown = ReadingDirection.RIGHT_TO_LEFT, asksFor = ReadingDirection.LEFT_TO_RIGHT)

    @Test
    @Config(sdk = [36], qualifiers = "w400dp-h2000dp")
    fun `read right to left is off left to right, and turning it on asks for right to left`() =
        assertDirectionSwitch(shown = ReadingDirection.LEFT_TO_RIGHT, asksFor = ReadingDirection.RIGHT_TO_LEFT)

    /** The row among the reading settings, as Settings draws it: its one stop, its state, and what a tap asks for. */
    private fun assertDirectionSwitch(shown: ReadingDirection, asksFor: ReadingDirection) {
        val intents = mutableListOf<SettingsIntent>()
        val state = SettingsUIState(isLoading = false, readingDirection = shown)
        composeRule.setContent {
            ComiquetaThemeContent {
                LazyColumn { viewerSettingsSection(uiState = state, onIntent = { intents += it }) }
            }
        }

        val row = composeRule.onNode(
            isToggleable() and hasText(context.getString(R.string.settings_read_right_to_left_title))
        )
        if (shown == ReadingDirection.RIGHT_TO_LEFT) row.assertIsOn() else row.assertIsOff()
        row.assert(hasText(context.getString(R.string.settings_read_right_to_left_desc)))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .performClick()
        composeRule.waitForIdle()

        assertThat(intents).containsExactly(SettingsIntent.UpdateReadingDirection(asksFor))
    }
}
