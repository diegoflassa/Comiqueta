package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import androidx.lifecycle.viewModelScope
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IAddCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IDeleteCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IGetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.IUpdateCategoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Leaving the categories screen cancels a save or a delete still running, and a cancellation is not a failure
 * (ARCHITECTURE.md, "Cancellation must never be swallowed"): it is neither sent to Crashlytics nor toasted as
 * an error. Crashlytics has no Firebase app in a JVM test, so a cancellation caught as a failure fails the test
 * where it would have been reported.
 */
@ExperimentalCoroutinesApi
class CategoriesViewModelCancellationTest {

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
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `leaving while a new category is saved reports nothing`() = runTest(testDispatcher) {
        whenever(addCategoryUseCase.invoke(any())).doSuspendableAnswer { awaitCancellation() }
        val viewModel = newViewModel()

        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        runCurrent()
        verify(addCategoryUseCase).invoke("Marvel")

        viewModel.viewModelScope.cancel()
        runCurrent()
    }

    @Test
    fun `leaving while a category is deleted reports nothing`() = runTest(testDispatcher) {
        whenever(deleteCategoryUseCase.invoke(any())).doSuspendableAnswer { awaitCancellation() }
        val viewModel = newViewModel()

        viewModel.processIntent(CategoriesIntent.CategoryDelete(MARVEL))
        runCurrent()
        verify(deleteCategoryUseCase).invoke(MARVEL)

        viewModel.viewModelScope.cancel()
        runCurrent()
    }

    @Test
    fun `leaving while a category is deleted by id reports nothing`() = runTest(testDispatcher) {
        whenever(deleteCategoryUseCase.byId(any())).doSuspendableAnswer { awaitCancellation() }
        val viewModel = newViewModel()

        viewModel.processIntent(CategoriesIntent.DeleteCategoryById(MARVEL.id))
        runCurrent()
        verify(deleteCategoryUseCase).byId(MARVEL.id)

        viewModel.viewModelScope.cancel()
        runCurrent()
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
    }
}
