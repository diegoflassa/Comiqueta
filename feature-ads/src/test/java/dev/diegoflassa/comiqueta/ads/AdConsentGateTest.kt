package dev.diegoflassa.comiqueta.ads

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber

/**
 * The consent gate. It is closed until `MainActivity` opens it, and while it is closed no format reaches the SDK: each
 * says why, and that line is also what shows the effect ran. A request waits for the gate, and an ad already held is
 * destroyed when the gate closes.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdConsentGateTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val logged = mutableListOf<String>()

    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            logged += message
        }
    }

    private val activity: Activity = mock()
    private val request: AdRequest = mock()
    private var gate by mutableStateOf(AdConsentState.NotGathered)

    @Before
    fun setUp() {
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
    }

    @Test
    fun `a banner ad is not requested while the gate is closed`() {
        composeRule.setContent { BannerAdView(adUnitId = UNIT) }
        composeRule.waitForIdle()

        assertThat(adViewsOnScreen()).isEqualTo(0)
        assertThat(logged).containsExactly(BANNER_SKIPPED)
    }

    @Test
    fun `an app open ad is not requested while the gate is closed`() = assertFullScreenIsSkipped(
        AppOpenAd::class.java,
        "[Comiqueta][AppOpenAdController] App Open ad loading skipped: the consent gate is closed."
    ) {
        LoadAppOpenAd(activity, UNIT, true, request, onAdLoaded = {}, onAdFailedToLoad = {})
    }

    @Test
    fun `an interstitial ad is not requested while the gate is closed`() = assertFullScreenIsSkipped(
        InterstitialAd::class.java,
        "[Comiqueta][InterstitialAdController] Interstitial ad loading skipped: the consent gate is closed."
    ) {
        LoadInterstitialAd(activity, UNIT, true, request, onAdLoaded = {}, onAdFailedToLoad = {})
    }

    @Test
    fun `a rewarded ad is not requested while the gate is closed`() = assertFullScreenIsSkipped(
        RewardedAd::class.java,
        "[Comiqueta][RewardedAdController] Rewarded ad loading skipped: the consent gate is closed."
    ) {
        LoadRewardedAd(activity, UNIT, true, request, onAdLoaded = {}, onAdFailedToLoad = {})
    }

    @Test
    fun `a native ad is not requested while the gate is closed`() {
        Mockito.mockConstruction(AdLoader.Builder::class.java).use { builders ->
            composeRule.setContent { EnabledNativeAd() }
            composeRule.waitForIdle()

            assertThat(builders.constructed()).isEmpty()
        }
        assertThat(logged)
            .containsExactly("[Comiqueta][NativeAdView] Native ad loading skipped: the consent gate is closed.")
    }

    @Test
    fun `a banner is requested once, when the gate opens`() {
        setGatedContent { BannerAdView(adUnitId = UNIT) }
        assertThat(adViewsOnScreen()).isEqualTo(0)
        assertThat(logged).containsExactly(BANNER_SKIPPED)

        moveGate(OPEN)

        assertThat(adViewsOnScreen()).isEqualTo(1)
        assertThat(logged.count { it.startsWith("[Comiqueta][BannerAdView] Requesting Banner Ad:") }).isEqualTo(1)
    }

    @Test
    fun `a banner on screen is destroyed when the gate closes`() {
        gate = OPEN
        setGatedContent { BannerAdView(adUnitId = UNIT) }
        assertThat(adViewsOnScreen()).isEqualTo(1)

        moveGate(AdConsentState.NotGathered)

        assertThat(adViewsOnScreen()).isEqualTo(0)
        assertThat(logged.count { it.startsWith("[Comiqueta][BannerAdView] Disposing BannerAdView") }).isEqualTo(1)
    }

    @Test
    fun `an app open ad waits for the gate and is requested once when it opens`() {
        Mockito.mockStatic(AppOpenAd::class.java).use { sdk ->
            setGatedContent { LoadAppOpenAd(activity, UNIT, true, request, onAdLoaded = {}, onAdFailedToLoad = {}) }
            sdk.verifyNoInteractions()

            moveGate(OPEN)

            sdk.verify {
                AppOpenAd.load(any<Context>(), eq(UNIT), any<AdRequest>(), any<AppOpenAd.AppOpenAdLoadCallback>())
            }
        }
    }

    @Test
    fun `a native ad already loaded is destroyed when the gate closes`() {
        val loader: AdLoader = mock()
        val nativeAd: NativeAd = mock()
        Mockito.mockConstruction(AdLoader.Builder::class.java) { builder, _ ->
            whenever(builder.forNativeAd(any())).thenReturn(builder)
            whenever(builder.withAdListener(any())).thenReturn(builder)
            whenever(builder.build()).thenReturn(loader)
        }.use { builders ->
            gate = OPEN
            setGatedContent { EnabledNativeAd() }
            val loaded = argumentCaptor<NativeAd.OnNativeAdLoadedListener>()
            verify(builders.constructed().single()).forNativeAd(loaded.capture())

            composeRule.runOnUiThread {
                // The gate closes in the same frame as the ad arrives, so it is never inflated into a layout
                loaded.firstValue.onNativeAdLoaded(nativeAd)
                gate = AdConsentState.NotGathered
            }
            composeRule.waitForIdle()

            verify(nativeAd).destroy()
        }
    }

    private fun <T> assertFullScreenIsSkipped(format: Class<T>, line: String, content: @Composable () -> Unit) {
        Mockito.mockStatic(format).use { sdk: MockedStatic<T> ->
            composeRule.setContent(content)
            composeRule.waitForIdle()

            sdk.verifyNoInteractions()
        }
        assertThat(logged).containsExactly(line)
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

    private fun setGatedContent(content: @Composable () -> Unit) {
        composeRule.setContent { CompositionLocalProvider(LocalAdConsentState provides gate, content = content) }
        composeRule.waitForIdle()
    }

    private fun moveGate(to: AdConsentState) {
        composeRule.runOnUiThread { gate = to }
        composeRule.waitForIdle()
    }

    @Composable
    private fun EnabledNativeAd() {
        NativeAdView(
            adUnitId = UNIT,
            enabled = true,
            nativeAdLayoutResId = 1,
            headlineViewResId = 2,
            bodyViewResId = 3,
            callToActionViewResId = 4,
            iconViewResId = 5,
            adRequest = request
        )
    }

    private companion object {
        const val UNIT = "test-ad-unit"
        const val BANNER_SKIPPED = "[Comiqueta][BannerAdView] Banner ad loading skipped: the consent gate is closed."

        val OPEN = AdConsentState(canRequestAds = true, privacyOptionsRequired = false)
    }
}
