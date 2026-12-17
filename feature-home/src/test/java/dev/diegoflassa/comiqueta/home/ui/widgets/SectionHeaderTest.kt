package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.sqrt

/**
 * The list and grid icons grow with the screen. Their button did not, so past 28 dp its round 40 dp clip cut their
 * corners off, as it did on a tablet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SectionHeaderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    @Config(qualifiers = "w800dp-h1280dp-xhdpi")
    fun `on a tablet each view mode button holds its whole icon`() {
        show()

        for (description in viewModes()) {
            val button = composeRule.onNodeWithContentDescription(description).getUnclippedBoundsInRoot()
            val icon = composeRule.onNodeWithContentDescription(description, useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
            // A square lies inside a circle when its diagonal is no longer than the circle is wide.
            assertThat(icon.width.value * sqrt(2f)).isAtMost(button.width.value + ROUNDING_DP)
        }
    }

    @Test
    @Config(qualifiers = "w411dp-h915dp-420dpi")
    fun `on a phone the view mode buttons keep Material's size`() {
        show()

        for (description in viewModes()) {
            composeRule.onNodeWithContentDescription(description)
                .assertWidthIsEqualTo(40.dp)
                .assertHeightIsEqualTo(40.dp)
        }
    }

    private fun viewModes(): List<String> = listOf(
        context.getString(R.string.view_as_list_description),
        context.getString(R.string.view_as_grid_description),
    )

    private fun show() {
        composeRule.setContent {
            ComiquetaThemeContent {
                SectionHeader(
                    title = "All comics",
                    isExpanded = true,
                    showGridListOption = true,
                    onHeaderClick = {},
                    currentViewMode = ViewMode.LIST,
                )
            }
        }
    }

    private companion object {
        const val ROUNDING_DP = 0.5f
    }
}
