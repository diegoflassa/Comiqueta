package dev.diegoflassa.comiqueta.home.ui.home

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdView
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.ads.AdConsentState
import dev.diegoflassa.comiqueta.ads.LocalAdConsentState
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.ui.widgets.HomeBottomAppBarTestTags
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber

private const val BANNER_UNIT = "test-banner-unit"
private const val NAVIGATION_BAR_PX = 48

/**
 * Home shows its banner only once the consent gate is open. Until then it says why there is none, and its bottom bar
 * keeps clear of the system navigation bar itself: with a banner, the banner is what sits on it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeScreenAdBannerTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val logged = mutableListOf<String>()

    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            logged += message
        }
    }

    @Before
    fun setUp() {
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
    }

    @Test
    fun `no banner is built while the consent gate is closed`() {
        show(AdConsentState.NotGathered)

        assertThat(adViewsOnScreen()).isEqualTo(0)
        assertThat(logged).contains("[Comiqueta][BannerAdView] Banner left out of Home: the consent gate is closed.")
    }

    @Test
    fun `one banner is shown once the gate is open`() {
        show(AdConsentState(canRequestAds = true, privacyOptionsRequired = false))

        assertThat(adViewsOnScreen()).isEqualTo(1)
    }

    @Test
    fun `the bottom bar stays above the navigation bar while the gate holds the banner back`() {
        show(AdConsentState.NotGathered)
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

        val screen = composeRule.onNodeWithTag(HomeScreenTestTags.ROOT).fetchSemanticsNode().boundsInRoot
        val barBody = composeRule.onNodeWithTag(HomeBottomAppBarTestTags.BODY, useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot
        assertThat(screen.bottom - barBody.bottom).isEqualTo(NAVIGATION_BAR_PX.toFloat())
    }

    /** The banners in the window. Real views: a mocked `AdView` cannot join the hierarchy. */
    private fun adViewsOnScreen(): Int {
        fun count(view: View): Int = when (view) {
            is AdView -> 1
            is ViewGroup -> (0 until view.childCount).sumOf { count(view.getChildAt(it)) }
            else -> 0
        }
        return count(composeRule.activity.window.decorView)
    }

    private fun show(consent: AdConsentState) {
        composeRule.setContent {
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            CompositionLocalProvider(LocalAdConsentState provides consent) {
                ComiquetaThemeContent {
                    HomeScreenContent(
                        state = HomeContentState(HomeUIState(), none, none, none),
                        snackbarHostState = remember { SnackbarHostState() },
                        bannerAdUnitId = BANNER_UNIT
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
