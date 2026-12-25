# Usage data consent - plan (USAGE-CONSENT)

**Plan:** USAGE-CONSENT - Firebase Analytics and Performance collect only while the user allows it. **Mode:** BUGFIX.
**Status:** Complete - written, run and closed 2026-12-25; the owner asked for it that day ("Fix it all please").
**Written by:** Claude Opus 5.6. **Backlog:** KI-TBD #66. **Schema:** none. **Code as of:** branch `feature/v1.0.0`, HEAD
`081cbf5`.

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | The user's answer is kept, and is a no until given | `:core` | `PrivacyPreferencesRepositoryTest` (extend) | - | Done 2026-12-25 |
| T2 | Both collectors off in the manifest, then following the answer | `:app` | `UsageDataTest` (new), `MainActivityAdConsentTest` (extend) | T1 | Done 2026-12-25 |
| T3 | A second switch in Settings > Privacy, in four languages | `:feature-settings` | `PrivacySwitchesScreenTest` (was `SessionRecordingScreenTest`) | T1 | Done 2026-12-25 |
| T4 | Build validation, then close #66 | all | - | T1-T3 | Done 2026-12-25 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1-T4 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |

## Root cause

Both libraries start with the app by themselves, before any of its code runs, and collect unless told not to. Nothing told
them, and nobody was asked.

## Design

- **Off in the manifest.** `firebase_analytics_collection_enabled` and `firebase_performance_collection_enabled` are false,
  so nothing is collected before the answer is read. The `_deactivated` flags are not used: nothing can turn those back on.
- **`UsageData`** (`:app`, one per process) follows the saved answer from each `MainActivity` and hands it to both. Each
  library keeps the last value it was given, over the manifest's, so a no is handed over as well as a yes. An answer that
  cannot be read is a no.
- **`IPrivacyPreferencesRepository`** keeps the answer under `usage_data_allowed`, apart from the recording answer: a yes to
  one is not a yes to the other. The recordings can show the user's comics, and the usage data does not.
- **`PrivacyViewModel`** holds both switches; it was `SessionRecordingViewModel`.

**Rejected.** One switch for both: it would ask for the recordings to get the speed figures. A question at the first start:
one more dialog before the library, for something the app does not need.

## Left open

- **Crash reports.** Crashlytics still sends them without asking. Whether to ask is the owner's decision.
- **A privacy policy.** The app links to none, and only the owner can give its address.

## Revision history

- 2026-12-25: written and run in one session.
