package dev.diegoflassa.comiqueta.viewer.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Pins the paged reader's pinch-zoom and pan arithmetic (KI-01) and the NaN guards KI-02 added to it, which until
 * this moved out of `ViewerScreen` only a device could reach.
 *
 * The page is 1000 x 2000 px in a 1000 x 1500 px viewport, so it fits at 750 x 1500 and every limit below is exact:
 * at 2x it may move 250 px either way across and 750 px either way down.
 */
class PageTransformTest {

    private val viewport = Size(1000f, 1500f)
    private val pageAspectRatio = spreadAspectRatio(primaryWidth = 1000, primaryHeight = 2000, secondaryWidth = null)

    private fun PageTransform.frame(
        pressedCount: Int,
        zoom: Float = 1f,
        pan: Offset = Offset.Zero,
        centroid: Offset = Offset(500f, 750f),
        contentAspectRatio: Float = pageAspectRatio,
    ) = afterFrame(pressedCount, zoom, pan, centroid, viewport, contentAspectRatio)

    // region KI-02 - a NaN never reaches the offsets

    @Test
    fun `a pinch whose centroid x is not a number keeps the offsets`() {
        val zoomed = PageTransform(scale = 2f, offsetX = 40f, offsetY = -30f)

        val next = zoomed.frame(pressedCount = 2, zoom = 1.5f, centroid = Offset(Float.NaN, 300f))

        assertThat(next).isEqualTo(PageTransform(scale = 3f, offsetX = 40f, offsetY = -30f))
    }

    @Test
    fun `a pinch whose centroid y is not a number keeps the offsets`() {
        val zoomed = PageTransform(scale = 2f, offsetX = 40f, offsetY = -30f)

        val next = zoomed.frame(pressedCount = 2, zoom = 1.5f, centroid = Offset(300f, Float.NaN))

        assertThat(next).isEqualTo(PageTransform(scale = 3f, offsetX = 40f, offsetY = -30f))
    }

    @Test
    fun `with one finger the centroid is never read, whatever it holds`() {
        // An infinite centroid times a scale change of zero is NaN: only the finger count keeps it out.
        val zoomed = PageTransform(scale = 2f, offsetX = 40f, offsetY = -30f)

        val next = zoomed.frame(pressedCount = 1, centroid = Offset(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY))

        assertThat(next).isEqualTo(zoomed)
    }

    @Test
    fun `releasing with an offset that is not a number drops the page back to fit`() {
        assertThat(PageTransform(scale = 3f, offsetX = Float.NaN, offsetY = 10f).settled()).isEqualTo(PageTransform())
        assertThat(PageTransform(scale = 3f, offsetX = 10f, offsetY = Float.NaN).settled()).isEqualTo(PageTransform())
    }

    @Test
    fun `releasing at or below the snap scale drops the page back to fit`() {
        assertThat(PageTransform(scale = 1.04f, offsetX = 12f, offsetY = -8f).settled()).isEqualTo(PageTransform())
        assertThat(PageTransform(scale = SNAP_TO_FIT_SCALE, offsetX = 12f, offsetY = -8f).settled())
            .isEqualTo(PageTransform())
    }

    @Test
    fun `releasing above the snap scale keeps the zoom`() {
        val zoomed = PageTransform(scale = 1.2f, offsetX = 12f, offsetY = -8f)

        assertThat(zoomed.settled()).isEqualTo(zoomed)
    }

    // endregion

    // region The centroid

    @Test
    fun `a pinch zooms about the centroid`() {
        val next = PageTransform().frame(pressedCount = 2, zoom = 2f, centroid = Offset(100f, 50f))

        // Doubling about (100, 50) keeps that point under the fingers: the page moves by as much again.
        assertThat(next).isEqualTo(PageTransform(scale = 2f, offsetX = -100f, offsetY = -50f))
    }

    @Test
    fun `one finger pans without zooming even when the event reports a zoom`() {
        val zoomed = PageTransform(scale = 2f)

        val next = zoomed.frame(pressedCount = 1, zoom = 3f, pan = Offset(-20f, 10f), centroid = Offset(100f, 100f))

        assertThat(next).isEqualTo(PageTransform(scale = 2f, offsetX = -20f, offsetY = 10f))
    }

    // endregion

    // region The clamp

    @Test
    fun `the scale never passes five`() {
        assertThat(PageTransform(scale = 4f).frame(pressedCount = 2, zoom = 2f).scale).isEqualTo(MAX_PAGE_SCALE)
    }

    @Test
    fun `zooming out past fit stops at fit, centred`() {
        val zoomed = PageTransform(scale = 2f, offsetX = 100f, offsetY = 100f)

        assertThat(zoomed.frame(pressedCount = 2, zoom = 0.25f)).isEqualTo(PageTransform())
    }

    @Test
    fun `a pan stops at the edges of the zoomed page`() {
        val next = PageTransform(scale = 2f).frame(pressedCount = 1, pan = Offset(-10_000f, 10_000f))

        assertThat(next).isEqualTo(PageTransform(scale = 2f, offsetX = -250f, offsetY = 750f))
    }

    @Test
    fun `an axis the zoomed page still fits stays centred`() {
        // Two pages side by side fit at 1000 x 1000: at 1.2x the spread is wider than the viewport, not taller.
        val spread = spreadAspectRatio(primaryWidth = 1000, primaryHeight = 2000, secondaryWidth = 1000)

        val next = PageTransform(scale = 1.2f)
            .frame(pressedCount = 1, pan = Offset(50f, 80f), contentAspectRatio = spread)

        assertThat(next.offsetX).isWithin(TOLERANCE).of(50f)
        assertThat(next.offsetY).isEqualTo(0f)
    }

    @Test
    fun `a spread is as wide as both pages at the first page's height`() {
        assertThat(spreadAspectRatio(primaryWidth = 1000, primaryHeight = 1500, secondaryWidth = 800))
            .isWithin(TOLERANCE).of(1.2f)
        assertThat(spreadAspectRatio(primaryWidth = 1000, primaryHeight = 2000, secondaryWidth = null)).isEqualTo(0.5f)
    }

    // endregion

    // region Who takes the frame

    @Test
    fun `one finger at fit falls through to the page curl`() {
        assertThat(PageTransform().handlesFrame(pressedCount = 1, owningGesture = false)).isFalse()
    }

    @Test
    fun `one finger on a zoomed page pans`() {
        assertThat(PageTransform(scale = 2f).handlesFrame(pressedCount = 1, owningGesture = false)).isTrue()
    }

    @Test
    fun `two fingers always transform`() {
        assertThat(PageTransform().handlesFrame(pressedCount = 2, owningGesture = false)).isTrue()
    }

    @Test
    fun `a gesture zoomed back to fit keeps the fingers until they lift`() {
        assertThat(PageTransform().handlesFrame(pressedCount = 1, owningGesture = true)).isTrue()
    }

    // endregion

    // region pages either side of a hinge

    @Test
    fun `pages that touch keep their own proportions`() {
        assertThat(ratioAcrossGap(pagesRatio = 4f / 3f, gap = 0f, viewport = Size(600f, 300f))).isEqualTo(4f / 3f)
    }

    @Test
    fun `where the height limits the pages, the gap only makes the spread wider`() {
        // 400 x 300 px of pages, and 20 px between them
        assertThat(ratioAcrossGap(pagesRatio = 4f / 3f, gap = 20f, viewport = Size(600f, 300f))).isWithin(TOLERANCE).of(420f / 300f)
    }

    @Test
    fun `where the width limits the pages, the spread with its gap is as wide as the window`() {
        // The pages have 580 px of the 600: 435 px tall
        assertThat(ratioAcrossGap(pagesRatio = 4f / 3f, gap = 20f, viewport = Size(600f, 800f))).isWithin(TOLERANCE).of(600f / 435f)
    }

    // endregion

    private companion object {
        const val TOLERANCE = 1e-3f
    }
}
