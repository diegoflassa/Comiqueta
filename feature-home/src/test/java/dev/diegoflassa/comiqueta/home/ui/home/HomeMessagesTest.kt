package dev.diegoflassa.comiqueta.home.ui.home

import android.app.Application
import android.net.Uri
import android.os.Looper
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.net.toUri
import androidx.paging.PagingData
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicFavoriteUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.navigation.NavigationViewModel
import dev.diegoflassa.comiqueta.home.R
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import dev.diegoflassa.comiqueta.core.R as CoreR

/**
 * What Home has to say is a snackbar in its own host (ui_overhaul_plan.md T12), where it was a system toast. The view
 * models are the real ones: only what they ask the library for is replaced.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeMessagesTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val application: Application = ApplicationProvider.getApplicationContext()
    private val host = SnackbarHostState()
    private val shown get() = host.currentSnackbarData?.visuals?.message

    /**
     * No snackbar outlives its test: taken down with the composition, it writes state that no frame applies any more,
     * and the screens of the tests that run next stop updating.
     */
    @After
    fun dismissWhatIsStillShown() {
        repeat(MOST_MESSAGES) {
            composeRule.runOnIdle { host.currentSnackbarData?.dismiss() }
            composeRule.waitForIdle()
        }
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun `a message is a snackbar, and the effect after it does not cut it short`() {
        val addFolder = mock<AddMonitoredFolderUseCase>()
        val viewModel = homeViewModel(addFolder)
        val navigation = NavigationViewModel()
        composeRule.setContent { HomeEffects(viewModel, navigation, host) }

        chooseFolder(viewModel, addFolder, AddFolderResult.ALREADY_INCLUDED)
        chooseFolder(viewModel, addFolder, AddFolderResult.REFUSED)

        assertThat(shown).isEqualTo(application.getString(CoreR.string.common_folder_already_included))
        composeRule.runOnIdle { host.currentSnackbarData?.dismiss() }
        composeRule.waitForIdle()
        assertThat(shown).isEqualTo(application.getString(R.string.failed_secure_access_folder))
        assertThat(ShadowToast.shownToastCount()).isEqualTo(0)
    }

    @Test
    fun `a comic change that was not saved is told in the same host`() {
        val setFavorite = mock<SetComicFavoriteUseCase>()
        whenever { setFavorite.invoke(any(), any()) }.thenReturn(false)
        val viewModel = ComicOrganizingViewModel(setFavorite, mock<SetComicCategoryUseCase>())
        composeRule.setContent { ComicOrganizing(viewModel, ImmutableList(emptyList()), host) }

        composeRule.runOnIdle {
            viewModel.reduce(HomeIntent.SetFavorite(Comic(filePath = "content://comics/a.cbz", title = "A"), true))
        }
        composeRule.waitForIdle()

        assertThat(shown).isEqualTo(application.getString(R.string.home_favorite_not_saved))
        assertThat(ShadowToast.shownToastCount()).isEqualTo(0)
    }

    private fun chooseFolder(viewModel: HomeViewModel, addFolder: AddMonitoredFolderUseCase, answer: AddFolderResult) {
        whenever { addFolder.invoke(any()) }.thenReturn(answer)
        composeRule.runOnIdle { viewModel.reduce(HomeIntent.FolderSelected(FOLDER)) }
        composeRule.waitForIdle()
    }

    private fun homeViewModel(addFolder: AddMonitoredFolderUseCase) = HomeViewModel(
        application,
        mock(),
        mock { on { invoke(any()) } doReturn flowOf(PagingData.empty()) },
        mock { on { invoke() } doReturn flowOf(emptyList()) },
        addFolder,
        mock(),
        mock { on { invoke() } doReturn flowOf(null) },
    )

    private companion object {
        const val MOST_MESSAGES = 2
        val FOLDER: Uri = "content://com.android.externalstorage.documents/tree/primary%3AComics".toUri()
    }
}
