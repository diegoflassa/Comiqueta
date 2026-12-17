package dev.diegoflassa.comiqueta.ads

import android.app.Activity
import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber

/**
 * What the five ad formats leave in the log. Each line carries its scenario filter and the values it names: the ad unit
 * and the SDK's error text in full in a debug build, redacted in release, where the error code and domain survive.
 * The consent gate is opened here, because these lines are what follows an allowed request.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AdLoadLogTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val logged = mutableListOf<String>()

    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            logged += message
        }
    }

    private val error: LoadAdError = mock {
        on { code } doReturn 3
        on { domain } doReturn DOMAIN
        on { message } doReturn REASON
    }

    @Before
    fun setUp() {
        Timber.plant(tree)
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
        LogRedaction.configure(isDebugBuild = false)
    }

    @Test
    fun `a debug build logs the ad unit and the load error in full`() {
        LogRedaction.configure(isDebugBuild = true)

        loadEveryFormat()

        assertThat(logged).containsExactlyElementsIn(expectedLines(unit = UNIT, reason = REASON))
    }

    @Test
    fun `a release build redacts the ad unit and the error text and keeps the code and domain`() {
        LogRedaction.configure(isDebugBuild = false)

        loadEveryFormat()

        assertThat(logged).containsExactlyElementsIn(
            expectedLines(unit = "[REDACTED len=${UNIT.length}]", reason = "[REDACTED len=${REASON.length}]")
        )
    }

    /** Composes all five formats, answers each load both ways, and removes the native and banner ads to dispose of them. */
    private fun loadEveryFormat() {
        val activity: Activity = mock()
        val request: AdRequest = mock()
        val loader: AdLoader = mock()
        var adViewsShown by mutableStateOf(true)

        Mockito.mockStatic(AppOpenAd::class.java).use { appOpen ->
            Mockito.mockStatic(InterstitialAd::class.java).use { interstitial ->
                Mockito.mockStatic(RewardedAd::class.java).use { rewarded ->
                    Mockito.mockConstruction(AdLoader.Builder::class.java) { builder, _ ->
                        whenever(builder.forNativeAd(any())).thenReturn(builder)
                        whenever(builder.withAdListener(any())).thenReturn(builder)
                        whenever(builder.build()).thenReturn(loader)
                    }.use { builders ->
                        val openGate = AdConsentState(canRequestAds = true, privacyOptionsRequired = false)
                        composeRule.setContent {
                            CompositionLocalProvider(LocalAdConsentState provides openGate) {
                                LoadAppOpenAd(activity, UNIT, true, request, onAdLoaded = {}, onAdFailedToLoad = {})
                                LoadInterstitialAd(activity, UNIT, true, request, onAdLoaded = {}, onAdFailedToLoad = {})
                                LoadRewardedAd(activity, UNIT, true, request, onAdLoaded = {}, onAdFailedToLoad = {})
                                if (adViewsShown) {
                                    BannerAdView(adUnitId = UNIT)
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
                            }
                        }
                        composeRule.waitForIdle()

                        val appOpenCallback = argumentCaptor<AppOpenAd.AppOpenAdLoadCallback>()
                        appOpen.verify {
                            AppOpenAd.load(any<Context>(), eq(UNIT), any<AdRequest>(), appOpenCallback.capture())
                        }
                        val interstitialCallback = argumentCaptor<InterstitialAdLoadCallback>()
                        interstitial.verify {
                            InterstitialAd.load(any<Context>(), eq(UNIT), any<AdRequest>(), interstitialCallback.capture())
                        }
                        val rewardedCallback = argumentCaptor<RewardedAdLoadCallback>()
                        rewarded.verify {
                            RewardedAd.load(any<Context>(), eq(UNIT), any<AdRequest>(), rewardedCallback.capture())
                        }
                        val nativeLoaded = argumentCaptor<NativeAd.OnNativeAdLoadedListener>()
                        val nativeListener = argumentCaptor<AdListener>()
                        verify(builders.constructed().single()).forNativeAd(nativeLoaded.capture())
                        verify(builders.constructed().single()).withAdListener(nativeListener.capture())
                        // A real view: a mocked one cannot join the hierarchy. Its listener is read off the screen.
                        val bannerListener = requireNotNull(adViewOnScreen()).adListener

                        composeRule.runOnUiThread {
                            appOpenCallback.firstValue.onAdLoaded(mock())
                            appOpenCallback.firstValue.onAdFailedToLoad(error)
                            interstitialCallback.firstValue.onAdLoaded(mock())
                            interstitialCallback.firstValue.onAdFailedToLoad(error)
                            rewardedCallback.firstValue.onAdLoaded(mock())
                            rewardedCallback.firstValue.onAdFailedToLoad(error)
                            nativeListener.firstValue.onAdFailedToLoad(error)
                            nativeListener.firstValue.onAdImpression()
                            nativeListener.firstValue.onAdClicked()
                            bannerListener.onAdLoaded()
                            bannerListener.onAdFailedToLoad(error)
                            bannerListener.onAdImpression()
                            bannerListener.onAdClicked()
                            // Removed in the same frame, so the loaded ad is never inflated into a layout
                            nativeLoaded.firstValue.onNativeAdLoaded(mock())
                            adViewsShown = false
                        }
                        composeRule.waitForIdle()
                    }
                }
            }
        }
    }

    private fun adViewOnScreen(): AdView? {
        fun find(view: View): AdView? = when (view) {
            is AdView -> view
            is ViewGroup -> (0 until view.childCount).firstNotNullOfOrNull { find(view.getChildAt(it)) }
            else -> null
        }
        return find(composeRule.activity.window.decorView)
    }

    private fun expectedLines(unit: String, reason: String): List<String> {
        val failure = "code=3 domain=$DOMAIN error=$reason"
        val fullScreen = listOf(
            "[Comiqueta][AppOpenAdController]" to "App Open Ad",
            "[Comiqueta][InterstitialAdController]" to "Interstitial Ad",
            "[Comiqueta][RewardedAdController]" to "Rewarded Ad"
        ).flatMap { (filter, format) ->
            listOf(
                "$filter Requesting $format: $unit",
                "$filter $format loaded: $unit",
                "$filter $format failed to load: $unit, $failure"
            )
        }
        val native = "[Comiqueta][NativeAdView]"
        val banner = "[Comiqueta][BannerAdView]"
        val bannerLines = listOf(
            "$banner Requesting Banner Ad: $unit",
            "$banner Banner Ad loaded: $unit",
            "$banner Banner Ad failed to load: $unit, $failure",
            "$banner Banner Ad impression recorded: $unit",
            "$banner Banner Ad clicked: $unit",
            "$banner Disposing BannerAdView, destroying ad: $unit"
        )
        return fullScreen + bannerLines + listOf(
            "$native Requesting Native Ad: $unit",
            "$native Native Ad loaded: $unit",
            "$native Native Ad failed to load: $unit, $failure",
            "$native Native Ad impression recorded: $unit",
            "$native Native Ad clicked: $unit",
            "$native Disposing NativeAdView, destroying ad: $unit"
        )
    }

    private companion object {
        const val UNIT = "test-ad-unit"
        const val DOMAIN = "com.google.android.gms.ads"
        const val REASON = "No fill."
    }
}
