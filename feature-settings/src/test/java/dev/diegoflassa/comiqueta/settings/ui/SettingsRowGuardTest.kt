package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.content.Context
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The Settings controls repeated on every row fire once per deliberate activation (UI_RULES §19), and the rows share
 * one guard per action: two folders tapped inside one window open one folder, two remove buttons ask about one, two Grant
 * buttons ask once, and a setting's switch and its row change it once. Add folder reads its phase from the state - the
 * add button is off until the picker answers.
 *
 * Runs Compose under Robolectric on the stateless screen; the intents it sends are recorded rather than handled.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsRowGuardTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val intents = mutableListOf<SettingsIntent>()

    @Test
    fun `two folders tapped inside one window open one folder`() {
        show(FOLDERS)
        composeRule.mainClock.autoAdvance = false

        composeRule.onNodeWithText(COMICS_PATH).performClick()
        composeRule.onNodeWithText(MANGA_PATH).performClick()

        assertThat(intents.filterIsInstance<SettingsIntent.OpenFolder>()).hasSize(1)
    }

    @Test
    fun `two remove buttons tapped inside one window ask about one folder`() {
        show(FOLDERS)
        composeRule.mainClock.autoAdvance = false

        listOf("Comics", "Manga").forEach { name ->
            composeRule.onNodeWithContentDescription(context.getString(R.string.settings_remove_folder_action_desc, name)).performClick()
        }

        assertThat(intents.filterIsInstance<SettingsIntent.RemoveFolderClicked>()).hasSize(1)
    }

    @Test
    fun `the add button is off while a folder is being added`() {
        show(FOLDERS.copy(isAddFolderInFlight = true))

        composeRule.onNodeWithText(context.getString(R.string.settings_add_folder_button)).assertIsNotEnabled()
    }

    @Test
    @Config(qualifiers = TALL_WINDOW)
    fun `two Grant buttons tapped inside one window ask once`() {
        show(
            READY.copy(
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(isGranted = false, shouldShowRationale = true),
                    Manifest.permission.READ_MEDIA_IMAGES to PermissionDisplayStatus(isGranted = false, shouldShowRationale = true)
                )
            )
        )
        composeRule.mainClock.autoAdvance = false

        val grant = composeRule.onAllNodesWithText(context.getString(R.string.settings_button_grant_permission))
        grant[0].performClick()
        grant[1].performClick()

        assertThat(intents.filterIsInstance<SettingsIntent.RequestPermission>()).hasSize(1)
    }

    @Test
    @Config(qualifiers = TALL_WINDOW)
    fun `two quick taps on App settings open it once`() {
        show(
            READY.copy(
                permissionDisplayStatuses = mapOf(
                    Manifest.permission.POST_NOTIFICATIONS to PermissionDisplayStatus(isGranted = true, shouldShowRationale = false)
                )
            )
        )
        composeRule.onNodeWithText(context.getString(R.string.settings_permissions_all_allowed)).performClick()
        composeRule.waitForIdle()
        composeRule.mainClock.autoAdvance = false

        composeRule.onNode(hasText(context.getString(R.string.settings_button_app_settings)) and hasClickAction())
            .performTouchInput {
                click()
                click()
            }

        assertThat(intents.filterIsInstance<SettingsIntent.OpenAppSettingsClicked>()).hasSize(1)
    }

    @Test
    fun `two taps of an on-off setting inside one window change it once`() {
        show()
        val row = scrollTo(R.string.settings_page_flip_sound_title)
        composeRule.mainClock.autoAdvance = false

        row.performClick()
        row.performClick()

        assertThat(intents.filterIsInstance<SettingsIntent.UpdatePageFlipSoundEnabled>()).hasSize(1)
    }

    @Test
    fun `two taps of the reading direction inside one window change it once`() {
        show()
        val row = scrollTo(R.string.settings_read_right_to_left_title)
        composeRule.mainClock.autoAdvance = false

        row.performClick()
        row.performClick()

        assertThat(intents).containsExactly(SettingsIntent.UpdateReadingDirection(ReadingDirection.RIGHT_TO_LEFT))
    }

    @Test
    fun `the saved reading mode is the one marked, and another one picked is saved once`() {
        show(READY.copy(readingMode = ReadingMode.AUTOMATIC))
        scrollTo(R.string.settings_reading_mode_webtoon_desc)
        ReadingMode.entries.forEach { mode ->
            val option = composeRule.onNodeWithTag(SettingsScreenTestTags.readingModeOption(mode))
            if (mode == ReadingMode.AUTOMATIC) option.assertIsSelected() else option.assertIsNotSelected()
        }

        composeRule.onNodeWithTag(SettingsScreenTestTags.readingModeOption(ReadingMode.DOUBLE)).performClick()

        assertThat(intents).containsExactly(SettingsIntent.UpdateReadingMode(ReadingMode.DOUBLE))
    }

    @Test
    fun `the reading mode in use, picked again, saves nothing`() {
        show(READY.copy(readingMode = ReadingMode.WEBTOON))
        scrollTo(R.string.settings_reading_mode_webtoon_desc)

        composeRule.onNodeWithTag(SettingsScreenTestTags.readingModeOption(ReadingMode.WEBTOON)).performClick()

        assertThat(intents).isEmpty()
    }

    private fun show(state: SettingsUIState = READY) {
        composeRule.setContent {
            ComiquetaThemeContent { SettingsScreenContent(uiState = state, onBack = {}, onIntent = { intents += it }) }
        }
        composeRule.waitForIdle()
    }

    /** The settings list is lazy, so an entry below the fold is not composed until it is scrolled to. */
    private fun scrollTo(textId: Int): SemanticsNodeInteraction = context.getString(textId).let { text ->
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
        composeRule.onNodeWithText(text)
    }

    private companion object {
        /** Tall enough for the whole list to be composed at once. */
        const val TALL_WINDOW = "w400dp-h3000dp"
        const val COMICS_PATH = "Internal storage / Comics"
        const val MANGA_PATH = "Internal storage / Download / Manga"

        val READY = SettingsUIState(isLoading = false)
        val FOLDERS = READY.copy(
            comicsFolders = listOf(
                "content://com.android.externalstorage.documents/tree/primary%3AComics".toUri(),
                "content://com.android.externalstorage.documents/tree/primary%3ADownload%2FManga".toUri()
            )
        )
    }
}
