package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IAddCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IDeleteCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IGetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IUpdateCategoryUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * The categories writes fire once per deliberate activation (UI_RULES §19): a second Save while the first is written,
 * or a second delete while the first runs, reaches nothing, and each flag the controls read `enabled` from follows its
 * guard. The two deletes - by category and by id - are one action and share one guard.
 *
 * Also pins a defect fixed with them: closing the dialog, by Cancel or by a save, used to leave the screen, so adding
 * two categories took two trips through Settings. The list is the screen; only the back arrow leaves it.
 *
 * The writes are held open on a gate, so the second activation lands while the first is in flight.
 */
@ExperimentalCoroutinesApi
class CategoriesViewModelGuardTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getCategoriesUseCase: IGetCategoriesUseCase = mock()
    private val addCategoryUseCase: IAddCategoryUseCase = mock()
    private val updateCategoryUseCase: IUpdateCategoryUseCase = mock()
    private val deleteCategoryUseCase: IDeleteCategoryUseCase = mock()
    private val context: Context = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(getCategoriesUseCase.invoke()).thenReturn(flowOf(emptyList()))
        whenever(context.getString(any())).thenReturn("message")
        whenever(context.getString(any(), anyVararg())).thenReturn("message")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `a second Save while the first is written reaches the use case once`() = runTest(testDispatcher) {
        val written = CompletableDeferred<Long>()
        whenever(addCategoryUseCase.invoke(any())).doSuspendableAnswer { written.await() }
        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        runCurrent()
        assertThat(viewModel.uiState.value.isSaving).isTrue()

        written.complete(1L)
        advanceUntilIdle()
        verify(addCategoryUseCase, times(1)).invoke("Marvel")
        assertThat(viewModel.uiState.value.isSaving).isFalse()
    }

    @Test
    fun `a second delete while the first runs reaches nothing, whichever way it is asked`() = runTest(testDispatcher) {
        val deleted = CompletableDeferred<Unit>()
        whenever(deleteCategoryUseCase.invoke(any())).doSuspendableAnswer { deleted.await() }
        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.processIntent(CategoriesIntent.CategoryDelete(MARVEL))
        viewModel.processIntent(CategoriesIntent.CategoryDelete(MARVEL))
        viewModel.processIntent(CategoriesIntent.DeleteCategoryById(DC.id))
        runCurrent()
        assertThat(viewModel.uiState.value.isDeleting).isTrue()

        deleted.complete(Unit)
        advanceUntilIdle()
        verify(deleteCategoryUseCase, times(1)).invoke(MARVEL)
        verify(deleteCategoryUseCase, never()).byId(any())
        assertThat(viewModel.uiState.value.isDeleting).isFalse()
    }

    @Test
    fun `cancelling the dialog closes it and stays on the screen`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        viewModel.processIntent(CategoriesIntent.DismissDialog)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.showDialog).isFalse()
        assertThat(effects).doesNotContain(CategoriesEffect.NavigateBack)
    }

    @Test
    fun `saving a category closes the dialog and stays on the screen`() = runTest(testDispatcher) {
        whenever(addCategoryUseCase.invoke(any())).thenReturn(1L)
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)
        advanceUntilIdle()

        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        verify(addCategoryUseCase).invoke("Marvel")
        assertThat(viewModel.uiState.value.showDialog).isFalse()
        assertThat(effects).containsExactly(CategoriesEffect.ShowToast("message"))
    }

    private fun TestScope.collectEffects(viewModel: CategoriesViewModel): List<CategoriesEffect> {
        val effects = mutableListOf<CategoriesEffect>()
        // Unconfined, so it collects at once: advanceUntilIdle stops when only background work is left.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effect.collect { effects += it } }
        return effects
    }

    private fun newViewModel() = CategoriesViewModel(
        getCategoriesUseCase,
        addCategoryUseCase,
        updateCategoryUseCase,
        deleteCategoryUseCase,
        context
    )

    private companion object {
        val MARVEL = Category(id = 7L, name = "Marvel", createdAt = 1_000L)
        val DC = Category(id = 8L, name = "DC", createdAt = 2_000L)
    }
}
