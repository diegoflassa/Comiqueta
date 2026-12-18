package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * The scan banner is the one thing drawn on `secondaryContainer`: its text and icon in `onSecondaryContainer`, its OK
 * button and its progress in `primary`. Both pairs have to read at WCAG AA's 4.5:1 in either scheme. The placeholders
 * this replaced, green on red, read at 2.9:1 for the text, and the light scheme's grey button at 2.1:1.
 *
 * Whatever is drawn on `primary` - the add-folder button's plus sign, a button's label, a switch's thumb - takes
 * `onPrimary`, so that pair has to read as well. In the light scheme it was white on grey, 1.9:1.
 */
class ComiquetaColorSchemeContrastTest {

    private fun contrast(a: Color, b: Color): Double {
        val lighter = maxOf(a.luminance(), b.luminance()).toDouble()
        val darker = minOf(a.luminance(), b.luminance()).toDouble()
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertBannerReads(name: String, scheme: ColorScheme) {
        assertWithMessage("$name: the banner's text on its container")
            .that(contrast(scheme.onSecondaryContainer, scheme.secondaryContainer)).isAtLeast(AA_TEXT)
        assertWithMessage("$name: the banner's OK button on its container")
            .that(contrast(scheme.primary, scheme.secondaryContainer)).isAtLeast(AA_TEXT)
    }

    private fun assertPrimaryContentReads(name: String, scheme: ColorScheme) {
        assertWithMessage("$name: what is drawn on the primary colour")
            .that(contrast(scheme.onPrimary, scheme.primary)).isAtLeast(AA_TEXT)
    }

    @Test
    fun `the scan banner reads in the light scheme`() = assertBannerReads("light", comiquetaLightColorScheme)

    @Test
    fun `the scan banner reads in the dark scheme`() = assertBannerReads("dark", comiquetaDarkColorScheme)

    @Test
    fun `what is drawn on the primary colour reads in the light scheme`() =
        assertPrimaryContentReads("light", comiquetaLightColorScheme)

    @Test
    fun `what is drawn on the primary colour reads in the dark scheme`() =
        assertPrimaryContentReads("dark", comiquetaDarkColorScheme)

    private companion object {
        const val AA_TEXT = 4.5
    }
}
