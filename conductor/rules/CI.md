# CI Gate — Comiqueta

**Status:** ✅ Active — document-only
**Scope:** Solo-developer project on Windows. The hosted workflow (`.github/workflows/android-ci.yml`) runs what needs no device.
**Mode:** manual pre-PR checklist, the gate. The workflow repeats detekt, ktlint, lint and the JVM tests on a pull request to, or a push to, `main` and `develop`; only a push builds and distributes. No git hook.

---

## Rationale

The hosted workflow cannot run the instrumented SAF/scan-worker suites, which need a real device with real storage permissions. Enforcement is the developer's manual checklist below.

> Builds and tests need no confirmation (`CORE_RULES.md §1`), so the assistant runs the steps a change calls for. Git writes still do (`§2`), and step 2 installs on a device, so the device is confirmed first (`GRADLE_RULES.md` §27).

---

## Pre-PR checklist (manual)

Before merging to `main`, run in order:

1. **Unit tests** — `./gradlew test`
2. **Instrumented tests** — `./gradlew connectedDebugAndroidTest -x :app:connectedDebugAndroidTest` on a device with real storage (the SAF scan worker cannot be meaningfully exercised on a bare emulator). Never the root connected task without the `-x`: `:app`'s own device tests uninstall the app and its data from the device, which on the owner's phone is the real library. Run `:app`'s tests only on a device or emulator that holds nothing to lose
3. **Static analysis** — `./gradlew detekt`, which also runs the three architecture-boundary guards from [`ARCHITECTURE.md`](ARCHITECTURE.md): `detektDomainBoundary` (no Android, no `androidx` but `PagingData`, nothing from `core/data` in `core/domain` or a feature's `domain/`) `detektFeatureBoundary` (no Room type, scan worker, WorkManager or DataStore in a feature) and `detektFeatureUiBoundary` (nothing from `core/data` but the logger and `Config` in a feature's `ui/`), and `checkModuleGraph` (no feature depending on another but `:feature-ads`). It runs `:app`'s rule set over every module, and only what the library modules' baselines list is let through: a new finding fails it
4. **Assemble** — `./gradlew assembleDebug` and, for release-impacting changes, `./gradlew assembleRelease` (catches R8 / resource-shrink breakage that debug misses)

Failing any of these blocks the merge.

**From the first release on, schema changes additionally require** the migration test from [`CORE_RULES.md §13`](CORE_RULES.md) to pass — a Room version bump without it is an incomplete change. Before it, no migration test is kept.

---

## What is intentionally NOT enforced

| Gate | Why skipped |
|---|---|
| Device tests on the hosted workflow | Instrumented coverage needs a real device with user-granted SAF permissions. |
| Coverage thresholds | The inventory in [`TEST_COVERAGE.md`](../knowledge/TEST_COVERAGE.md) tracks real gaps; a numeric threshold invites gaming. |

---

## When to promote this to real CI

Any one of: a second contributor lands a commit · a device farm is provisioned · the release cadence becomes scheduled rather than manual.

At that point, mirror steps 1, 3, and 4 in a workflow file and add a device-farm job for step 2.

---

## Cross-references

- [`CORE_RULES.md §1`](CORE_RULES.md) — builds and tests need no confirmation. [`§2`](CORE_RULES.md) — Git Safety. [`§13`](CORE_RULES.md) — DB migration safety.
- [`TEST_COVERAGE.md`](../knowledge/TEST_COVERAGE.md) — per-module inventory and known gaps.
