package dev.diegoflassa.comiqueta.ads

import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.google.android.gms.ads.AdView
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The banner takes the height of the ad it asks for. A large adaptive banner is taller than the 50 dp of a classic
 * one, and a shorter slot cuts the ad off, which AdMob's policy does not allow. The consent gate is opened here,
 * because a closed one shows no banner to measure.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h961dp-420dpi")
class BannerAdViewSizeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `the banner is as tall as the ad it asks for`() {
        val openGate = AdConsentState(canRequestAds = true, privacyOptionsRequired = false)
        composeRule.setContent {
            CompositionLocalProvider(LocalAdConsentState provides openGate) {
                BannerAdView(adUnitId = "test-banner-unit")
            }
        }
        composeRule.waitForIdle()

        val adView = requireNotNull(composeRule.activity.window.decorView.findAdView())
        val askedHeight = requireNotNull(adView.adSize).getHeightInPixels(adView.context)
        val classicHeight = CLASSIC_BANNER_HEIGHT_DP * adView.resources.displayMetrics.density

        // Without this, a slot of the classic height would pass too
        assertThat(askedHeight.toFloat()).isGreaterThan(classicHeight)
        assertThat(adView.height).isAtLeast(askedHeight)
    }

    /** Beside Home's navigation rail the banner has less than the window: an ad wider than its slot is never shown. */
    @Test
    fun `the banner asks for an ad as wide as the room it is given`() {
        val openGate = AdConsentState(canRequestAds = true, privacyOptionsRequired = false)
        composeRule.setContent {
            CompositionLocalProvider(LocalAdConsentState provides openGate) {
                BannerAdView(modifier = Modifier.width(ROOM_DP.dp), adUnitId = "test-banner-unit")
            }
        }
        composeRule.waitForIdle()

        val adView = requireNotNull(composeRule.activity.window.decorView.findAdView())

        assertThat(requireNotNull(adView.adSize).width).isEqualTo(ROOM_DP)
    }

    private fun View.findAdView(): AdView? = when (this) {
        is AdView -> this
        is ViewGroup -> (0 until childCount).firstNotNullOfOrNull { getChildAt(it).findAdView() }
        else -> null
    }

    private companion object {
        const val CLASSIC_BANNER_HEIGHT_DP = 50
        const val ROOM_DP = 331
    }
}
