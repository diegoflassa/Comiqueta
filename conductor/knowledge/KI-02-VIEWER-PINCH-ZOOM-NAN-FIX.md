# KI-02: Viewer Pinch-to-Zoom NaN State Corruption Fix

[CLAUDE.md](../../CLAUDE.md)

**Files:**
- `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/PageTransform.kt` - the guards (parts 1-3)
- `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/components/ZoomablePage.kt` - the gesture handler that applies them
- `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/ViewerViewModel.kt`
- `feature-viewer/src/main/java/dev/diegoflassa/comiqueta/viewer/ui/anim/pageFlip/` (all gesture files)

**Problem:** After pinch-to-zoom gesture and returning to normal zoom level, the displayed page changes to the wrong page, and navigation (swipe left/right, tap navigation) becomes completely broken. The UI showed NaN offsets and zoom scale stuck above 1.0x.

**Root Cause:** IEEE 754 floating-point arithmetic vulnerability in centroid-based offset calculation.

When the user lifts fingers during a pinch-out gesture (not simultaneously), the `pressedCount` variable drops below 2 before reaching zero. On these intermediate frames:
1. `calculateCentroid(useCurrent = true)` returns `Offset.Unspecified` (NaN coordinates) because fewer than 2 fingers are pressed
2. The offset pivot adjustment formula executes: `itemOffsetX - (centroid.x - itemOffsetX) * (itemScale / oldLocalItemScale - 1)`
3. With `centroid.x = NaN` and scale delta ≈ 0, this evaluates as: `itemOffsetX - NaN * 0`
4. In IEEE 754, `NaN * 0 = NaN`, so the result becomes `itemOffsetX - NaN = NaN`
5. All subsequent offset calculations propagate the NaN value, poisoning the zoom state permanently

The NaN state remains even after the gesture completes because:
- Scale becomes stuck at ~1.2x (never reaches 1.0f due to NaN math)
- Condition `globalZoomScale > 1.01f` remains true, keeping `globalIsPinchZoomActive = true`
- This disables all page navigation gestures (drag and tap)
- No recovery mechanism existed to escape this corrupted state

**Fix:** Three-part mitigation strategy.

### Part 1: Centroid Guard (`PageTransform.afterFrame`)
The pivot adjustment uses the centroid only when at least 2 fingers are pressed, and only when both of its coordinates are numbers:

```kotlin
if (pressedCount >= 2 && !centroid.x.isNaN() && !centroid.y.isNaN()) {
    val scaleDelta = newScale / scale - 1
    x -= (centroid.x - x) * scaleDelta
    y -= (centroid.y - y) * scaleDelta
}
```

This prevents the centroid from ever being used when `pressedCount < 2`, eliminating the source of NaN values.

### Part 2: Pinch End NaN Recovery (`PageTransform.settled`)
On the frame where no finger is pressed (`pressedCount == 0`), `ZoomablePage` replaces the transform with `settled()`, which cleans up a NaN state in addition to the scale threshold snapping, and then releases the navigation lock:

```kotlin
fun settled(): PageTransform =
    if (scale <= SNAP_TO_FIT_SCALE || offsetX.isNaN() || offsetY.isNaN()) PageTransform() else this
```

This serves as a safety net to recover from any NaN state that somehow propagates despite the centroid guard.

### Part 3: Increased Snap Threshold
The zoom-to-1.0 snap threshold, `SNAP_TO_FIT_SCALE`, is `1.05f` (it was `1.01f`), allowing the state machine to recover from slightly zoomed states that might otherwise remain stuck.

### Regression test
`PageTransformTest` (JVM, `feature-viewer/src/test/.../viewer/ui/components/`) pins all three parts: a pinch whose centroid has a NaN coordinate keeps the offsets, one finger never reads the centroid (an infinite one included), a release with a NaN offset or at or below the snap scale drops the page back to fit, and one above it keeps the zoom.

### Additional: UI & Log Hygiene
- Loading indicators use `CircularProgressIndicator(color = Color.White)` for visibility during dark comic pages (`ViewerScreen`'s loading state and `ZoomablePage`'s page placeholder)
- No `[PageNavFix]` debug logging statements remain in ViewerViewModel.kt or any pageFlip gesture files

**Technical Explanation:**
This fix is rooted in understanding IEEE 754 floating-point semantics:
- `NaN` is contagious: any arithmetic operation with `NaN` produces `NaN` (except for some special cases like `NaN * 0`)
- However, `NaN * 0` specifically evaluates to `NaN`, not `0`
- This is the root of the poisoning: multiplying a non-zero offset by a near-zero scale delta still produces NaN when the offset is NaN

By guarding the centroid-dependent calculation and explicitly checking for NaN before execution, we eliminate the condition under which NaN can be introduced into the offset state.

**Impact:**
- Navigation is now reliably restored after pinch-to-zoom gestures complete
- Zoom state is properly reset when the gesture ends
- Recovery mechanism prevents permanent corruption even if edge cases occur
- Loading indicators now visible on dark pages

**Last verified:** 2026-12-10
