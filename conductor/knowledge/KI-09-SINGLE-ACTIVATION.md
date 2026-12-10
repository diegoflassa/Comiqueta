# KI-09: Single Activation - the Core Guards and the Viewer's Controls

**Scope:** `core/.../core/ui/guard/` (`BounceGuard`, `ActionGuard`) and the viewer's controls in `feature-viewer`
**Last verified:** 2026-12-10
**Reflects code:** `9f5cf1b` plus the uncommitted change that added the core guards (restamp with its commit)

## Problem

UI_RULES §19 asks every control to fire its action once per deliberate activation, and until the core guards came in
each screen had to build its own: Home has an inline bounce lock in `BottomNavItem` and a ViewModel claim in
`HomeAddFolderGuard`, and the viewer had nothing. A double tap on the viewer's back arrow - or the arrow and the system
back together - popped two screens, and a double tap on "Set as cover" decoded and wrote the cover twice.

## Root Cause / Rules

1. **Two guards, picked by the shape of the action (§19's table), both in `core/ui/guard/`.**
   - `BounceGuard` is for an action that completes synchronously - navigation, opening a menu. `run` executes the
     first activation and locks; an activation while locked is dropped. `rememberBounceGuard(name)` keeps one for the
     composition and unlocks it `BOUNCE_WINDOW_MILLIS` (350 ms, the Home bottom bar's window) after each activation.
   - `ActionGuard` is for an action with an outcome - a write. The ViewModel holds it, claims it by compare-and-set
     before anything suspends, and releases it by compare-and-set in a `finally`. It is in memory only (§19.7).
2. **The phase drives `enabled` (§19.3).** A control behind a `BounceGuard` reads `!guard.isLocked`; a control behind
   an `ActionGuard` reads a flag the ViewModel mirrors into its UI state.
3. **Both edges are logged at `logI`, which survives release (§19.9, LOGGING_RULES §8.6).** `BounceGuard` logs
   `<name> bounce claimed`, `... blocked` and `... released` itself, with the caller's filter carried in `name`
   (KI-04). `ActionGuard` returns whether a call changed it, and the caller logs the edge under its own filter.
4. **The viewer's back.** The top bar's arrow and the system back fire one action, so they share one `BounceGuard`
   (§19.6). The `BackHandler` stays enabled while the guard is locked: disabled, the press would fall through to the
   activity and close the app, so the guard drops it instead.
5. **The viewer's overflow menu** opens behind its own `BounceGuard`. **"Set as cover"** is guarded in
   `ViewerViewModel` by an `ActionGuard`, mirrored into `ViewerUIState.isSettingCover`, which disables the menu item
   while a cover is written.
6. **Declared exemptions (§19, "an exemption is opt-in and declared in a comment at the control").** The paged
   viewer's tap zones turn one page per tap, and a second tap is a second page the reader asked for; the centre tap and
   the webtoon tap show or hide the bars on every tap; a thumbnail goes to its page, so a repeat lands where the first
   did; the error text clears the error, which is idempotent, and leaves the screen with it.
7. **The rest of the app is not audited yet.** Home's two guards predate the core helpers and have not adopted them;
   the other screens' controls are KI-TBD #11.

## Fix / Implementation

| File | Role |
|---|---|
| `core/.../core/ui/guard/BounceGuard.kt` | `BounceGuard`, `rememberBounceGuard`, `BOUNCE_WINDOW_MILLIS` |
| `core/.../core/ui/guard/ActionGuard.kt` | The compare-and-set claim for an action with an outcome |
| `feature-viewer/.../viewer/ui/ViewerScreen.kt` | The shared back guard, the overflow guard, the menu item's `enabled`, the tap-zone exemption |
| `feature-viewer/.../viewer/ui/ViewerViewModel.kt` | `setAsCoverGuard`, claimed in `handleSetAsCover`, released in its `finally` |
| `feature-viewer/.../viewer/ui/ViewerUIState.kt` | `isSettingCover` |
| `feature-viewer/.../viewer/ui/components/ThumbnailNavBar.kt`, `WebtoonContent.kt` | The thumbnail and webtoon exemptions |

## Validation

- [x] JVM `BounceGuardTest` - claim, drop and release, and the log line for each edge (`:core:testDebugUnitTest`)
- [x] JVM `ActionGuardTest` - one claim wins until released; each call reports whether it changed the guard
- [x] Robolectric `ViewerViewModelCoverTest` - a double "Set as cover" writes one cover; `isSettingCover` is set
  before the write and cleared after it, and the next request writes again (`:feature-viewer:testDebugUnitTest`)
- [x] Robolectric `ViewerScreenGuardTest` - a double tap on the arrow pops one screen; the arrow is off while locked
  and pops again after the window; the arrow and the system back in one window pop one screen; the menu item is off
  while a cover is written and sends one request when it is not
