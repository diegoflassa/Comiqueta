package dev.diegoflassa.comiqueta.ads

import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import com.google.android.gms.ads.AgeRestrictedTreatment
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener
import com.google.android.ump.ConsentDebugSettings
import com.google.android.ump.ConsentForm.OnConsentFormDismissedListener
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentInformation.OnConsentInfoUpdateFailureListener
import com.google.android.ump.ConsentInformation.OnConsentInfoUpdateSuccessListener
import com.google.android.ump.ConsentInformation.PrivacyOptionsRequirementStatus
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.FormError
import com.google.android.ump.UserMessagingPlatform
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.Mockito.times
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * [AdConsent], the consent gate every ad format waits on (KI-TBD #36): closed until UMP has gathered consent - given or
 * declined, or not required - and the ads SDK has started; the SDK started once per process with the app's request
 * configuration; the EEA test geography asked for in a debuggable build only; and the privacy options form's answer
 * read back.
 *
 * UMP and `MobileAds` are reached through static entry points and stubbed, so nothing leaves the machine. Each case
 * plays UMP's part by calling back the listeners the class handed it. One test dispatcher stands for the main thread
 * and for IO: Mockito's static stubs hold only on the thread that set them, and it lets a case look at the gate before
 * the SDK's start has run.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@OptIn(ExperimentalCoroutinesApi::class)
class AdConsentTest {

    private val dispatcher = StandardTestDispatcher()
    private val information = mock<ConsentInformation>()
    private lateinit var ump: MockedStatic<UserMessagingPlatform>
    private lateinit var mobileAds: MockedStatic<MobileAds>
    private lateinit var activity: Activity
    private lateinit var adConsent: AdConsent

    @Before
    fun setUp() {
        ump = Mockito.mockStatic(UserMessagingPlatform::class.java)
        ump.`when`<ConsentInformation> { UserMessagingPlatform.getConsentInformation(any()) }.thenReturn(information)
        mobileAds = Mockito.mockStatic(MobileAds::class.java)
        whenever(information.privacyOptionsRequirementStatus).thenReturn(PrivacyOptionsRequirementStatus.UNKNOWN)
        activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        adConsent = AdConsent(activity.applicationContext, dispatcher, dispatcher)
    }

    @After
    fun tearDown() {
        mobileAds.close()
        ump.close()
    }

    @Test
    fun `nothing may be requested before consent is gathered`() {
        assertThat(adConsent.state.value).isEqualTo(AdConsentState.NotGathered)
        mobileAds.verifyNoInteractions()
    }

    @Test
    fun `a returning user's consent opens the gate without waiting for the network`() = runTest(dispatcher) {
        // UMP puts the previous session's answer back as soon as the update is asked for; no listener has run.
        whenever(information.canRequestAds()).thenReturn(true)

        adConsent.gather(activity)
        advanceUntilIdle()

        mobileAds.verify { MobileAds.initialize(any<Context>(), any<OnInitializationCompleteListener>()) }
        assertThat(adConsent.state.value.canRequestAds).isTrue()
    }

    @Test
    fun `while the consent form is open nothing may be requested`() = runTest(dispatcher) {
        whenever(information.canRequestAds()).thenReturn(false)
        adConsent.gather(activity)
        advanceUntilIdle()

        updateSucceeded()
        val formDismissed = argumentCaptor<OnConsentFormDismissedListener>()
        ump.verify { UserMessagingPlatform.loadAndShowConsentFormIfRequired(eq(activity), formDismissed.capture()) }
        advanceUntilIdle()
        assertThat(adConsent.state.value.canRequestAds).isFalse()
        mobileAds.verifyNoInteractions()

        // The user answers - either way, UMP reports OBTAINED.
        whenever(information.canRequestAds()).thenReturn(true)
        formDismissed.firstValue.onConsentFormDismissed(null)
        advanceUntilIdle()

        assertThat(adConsent.state.value.canRequestAds).isTrue()
    }

    @Test
    fun `a failed update with no earlier consent keeps the gate closed`() = runTest(dispatcher) {
        whenever(information.canRequestAds()).thenReturn(false)
        adConsent.gather(activity)

        updateFailure().onConsentInfoUpdateFailure(FormError(2, "offline"))
        advanceUntilIdle()

        assertThat(adConsent.state.value.canRequestAds).isFalse()
        mobileAds.verifyNoInteractions()
    }

    @Test
    fun `the gate opens only once the ads SDK has started`() = runTest(dispatcher) {
        whenever(information.canRequestAds()).thenReturn(true)

        adConsent.gather(activity)

        assertThat(adConsent.state.value.canRequestAds).isFalse()
        mobileAds.verifyNoInteractions()
        advanceUntilIdle()
        assertThat(adConsent.state.value.canRequestAds).isTrue()
    }

    @Test
    fun `the ads SDK starts once with the app's request configuration however often consent is gathered`() =
        runTest(dispatcher) {
            whenever(information.canRequestAds()).thenReturn(true)

            // An Activity recreated, before and after the first start has run.
            adConsent.gather(activity)
            adConsent.gather(activity)
            advanceUntilIdle()
            adConsent.gather(activity)
            advanceUntilIdle()

            mobileAds.verify({ MobileAds.initialize(any<Context>(), any<OnInitializationCompleteListener>()) }, times(1))
            val configuration = argumentCaptor<RequestConfiguration>()
            mobileAds.verify({ MobileAds.setRequestConfiguration(configuration.capture()) }, times(1))
            assertThat(configuration.firstValue.maxAdContentRating)
                .isEqualTo(RequestConfiguration.MAX_AD_CONTENT_RATING_PG)
            assertThat(configuration.firstValue.ageRestrictedTreatment).isEqualTo(AgeRestrictedTreatment.UNSPECIFIED)
        }

    @Test
    fun `privacy options are offered only when UMP requires them`() = runTest(dispatcher) {
        val offered = PrivacyOptionsRequirementStatus.entries.associateWith { status ->
            whenever(information.privacyOptionsRequirementStatus).thenReturn(status)
            val consent = AdConsent(activity.applicationContext, dispatcher, dispatcher)
            consent.gather(activity)
            consent.state.value.privacyOptionsRequired
        }

        assertThat(offered).containsExactly(
            PrivacyOptionsRequirementStatus.REQUIRED, true,
            PrivacyOptionsRequirementStatus.NOT_REQUIRED, false,
            PrivacyOptionsRequirementStatus.UNKNOWN, false,
        )
    }

    @Test
    fun `a debuggable build asks for the EEA test geography and a release build for none`() = runTest(dispatcher) {
        setDebuggable(true)
        adConsent.gather(activity)
        setDebuggable(false)
        adConsent.gather(activity)

        val parameters = argumentCaptor<ConsentRequestParameters>()
        verify(information, times(2)).requestConsentInfoUpdate(
            eq(activity),
            parameters.capture(),
            any<OnConsentInfoUpdateSuccessListener>(),
            any<OnConsentInfoUpdateFailureListener>()
        )
        assertThat(parameters.firstValue.consentDebugSettings?.debugGeography)
            .isEqualTo(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
        assertThat(parameters.secondValue.consentDebugSettings).isNull()
    }

    @Test
    fun `the privacy options form reads UMP again and hands back its error`() = runTest(dispatcher) {
        whenever(information.canRequestAds()).thenReturn(true)
        adConsent.gather(activity)
        advanceUntilIdle()
        val answers = mutableListOf<PrivacyOptionsError?>()

        adConsent.showPrivacyOptionsForm(activity) { answers += it }
        val formDismissed = argumentCaptor<OnConsentFormDismissedListener>()
        ump.verify { UserMessagingPlatform.showPrivacyOptionsForm(eq(activity), formDismissed.capture()) }
        whenever(information.canRequestAds()).thenReturn(false)
        whenever(information.privacyOptionsRequirementStatus).thenReturn(PrivacyOptionsRequirementStatus.REQUIRED)
        formDismissed.firstValue.onConsentFormDismissed(FormError(3, "form unavailable"))

        assertThat(answers).containsExactly(PrivacyOptionsError(3, "form unavailable"))
        assertThat(adConsent.state.value).isEqualTo(
            AdConsentState(canRequestAds = false, privacyOptionsRequired = true)
        )
    }

    /** UMP answers the consent update; the class then asks it to show the form if one is due. */
    private fun TestScope.updateSucceeded() {
        val success = argumentCaptor<OnConsentInfoUpdateSuccessListener>()
        verify(information).requestConsentInfoUpdate(
            eq(activity),
            any<ConsentRequestParameters>(),
            success.capture(),
            any<OnConsentInfoUpdateFailureListener>()
        )
        success.firstValue.onConsentInfoUpdateSuccess()
        advanceUntilIdle()
    }

    private fun updateFailure(): OnConsentInfoUpdateFailureListener {
        val failure = argumentCaptor<OnConsentInfoUpdateFailureListener>()
        verify(information).requestConsentInfoUpdate(
            eq(activity),
            any<ConsentRequestParameters>(),
            any<OnConsentInfoUpdateSuccessListener>(),
            failure.capture()
        )
        return failure.firstValue
    }

    /** Whether the app is debuggable is read from its `ApplicationInfo` flags, as `MyApplicationTest` sets them. */
    private fun setDebuggable(debuggable: Boolean) {
        val info = checkNotNull(
            shadowOf(activity.packageManager).getInternalMutablePackageInfo(activity.packageName).applicationInfo
        )
        info.flags = if (debuggable) {
            info.flags or ApplicationInfo.FLAG_DEBUGGABLE
        } else {
            info.flags and ApplicationInfo.FLAG_DEBUGGABLE.inv()
        }
    }
}
