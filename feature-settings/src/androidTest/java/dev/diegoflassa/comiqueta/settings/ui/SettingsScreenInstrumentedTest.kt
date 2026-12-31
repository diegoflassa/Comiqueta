package dev.diegoflassa.comiqueta.settings.ui

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.core.net.toUri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.diegoflassa.comiqueta.core.R as CoreR
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsConfirmation
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The settings screen on its own inputs: no Hilt and no ViewModel. */
@RunWith(AndroidJUnit4::class)
class SettingsScreenInstrumentedTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val intents = mutableListOf<SettingsIntent>()
    private var confirmCount = 0
    private var dismissCount = 0
    private var backCount = 0

    @Test
    fun everyMonitoredFolderHasItsRow() {
        render(READY.copy(comicsFolders = listOf(folder("Comics"), folder("Manga"))))

        composeRule.onNodeWithTag(SettingsScreenTestTags.ROOT).assertIsDisplayed()
        listOf("Comics", "Manga").forEach { name ->
            val row = hasTestTag(SettingsScreenTestTags.FOLDER_ITEM) and hasText(name)
            scrollTo(row).assertIsDisplayed()
        }
    }

    @Test
    fun theFirstLoadShowsTheIndicator() {
        render(SettingsUIState(isLoading = true))

        scrollTo(hasTestTag(SettingsScreenTestTags.LOADING)).assertIsDisplayed()
    }

    @Test
    fun addFolderSendsItsIntent() {
        render(READY)

        scrollTo(hasTestTag(SettingsScreenTestTags.ADD_FOLDER_BUTTON)).performClick()

        composeRule.runOnIdle { assertEquals(listOf<SettingsIntent>(SettingsIntent.AddFolderClicked), intents) }
    }

    @Test
    fun clearingTheLibraryIsOffWhileAClearRuns() {
        render(READY.copy(isClearingLibrary = true))

        scrollTo(hasTestTag(SettingsScreenTestTags.CLEAR_LIBRARY_ENTRY)).assertIsNotEnabled()
    }

    @Test
    fun confirmAnswersTheDialogOnce() {
        render(READY, confirmation())

        composeRule.onNodeWithTag(SettingsScreenTestTags.CONFIRM_DIALOG).assertIsDisplayed()
        dialogButton(R.string.confirm_clear_database_action).performClick()

        composeRule.runOnIdle {
            assertEquals(1, confirmCount)
            assertEquals(0, dismissCount)
        }
    }

    @Test
    fun cancelDismissesTheDialog() {
        render(READY, confirmation())

        dialogButton(CoreR.string.common_cancel).performClick()

        composeRule.runOnIdle {
            assertEquals(1, dismissCount)
            assertEquals(0, confirmCount)
        }
    }

    @Test
    fun theBackArrowCallsOnBackOnce() {
        render(READY)
        val description = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.action_back)

        composeRule.onNodeWithTag(SettingsScreenTestTags.BACK_BUTTON)
            .assertContentDescriptionEquals(description)
            .performClick()

        composeRule.runOnIdle { assertEquals(1, backCount) }
    }

    private fun render(uiState: SettingsUIState, confirmation: SettingsConfirmation? = null) {
        composeRule.setContent {
            ComiquetaThemeContent {
                SettingsScreenContent(
                    uiState = uiState,
                    onBack = { backCount++ },
                    confirmation = confirmation,
                    onIntent = { intents += it }
                )
            }
        }
    }

    /** The settings list is lazy, so an entry below the fold is not composed until it is scrolled to. */
    private fun scrollTo(matcher: SemanticsMatcher): SemanticsNodeInteraction {
        composeRule.onNodeWithTag(SettingsScreenTestTags.LIST).performScrollToNode(matcher)
        return composeRule.onNode(matcher)
    }

    private fun dialogButton(label: Int) = composeRule.onNode(
        hasText(InstrumentationRegistry.getInstrumentation().targetContext.getString(label)) and
            hasClickAction() and hasAnyAncestor(isDialog())
    )

    private fun confirmation() = SettingsConfirmation(
        pending = PendingConfirmation.ClearLibrary,
        onDismiss = { dismissCount++ },
        onConfirm = { confirmCount++ }
    )

    private fun folder(name: String) =
        "content://com.android.externalstorage.documents/tree/primary%3A$name".toUri()

    private companion object {
        /** Nothing loading, no folders and no permissions, so every section shows its controls. */
        val READY = SettingsUIState(isLoading = false)
    }
}
