package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.components.PageSoundVolumeRow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The page sound's volume in Settings: shows the saved level, keeps and sounds a new one, and is off with the sound. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PageSoundVolumeRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val played = mutableListOf<Int>()
    private val chosen = mutableListOf<Int>()

    private fun show(enabled: Boolean) = composeRule.setContent {
        PageSoundVolumeRow(percent = 50, enabled = enabled, onChosen = { chosen += it }, sound = { played += it })
    }

    private fun slider() =
        composeRule.onNodeWithContentDescription(context.getString(R.string.settings_page_flip_sound_volume_title))

    private fun level(percent: Int) =
        composeRule.onNodeWithText(context.getString(R.string.settings_page_flip_sound_volume_value, percent), substring = true)

    @Test
    fun `letting go of the slider keeps the new level and sounds it`() {
        show(enabled = true)
        level(50).assertExists()

        slider().performSemanticsAction(SemanticsActions.SetProgress) { setProgress -> assertThat(setProgress(80f)).isTrue() }

        level(80).assertExists()
        assertThat(chosen).containsExactly(80)
        assertThat(played).containsExactly(80)
    }

    @Test
    fun `it is off while the sound is off`() {
        show(enabled = false)

        slider().assertIsNotEnabled()
    }
}
