package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.Context
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.test.core.app.ApplicationProvider
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeContentState
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A section the user folded stays folded after a rotation, or after a comic was opened and closed (KI-TBD #68). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class ComicsContentFoldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun `a folded section stays folded when Home comes back`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent {
            val all = remember { MutableStateFlow(PagingData.from(listOf(COMIC))) }.collectAsLazyPagingItems()
            val none = remember { MutableStateFlow(PagingData.from(emptyList<Comic>())) }.collectAsLazyPagingItems()
            ComiquetaThemeContent {
                ComicsContent(
                    state = HomeContentState(
                        uiState = HomeUIState(isLoading = false),
                        comics = all,
                        latestComics = none,
                        favoriteComics = none,
                    ),
                    onIntent = {}
                )
            }
        }
        composeRule.onNodeWithText(COMIC.title.orEmpty()).assertIsDisplayed()

        composeRule.onNodeWithText(context.getString(R.string.all_comics_section_title)).performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(COMIC.title.orEmpty()).assertDoesNotExist()

        restoration.emulateSavedInstanceStateRestore()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(COMIC.title.orEmpty()).assertDoesNotExist()
    }

    private companion object {
        val COMIC = Comic(filePath = "content://comics/1.cbz", title = "Comic 1")
    }
}
