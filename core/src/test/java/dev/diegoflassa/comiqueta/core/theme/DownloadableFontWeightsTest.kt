package dev.diegoflassa.comiqueta.core.theme

import androidx.compose.ui.text.font.FontListFontFamily
import androidx.compose.ui.text.font.FontWeight
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A downloadable family holds only the weights it is asked for. With the regular one alone, every medium title and
 * button label is drawn regular, and only once the font has downloaded.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DownloadableFontWeightsTest {

    @Test
    fun `each family of the typography has a font for every weight the app draws`() {
        val families = with(ComiquetaTypography().typography) {
            listOf(
                displayLarge, displayMedium, displaySmall,
                headlineLarge, headlineMedium, headlineSmall,
                titleLarge, titleMedium, titleSmall,
                bodyLarge, bodyMedium, bodySmall,
                labelLarge, labelMedium, labelSmall,
            )
        }.map { it.fontFamily }.distinct()

        families.forEach { family ->
            assertThat((family as FontListFontFamily).fonts.map { it.weight })
                .containsAtLeast(FontWeight.Normal, FontWeight.Medium, FontWeight.Bold)
        }
    }
}
