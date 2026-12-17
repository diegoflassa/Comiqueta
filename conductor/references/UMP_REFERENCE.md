# Google User Messaging Platform (UMP) SDK for Android - reference excerpts

> **Provenance.** Google's API reference for `com.google.android.ump:user-messaging-platform` **4.0.0**, the version
> this app builds against (`gradle/libs.versions.toml`, `com-google-android-ump-messaging-platform`). It was read from
> the library's javadoc jar, which Gradle downloads from Google's Maven repository beside the library itself, and
> copied here on 2026-12-17. Only the sentences this project relies on are quoted, verbatim, class by class. Two
> sentences are quoted as the source has them, with a word missing; they are marked *(sic)*.
>
> **Status: the vendor's published reference for that version - authoritative for what the SDK's methods do.** It is
> not Google's integration guide. The guides (for example on where to put the privacy options entry point, or how the
> ads SDK applies the stored answer) were not available when this was copied and are not quoted here. Nothing below
> claims what they say.
>
> **When the SDK is upgraded,** read the new version's reference and update this file. Move this copy to
> `superseded/` first if anything quoted here changed.

## `ConsentInformation`

"Utility methods for collecting consent from users."

- **`canRequestAds()`** - "Indicates whether the SDK has gathered consent aligned with the app's configured messages.
  This method returns false until requestConsentInfoUpdate is called. Once requestConsentInfoUpdate is called, this
  method returns true when getConsentStatus returns NOT_REQUIRED or OBTAINED."
- **`getConsentStatus()`** - "Gets the current consent status." Returns "UNKNOWN until requestConsentInfoUpdate is
  called, and defaults to the previous session's value until requestConsentInfoUpdate completes successfully and
  OnConsentInfoUpdateSuccessListener is called."
- **`getPrivacyOptionsRequirementStatus()`** - "Gets the status indicating whether a privacy options button is
  required." Returns "UNKNOWN until requestConsentInfoUpdate is called, and defaults to the previous session's value
  until requestConsentInfoUpdate completes successfully and is called." *(sic)*
- **`isConsentFormAvailable()`** - "Returns true if a ConsentForm is available, false otherwise."
- **`requestConsentInfoUpdate(activity, consentRequestParameters, successListener, failureListener)`** - "Requests a
  consent information update. This API must be called in each app session before calling getConsentStatus. After this
  API is called, the getConsentStatus API return value will be updated synchronously to hold the consent state from
  the previous app session, if one exists. getConsentStatus may be updated again to the up-to-date status after is
  called." *(sic)* Its `activity` is "The activity used to collect screen cut-outs."
- **`reset()`** - "Resets the ConsentInformation to initialized status. This should only be used for debugging."

### `ConsentInformation.ConsentStatus`

| Constant | Value | Reference text |
|---|---|---|
| `UNKNOWN` | 0 | "Consent status is unknown. requestConsentInfoUpdate needs to be called to update the ConsentStatus." |
| `NOT_REQUIRED` | 1 | "User consent not required." |
| `REQUIRED` | 2 | "User consent required but not yet obtained." |
| `OBTAINED` | 3 | "User consent obtained. Personalized vs non-personalized undefined." |

### `ConsentInformation.PrivacyOptionsRequirementStatus`

| Value | Reference text |
|---|---|
| `NOT_REQUIRED` | "Privacy options entry point is not required." |
| `REQUIRED` | "Privacy options entry point is required." |
| `UNKNOWN` | "Privacy options requirement status is unknown." |

## `UserMessagingPlatform`

- **`getConsentInformation(context)`** - "Gets the ConsentInformation."
- **`loadAndShowConsentFormIfRequired(activity, onConsentFormDismissedListener)`** - "Loads a consent form and
  immediately shows it from the provided Activity if getConsentStatus is REQUIRED. Calls OnConsentFormDismissedListener
  when this method finishes, which may occur due to one of the following: the user is presented with the form, selects
  an option, and dismisses the form; the form is not required to show; the form fails to load, returning a non-null
  FormError; the form fails to show, returning a non-null FormError. This method must be called on the main thread."
- **`loadConsentForm(context, successListener, failureListener)`** - "Loads a ConsentForm. Checks that
  isConsentFormAvailable returns true prior to calling this method. This method must be called on the main thread."
- **`showPrivacyOptionsForm(activity, onConsentFormDismissedListener)`** - "Presents a privacy options form from the
  provided Activity if getPrivacyOptionsRequirementStatus is REQUIRED. This method should only be called in response to
  a user input to request a privacy options form to be shown. The privacy options form is preloaded by the SDK
  automatically when a form becomes available. If no form has been preloaded, the SDK will try to load one
  asynchronously. OnConsentFormDismissedListener is called after the user is presented with a form, selects an option,
  and dismisses the form. OnConsentFormDismissedListener may also return asynchronously on the next run loop with a
  non-null FormError under one of the following error conditions: the form is not available; the form fails to show;
  the form is still being preloaded. This method must be called on the main thread."

## `ConsentDebugSettings` and `ConsentRequestParameters`

- **`ConsentDebugSettings.Builder.addTestDeviceHashedId(hashedId)`** - "Registers a device as a test device. Test
  devices respect debug geography settings to enable easier testing. Test devices must be added individually so that
  debug geography settings won't accidentally get released to all users. You can access the hashedDeviceId from logcat
  once your app calls requestConsentInfoUpdate"
- **`ConsentDebugSettings.Builder.setDebugGeography(debugGeography)`** - "Sets the debug geography for testing
  purposes. Default value is DEBUG_GEOGRAPHY_DISABLED."
- **`ConsentDebugSettings.isTestDevice()`** - "Returns true if this device is a test device."
- **`ConsentRequestParameters.getConsentDebugSettings()`** - "Gets the ConsentDebugSettings."

## What follows from it

- **`canRequestAds()` means "consent was gathered", not "consent was given".** A user who answers the form either way
  reaches `OBTAINED`, which the reference says leaves personalisation "undefined". A gate on `canRequestAds()` stops ad
  requests before consent is gathered. It does not stop them after a refusal.
- **A returning user does not wait for the network.** `requestConsentInfoUpdate` restores the previous session's
  status synchronously, so `canRequestAds()` can be read right after the call.
- **The privacy options form exists only where it is required.** Outside `REQUIRED`, `showPrivacyOptionsForm` has no
  form to present and can answer with a `FormError` instead.
- **A debug geography applies only to a registered test device.** Forcing the EEA geography in a debug build changes
  nothing on a phone that was not added with `addTestDeviceHashedId`.
