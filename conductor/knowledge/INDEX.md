# KI Index — Comiqueta

One-line summaries. Fetch an individual KI file **only** if the current task matches.

| ID | File | Topic | When to read | Key files |
|----|------|-------|--------------|-----------|
| KI-01 | KI-01-VIEWER-PINCH-ZOOM-FIX.md | Viewer zoom (2-finger) + pan (1-finger), border-clamped | Touching viewer gesture handling / zoom / pan | `ZoomablePage.kt`, `PageZoom.kt`, `PageTransform.kt`, `isTransformGestureInProgress`, `maxTranslateX/Y` |
| KI-02 | KI-02-VIEWER-PINCH-ZOOM-NAN-FIX.md | NaN state corruption in zoom matrix | Reproducing NaN in zoom offsets / transform math after pinch | `PageTransform.kt`, `PageZoom.kt`, `ViewerViewModel.kt`, `pageFlip/` gesture files |
| KI-03 | KI-03-TOKEN-AUDIT-AND-PRUNING.md | Token budget audit + index pruning rules | Editing `conductor/index.md` / running `token_audit` | `conductor/index.md`, `CLAUDE.md`, `RULES.md` |
| KI-04 | KI-04-LOG-FILTERS.md | Log filter catalogue (SOT for every `[Comiqueta][X]` tag) | Adding/renaming/removing a log filter, running `/remove-filter` | `TimberLogger.kt`, all `TimberLogger.log*` call sites |
| KI-05 | KI-05-MODEL-SELECTION.md | Choosing the model for a deferred task: three tiers over the seven-model pool, the recommended model picked by the task's hardest step, a fallback only from a different provider at the same tier or higher, fallback notes, and an evidence log that corrects the tiers | Writing a plan task, a backlog row or a handoff; judging whether a fallback matches | `conductor/rules/PLANNING_RULES.md` §24 |
| KI-06 | KI-06-HOME-BOTTOM-BAR.md | Home bar 360×56 uniform scale at its upright size, full-width body with a centred cutout, integrated circular action, inset/banner ownership; the navigation rail and one-row top bar of a window wider than tall | Touching Home bottom bar, its rail, top bar or destinations, FAB/cutout, `HomeBottomBarGeometry`, or `bottomBarShape` | `HomeBottomAppBar.kt`, `HomeNavigationRail.kt`, `HomeDestination.kt`, `HomeBottomBarGeometry.kt`, `Shapes.kt`, `HomeScreenContent.kt` |
| KI-07 | KI-07-COMIC-ARCHIVE-READER.md | One reader for every comic the app opens: the five indexed formats, the page filter and natural order (the cover is page 1 by construction), ComicInfo.xml, downsampling | Touching the scan's cover or metadata, the viewer's page list or page decode, or adding a format | `core/data/archive/`, `SafFolderScanWorker.kt`, `GetComicInfoUseCase.kt`, `DecodeComicPageUseCase.kt` |
| KI-08 | KI-08-READING-PROGRESS.md | Reading progress: which writer owns which `comics` column, the scan's partial save and one search row per comic, the 3-second dwell before a page is saved, the page count's sources, resuming (curl state per comic and layout), the Home "Page X of Y" | Touching the `comics` table, a DAO write, the scan's save, the viewer's page save or resume, or a Home item's reading position | `ComicsDao.kt`, `ComicScanFields.kt`, `ReadingProgressRecorder.kt`, `ViewerScreen.kt`, `ReadingPosition.kt` |
| KI-09 | KI-09-SINGLE-ACTIVATION.md | Single activation (UI_RULES §19): the core `BounceGuard` and `ActionGuard`, which one an action takes, the viewer's shared back guard, overflow and set-as-cover guards and its declared exemptions | Adding or touching a tappable control, adopting a guard on another screen, or touching the viewer's top bar, back or set-as-cover | `core/ui/guard/`, `ViewerScreen.kt`, `ViewerViewModel.kt`, `ViewerUIState.kt` |
| KI-10 | KI-10-LIBRARY-SEARCH.md | Library search: the typed text read as words (all required, the last by its start), what `comics_fts` matches, the redacted log line, the search box's state and size | Touching the search field, the search query or `comics_fts` | `ComicsRepository.kt`, `ComicsDao.kt`, `ComicFtsEntity.kt`, `ComicSearchField.kt` |
| KI-11 | KI-11-ADAPTIVE-LAYOUTS.md | Adaptive layouts: the one `WindowLayout` model (width and height classes, landscape, fold), readable widths, the shared loading, empty, error and confirm views, Statistics' columns, Home's one grid of covers and rows, Settings beside Categories | Laying a screen out by the window or a fold, adding a loading, empty, error or confirm view, touching Statistics or what `NavDisplay` shows side by side | `WindowLayout.kt`, `ReadableWidth.kt`, `StateViews.kt`, `ConfirmDialog.kt`, `StatisticsContent.kt` |
| KI-12 | KI-12-READER-CONTROLS.md | Reader controls: when the bars show and go, the title, the page slider and its number, the thumbnails, the screen kept on, the snackbars, the bars in a short or half-open window, the one reading mode and the page layout it gives | Touching the viewer's bars, the slider, the thumbnails, the bars' visibility, the keep-screen-on, the reading mode or where the pages stand | `ViewerBars.kt`, `PageSlider.kt`, `ThumbnailNavBar.kt`, `ReaderLayout.kt`, `ReaderMenu.kt`, `PageLayout.kt`, `PageArranger.kt` |
| KI-13 | KI-13-DESIGN-SYSTEM.md | Design system: every UI and UX decision with its reason, place in the code and test - colours in both themes and the reader, type, sizes, the screen's frame, shared components, states and messages, behaviour, each screen, words, accessibility, privacy on screen, open points | Drawing or changing a screen, dialog, setting or component; adding a colour, icon or user-facing words | `core/theme/`, `core/ui/`, `Color.kt`, `ReaderColors.kt`, `StateViews.kt`, `ConfirmDialog.kt` |
| KI-TBD | KI-TBD.md | **Master index of all deferred / not-yet-implemented items** | Planning next work, checking what is outstanding before starting a task | (index only — see linked KIs) |
| KI-TBD-HISTORY | KI-TBD-HISTORY.md | **Closed-item history** - every KI-TBD entry closed since 2026-10-16, newest first, with what shipped and its evidence; nothing in it is open | Tracing when and how a backlog item closed, or a suspected regression | (history only - untracked like KI-TBD) |
| KI-AUTHORING | KI-AUTHORING.md | KI authoring rules: index maintenance, present-tense spec, self-sufficiency, size limits | Creating, renaming, revising, or deleting any KI | (this directory) |

Do NOT pre-load. Index first, fetch on match.

---

## Coverage State

Per-module test inventory, known gaps, and verification commands live in [`TEST_COVERAGE.md`](TEST_COVERAGE.md).

## Skills (Lazy-Load) → [`.agents/skills/`](../../.agents/skills/)

> Read a skill only when its exclusive purpose is the active task. Never pre-load.

| Skill | Exclusive purpose |
|---|---|
| [testing-setup](../../.agents/skills/testing-setup/SKILL.md) | Test infrastructure (unit / UI / screenshot / E2E) |
| [r8-analyzer](../../.agents/skills/r8-analyzer/SKILL.md) | R8/ProGuard keep-rule audit + APK size |
| [perfetto-trace-analysis](../../.agents/skills/perfetto-trace-analysis/SKILL.md) | Runtime jank / latency / memory root-cause via traces |
| [android-cli](../../.agents/skills/android-cli/SKILL.md) | ADB / device orchestration (deploy, logcat, screenshots) |
| [log-analysis](../../.agents/skills/log-analysis/SKILL.md) | Read-only analysis of large log files, targeted by the app filter |
| [edge-to-edge](../../.agents/skills/edge-to-edge/SKILL.md) | Compose system-bar / IME inset handling |
| [adaptive](../../.agents/skills/adaptive/SKILL.md) | Adaptive Compose layouts for window-size classes, foldables, large screens |
| [android-intent-security](../../.agents/skills/android-intent-security/SKILL.md) | Intent-surface security — exported components, `PendingIntent`, deep links, redirection |
| [android-profiler](../../.agents/skills/android-profiler/SKILL.md) | Record + analyse Android Studio Profiler / Perfetto traces — CPU, memory, jank, power |
| [engage-sdk-integration](../../.agents/skills/engage-sdk-integration/SKILL.md) | Integrate + debug the Play Engage SDK — content clusters, recommendations, continuation |
| [navigation-event](../../.agents/skills/navigation-event/SKILL.md) | Intercept back gestures, run Predictive Back animations via `NavigationEventDispatcher` |
| [play-billing-library-version-upgrade](../../.agents/skills/play-billing-library-version-upgrade/SKILL.md) | Upgrade / migrate Google Play Billing Library across major versions |
| [play-policy-insights](../../.agents/skills/play-policy-insights/SKILL.md) | Audit the app against Google Play policy — data safety, permissions, account deletion |
