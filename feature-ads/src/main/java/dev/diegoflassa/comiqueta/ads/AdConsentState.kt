package dev.diegoflassa.comiqueta.ads

import android.app.Activity
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * What the user's ad consent allows now, as UMP last reported it in this process. [AdConsent] publishes it, and
 * `MainActivity` hands it to the screens through [LocalAdConsentState].
 */
data class AdConsentState(
    /**
     * An ad may be requested: consent is gathered - given or declined - or not required, and the ads SDK has started.
     * UMP's `OBTAINED` leaves personalisation undefined (conductor/references/UMP_REFERENCE.md), so this does not say
     * that the user agreed to anything.
     */
    val canRequestAds: Boolean,
    /** UMP requires the app to offer its privacy options form. */
    val privacyOptionsRequired: Boolean,
) {
    companion object {
        /** Nothing asked of UMP yet: no ad may be requested, and there is no form to offer. */
        val NotGathered = AdConsentState(canRequestAds = false, privacyOptionsRequired = false)
    }
}

/** Why UMP could not show its privacy options form: its error code and message. */
data class PrivacyOptionsError(val code: Int, val message: String)

/** Opens UMP's privacy options form over the activity; the callback gets null once the user has closed it. */
typealias ShowPrivacyOptions = (activity: Activity, onDismissed: (PrivacyOptionsError?) -> Unit) -> Unit

/**
 * The consent gate every ad format reads before it requests anything. Closed until `MainActivity` provides the real
 * state, so a screen composed anywhere else - a preview, a test - requests no ad unless it opens the gate itself.
 */
val LocalAdConsentState = compositionLocalOf { AdConsentState.NotGathered }

/** How a screen opens the privacy options form. Null until `MainActivity` provides it: no entry without a form. */
val LocalShowPrivacyOptions = staticCompositionLocalOf<ShowPrivacyOptions?> { null }
