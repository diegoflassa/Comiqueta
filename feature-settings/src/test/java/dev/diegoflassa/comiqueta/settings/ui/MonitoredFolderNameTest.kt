package dev.diegoflassa.comiqueta.settings.ui

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Settings names each folder the way the user knows it, says where it is, and its bin says which folder it removes
 * (KI-TBD #74). It used to show the folder's address, and every bin read the same.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MonitoredFolderNameTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `two folders with one name are told apart by where they are`() {
        show("$STORAGE/tree/primary%3ADownload%2FComics", "$STORAGE/tree/B298-AD8E%3AComics")

        assertThat(composeRule.onAllNodesWithText("Comics").fetchSemanticsNodes()).hasSize(2)
        assertInARow("Internal storage / Download / Comics")
        assertInARow("External storage / Comics")
        assertNoAddress()
    }

    @Test
    fun `the top of a card is called by its place, once`() {
        show("$STORAGE/tree/B298-AD8E%3A")

        assertInARow("External storage")
        assertBinRemoves("External storage")
        assertNoAddress()
    }

    @Test
    fun `another app's folder, whose address says nothing, shows none of it`() {
        show("content://cloud.example/tree/acc%3D1%3Bdoc%3Dabc")

        assertInARow("Chosen folder")
        assertBinRemoves("Chosen folder")
        assertNoAddress()
    }

    @Test
    fun `each bin says which folder it removes`() {
        show("$STORAGE/tree/primary%3AComics", "$STORAGE/tree/primary%3AManga")

        assertBinRemoves("Comics")
        assertBinRemoves("Manga")
    }

    private fun show(vararg addresses: String) {
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreenContent(
                    uiState = SettingsUIState(isLoading = false, comicsFolders = addresses.map { it.toUri() }),
                    onBack = {},
                    onIntent = {}
                )
            }
        }
    }

    private fun assertInARow(text: String) {
        composeRule.onNode(hasText(text) and hasAnyAncestor(hasTestTag(SettingsScreenTestTags.FOLDER_ITEM)), useUnmergedTree = true)
            .assertIsDisplayed()
    }

    private fun assertBinRemoves(name: String) {
        composeRule.onNodeWithContentDescription(context.getString(R.string.settings_remove_folder_action_desc, name)).assertIsDisplayed()
    }

    private fun assertNoAddress() {
        assertThat(composeRule.onAllNodesWithTag(SettingsScreenTestTags.FOLDER_ITEM).fetchSemanticsNodes()).isNotEmpty()
        listOf("/tree", "primary:", "B298-AD8E", "acc=").forEach { part ->
            assertThat(composeRule.onAllNodesWithText(part, substring = true).fetchSemanticsNodes()).isEmpty()
        }
    }

    private companion object {
        const val STORAGE = "content://com.android.externalstorage.documents"
    }
}
