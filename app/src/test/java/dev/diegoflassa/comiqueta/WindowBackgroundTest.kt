package dev.diegoflassa.comiqueta

import android.app.Application
import android.content.Context
import android.view.ContextThemeWrapper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The window is painted before the first frame of Compose, from XML: it has to be the page colour the theme then draws,
 * or the app flashes another one as it opens.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class WindowBackgroundTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    @Config(qualifiers = "notnight")
    fun `the window behind the first frame is the light page`() = assertWindowIsThePage(darkTheme = false)

    @Test
    @Config(qualifiers = "night")
    fun `the window behind the first frame is the dark page`() = assertWindowIsThePage(darkTheme = true)

    private fun assertWindowIsThePage(darkTheme: Boolean) {
        var page = Color.Unspecified
        composeRule.setContent {
            ComiquetaThemeContent(darkTheme = darkTheme) { page = ComiquetaTheme.colorScheme.background }
        }
        composeRule.waitForIdle()

        val themed = ContextThemeWrapper(context, R.style.Theme_Comiqueta)
        val attributes = themed.obtainStyledAttributes(intArrayOf(android.R.attr.windowBackground))
        val window = attributes.getColor(0, 0)
        attributes.recycle()
        assertThat(window).isEqualTo(page.toArgb())
    }
}
