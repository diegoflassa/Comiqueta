# KI-01: Viewer Pinch-to-Zoom & Pan
[CLAUDE.md](../../CLAUDE.md)

**Files:**
- `feature-viewer/.../viewer/ui/components/ZoomablePage.kt` - one item of the paged reader: what it draws
- `feature-viewer/.../viewer/ui/components/PageArtwork.kt` - the artwork it draws, and what stands in while it loads
- `feature-viewer/.../viewer/ui/components/PageZoom.kt` - the item's zoom state and its gesture handler
- `feature-viewer/.../viewer/ui/components/PageTransform.kt` - the arithmetic, pure
- `feature-viewer/.../viewer/ui/ViewerScreen.kt` - decides the navigation lock
- `feature-viewer/.../viewer/ui/components/CurlPages.kt` - applies it to the page curl

## Gesture contract

Each item of the paged reader - a page, or a spread in double-page mode - is a `ZoomablePage`. Only the current one handles gestures, inside the one `awaitPointerEventScope` loop of `PageZoom.kt`. Its state is a `PageTransform` (`scale` 1f-5f, `offsetX/Y`), reported to the ViewModel via `UpdateZoom` so the zoom survives a page turn: an item that becomes current again is restored from it when the kept scale is above `ZOOMED_IN_SCALE` (1.01f), and one that stops being current drops back to fit. A change of page layout puts the page back at fit (KI-08 rule 7).

- **Who takes a frame** (`PageTransform.handlesFrame`): two fingers always; one finger only while the page is zoomed in, or while a gesture the handler already owns goes on. At fit a single finger falls through unconsumed, so the page curl turns the page.
- **Pinch (2 fingers):** `calculateZoom()` scales about the touch centroid, clamped to 1f-5f; `calculatePan()` moves the page.
- **Pan (1 finger, zoomed in):** `calculatePan()` moves the page. A zoom the event reports is ignored.
- **Border clamp:** the page is fitted inside the viewport the way `ContentScale.Fit` draws it - a spread as both pages side by side at the first page's height (`spreadAspectRatio`), with the hinge between them in a window folded like a book (`ratioAcrossGap`) - and a spread with only one half's art is fitted by that half, as wide as two (KI-07 rule 15); the offsets are coerced to `±maxTranslate`, where `maxTranslateX = max(fittedWidth × scale - viewportWidth, 0) / 2` (same for Y). The page never pans past its own edges, an axis that still fits once scaled stays centred, and at fit both offsets are 0.
- **Nav lock:** `ReaderPages` (`ReaderLayout.kt`) decides, and `CurlPages` disables the page curl's drag and tap navigation while `zoomScale > ZOOMED_IN_SCALE || isTransformGestureInProgress`. `isTransformGestureInProgress` follows `ZoomablePage`'s `onGestureOwnershipChange`: set on the first frame the handler takes, cleared when every finger is up or the handler stops. Every frame the handler takes is consumed, so the curl's detector cancels instead of reading a swipe.

```kotlin
val pressedCount = changes.count { it.pressed }
if (pressedCount == 0) { transform = transform.settled(); /* release ownership */ continue }
if (!transform.handlesFrame(pressedCount, owningGesture)) continue   // one finger at fit: the curl's
transform = transform.afterFrame(pressedCount, event.calculateZoom(), event.calculatePan(),
    event.calculateCentroid(useCurrent = true), viewport, contentAspectRatio)
changes.forEach { it.consume() }
```

## Pinch lifecycle fix (regression guard)

**Problem:** After unpinch back to 1.0x, residual finger movement triggered page drag → unintended page turn + navigation lock.

**Root cause:** the navigation lock was derived from scale alone (`> 1.01f`), so it turned off while fingers were still on screen.

**Fix:** the lock follows the gesture, not the scale. The handler owns a gesture from the first frame it takes until every finger is up, whatever the scale meanwhile - `handlesFrame` keeps a single finger while `owningGesture` is set - and `isTransformGestureInProgress` follows that ownership.

**Pinned by:** `PageTransformTest` (JVM: who takes a frame - including a gesture zoomed back to fit keeping its fingers - the clamp and the centroid) and the device suite `ViewerZoomPanGestureTest` (two fingers zoom, one finger turns the page at 1x, one finger pans once zoomed).

See [KI-02](KI-02-VIEWER-PINCH-ZOOM-NAN-FIX.md) for the NaN-offset corruption guard on the same handler.

**Last verified:** 2026-12-31
