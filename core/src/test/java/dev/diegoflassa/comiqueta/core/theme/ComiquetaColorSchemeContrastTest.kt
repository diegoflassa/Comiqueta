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
 *
 * Fourteen more roles were pure red, green or blue. Text is held to 4.5:1 on the ground it is drawn on, and `outline` -
 * the ring and thumb of a switch that is off, a text field's border - to the 3:1 WCAG asks of a control's edge.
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

    @Test
    fun `no role is a placeholder in either scheme`() {
        schemes.forEach { (name, scheme) ->
            roles(scheme).forEach { (role, color) ->
                assertWithMessage("$name: $role").that(color).isNotIn(listOf(Color.Red, Color.Green, Color.Blue))
            }
        }
    }

    @Test
    fun `each colour's own content reads on it`() {
        schemes.forEach { (name, scheme) ->
            listOf(
                Triple("secondary", scheme.onSecondary, scheme.secondary),
                Triple("tertiary container", scheme.onTertiaryContainer, scheme.tertiaryContainer),
                Triple("inverse surface", scheme.inverseOnSurface, scheme.inverseSurface),
                Triple("an action on the inverse surface", scheme.inversePrimary, scheme.inverseSurface),
            ).forEach { (what, content, ground) ->
                assertWithMessage("$name: $what").that(contrast(content, ground)).isAtLeast(AA_TEXT)
            }
        }
    }

    @Test
    fun `text reads on every surface tone, the dialogs' among them`() {
        schemes.forEach { (name, scheme) ->
            mapOf(
                "dim" to scheme.surfaceDim,
                "bright" to scheme.surfaceBright,
                "container lowest" to scheme.surfaceContainerLowest,
                "container low" to scheme.surfaceContainerLow,
                "container" to scheme.surfaceContainer,
                "container high, a dialog" to scheme.surfaceContainerHigh,
            ).forEach { (tone, ground) ->
                assertWithMessage("$name: $tone").that(contrast(scheme.onSurface, ground)).isAtLeast(AA_TEXT)
            }
        }
    }

    @Test
    fun `an outline shows on a switch's track, a dialog and the page`() {
        schemes.forEach { (name, scheme) ->
            mapOf(
                "a switch's track" to scheme.surfaceContainerHighest,
                "a dialog" to scheme.surfaceContainerHigh,
                "the page" to scheme.background,
            ).forEach { (where, ground) ->
                assertWithMessage("$name: $where").that(contrast(scheme.outline, ground)).isAtLeast(AA_CONTROL)
            }
        }
    }

    private val schemes = mapOf("light" to comiquetaLightColorScheme, "dark" to comiquetaDarkColorScheme)

    private fun roles(scheme: ColorScheme): Map<String, Color> = with(scheme) {
        mapOf(
            "secondary" to secondary,
            "onSecondary" to onSecondary,
            "tertiaryContainer" to tertiaryContainer,
            "onTertiaryContainer" to onTertiaryContainer,
            "outline" to outline,
            "scrim" to scrim,
            "inverseSurface" to inverseSurface,
            "inverseOnSurface" to inverseOnSurface,
            "inversePrimary" to inversePrimary,
            "surfaceDim" to surfaceDim,
            "surfaceBright" to surfaceBright,
            "surfaceContainerLowest" to surfaceContainerLowest,
            "surfaceContainerLow" to surfaceContainerLow,
            "surfaceContainerHigh" to surfaceContainerHigh,
        )
    }

    private companion object {
        const val AA_TEXT = 4.5
        const val AA_CONTROL = 3.0
    }
}
