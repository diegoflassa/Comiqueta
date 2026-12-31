package dev.diegoflassa.comiqueta.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.ui.extensions.findActivity

private const val TAG = "BannerAdView"

/**
 * A large anchored adaptive banner for [adUnitId], as wide as the room it is given: beside a navigation rail that is
 * less than the window, and an ad wider than its slot is never shown. Nothing is requested while the unit is blank or
 * the consent gate ([LocalAdConsentState]) is closed, and a banner on screen is destroyed when the gate closes.
 */
@Composable
fun BannerAdView(
    modifier: Modifier = Modifier,
    adUnitId: String
) {
    if (adUnitId.isBlank()) {
        LaunchedEffect(Unit) {
            TimberLogger.logI(TAG, "[Comiqueta][BannerAdView] Banner ad loading skipped: adUnitId is blank.")
        }
        return
    }

    val canRequestAds = LocalAdConsentState.current.canRequestAds
    if (!canRequestAds) {
        LaunchedEffect(Unit) {
            TimberLogger.logI(TAG, "[Comiqueta][BannerAdView] Banner ad loading skipped: the consent gate is closed.")
        }
        return
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(ComiquetaTheme.colorScheme.surfaceContainerHighest)
    ) {
        val roomWidth = maxWidth.value.toInt()
        // An ad cannot change its size: another width is another ad
        key(roomWidth) { AdaptiveBanner(adUnitId = adUnitId, widthInDp = roomWidth) }
    }
}

@Composable
private fun AdaptiveBanner(adUnitId: String, widthInDp: Int) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var adViewInstance: AdView? = null

    // No height here: the AdView measures itself to the adaptive size it asks for, before the ad arrives too. A
    // shorter slot would cut the ad off.
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { ctx -> createBannerAdView(ctx, adUnitId, widthInDp).also { adViewInstance = it } },
        update = {
            /* Called when the view is recomposed. Can update AdRequest if needed. */
        }
    )

    DisposableEffect(
        key1 = lifecycleOwner,
        key2 = adUnitId
    ) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> adViewInstance?.resume()
                Lifecycle.Event.ON_PAUSE -> adViewInstance?.pause()
                Lifecycle.Event.ON_DESTROY -> adViewInstance?.destroy()
                else -> {
                    /* Do nothing for other events */
                }
            }
        }

        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            TimberLogger.logD(TAG, "[Comiqueta][BannerAdView] Disposing BannerAdView, destroying ad: ${LogRedaction.text(adUnitId)}")
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            adViewInstance?.destroy()
            adViewInstance = null
        }
    }
}

/** A banner [widthInDp] wide, already asked to load [adUnitId] and logging what becomes of it. */
private fun createBannerAdView(context: Context, adUnitId: String, widthInDp: Int): AdView {
    val activityContext = context.findActivity() ?: context
    return AdView(activityContext).apply {
        val activity = activityContext as? Activity

        // getCurrentOrientationAnchoredAdaptiveBannerAdSize is deprecated in
        // play-services-ads 25.x along with the rest of the fixed-height anchored family.
        // getLargeAnchoredAdaptiveBannerAdSize is the supported replacement and picks the
        // orientation itself, so the "current orientation" part of the old name is implicit.
        val adSize = activity?.let { currentActivity ->
            AdSize.getLargeAnchoredAdaptiveBannerAdSize(
                currentActivity,
                widthInDp
            )
        } ?: AdSize.BANNER

        setAdSize(adSize)
        setAdUnitId(adUnitId)
        adListener = loggingAdListener(adUnitId)

        TimberLogger.logI(TAG, "[Comiqueta][BannerAdView] Requesting Banner Ad: ${LogRedaction.text(adUnitId)}")
        loadAd(AdRequest.Builder().build())
    }
}

/** The SDK refreshes a banner on its own, so the loaded and impression lines repeat for as long as it is shown. */
private fun loggingAdListener(adUnitId: String) = object : AdListener() {
    override fun onAdLoaded() {
        TimberLogger.logI(TAG, "[Comiqueta][BannerAdView] Banner Ad loaded: ${LogRedaction.text(adUnitId)}")
    }

    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
        TimberLogger.logE(
            TAG,
            "[Comiqueta][BannerAdView] Banner Ad failed to load: ${LogRedaction.text(adUnitId)}, ${loadAdError.toLogFields()}"
        )
    }

    override fun onAdImpression() {
        TimberLogger.logI(TAG, "[Comiqueta][BannerAdView] Banner Ad impression recorded: ${LogRedaction.text(adUnitId)}")
    }

    override fun onAdClicked() {
        TimberLogger.logI(TAG, "[Comiqueta][BannerAdView] Banner Ad clicked: ${LogRedaction.text(adUnitId)}")
    }
}
