package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.categories.R
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.AddCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.DeleteCategoryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.category.UpdateCategoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

/**
 * What the categories screen does when the built-in category's name is typed (KI-TBD #38, CATEGORY-ALL): adding or
 * renaming to "All", in any case and with blanks around it, is refused with its own message, before anything is
 * written, and the dialog stays open with what was typed, as it does for an empty name.
 *
 * Pins the defect the fix removed: the repository refused the name with a -1 the screen ignored, so it toasted that the
 * category was added when nothing was; a rename showed the repository's English exception text.
 *
 * The messages are told apart by wording each one, as [CategoriesViewModelGuardTest] does.
 */
@ExperimentalCoroutinesApi
class CategoriesViewModelReservedNameTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getCategoriesUseCase: GetCategoriesUseCase = mock()
    private val addCategoryUseCase: AddCategoryUseCase = mock()
    private val updateCategoryUseCase: UpdateCategoryUseCase = mock()
    private val deleteCategoryUseCase: DeleteCategoryUseCase = mock()
    private val context: Context = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(getCategoriesUseCase.invoke()).thenReturn(flowOf(emptyList()))
        whenever(context.getString(any())).thenReturn("message")
        whenever(context.getString(any(), anyVararg())).thenReturn("message")
        word(R.string.category_added, "added")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `adding the built-in name is refused under the field and nothing is added`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("All"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.RESERVED)
        assertThat(effects).isEmpty()
        verifyNoInteractions(addCategoryUseCase, updateCategoryUseCase)
    }

    @Test
    fun `the refusal does not depend on the letters or the blanks`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)
        viewModel.processIntent(CategoriesIntent.CategoryAdd)

        listOf("all", "ALL", "  All  ").forEach { name ->
            viewModel.processIntent(CategoriesIntent.SetNewCategoryName(name))
            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.RESERVED)
        }

        assertThat(effects).isEmpty()
        verifyNoInteractions(addCategoryUseCase, updateCategoryUseCase)
    }

    @Test
    fun `the refusal keeps the dialog open with what was typed`() = runTest(testDispatcher) {
        whenever(addCategoryUseCase.invoke(any())).thenReturn(1L)
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("  All  "))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        val refused = viewModel.uiState.value
        assertThat(refused.showDialog).isTrue()
        assertThat(refused.newCategoryName).isEqualTo("  All  ")
        assertThat(refused.nameError).isEqualTo(CategoryNameError.RESERVED)
        assertThat(refused.isSaving).isFalse()

        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        verify(addCategoryUseCase, times(1)).invoke("Marvel")
        assertThat(effects).containsExactly(toast("added Marvel"))
    }

    @Test
    fun `renaming a category to the built-in name is refused under the field`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryEdit(MARVEL))
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("all"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.RESERVED)
        assertThat(effects).isEmpty()
        verifyNoInteractions(updateCategoryUseCase, addCategoryUseCase)
        assertThat(viewModel.uiState.value.showDialog).isTrue()
        assertThat(viewModel.uiState.value.categoryToEdit).isEqualTo(MARVEL)
    }

    @Test
    fun `a name that only looks like the built-in one is saved`() = runTest(testDispatcher) {
        whenever(addCategoryUseCase.invoke(any())).thenReturn(1L)
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        listOf("Allied", "All-Star").forEach { name ->
            viewModel.processIntent(CategoriesIntent.CategoryAdd)
            viewModel.processIntent(CategoriesIntent.SetNewCategoryName(name))
            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()
            verify(addCategoryUseCase).invoke(name)
        }

        assertThat(effects).containsExactly(toast("added Allied"), toast("added All-Star")).inOrder()
    }

    @Test
    fun `a refusal from the use case is reported as an error and never as added`() = runTest(testDispatcher) {
        val failure = IllegalArgumentException("x")
        whenever(addCategoryUseCase.invoke(any())).thenThrow(failure)

        withCrashlytics { crashlytics ->
            val viewModel = newViewModel()
            val effects = collectEffects(viewModel)

            viewModel.processIntent(CategoriesIntent.CategoryAdd)
            viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel"))
            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.NOT_SAVED)
            assertThat(viewModel.uiState.value.showDialog).isTrue()
            assertThat(effects).isEmpty()
            verify(crashlytics).recordException(failure)
        }

        verify(addCategoryUseCase, times(1)).invoke("Marvel")
        verify(updateCategoryUseCase, never()).invoke(any())
    }

    /** Words the message [id] as [text], followed by what it is formatted with, so a toast tells which it is. */
    private fun word(id: Int, text: String) {
        whenever(context.getString(eq(id))).thenReturn(text)
        whenever(context.getString(eq(id), anyVararg())).thenAnswer { "$text ${it.getArgument<Any?>(1)}" }
    }

    private fun toast(message: String) = CategoriesEffect.ShowMessage(message)

    private fun withCrashlytics(block: (FirebaseCrashlytics) -> Unit) {
        val crashlytics: FirebaseCrashlytics = mock()
        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
            block(crashlytics)
        }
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
    }
}
