package dev.diegoflassa.comiqueta.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AgeRestrictedTreatment
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.extensions.modoDebugHabilitado
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "AdConsent"

/**
 * The one owner of the user's ad consent and of the ads SDK's start: no other code calls UMP or `MobileAds`.
 *
 * [state] is the consent gate. It opens only when UMP's `canRequestAds()` is true - consent gathered, given or
 * declined, or not required (conductor/references/UMP_REFERENCE.md) - and the ads SDK has started, because Google
 * orders it so: initialise, then load. It closes as soon as UMP says otherwise.
 *
 * Every write to [state] happens on [mainDispatcher], where UMP calls back, and reads UMP afresh, so the last write
 * always follows the last thing UMP said. Only the SDK's start runs on [ioDispatcher].
 */
@Singleton
class AdConsent internal constructor(
    private val context: Context,
    private val mainDispatcher: CoroutineDispatcher,
    private val ioDispatcher: CoroutineDispatcher,
) {

    @Inject
    constructor(@ApplicationContext context: Context) : this(context, Dispatchers.Main.immediate, Dispatchers.IO)

    private val scope = CoroutineScope(SupervisorJob() + mainDispatcher)
    private val mutableState = MutableStateFlow(AdConsentState.NotGathered)

    /** Read and written on [mainDispatcher] only. */
    private var consentInformation: ConsentInformation? = null
    private var mobileAdsStart: Job? = null
    private var mobileAdsStarted = false

    /** The consent gate: closed until consent is gathered and the ads SDK has started. */
    val state: StateFlow<AdConsentState> = mutableState.asStateFlow()

    /**
     * Asks UMP for the consent this session needs and shows its form when it is due. Called on the main thread on
     * every creation of the Activity: UMP's consent update belongs to each session, and the form needs an Activity.
     */
    suspend fun gather(activity: Activity) {
        // Off the main thread: reading UMP's stored answer is disk I/O, which StrictMode reports in a debug build.
        val information = withContext(ioDispatcher) { UserMessagingPlatform.getConsentInformation(context) }
        consentInformation = information
        information.requestConsentInfoUpdate(
            activity,
            requestParameters(activity),
            {
                TimberLogger.logI(
                    TAG,
                    "[Comiqueta][AdConsent] Consent info updated. Status: ${information.consentStatus}, " +
                        "canRequestAds: ${information.canRequestAds()}, " +
                        "privacy options: ${information.privacyOptionsRequirementStatus}"
                )
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) { formError ->
                    if (formError != null) {
                        TimberLogger.logE(TAG, "[Comiqueta][AdConsent] Consent form failed: ${formError.toLogFields()}")
                    } else {
                        TimberLogger.logI(TAG, "[Comiqueta][AdConsent] Consent form answered, or not required.")
                    }
                    publish(information)
                }
            },
            { updateError ->
                TimberLogger.logE(
                    TAG,
                    "[Comiqueta][AdConsent] Consent info update failed: ${updateError.toLogFields()}"
                )
                publish(information)
            }
        )
        // UMP has already put back the previous session's answer, so a returning user does not wait for the network.
        publish(information)
    }

    /** Opens UMP's privacy options form over [activity] after a tap, then reads UMP again: the answer may change. */
    fun showPrivacyOptionsForm(activity: Activity, onDismissed: (PrivacyOptionsError?) -> Unit) {
        TimberLogger.logD(TAG, "[Comiqueta][AdConsent] Showing the privacy options form.")
        UserMessagingPlatform.showPrivacyOptionsForm(activity) { formError ->
            if (formError != null) {
                TimberLogger.logE(TAG, "[Comiqueta][AdConsent] Privacy options form failed: ${formError.toLogFields()}")
            } else {
                TimberLogger.logI(TAG, "[Comiqueta][AdConsent] Privacy options form closed.")
            }
            consentInformation?.let(::publish)
            onDismissed(formError?.let { PrivacyOptionsError(it.errorCode, it.message) })
        }
    }

    /** The EEA geography in a debuggable build only; UMP applies it only to a registered test device. */
    private fun requestParameters(activity: Activity): ConsentRequestParameters {
        val builder = ConsentRequestParameters.Builder()
        if (activity.modoDebugHabilitado()) {
            builder.setConsentDebugSettings(
                ConsentDebugSettings.Builder(activity)
                    .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                    .build()
            )
        }
        return builder.build()
    }

    /** Reads UMP now and publishes what it allows. On the main thread, like every write to [state]. */
    private fun publish(information: ConsentInformation) {
        val consentGathered = information.canRequestAds()
        if (consentGathered && !mobileAdsStarted) startMobileAds(information)
        val privacyOptions = information.privacyOptionsRequirementStatus
        val next = AdConsentState(
            canRequestAds = consentGathered && mobileAdsStarted,
            privacyOptionsRequired = privacyOptions == PrivacyOptionsRequirementStatus.REQUIRED
        )
        if (next != mutableState.value) {
            TimberLogger.logI(
                TAG,
                "[Comiqueta][AdConsent] Consent gate ${if (next.canRequestAds) "open" else "closed"}. " +
                    "Privacy options required: ${next.privacyOptionsRequired}"
            )
            mutableState.value = next
        }
    }

    /**
     * Starts the ads SDK once per process, whichever Activity asked, then publishes again. A publish that comes before
     * the start has returned keeps the gate closed.
     */
    private fun startMobileAds(information: ConsentInformation) {
        if (mobileAdsStart != null) return
        mobileAdsStart = scope.launch {
            withContext(ioDispatcher) {
                // Replaces the deprecated setTagForChildDirectedTreatment/setTagForUnderAgeOfConsent int
                // pair: play-services-ads 25.x folds both into one AgeRestrictedTreatment enum, and
                // UNSPECIFIED is what the two former UNSPECIFIED constants meant together.
                MobileAds.setRequestConfiguration(
                    RequestConfiguration.Builder()
                        .setAgeRestrictedTreatment(AgeRestrictedTreatment.UNSPECIFIED)
                        .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_PG)
                        .build()
                )
                TimberLogger.logD(TAG, "[Comiqueta][AdConsent] AdMob RequestConfiguration set.")
                // MobileAds.initialize() blocks for ~1s on first run (it loads the GMS dynamite module and
                // DroidGuard). Calling it on the main thread cost ~84 dropped frames at startup, so it runs on
                // the IO dispatcher as Google recommends. The completion callback still returns on the main thread.
                MobileAds.initialize(context) { initializationStatus ->
                    TimberLogger.logI(
                        TAG,
                        "[Comiqueta][AdConsent] MobileAds initialized. Status: ${initializationStatus.adapterStatusMap}"
                    )
                }
            }
            mobileAdsStarted = true
            publish(information)
        }
    }
}

/** UMP's error code in full; its text redacted in `release`, as the ad formats log theirs (KI-04). */
private fun FormError.toLogFields(): String = "code=$errorCode error=${LogRedaction.text(message)}"
