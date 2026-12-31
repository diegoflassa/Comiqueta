package dev.diegoflassa.comiqueta.home.ui.stats

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.AuthorStat
import dev.diegoflassa.comiqueta.core.domain.model.CollectionStats
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.HeightClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.home.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import dev.diegoflassa.comiqueta.core.R as CoreR

/** Statistics on each window: its columns, its hinge, its way out of a failure and what a screen reader gets. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w1280dp-h900dp-mdpi")
class StatisticsScreenLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val stats = CollectionStats(
        totalComics = 412,
        cbzCount = 309,
        cbrCount = 103,
        topAuthors = listOf(AuthorStat(name = "Alan Moore", count = 14))
    )
    private var retries = 0

    @Test
    fun `a narrow window stacks the cards in one column`() {
        show(layout = windowOf(WidthClass.COMPACT))

        assertThat(card(R.string.stats_formats_title).top).isGreaterThan(card(R.string.stats_summary_title).bottom)
    }

    @Test
    fun `from 600 dp the cards sit in two columns`() {
        show(layout = windowOf(WidthClass.MEDIUM))

        val summary = card(R.string.stats_summary_title)
        assertThat(card(R.string.stats_formats_title).top).isEqualTo(summary.top)
        assertThat(card(R.string.stats_last_scan_title).top).isGreaterThan(summary.bottom)
    }

    @Test
    fun `from 1200 dp the cards sit in three columns`() {
        show(layout = windowOf(WidthClass.LARGE))

        val summary = card(R.string.stats_summary_title)
        assertThat(card(R.string.stats_formats_title).top).isEqualTo(summary.top)
        assertThat(card(R.string.stats_last_scan_title).top).isEqualTo(summary.top)
    }

    @Test
    @Config(qualifiers = "w800dp-h900dp-mdpi")
    fun `a book fold puts a card on each side of the hinge`() {
        show(layout = windowOf(WidthClass.MEDIUM, Fold.Book(IntRect(300, 0, 340, 900))))

        // The hinge is off centre on purpose: equal columns would cross it
        val figure = composeRule
            .onNodeWithTag(StatisticsScreenTestTags.TOTAL_COMICS_VALUE, useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertThat(figure.right.value).isAtMost(300f - MARGIN - CARD_PADDING)
        assertThat(card(R.string.stats_formats_title).left.value).isWithin(1f).of(340f + MARGIN + CARD_PADDING)
    }

    @Test
    fun `each label is read with its figure`() {
        show(layout = windowOf(WidthClass.MEDIUM))

        composeRule.onNode(hasText(context.getString(R.string.stats_total_comics)) and hasText("412")).assertExists()
        composeRule.onNode(hasText("CBZ") and hasText("309")).assertExists()
    }

    @Test
    fun `statistics that could not be read offer Retry`() {
        show(state = StatisticsUIState.Error, layout = windowOf(WidthClass.COMPACT))
        composeRule.onNodeWithText(context.getString(R.string.statistics_error_loading)).assertIsDisplayed()

        composeRule.onNodeWithText(context.getString(CoreR.string.common_retry)).performClick()

        assertThat(retries).isEqualTo(1)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun `at twice the text size the last card is reached by scrolling`() {
        show(layout = windowOf(WidthClass.COMPACT), fontScale = 2f)

        composeRule.onNodeWithText("Alan Moore", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    }

    private fun windowOf(width: WidthClass, fold: Fold = Fold.None) =
        WindowLayout(width, HeightClass.MEDIUM, isLandscape = false, fold = fold)

    /** The card's title, which stands for its place. */
    private fun card(title: Int): DpRect =
        composeRule.onNodeWithText(context.getString(title)).getUnclippedBoundsInRoot()

    private fun show(
        layout: WindowLayout,
        state: StatisticsUIState = StatisticsUIState.Success(stats),
        fontScale: Float = 1f
    ) {
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                ComiquetaThemeContent {
                    StatisticsScreenContent(
                        uiState = state,
                        onBack = {},
                        onRetry = { retries++ },
                        windowLayout = layout
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    private companion object {
        const val MARGIN = 24f
        const val CARD_PADDING = 16f
    }
}
