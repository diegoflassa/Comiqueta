package dev.diegoflassa.comiqueta.ads

import android.app.Activity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber

/**
 * A format that is disabled, or has no ad unit, never reaches the SDK and says why. The line it logs is also what
 * shows the effect ran, so "nothing was requested" cannot pass on a screen that never composed. A native ad that is
 * already held when its format is disabled is destroyed, not just forgotten.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdLoadGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val logged = mutableListOf<String>()

    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            logged += message
        }
    }

    private val activity: Activity = mock()
    private val request: AdRequest = mock()

    @Before
    fun setUp() {
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
    }

    @Test
    fun `a disabled app open ad is not requested`() = assertAppOpenIsSkipped(enabled = false, unit = UNIT)

    @Test
    fun `an app open ad with a blank unit is not requested`() = assertAppOpenIsSkipped(enabled = true, unit = BLANK)

    @Test
    fun `a disabled interstitial ad is not requested`() = assertInterstitialIsSkipped(enabled = false, unit = UNIT)

    @Test
    fun `an interstitial ad with a blank unit is not requested`() =
        assertInterstitialIsSkipped(enabled = true, unit = BLANK)

    @Test
    fun `a disabled rewarded ad is not requested`() = assertRewardedIsSkipped(enabled = false, unit = UNIT)

    @Test
    fun `a rewarded ad with a blank unit is not requested`() = assertRewardedIsSkipped(enabled = true, unit = BLANK)

    @Test
    fun `a disabled native ad is not requested`() = assertNativeIsSkipped(enabled = false, unit = UNIT)

    @Test
    fun `a native ad with a blank unit is not requested`() = assertNativeIsSkipped(enabled = true, unit = BLANK)

    @Test
    fun `a native ad already loaded is destroyed when it is disabled`() {
        val loader: AdLoader = mock()
        val nativeAd: NativeAd = mock()
        var enabled by mutableStateOf(true)
        Mockito.mockConstruction(AdLoader.Builder::class.java) { builder, _ ->
            whenever(builder.forNativeAd(any())).thenReturn(builder)
            whenever(builder.withAdListener(any())).thenReturn(builder)
            whenever(builder.build()).thenReturn(loader)
        }.use { builders ->
            composeRule.setContent {
                CompositionLocalProvider(LocalAdConsentState provides OPEN) {
                    NativeAdView(
                        adUnitId = UNIT,
                        enabled = enabled,
                        nativeAdLayoutResId = 1,
                        headlineViewResId = 2,
                        bodyViewResId = 3,
                        callToActionViewResId = 4,
                        iconViewResId = 5,
                        adRequest = request
                    )
                }
            }
            composeRule.waitForIdle()
            val loaded = argumentCaptor<NativeAd.OnNativeAdLoadedListener>()
            verify(builders.constructed().single()).forNativeAd(loaded.capture())

            composeRule.runOnUiThread {
                // Disabled in the same frame as the ad arrives, so it is never inflated into a layout
                loaded.firstValue.onNativeAdLoaded(nativeAd)
                enabled = false
            }
            composeRule.waitForIdle()

            verify(nativeAd).destroy()
        }
    }

    @Test
    fun `a banner ad with a blank unit is not requested`() {
        Mockito.mockConstruction(AdView::class.java).use { banners ->
            composeRule.setContent {
                BannerAdView(adUnitId = BLANK)
            }
            composeRule.waitForIdle()

            assertThat(banners.constructed()).isEmpty()
        }
        assertThat(logged)
            .containsExactly("[Comiqueta][BannerAdView] Banner ad loading skipped: adUnitId is blank.")
    }

    private fun assertAppOpenIsSkipped(enabled: Boolean, unit: String) {
        Mockito.mockStatic(AppOpenAd::class.java).use { sdk ->
            composeRule.setContent {
                LoadAppOpenAd(activity, unit, enabled, request, onAdLoaded = {}, onAdFailedToLoad = {})
            }
            composeRule.waitForIdle()

            sdk.verifyNoInteractions()
        }
        assertThat(logged)
            .containsExactly("[Comiqueta][AppOpenAdController] App Open ad loading disabled or adUnitId is blank.")
    }

    private fun assertInterstitialIsSkipped(enabled: Boolean, unit: String) {
        Mockito.mockStatic(InterstitialAd::class.java).use { sdk ->
            composeRule.setContent {
                LoadInterstitialAd(activity, unit, enabled, request, onAdLoaded = {}, onAdFailedToLoad = {})
            }
            composeRule.waitForIdle()

            sdk.verifyNoInteractions()
        }
        assertThat(logged)
            .containsExactly("[Comiqueta][InterstitialAdController] Interstitial ad loading disabled or adUnitId is blank.")
    }

    private fun assertRewardedIsSkipped(enabled: Boolean, unit: String) {
        Mockito.mockStatic(RewardedAd::class.java).use { sdk ->
            composeRule.setContent {
                LoadRewardedAd(activity, unit, enabled, request, onAdLoaded = {}, onAdFailedToLoad = {})
            }
            composeRule.waitForIdle()

            sdk.verifyNoInteractions()
        }
        assertThat(logged)
            .containsExactly("[Comiqueta][RewardedAdController] Rewarded ad loading disabled or adUnitId is blank.")
    }

    private fun assertNativeIsSkipped(enabled: Boolean, unit: String) {
        Mockito.mockConstruction(AdLoader.Builder::class.java).use { builders ->
            composeRule.setContent {
                NativeAdView(
                    adUnitId = unit,
                    enabled = enabled,
                    nativeAdLayoutResId = 1,
                    headlineViewResId = 2,
                    bodyViewResId = 3,
                    callToActionViewResId = 4,
                    iconViewResId = 5,
                    adRequest = request
                )
            }
            composeRule.waitForIdle()

            assertThat(builders.constructed()).isEmpty()
        }
        assertThat(logged)
            .containsExactly("[Comiqueta][NativeAdView] Native ad loading disabled or adUnitId is blank.")
    }

    private companion object {
        const val UNIT = "test-ad-unit"

        /** Spaces, not empty: the guard is for a blank unit. */
        const val BLANK = "   "

        val OPEN = AdConsentState(canRequestAds = true, privacyOptionsRequired = false)
    }
}
