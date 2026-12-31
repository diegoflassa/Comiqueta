package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * The two schemes: each role's colour, and that whatever is drawn on whatever reads in either of them.
 *
 * The roles are read from `ColorScheme` itself, so a role that is not listed here fails: none keeps the library's own
 * colour. The placeholders these replaced were pure red, green and blue, and the helpers that hid them asked which
 * scheme was in use instead of naming a role.
 */
class ComiquetaColorSchemeContrastTest {

    private val schemes = mapOf("light" to comiquetaLightColorScheme, "dark" to comiquetaDarkColorScheme)

    @Test
    fun `every role of the light scheme has its colour, none the library's`() {
        assertThat(roles(comiquetaLightColorScheme)).containsExactlyEntriesIn(ROLES.mapValues { rgb(it.value.first) })
    }

    @Test
    fun `every role of the dark scheme has its colour, none the library's`() {
        assertThat(roles(comiquetaDarkColorScheme)).containsExactlyEntriesIn(ROLES.mapValues { rgb(it.value.second) })
    }

    @Test
    fun `each colour's own content reads on it`() {
        schemes.forEach { (name, scheme) ->
            with(scheme) {
                mapOf(
                    "background" to (onBackground to background),
                    "surface" to (onSurface to surface),
                    "surface variant" to (onSurfaceVariant to surfaceVariant),
                    "primary" to (onPrimary to primary),
                    "primary container" to (onPrimaryContainer to primaryContainer),
                    "secondary" to (onSecondary to secondary),
                    "secondary container, the scan banner" to (onSecondaryContainer to secondaryContainer),
                    "the scan banner's button" to (primary to secondaryContainer),
                    "tertiary" to (onTertiary to tertiary),
                    "tertiary container" to (onTertiaryContainer to tertiaryContainer),
                    "error" to (onError to error),
                    "error container" to (onErrorContainer to errorContainer),
                    "snackbar" to (inverseOnSurface to inverseSurface),
                    "snackbar action" to (inversePrimary to inverseSurface),
                ).forEach { (what, pair) ->
                    assertWithMessage("$name: $what").that(contrastRatio(pair.first, pair.second)).isAtLeast(AA_TEXT)
                }
            }
        }
    }

    @Test
    fun `text reads and an outline shows on every ground`() {
        schemes.forEach { (name, scheme) ->
            grounds(scheme).forEach { (ground, color) -> assertReadsOn("$name: $ground", color, scheme) }
        }
    }

    private fun assertReadsOn(where: String, ground: Color, scheme: ColorScheme) {
        with(scheme) {
            mapOf(
                "onSurface" to onSurface,
                "onSurfaceVariant" to onSurfaceVariant,
                "primary" to primary,
                "secondary" to secondary,
                "tertiary" to tertiary,
                "error" to error,
            ).forEach { (role, text) ->
                assertWithMessage("$where, $role").that(contrastRatio(text, ground)).isAtLeast(AA_TEXT)
            }
            assertWithMessage("$where, outline").that(contrastRatio(outline, ground)).isAtLeast(AA_CONTROL)
        }
    }

    @Test
    fun `the light page is lighter than its text and the dark page darker`() {
        with(comiquetaLightColorScheme) { assertThat(background.luminance()).isGreaterThan(onBackground.luminance()) }
        with(comiquetaDarkColorScheme) { assertThat(background.luminance()).isLessThan(onBackground.luminance()) }
    }

    /** Everything text is drawn on: the page, the surfaces, the cards and bars. */
    private fun grounds(scheme: ColorScheme): Map<String, Color> = with(scheme) {
        mapOf(
            "background" to background,
            "surface" to surface,
            "surfaceVariant" to surfaceVariant,
            "surfaceContainerLowest" to surfaceContainerLowest,
            "surfaceContainerLow" to surfaceContainerLow,
            "surfaceContainer" to surfaceContainer,
            "surfaceContainerHigh" to surfaceContainerHigh,
            "surfaceContainerHighest" to surfaceContainerHighest,
        )
    }

    /** Every colour of [scheme] by its role. A `Color` getter returns its bits as a long, under a mangled name. */
    private fun roles(scheme: ColorScheme): Map<String, Color> = ColorScheme::class.java.methods
        .filter { it.name.startsWith("get") && it.parameterCount == 0 && it.returnType == Long::class.javaPrimitiveType }
        .associate { getter ->
            val role = getter.name.removePrefix("get").substringBefore('-').replaceFirstChar(Char::lowercaseChar)
            role to Color((getter.invoke(scheme) as Long).toULong())
        }

    private fun rgb(value: Int): Color = Color(OPAQUE or value)

    private companion object {
        const val OPAQUE = 0xFF000000.toInt()

        /** Role to its light and its dark colour. */
        val ROLES = mapOf(
            "background" to (0xF7F5F4 to 0x121111),
            "onBackground" to (0x1C1B1B to 0xF4F0EF),
            "surface" to (0xFCF8F8 to 0x181717),
            "onSurface" to (0x1C1B1B to 0xF4F0EF),
            "surfaceDim" to (0xE0DCDB to 0x121111),
            "surfaceBright" to (0xFCF8F8 to 0x383536),
            "surfaceContainerLowest" to (0xFFFFFF to 0x0E0D0D),
            "surfaceContainerLow" to (0xF4F0EF to 0x1D1B1C),
            "surfaceContainer" to (0xEFECEB to 0x231F20),
            "surfaceContainerHigh" to (0xE8E4E3 to 0x2D2A2B),
            "surfaceContainerHighest" to (0xE0DCDB to 0x383536),
            "surfaceVariant" to (0xEAE6E5 to 0x2B2829),
            "onSurfaceVariant" to (0x494646 to 0xC9C5C4),
            "surfaceTint" to (0x231F20 to 0xE8E4E3),
            "primary" to (0x231F20 to 0xE8E4E3),
            "onPrimary" to (0xFFFFFF to 0x1C1B1B),
            "primaryContainer" to (0xE4E0DF to 0x383536),
            "onPrimaryContainer" to (0x1C1B1B to 0xF4F0EF),
            "secondary" to (0x524F4F to 0xCBC7C6),
            "onSecondary" to (0xFFFFFF to 0x231F20),
            "secondaryContainer" to (0xE3E0DF to 0x333031),
            "onSecondaryContainer" to (0x1C1B1B to 0xF4F0EF),
            "tertiary" to (0x1B6B3A to 0x7AD896),
            "onTertiary" to (0xFFFFFF to 0x00391B),
            "tertiaryContainer" to (0xB8F3C8 to 0x00522A),
            "onTertiaryContainer" to (0x00210E to 0xA6F5BC),
            "error" to (0xBA1A1A to 0xFFB4AB),
            "onError" to (0xFFFFFF to 0x690005),
            "errorContainer" to (0xFFDAD6 to 0x93000A),
            "onErrorContainer" to (0x93000A to 0xFFDAD6),
            "outline" to (0x6E6B6B to 0x959090),
            "outlineVariant" to (0xC8C4C3 to 0x484546),
            "scrim" to (0x000000 to 0x000000),
            "inverseSurface" to (0x313030 to 0xE5E2E1),
            "inverseOnSurface" to (0xF4F0EF to 0x313030),
            "inversePrimary" to (0xC8C6C5 to 0x5F5E5E),
            // The fixed roles are the same in both schemes, as their name says
            "primaryFixed" to (0xE4E0DF to 0xE4E0DF),
            "primaryFixedDim" to (0xC8C6C5 to 0xC8C6C5),
            "onPrimaryFixed" to (0x1C1B1B to 0x1C1B1B),
            "onPrimaryFixedVariant" to (0x494646 to 0x494646),
            "secondaryFixed" to (0xE3E0DF to 0xE3E0DF),
            "secondaryFixedDim" to (0xCBC7C6 to 0xCBC7C6),
            "onSecondaryFixed" to (0x1C1B1B to 0x1C1B1B),
            "onSecondaryFixedVariant" to (0x494646 to 0x494646),
            "tertiaryFixed" to (0xA6F5BC to 0xA6F5BC),
            "tertiaryFixedDim" to (0x7AD896 to 0x7AD896),
            "onTertiaryFixed" to (0x00210E to 0x00210E),
            "onTertiaryFixedVariant" to (0x00522A to 0x00522A),
        )
    }
}
