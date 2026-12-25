# Session recording consent - plan (RECORDING-CONSENT)

**Plan:** RECORDING-CONSENT - Microsoft Clarity records the app's screens only while the user allows it. **Mode:** BUGFIX.
**Status:** Complete - written, run and closed 2026-12-25; the owner left the choice to the session that day ("Do what you
think it is best"). **Written by:** Claude Opus 5.6. **Backlog:** KI-TBD #48. **Schema:** none. **Code as of:** branch
`feature/v1.0.0`, HEAD `cb9c94f`.

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | The user's answer is kept, and is a no until given | `:core` | `PrivacyPreferencesRepositoryTest` (new) | - | Done 2026-12-25 |
| T2 | Clarity follows the answer | `:app` | `SessionRecordingTest` (new), `MyApplicationTest`, `MainActivityAdConsentTest` (extend) | T1 | Done 2026-12-25 |
| T3 | A switch in Settings, in four languages | `:feature-settings` | `SessionRecordingScreenTest` (new) | T1 | Done 2026-12-25 |
| T4 | Build validation, then close #48 | all | - | T1-T3 | Done 2026-12-25 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1-T4 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |

## Root cause

`MyApplication.onCreate` started Clarity whenever a project id was configured. Nobody was asked, nothing in the app said
that its screens were recorded, and there was no way to turn it off.

## Design

- **Off until the user turns it on.** No first-run question: the switch is in Settings > Privacy, and its text says who
  receives the recordings and that they can show the titles and pages of the user's comics.
- **Not started, rather than started and paused.** Until a yes, no Clarity method is called.
- **`SessionRecording`** (`:app`, one per process) follows the saved answer from each `MainActivity`. It starts Clarity over
  the Activity, because a screen is already open when the user says yes. Clarity has no stop: a no pauses it, and the next
  process does not start it. An answer that cannot be read is a no.
- **`IPrivacyPreferencesRepository`** keeps the answer under `session_recording_allowed`, in the preferences file that is
  part of the backup: a restored phone keeps its owner's answer.
- **`SessionRecordingViewModel`** holds the switch: `SettingsViewModel` already takes more dependencies than the style limit.

**Rejected.** Asking through Google's consent form: it answers for ads, and it is shown only where Google requires it. A
question at the first start: one more dialog before the library, for something the app does not need.

## Left open

A privacy policy: the app links to none, and only the owner can give its address. Firebase Analytics and Performance also
collect without asking.

## Revision history

- 2026-12-25: written and run in one session.
