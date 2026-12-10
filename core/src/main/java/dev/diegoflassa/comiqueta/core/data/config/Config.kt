package dev.diegoflassa.comiqueta.core.data.config

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.R
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The app's build-time settings - the Clarity project and the AdMob units - read from string resources, one instance
 * for the app's lifetime.
 */
@Singleton
class Config @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    val clarityId by lazy {
        context.getString(R.string.CLARITY_ID)
    }
    val enableADs by lazy {
        context.getString(R.string.ENABLE_ADS).toBoolean()
    }
    val appAdsId by lazy {
        context.getString(R.string.APP_ADS_ID)
    }
    val adMobId by lazy {
        context.getString(R.string.ADMOB_ID)
    }
    val addBannerId by lazy {
        context.getString(R.string.ADD_BANNER_ID)
    }
    val addInterstitialId by lazy {
        context.getString(R.string.ADD_INTERSTITIAL_ID)
    }
    val adRewardedId by lazy {
        context.getString(R.string.ADD_REWARDED_ID)
    }
    val adNativeId by lazy {
        context.getString(R.string.ADD_NATIVE_ID)
    }
    val adAppOpenId by lazy {
        context.getString(R.string.ADD_APP_OPEN_ID)
    }
}
