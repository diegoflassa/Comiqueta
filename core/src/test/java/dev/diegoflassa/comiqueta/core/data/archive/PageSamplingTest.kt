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
    fun `a target that is not positive asks for no downsampling instead of looping forever`() {
        assertThat(PageSampling.inSampleSize(2400, 3600, 0)).isEqualTo(1)
        assertThat(PageSampling.inSampleSize(2400, 3600, 300, -1)).isEqualTo(1)
    }
}
