# Crash reports choice - plan (CRASH-REPORTS)

**Plan:** CRASH-REPORTS - the user can stop the reports Firebase Crashlytics sends. **Mode:** FEATURE.
**Status:** Complete - written, run and closed 2026-12-25; the owner asked for it that day ("fix all remaining tasks").
**Written by:** Claude Opus 5.6. **Backlog:** KI-TBD #78. **Schema:** none. **Code as of:** branch `feature/v1.0.0`, HEAD
`ef26d23`.

## Task index

| ID | Task | Modules | Tests | Depends on | Status |
|---|---|---|---|---|---|
| T1 | The user's answer is kept, and is a yes until they say no | `:core` | `PrivacyPreferencesRepositoryTest` (extend) | - | Done 2026-12-25 |
| T2 | Crashlytics follows the answer | `:app` | `CrashReportsTest` (new), `MainActivityAdConsentTest` (extend) | T1 | Done 2026-12-25 |
| T3 | A third switch in Settings > Privacy, in four languages | `:feature-settings` | `PrivacySwitchesScreenTest` (extend) | T1 | Done 2026-12-25 |
| T4 | Build validation, then close #78 | all | - | T1-T3 | Done 2026-12-25 |

## Routing

| ID | Recommended | Fallback |
|---|---|---|
| T1-T4 | `Claude Opus 5.5 · Think ON · Effort Extra High` | `Grok 4.7` |

## Design

- **On until the user says no.** The reports are how the developer learns that the app fails, and they do not show the user's
  pages. The switch says that a report can carry the name of a file that failed to open, because an exception's text can.
- **`CrashReports`** (`:app`, one per process) follows the saved answer from each `MainActivity` and hands it to Crashlytics,
  which keeps the last value it was given and so obeys it from the start of the next process.
- **A no also deletes the reports waiting on the device.** Crashlytics goes on writing them, and a later yes would send them.
- **An answer that cannot be read changes nothing:** Crashlytics keeps the last one that could.

**Rejected.** Off until the user says yes, as the other two switches are: almost nobody would turn it on, and a failure in the
first release would go unseen. One switch with the usage data: a no to being measured is not a no to reporting a failure.

## Left open

- **Consent in Europe.** Whether crash reports need a yes first is a legal question the owner has to confirm.

## Revision history

- 2026-12-25: written and run in one session.
