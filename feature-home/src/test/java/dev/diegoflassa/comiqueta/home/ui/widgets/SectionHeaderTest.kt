package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** A section's header: list and grid are one control with one of them in use, and the fold button says what it folds. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h640dp-xhdpi")
class SectionHeaderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val chosen = mutableListOf<ViewMode>()

    @Test
    fun `list and grid are one control with one of them in use`() {
        show()

        composeRule.onAllNodes(isSelected()).assertCountEquals(1)
    }

    @Test
    fun `each view is as tall to touch as a finger needs`() {
        show()

        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_list_description))
            .assertTouchHeightIsEqualTo(48.dp)
        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_grid_description))
            .assertTouchHeightIsEqualTo(48.dp)
    }

    @Test
    fun `choosing the other view asks for it, and choosing the one in use asks for nothing`() {
        show()

        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_list_description)).performClick()
        composeRule.onNodeWithContentDescription(context.getString(R.string.view_as_grid_description)).performClick()

        composeRule.runOnIdle { assertThat(chosen).containsExactly(ViewMode.GRID) }
    }

    /** English said "Collapse home" for a button that folds one section of it. */
    @Test
    fun `the fold button speaks of the section in every language`() {
        val expected = mapOf(
            "en" to ("Collapse section" to "Expand section"),
            "pt-rBR" to ("Recolher seção" to "Expandir seção"),
            "es" to ("Contraer sección" to "Expandir sección"),
            "de" to ("Bereich einklappen" to "Bereich ausklappen"),
        )
        for ((language, texts) in expected) {
            RuntimeEnvironment.setQualifiers(language)
            val resources = ApplicationProvider.getApplicationContext<Context>().resources

            assertThat(resources.getString(R.string.home_section_collapse)).isEqualTo(texts.first)
            assertThat(resources.getString(R.string.home_section_expand)).isEqualTo(texts.second)
        }
    }

    private fun show() {
        composeRule.setContent {
            ComiquetaThemeContent {
                SectionHeader(
                    title = "All comics",
                    isExpanded = true,
                    onHeaderClick = {},
                    viewModes = ViewModeChoice(ViewMode.LIST) { chosen += it },
                )
            }
        }
    }
}
