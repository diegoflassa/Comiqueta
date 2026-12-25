package dev.diegoflassa.comiqueta.core.data.archive

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** Pins the one downsampling rule: never below the target, and the viewer's width-only form. */
class PageSamplingTest {

    @Test
    fun `a page no larger than its target is decoded whole`() {
        assertThat(PageSampling.inSampleSize(300, 450, 300, 450)).isEqualTo(1)
        assertThat(PageSampling.inSampleSize(200, 4000, 300)).isEqualTo(1)
    }

    @Test
    fun `the thumbnail rule halves while both sides stay at or above the target`() {
        // 2400x3600 -> /4 = 600x900, /8 would be 300x450: still at the target, so 8.
        assertThat(PageSampling.inSampleSize(2400, 3600, 300, 450)).isEqualTo(8)
        // A wide page stops on its height.
        assertThat(PageSampling.inSampleSize(4000, 1000, 300, 450)).isEqualTo(2)
    }

    @Test
    fun `the viewer's rule looks at the width only`() {
        assertThat(PageSampling.inSampleSize(2400, 100, 300)).isEqualTo(8)
        assertThat(PageSampling.inSampleSize(2399, 100, 300)).isEqualTo(4)
    }

    @Test
    fun `a page Android would refuse to draw is sampled until it fits, and no other is`() {
        assertThat(PageSampling.withinPixelLimit(4000, 6000)).isEqualTo(1)
        assertThat(PageSampling.withinPixelLimit(4000, 6001)).isEqualTo(2)
        assertThat(PageSampling.withinPixelLimit(20_000, 30_000)).isEqualTo(8)
        // The sample already asked for is kept when it is enough
        assertThat(PageSampling.withinPixelLimit(4000, 6001, sample = 4)).isEqualTo(4)
        // A size whose product passes an Int
        assertThat(PageSampling.withinPixelLimit(60_000, 60_000)).isEqualTo(16)
    }

    @Test
    fun `a scan larger than two screens is kept across two, and a smaller page as it is`() {
        // 4000 -> 2160, on a screen 1080 wide: 28 MB instead of 96
        assertThat(PageSampling.imageSize(4000, 6000, screenWidth = 1080)).isEqualTo(size(1, 4000, 2160))
        assertThat(PageSampling.imageSize(9000, 13_500, screenWidth = 1080)).isEqualTo(size(4, 2250, 2250))
        assertThat(PageSampling.imageSize(1988, 3056, screenWidth = 1080)).isEqualTo(size(1, 1988, 1988))
        // Scaling for less than a tenth would only blur it
        assertThat(PageSampling.imageSize(2300, 3500, screenWidth = 1080)).isEqualTo(size(1, 2300, 2300))
    }

    @Test
    fun `a spread and a webtoon's strip are measured by their shorter side`() {
        assertThat(PageSampling.imageSize(6000, 4000, screenWidth = 1080)).isEqualTo(size(1, 6000, 3240))
        assertThat(PageSampling.imageSize(800, 12_000, screenWidth = 1080)).isEqualTo(size(1, 800, 800))
    }

    @Test
    fun `a page is still never larger than Android can draw`() {
        // On a tablet two screens of this strip would be 51 million pixels
        val strip = PageSampling.imageSize(3200, 16_000, screenWidth = 1600)

        assertThat(strip).isEqualTo(size(2, 1600, 1600))
    }

    @Test
    fun `a thumbnail is as wide as asked, never wider than its page`() {
        assertThat(PageSampling.imageSize(1988, 3056, screenWidth = 1080, targetWidth = 200)).isEqualTo(size(8, 248, 200))
        assertThat(PageSampling.imageSize(150, 200, screenWidth = 1080, targetWidth = 200)).isEqualTo(size(1, 150, 150))
        assertThat(PageSampling.imageSize(1988, 3056, screenWidth = 1080, targetWidth = 0)).isEqualTo(size(1, 1988, 1988))
    }

    @Test
    fun `bytes that are no image ask for nothing`() {
        assertThat(PageSampling.imageSize(-1, -1, screenWidth = 1080, targetWidth = 200)).isEqualTo(size(1, -1, -1))
    }

    private fun size(sample: Int, sampledWidth: Int, width: Int) = PageSampling.ImageSize(sample, sampledWidth, width)

    @Test
    fun `a PDF page to read is drawn across two screens, not at its size in points`() {
        assertThat(PageSampling.pdfPageSize(600, 800, screenWidth = 1080)).isEqualTo(2160 to 2880)
        // Larger than that already
        assertThat(PageSampling.pdfPageSize(3000, 2000, screenWidth = 1080)).isEqualTo(3000 to 2000)
    }

    @Test
    fun `a PDF page never passes the pixel limit`() {
        listOf(600 to 20_000, 14_400 to 14_400, 600 to 800).forEach { (width, height) ->
            val (w, h) = PageSampling.pdfPageSize(width, height, screenWidth = 2560)
            assertThat(w.toLong() * h).isAtMost(PageSampling.MAX_PAGE_PIXELS)
            assertThat(w.toDouble() / h).isWithin(0.001).of(width.toDouble() / height)
        }
    }

    @Test
    fun `a target width makes a PDF page smaller and never larger`() {
        assertThat(PageSampling.pdfPageSize(600, 800, screenWidth = 1080, targetWidth = 300)).isEqualTo(300 to 400)
        assertThat(PageSampling.pdfPageSize(200, 400, screenWidth = 1080, targetWidth = 300)).isEqualTo(200 to 400)
    }

    @Test
    fun `a target that is not positive asks for no downsampling instead of looping forever`() {
        assertThat(PageSampling.inSampleSize(2400, 3600, 0)).isEqualTo(1)
        assertThat(PageSampling.inSampleSize(2400, 3600, 300, -1)).isEqualTo(1)
    }
}
