package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The scan banner counts files and comics, and each count takes its own grammatical number: one file is not "files"
 * just because there are several comics, in any language the app ships.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeScanBannerTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `one file and one comic read in the singular`() {
        show(totalFiles = 1, processedFiles = 1, comics = 1)

        composeRule.onNodeWithText("Scanning: 100% (1/1 file, 1 comic)").assertIsDisplayed()
    }

    @Test
    fun `several files with one comic keep each count's own number`() {
        show(totalFiles = 3, processedFiles = 2, comics = 1)

        composeRule.onNodeWithText("Scanning: 100% (2/3 files, 1 comic)").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "de")
    fun `one file and one comic read in the singular in German`() {
        show(totalFiles = 1, processedFiles = 1, comics = 1)

        composeRule.onNodeWithText("Scan: 100% (1/1 Datei, 1 Comic)").assertIsDisplayed()
    }

    private fun show(totalFiles: Int, processedFiles: Int, comics: Int) {
        val state = HomeUIState(
            isScanningFolders = true,
            scanProgress = 100,
            scanProcessedFiles = processedFiles,
            scanTotalFiles = totalFiles,
            processedComicsCount = comics
        )
        composeRule.setContent {
            val none = rememberPreviewLazyPagingItems(emptyList<Comic>())
            ComiquetaThemeContent {
                HomeScreenContent(
                    comics = none,
                    latestComics = none,
                    favoriteComics = none,
                    uiState = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    onIntent = {}
                )
            }
        }
        composeRule.waitForIdle()
    }
}
