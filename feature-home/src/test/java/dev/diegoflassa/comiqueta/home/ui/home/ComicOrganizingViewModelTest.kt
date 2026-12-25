package dev.diegoflassa.comiqueta.home.ui.home

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.model.Comic
import dev.diegoflassa.comiqueta.core.domain.repository.IComicsRepository
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.SetComicFavoriteUseCase
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.util.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/** The favourite mark and the category reach the library once, and a change that is not saved is told. */
@ExperimentalCoroutinesApi
class ComicOrganizingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val library = mock<IComicsRepository>()
    private val viewModel = ComicOrganizingViewModel(SetComicFavoriteUseCase(library), SetComicCategoryUseCase(library))
    private val akira = Comic(filePath = "content://lib/akira", title = "Akira", categoryId = MANGA)

    @Test
    fun `a favourite is saved, and a second tap while it is being saved is dropped`() = runInTest {
        val saving = CompletableDeferred<Boolean>()
        whenever { library.setFavorite(any(), any()) } doSuspendableAnswer { saving.await() }

        viewModel.reduce(HomeIntent.SetFavorite(akira, true))
        viewModel.reduce(HomeIntent.SetFavorite(akira, true))
        advanceUntilIdle()
        verify(library, times(1)).setFavorite(akira.filePath, true)

        saving.complete(true)
        advanceUntilIdle()
        viewModel.reduce(HomeIntent.SetFavorite(akira, false))
        advanceUntilIdle()
        verify(library).setFavorite(akira.filePath, false)
    }

    @Test
    fun `a category is chosen for the comic whose menu asked, and the choice closes`() = runInTest {
        whenever { library.setCategory(any(), anyOrNull()) } doSuspendableAnswer { true }

        viewModel.reduce(HomeIntent.ChooseCategory(akira))
        assertThat(viewModel.comicToCategorize.value).isEqualTo(akira)
        viewModel.reduce(HomeIntent.CategoryChosen(CLASSICS))
        viewModel.reduce(HomeIntent.CategoryChosen(CLASSICS))
        advanceUntilIdle()

        assertThat(viewModel.comicToCategorize.value).isNull()
        verify(library, times(1)).setCategory(akira.filePath, CLASSICS)
    }

    @Test
    fun `none, and the built-in category that holds every comic, take it out of its category`() = runInTest {
        whenever { library.setCategory(any(), anyOrNull()) } doSuspendableAnswer { true }

        listOf(null, Category.ALL_ID).forEach { choice ->
            viewModel.reduce(HomeIntent.ChooseCategory(akira))
            viewModel.reduce(HomeIntent.CategoryChosen(choice))
            advanceUntilIdle()
        }

        verify(library, times(2)).setCategory(akira.filePath, null)
    }

    @Test
    fun `closing the choice, or choosing the category it has, saves nothing`() = runInTest {
        viewModel.reduce(HomeIntent.ChooseCategory(akira))
        viewModel.reduce(HomeIntent.CategoryChoiceDismissed)
        assertThat(viewModel.comicToCategorize.value).isNull()

        viewModel.reduce(HomeIntent.ChooseCategory(akira))
        viewModel.reduce(HomeIntent.CategoryChosen(MANGA))
        advanceUntilIdle()

        verify(library, never()).setCategory(any(), anyOrNull())
    }

    @Test
    fun `a change that is not saved is told, and the next one can be made`() = runInTest {
        whenever { library.setFavorite(any(), any()) } doThrow IllegalStateException("disk full")
        whenever { library.setCategory(any(), anyOrNull()) } doSuspendableAnswer { false }

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            viewModel.failures.test {
                viewModel.reduce(HomeIntent.SetFavorite(akira, true))
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo(R.string.home_favorite_not_saved)

                viewModel.reduce(HomeIntent.ChooseCategory(akira))
                viewModel.reduce(HomeIntent.CategoryChosen(CLASSICS))
                advanceUntilIdle()
                assertThat(awaitItem()).isEqualTo(R.string.home_category_not_saved)
            }
        }
    }

    private fun runInTest(body: suspend kotlinx.coroutines.test.TestScope.() -> Unit) =
        runTest(mainDispatcherRule.testDispatcher) { body() }

    private companion object {
        const val MANGA = 2L
        const val CLASSICS = 3L
    }
}
