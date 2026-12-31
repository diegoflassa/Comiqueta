package dev.diegoflassa.comiqueta.core.ui.adaptive

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.window.layout.FoldingFeature.Orientation
import androidx.window.layout.FoldingFeature.State
import androidx.window.testing.layout.FoldingFeature
import androidx.window.testing.layout.TestWindowLayoutInfo
import androidx.window.testing.layout.WindowLayoutInfoPublisherRule
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The window's size and fold are collected and handed on, also when the fold changes. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w673dp-h841dp")
class RememberWindowLayoutTest {

    private val folds = WindowLayoutInfoPublisherRule()
    private val composeRule = createAndroidComposeRule<ComponentActivity>()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(folds).around(composeRule)

    @Test
    fun `it follows the window's size and its fold`() {
        lateinit var layout: WindowLayout
        composeRule.setContent { layout = rememberWindowLayout() }
        composeRule.waitForIdle()
        assertThat(layout.widthClass).isEqualTo(WidthClass.MEDIUM)
        assertThat(layout.heightClass).isEqualTo(HeightClass.MEDIUM)
        assertThat(layout.isLandscape).isFalse()
        assertThat(layout.fold).isEqualTo(Fold.None)

        val halfOpen = FoldingFeature(
            activity = composeRule.activity,
            state = State.HALF_OPENED,
            orientation = Orientation.VERTICAL
        )
        folds.overrideWindowLayoutInfo(TestWindowLayoutInfo(listOf(halfOpen)))
        composeRule.waitForIdle()

        assertThat(layout.fold).isInstanceOf(Fold.Book::class.java)
    }
}
