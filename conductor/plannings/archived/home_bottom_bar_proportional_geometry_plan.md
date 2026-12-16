# Home Bottom Bar: Proportional Geometry

## Task Index

All tasks, T1-T6, are complete. The acceptance checklist is ticked only where there is evidence; the note under it lists what is not verified.

| ID | Task | Status | Depends on |
|---|---|---|---|
| T1 | Pin the current defect and establish geometry/layout regression tests | Complete 2026-09-20 - both geometry tests fail pre-fix at 50dp versus 56dp on Moto G100 | Implementation approval |
| T2 | Split Home responsibilities without changing behavior | Complete 2026-09-20 | T1 |
| T3 | Implement one proportional bar, cutout and circular action component | Complete 2026-09-20 | T2 |
| T4 | Integrate runtime and previews; verify ads, insets and interactions | Complete 2026-09-20 | T3 |
| T5 | Synchronize documentation and record acceptance evidence | Complete 2026-09-20 | T4 |
| T6 | Final build validation | Complete 2026-12-16 - lint, 225 unit tests, 26 instrumented tests on Moto G100 and assembleDebug pass; four project-code lint warnings deferred to backlog #13 | T5 and explicit build approval |

## Scope And Provenance

- Mode: BUGFIX. Plan code: HOME-BAR. Date: 2026-09-19. Status: Complete 2026-12-16.
- Source revision inspected: `652303d`. Static diagnosis only; no app, emulator, build or tests were run.
- Backlog item #10 is owned by this plan (T1-T6). Item #7, the broader UI-test work, is not closed by it.
- User request: correct the bar used by `HomeScreen`, preserving the first supplied image across device resolutions and screen sizes. Base bar dimensions: width 360, height 56. Both dimensions must adapt to the device.
- User explicitly requested planning only, including all necessary changes, with no implementation.
- User clarification: the bar must extend across the entire screen width, while its central assembly always retains the same proportions. The background cannot be narrowed by safe-area padding, outer margins or a tablet max-width container.
- No blocking question is needed to write this plan. The proportional interpretation and measurement uncertainty are explicit below; do not silently replace them with a fixed-height or capped tablet bar.
- Only documentation changes accompany this plan. Unrelated local changes to `gradle.properties` and `gradle/libs.versions.toml` are not part of it and must be preserved.
- Author: current Kilo session. The repository prescribes a different planning model; that model was not invoked, and no authorship by it is claimed. The future task routings below follow the repository pool.

### Reference Evidence Preserved From The Request

This is a textual transcription of the user-provided visual brief, not a pixel-perfect copy of the four attachments. The original attachment files are not available as workspace assets. Do not pretend this document contains an exported vector or a measured screenshot baseline.

| Input | User-supplied fact / visible observation | Confidence |
|---|---|---|
| Image 1 | Desired full-width dark bar, two destinations on each side, circular centered plus action nestled in a shallow rounded cutout | User-designated target |
| Image 1 + message | Base bar width 360 and height 56; exclude the protruding part of the button from the 56-unit body | Dimensions explicit; body interpretation from image |
| Image 2 | Selection label reads approximately 51.84 x 51.6 for the central action | Visible raster annotation; use a true circle, not an ellipse |
| Image 3 | Moto G100 result has a deeper-looking white crescent beneath the central button; ad banner lies below navigation | Reported failure, not desired baseline |
| Image 4 | Tablet result has a different central-to-total-width proportion; no visible ad banner in this capture | Reported failure; do not infer ad configuration or actual dp from the image |

Use approximately 52 design units as the circular diameter and approximately 14 units of upward protrusion (center Y approximately 12 relative to the bar top). These two values are raster-derived starting measurements, not exact user dimensions. Preserve the thin surrounding gap visible in image 1 and review the normalized 360-unit rendering before accepting the baseline. If the original vector becomes available, retain it in `conductor/references/`, register provenance there, and refine only these uncertain measurements; the 360 x 56 contract remains fixed. No external filesystem or chat URL is required to understand this brief.

## Root Cause

Paths below are relative to the repository root. Line numbers describe the inspected revision and will move after extraction.

| Evidence | Consequence |
|---|---|
| `core/src/main/java/dev/diegoflassa/comiqueta/core/ui/Scaling.kt:42-52` computes `sqrt((width/refWidth) * (height/refHeight))`; `DpExtensions.kt:14-18` applies it to dp | The bar dimensions vary with window height even when its available width is unchanged. The default reference is 360 x 640, not the bar's 360 x 56 design. |
| `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Dimen.kt:21-33`: diameter 45, bar height 50, offset 17 | The base dimensions already differ from the supplied reference. |
| `feature-home/src/main/java/dev/diegoflassa/comiqueta/home/ui/widgets/HomeBottomAppBar.kt:79-88` draws the cutout only inside `90.dp.scaled()` while side groups fill the remainder | Local center geometry and total bar width do not use one proportional coordinate system. |
| `core/src/main/java/dev/diegoflassa/comiqueta/core/theme/Shapes.kt:81-159` remaps a 97.05-unit cutout plus two 10-unit wings to 90 scaled units; Y uses 55.7 design units | X and Y scale differently (`90/117.05` versus `50/55.7`, before common scaling), deforming the original curve. |
| `HomeScreen.kt:539-563` uses Scaffold's separate FAB placement plus `(fabOffset * 2.2f).scaled()` | The FAB center is not derived from the cutout center; Scaffold positioning and an empirical offset jointly determine the gap. |
| `HomeScreen.kt:432-465` uses another parent and a negative offset in the preview implementation | Existing previews do not reproduce runtime placement, especially with ads. Bar-only previews omit the FAB altogether. |
| `BottomNavItem.kt:41-42, 53-63` scales icons globally but leaves the label on a different sizing path | Content metrics can diverge from the new bar geometry unless explicitly integrated. |

`ComiquetaShapes.bottomBarShape` is consumed only by `HomeBottomAppBar` in the inspected Kotlin sources. `BottomBarShapeFillWidth` is currently private and unused; it contains useful original 360 x 55.7 curve coordinates, but simply activating it would retain independent X/Y scaling and would not solve FAB placement. Reconfirm callers before edits. Do not change the global `scaled()` implementation to fix a Home-local defect.

## Target Contract

1. Resolve the full finite app-window width from the bar host's local Compose constraints before horizontal safe-area content padding. The background spans edge to edge with no outer margins or maximum-width cap, including on tablets. In split-screen, screen means the app's current window, not the physical display. Do not use window height or a device-name branch.
2. Treat 360 x 56 as design-space units. In dp, let `W` be that full width and `s = W / 360`; body height is `56 * s`, and every geometric coordinate uses the same `s` in both axes. The central assembly (circle, cutout, protrusion and clearance) scales together, never stretching horizontally to fill extra width. Convert dp to pixels only at layout/drawing boundaries with the current density.
3. Keep the action truly circular: `D = 52 * s` provisionally; center X is `W / 2`, center Y is `12 * s` relative to body top. The provisionally reserved protrusion is `14 * s`. Calibrating D/center Y must update the shared tokens and tests together, never an independent offset.
4. Draw one full-width background path. Reuse the original full-width curve coordinates from `Shapes.kt` without horizontally squeezing them into a 90-unit slot. Retain their approximately 55.7-unit body coordinates, extend the flat bottom to exactly 56, and uniformly scale the path. Slight source-curve asymmetry must not be mistaken for a circular-button error; inspect the reference overlay rather than inventing a circular notch.
5. Lay out the action and cutout inside one measured component. Reserve the protrusion in its measured height so drawing, touch dispatch, Scaffold padding and snackbars agree. No separate Scaffold FAB, magic `2.2f`, negative offset from an ad container, or `graphicsLayer`-only visual resizing.
6. Reserve the cutout's horizontal region from navigation targets, with two evenly distributed items on each side. All four groups use the same body height. Match image 1 rather than extending click regions into the center action.
7. Navigation glyphs and the plus use explicit bar-local proportional sizes. Labels use bar-local base sp metrics with the geometric factor once and continue honoring Android fontScale. Never double-apply `scaled()` or neutralize accessibility font scaling. Large-font acceptance may require wrapping/reflow within destination cells, not changing the cutout or squeezing text below accessible size.
8. Keep visual geometry separate from minimum touch targets (48dp). At narrow widths a transparent measured touch envelope can extend above/below the visual body without stretching it; hit regions must remain non-overlapping. In extremely narrow windows where five valid targets cannot fit, do not silently overlap them or claim universal support: report the constraint and obtain a design decision before shipping that case.
9. Insets and banner height are not part of the 56-unit body or scale calculation. Consume each bottom inset once at the actual owning layout; verify the app-level host before assigning ownership. Horizontal safe-area insets protect interactive destination cells without narrowing the background or shifting the central assembly away from W/2. A banner below the component can move the whole assembly, never the button relative to its cutout.
10. Preserve existing theme colors, selected-state behavior, destination order, intents, folder-picker lifecycle and ad behavior. No navigation rail, multipane redesign, dependency upgrade, persistence change or global screen-scaling migration.

Expected body sizes at representative full window widths: 320dp -> 49.778dp; 360dp -> 56dp; 411dp -> 63.933dp; 600dp -> 93.333dp; 800dp -> 124.444dp. These are design expectations, not inferred device measurements. At equal W, height, ads, density and fontScale must not change the body or circle geometry. Full-width proportional scaling intentionally makes a wide landscape/tablet bar taller; do not add an unapproved cap that breaks the requested ratio. Invariant ratios include H/W=56/360, D/H=52/56 and centerY/H=12/56 (the latter two provisional until reference calibration); keeping the center proportional never means freezing its absolute pixel size.

## Model Routing

Pool snapshot used: repository PLANNING_RULES section 24.6, dated 2026-09-13, reviewed 2026-09-19. Pool: Claude 5.0 Opus, Claude 5.0 Sonnet, Claude 5.0 Haiku, Grok 4.6, Grok 4.2, Gemini 3.2 Pro High, Gemini 3.8 Flash High, GPT-5.6 Sol, Grok 4.20 (Reasoning), Grok 4.20 (Non-Reasoning), GPT-5.6 Sol Fast. These are routing recommendations, not claims of current provider availability.

T6 is routed against the pool of 2026-10-30 (PLANNING_RULES section 24.6), as of 2026-12-16. T1-T5 keep the routing they ran under.

| Task | Recommended | Reason | Fallback | Reason |
|---|---|---|---|---|
| T1 | Claude 5.0 Sonnet · Think ON · Effort Extra High | Specified geometry and Compose assertions | Grok 4.2 · Think ON | Same execution tier; use the explicit oracle below |
| T2 | Claude 5.0 Sonnet · Think ON · Effort Extra High | Responsibility boundaries are identified | Grok 4.2 · Think ON | Same execution tier for behavior-preserving extraction |
| T3 | Claude 5.0 Opus · Think ON · Effort Extra High | Curve fitting, measurement and accessible hit regions require judgement | Grok 4.6 · Effort High | Same judgement tier from another provider |
| T4 | Claude 5.0 Opus · Think ON · Effort Extra High | Insets, ads, Scaffold and asynchronous action lifecycle interact | Grok 4.6 · Effort High | Same judgement tier for integrated UI behavior |
| T5 | Claude 5.0 Haiku · Think ON | Synchronize established facts, not design new behavior | Gemini 3.8 Flash High | Same mechanical tier from another provider |
| T6 | Claude Sonnet 5.5 · Think ON · Effort Extra High | Ordered verification against a written contract, fixing in-scope causes | Gemini 3.2 Pro High | Same T2 tier from another provider |

## T1 - Pin The Defect

Recommended: Claude 5.0 Sonnet · Think ON · Effort Extra High. The input matrix and oracle are specified; this is test implementation, not further root-cause discovery.

Fallback: Grok 4.2 · Think ON. Same execution tier from another provider. Fallback notes: test actual rendered bounds/path output, not merely the future geometry helper against itself.

- Read `conductor/rules/INSTRUMENTED_TEST_STANDARD.md`, the `regression-test` skill and `PREVIEW_STANDARD.md` before implementation.
- Existing test infrastructure: `feature-home/build.gradle.kts:59-66` already declares Compose UI test, junit4 and test-manifest dependencies. Reuse it; do not add a screenshot plugin or upgrade dependencies merely to test this fix.
- Add `feature-home/src/androidTest/java/dev/diegoflassa/comiqueta/home/ui/widgets/HomeBottomAppBarTest.kt`, since no bar suite exists. Start with a deterministic host and current production bar. At full W=360dp, assert body H=56dp; assert that changing only host height does not change H. These checks must expose the existing scaling/base-height failure before the implementation is fixed.
- Baseline the production assembly as well as the component. Add stable tag constants for body, action and four destinations during the subsequent extraction; use the same cases after integration. Record red results when test execution is authorized. Do not claim red/green evidence from inspection alone.
- Plan plain JVM `HomeBottomBarGeometryTest.kt` under the matching `src/test/.../ui/widgets/` package for scalar geometry once T3 introduces the pure calculation. Keep Path raster checks in instrumented tests; Android graphics must not be assumed usable in a plain JVM test.
- The geometry oracle is the 360 x 56 contract, not the current `50.dp`, `45.dp`, 90-unit slot or `2.2f`. Keep existing unrelated tests unchanged.
- Completion: an exact-defect regression harness and preserved pre-fix evidence, with no production behavior changed. A build/test command still needs authorization in that turn.

Execution evidence (2026-09-20): `:feature-home:connectedDebugAndroidTest` discovered both tests on a connected Moto G100 after the androidTest manifest removed the production AdMob initializer. Both failed against the existing component with an actual 50dp body versus the required 56dp. The same run also exposed the pre-existing `ExampleInstrumentedTest.useAppContext` namespace assertion (`featuresettings` versus `home.test`); that unrelated failure remains unchanged.

## T2 - Separate Home Responsibilities

Recommended: Claude 5.0 Sonnet · Think ON · Effort Extra High. Function boundaries are known; retain signatures, state/effect ownership and rendering behavior.

Fallback: Grok 4.2 · Think ON. Same execution tier for bounded extraction. Fallback notes: do not turn the extraction into a redesign of pagination or empty/loading handling.

- `HomeScreen.kt` currently contains 1,422 lines. Any implementation that edits it must finish with every edited/new implementation file at most 600 physical lines; aim for 200-400. A tiny call-site patch does not waive this rule.
- Keep the route, ViewModel collection, launchers and effects in `ui/home/HomeScreen.kt` (current lines 120-220).
- Move production layout into `ui/home/HomeScreenContent.kt` (current lines 470-714) and list/grid content into `ui/widgets/ComicsContent.kt` (current lines 908-1105). Preserve packages/import visibility deliberately; verify all call sites before moving.
- Move preview-only layout and list adapters into `ui/home/HomePreviewContent.kt` and `ui/widgets/ComicsPreviewContent.kt` (current ranges 222-468 and 716-906). Move fixtures, paging preview helper and preview declarations into `ui/home/HomeScreenPreviews.kt` (current range 1107-end). Refine boundaries by responsibility if imports/formatter push any file past 600; never use numbered Part files.
- Retain behavior first, then in T4 route preview and runtime bottom assemblies through the same component. Do not duplicate new geometry in a preview-only implementation.
- Preserve all loading, empty, list, grid, scan-progress, snackbar, permission and effect behavior. Load the Compose file-anchored rule and logging skill when moving/reviewing associated paths; preserve logging coverage and redaction.
- Completion: responsibility-based files, all references resolved, no lost previews/state/effects and no behavior changes introduced by the extraction.

## T3 - One Geometry And One Component

Recommended: Claude 5.0 Opus · Think ON · Effort Extra High. Coupling the curve, circular button, measured bounds and hit envelope requires visual and layout judgement.

Fallback: Grok 4.6 · Effort High. Same judgement tier from another provider. Fallback notes: preserve full-width scaling; neither a constant 56dp bar nor a tablet cap satisfies the contract.

- Make `HomeBottomAppBar.kt` own both the background and central action. Use one local constraint measurement and a small immutable bar-local geometry calculation (proposed `HomeBottomBarGeometry.kt`) shared by drawing, item placement, action bounds and measured occupied height.
- Use a full-width Shape with uniform scaling. Since callers are Home-only, either replace the current implementation behind `ComiquetaShapes.bottomBarShape` while retaining that theme contract, or use a Home-local shape and remove the confirmed-unused theme property/classes after searching all callers. Prefer retaining the theme contract if it needs no extra plumbing; do not keep two competing paths.
- Draw the background once with zero unintended default Material content padding, tonal overlay seams or inset consumption. Remove the center-only empty `BottomAppBar`, the 90-unit slot and the double application of the incoming modifier.
- Use a circular action whose actual measured size follows D, rather than relying on Extended FAB minimum dimensions/padding. Set elevation/shadow explicitly: the reference does not justify a broad deep crescent caused by elevation. Separate geometric gap assertions from shadow appearance.
- Reserve action protrusion in component measurement. Derive the action position directly from body origin and center coordinates. No unmeasured overflow that is drawn but cannot receive taps.
- Pass explicit bar-local icon/label metrics into `BottomNavItem.kt`; preserve reusable defaults for other confirmed callers if needed. Honor fontScale and minimum touch targets independently of the circle's visual size.
- Calibrate only the raster-estimated circle diameter/center and content metrics against a 360-unit normalized rendering. Require a positive, reference-like gap around the lower action contour; do not move the FAB until one screenshot looks acceptable without fixing the shared geometry.
- Extend T1 tests for 320/360/411/600/800dp, equal widths with different heights, densities 1/1.5/2.625/3 and fractional pixel rounding. Geometry tolerance: at most one physical pixel for measured edges, with normalized path samples outside an antialiasing edge band.
- Completion: body ratio `56/360`, circular width=height, centered X, shared-scale path, correct reserved height and no geometry dependency on window height or ads. No global `Scaling.kt` change.

## T4 - Runtime, Previews And Behavioral Safety

Recommended: Claude 5.0 Opus · Think ON · Effort Extra High. The remaining risk is interaction among layout ownership, system insets, advertisements and one-shot actions.

Fallback: Grok 4.6 · Effort High. Same judgement tier from another provider. Fallback notes: banner visibility must translate the complete assembly; it must not alter the gap or scale.

- Replace runtime Scaffold's separate FAB slot and `floatingActionButtonPosition` with the integrated bottom component. Remove the preview's separately positioned FAB. Keep `HomeIntent.AddFolderClicked` and all four navigation intent mappings unchanged.
- Remove obsolete local size/offset variables and imports. Retire obsolete Home-specific theme dimensions only after confirming no remaining callers; do not rewrite unrelated dimension consumers.
- Replace stale list/grid tail reservations using `bottomBarHeight.scaled() + fabDiameter.scaled()/2` with the actual measured occupied-space contract. Account for Scaffold content padding once, avoiding a second whole-bar spacer; retain only intentional content spacing. Test last-item visibility and scroll reachability.
- Inspect app host safe-area ownership, then define exactly one owner for bottom system insets and lateral safe-area content padding. Keep the background full window width even when a display cutout requires lateral padding of destination controls; the central assembly remains at W/2. With a banner outside Scaffold, verify both the banner and body remain above the navigation area. Test gesture and three-button navigation, portrait/landscape, split-screen and resize.
- Preview the real integrated assembly, including the circle, using deterministic banner/no-banner slots rather than live ads. Existing phone/tablet preview profiles (1080x2520 at 420dpi; 1200x2000 at 240dpi) are fixtures, not proof of the devices' active density. Add width-controlled 360dp baseline and resizable-window cases, light/dark and selected states.
- Load `strings` and `tapguard` for touched controls. Replace touched hardcoded descriptions (`home`, `library`, `bookmarks`, `favorite`) with owned localized resources or an accessible parent label; preserve EN/PT/ES/DE coverage. Add stable test tags and accessible roles.
- Audit existing activation guards before changing behavior. Navigation/filter activations use the appropriate short synchronous bounce guard. The add-folder flow needs one lifecycle-bound guard shared across launch/result/cancel/error, not a timer or a second widget-local flag. If absent, include the minimal `HomeViewModel`/intent/effect and test updates required by the skill; inspect their file sizes and decompose by responsibility if an edited file exceeds 600 lines. Every cancellation/error must release the guard without leaving the button disabled.
- Preserve existing log coverage; any added action-guard logs use the `logging` skill, survive release at the appropriate level and do not disclose sensitive release data. Do not add per-frame geometry logs or perform an unrelated logging cleanup.
- Extend `HomeViewModelTest.kt` only if action lifecycle changes are needed. Add `HomeScreenTest.kt` for actual host integration with deterministic state/paging and no network/Hilt requirement. Capture bounds via real semantics/layout nodes; raster-capture the component to check the curve and gap, since bounds alone do not detect a deformed Path.
- Completion: runtime/preview assembly parity, five usable non-overlapping controls, one activation per deliberate action, correct final-item/snackbar layout, and unchanged navigation/import/ad behavior.

## T5 - Documentation And Acceptance Evidence

Recommended: Claude 5.0 Haiku · Think ON. Record the contract and test evidence already established, without inventing implementation facts.

Fallback: Gemini 3.8 Flash High. Same mechanical tier from another provider. Fallback notes: a live plan is not a valid dependency of a tracked KI.

- No Home geometry KI exists in the current knowledge index. When code lands, create the focused present-tense `conductor/knowledge/KI-06-HOME-BOTTOM-BAR.md`, register it, and document actual files, geometry, inset ownership, tests and known supported-window limits. Load `ki-sync` and `KI-AUTHORING.md`; verify KI-06 is still free at execution time.
- Update `conductor/knowledge/TEST_COVERAGE.md` with real coverage and commands; never report previews or newly written but unexecuted tests as passing tests.
- Append one truthful fix entry to `CHANGELOG.md` under Unreleased. The planning entry is not evidence that the fix shipped.
- Record normalized before/after renders, device/window dp, density, fontScale, banner state and navigation mode in repository-owned evidence if captures are available. Load `reference-docs`, `agent-io` and `secrets` before retaining captured material; sanitize user comic/folder/ad/account details.
- Keep T6 and backlog item #10 open until validation finishes. After successful T6, close the owning backlog entry, update the plan task index/status and archive this same plan; do not leave an implemented item open or create a sibling plan. Preserve #7 for remaining screens.
- Completion: documentation matches implemented behavior and lists unverified hardware cases honestly; final closure still depends on T6.

## Acceptance Checklist

- [ ] At W=360dp the visible body is 56dp high, excludes FAB protrusion/insets/ads, and matches the transcribed reference silhouette.
- [ ] Background left/right edges coincide with the full app-window edges at every width, including tablet, landscape and asymmetric lateral-inset cases; no margin, safe-area shrink or max-width container creates side gaps.
- [ ] At 320/411/600/800dp, normalized body, action, path and protrusion match the 360 baseline within one physical pixel of layout rounding; action stays circular and centered.
- [ ] Two windows with equal full W but different heights produce identical bar geometry; resizing recomputes from current constraints without stale remembered measurements. The circle, cutout and clearance always share one uniform scale.
- [ ] Changing density alone preserves dp geometry; fontScale changes label accessibility, not the cutout or circle.
- [ ] Raster checks detect the original anisotropic cutout and excessive crescent; tests do not only compare a new helper to itself. Sample stable fill/background regions rather than brittle antialiased edges.
- [ ] Action lower edge and notch clearance are consistent at all widths. Shadows are not mistaken for the geometric boundary, and no seams appear between former side/center segments.
- [ ] Banners absent, present at two deterministic heights, loading and resized do not move the FAB relative to the notch or change the body ratio.
- [ ] Bottom and lateral insets, gesture/three-button navigation, rotation, landscape and split-screen do not overlap controls or consume padding twice.
- [ ] All five controls have valid, non-overlapping touch targets, correct semantics and selected state; EN/PT/ES/DE and fontScale 1.0/1.3/2.0 remain usable.
- [ ] Fast repeat activation does not launch duplicate navigation/pickers/imports; folder selection, cancel and failure restore a usable control. Existing intent mappings remain intact.
- [ ] The last list/grid item and snackbar remain visible; loading, empty, populated, scanning and minimized scan-progress states behave as before.
- [ ] Production and preview render the same bottom component. On-device comparisons include Moto G100 and the user's tablet when available; emulated profiles are labeled as substitutes, not claimed as hardware verification.
- [x] Every edited/new hand-maintained implementation file is at most 600 physical lines after formatting, with responsibility-based boundaries and no suppressions hiding defects.

Unticked items lack full evidence. Tests cover part of them: the body height at 320, 360, 411, 600 and 800dp, unchanged by window height and density; a 52dp square action at 360dp; one integrated action in the preview host; the add-folder guard ignoring a second claim. Not verified: the silhouette against the reference, the edge-to-edge background, tablet, split-screen, landscape and rotation, gesture and three-button insets, banner states, fontScale, the last list item and snackbar, and raster checks of the cutout.

## Dependencies, Risks And Execution Gates

- Existing Compose, Material3, Paging and instrumented test dependencies suffice for the proposed approach. Do not add adaptive-navigation libraries or rewrite Nav3 navigation for a shape correction.
- The proportional geometry contract is explicit; only fine raster calibration remains approximate. A definitive pixel-perfect match needs an original asset or visual approval of the calibrated reference, not guesses about screenshot physical density.
- Exact same silhouette and unconstrained accessibility text cannot be guaranteed for arbitrarily narrow windows. Test the stated matrix, keep visual proportions and accessible hit targets separate, and report any unsupported width/fontScale combination rather than silently clipping it.
- The mandatory split of `HomeScreen.kt` is the largest mechanical change; the separate extraction task and unchanged state/effect tests mitigate regression risk. Action-guard changes are conditional on actual missing coverage/guards, not permission for a general ViewModel rewrite.
- Each implementation task requires execution authorization; follow the repository's task-stop discipline. Build/commit permission is separate. No commit, staging, build or deployment is authorized by this document.
- For each bug-fix slice, include its pinning tests and affected KI/coverage/changelog sync in that same implementation turn. T5 consolidates evidence; it is not permission to postpone required per-slice synchronization.
- If test tools/hardware are unavailable, mark the corresponding validation blocked. Do not close the plan as fully verified. Unexpected unrelated worktree changes remain untouched.

## T6 - Final Build Validation

Recommended: Claude Sonnet 5.5 · Think ON · Effort Extra High. Ordered verification against a written contract, fixing in-scope root causes.

Fallback: Gemini 3.2 Pro High. Same T2 tier from another provider. Fallback notes: never weaken assertions, update golden images automatically, add suppressions, or revert the user's Gradle changes to obtain green results.

This is the last implementation step. Obtain explicit build/test authorization in the executing turn. Run these commands in order, fixing every fixable project warning/error before the next command and reporting pass/fail plus duration after each:

1. `./gradlew lint` - fix project-code warnings at their root, including recommended deprecation replacements; no new suppressions.
2. `./gradlew test` - all existing and new unit tests must pass; retain exact-defect assertions.
3. `./gradlew connectedDebugAndroidTest` - only when a device or emulator is connected; include the new component/screen tests and report device-specific failures. If unavailable, explicitly mark instrumented acceptance pending. Keep the phone unlocked, or Compose tests fail with "No compose hierarchies found". Over Wi-Fi adb the task can fail with every test passed (backlog #12): prefer USB, and read the JUnit XML and HTML results rather than the exit code. Caution: the root task also tests `:app` under the installed application id and uninstalls it afterwards, erasing that device's library and reading progress. On a device holding data worth keeping, exclude it with `-x :app:connectedDebugAndroidTest`, build with `:app:assembleDebug :app:assembleDebugAndroidTest`, install both APKs with `adb install -r` and run the test with `am instrument`.
4. `./gradlew assembleDebug` - debug build must complete without project compilation errors/warnings hidden by suppressions.

Every executed command must finish with `BUILD SUCCESSFUL`; the one exception is a connected run that is green by its XML under backlog #12, which the evidence names. Report external-tool warnings separately, document anything genuinely blocked, and provide the final changed-file list, test results, visual evidence status and remaining limitations. Apply the already-specified T5 status/backlog/archive updates only after this final gate succeeds; no additional implementation task follows this one.

Execution evidence (2026-12-16), on the Moto G100 over Wi-Fi adb:

- `lint`: successful, no errors. 20 project-code warnings fixed at their root. 50 dependency-version notices are reported, not upgraded.
- 13 project-code warnings remain: 8 `UnusedResources` are a false positive (`app` overrides the ad IDs that `core` reads), 1 `LogNotTimber` is the release log tree writing to the platform on purpose, and 3 `PluralsCandidate` plus 1 `FrequentlyChangingValue` are deferred to backlog #13.
- `test`: 225 passed.
- `connectedDebugAndroidTest`, library modules: 25 of 25 passed by XML while the task ended `BUILD FAILED` (backlog #12). `:feature-viewer` re-run after its gesture test moved to the v2 Compose rule: 4 passed.
- `:app`: installed with `adb install -r` and run with `am instrument`: 1 passed. The installed app and its data were kept.
- `assembleDebug`, `detekt` and `ktlintCheck`: successful.
- `HomePreviewContent.kt` was over the 600-line target. Its previews now live in `HomeScreenPreviews.kt`; after the split `:feature-home` passed lint, ktlint, its 47 unit tests and its 7 instrumented tests.
