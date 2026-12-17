package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import dev.diegoflassa.comiqueta.home.ui.home.rememberPreviewLazyPagingItems
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Home's widgets fire once per deliberate activation (UI_RULES §19). A section header's row and its arrow are one
 * toggle and share one guard; a bottom-bar item navigates once; and opening a comic is one action whichever comic is
 * tapped, so two comics inside one window push one viewer.
 *
 * Runs Compose under Robolectric; the intents and calls the widgets make are counted rather than handled.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeWidgetGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `a section header's row and its arrow inside one window toggle it once`() {
        var toggles = 0
        composeRule.setContent {
            ComiquetaThemeContent {
                SectionHeader(title = TITLE, isExpanded = true, onHeaderClick = { toggles++ }, currentViewMode = ViewMode.LIST)
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText(TITLE).performClick()
        composeRule.onNodeWithContentDescription(context.getString(R.string.home_section_collapse)).performClick()

        assertThat(toggles).isEqualTo(1)
    }

    @Test
    fun `two quick taps on a bottom bar item navigate once`() {
        val taps = mutableListOf<BottomNavItems>()
        composeRule.setContent {
            ComiquetaThemeContent {
                BottomNavItem(
                    icon = Icons.Filled.Home,
                    contentDescription = LABEL,
                    label = LABEL,
                    type = BottomNavItems.HOME,
                    isSelected = false,
                    onClick = { taps += it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText(LABEL).performTouchInput {
            click()
            click()
        }

        assertThat(taps).containsExactly(BottomNavItems.HOME)
    }

    @Test
    fun `two comics tapped inside one window open one`() {
        val intents = mutableListOf<HomeIntent>()
        composeRule.setContent {
            val comics = rememberPreviewLazyPagingItems(listOf(AKIRA, BONE))
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            ComiquetaThemeContent {
                ComicsContent(
                    state = HomeContentState(
                        uiState = HomeUIState(),
                        comics = comics,
                        latestComics = none,
                        favoriteComics = none,
                    ),
                    onIntent = { intents += it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText(AKIRA_TITLE).performClick()
        composeRule.onNodeWithText(BONE_TITLE).performClick()

        assertThat(intents.filterIsInstance<HomeIntent.ComicSelected>()).hasSize(1)
    }

    private companion object {
        const val TITLE = "Latest comics"
        const val LABEL = "Library"
        const val AKIRA_TITLE = "Akira"
        const val BONE_TITLE = "Bone"
        val AKIRA = Comic(filePath = "content://comics/akira.cbz", title = AKIRA_TITLE)
        val BONE = Comic(filePath = "content://comics/bone.cbz", title = BONE_TITLE)
    }
}
