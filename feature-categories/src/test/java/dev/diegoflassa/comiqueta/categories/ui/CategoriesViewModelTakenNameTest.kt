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
import kotlinx.coroutines.flow.flow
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

/**
 * Two categories with one name cannot be told apart in Home's tabs or in a comic's menu, so the second is refused with
 * its own message under the field, and the dialog stays open with what was typed (KI-TBD #73). Nothing used to stop it.
 *
 * The messages of the saves that succeed are told apart by wording each one, as [CategoriesViewModelGuardTest] does.
 */
@ExperimentalCoroutinesApi
class CategoriesViewModelTakenNameTest {

    private val testDispatcher = StandardTestDispatcher()

    private val getCategoriesUseCase: GetCategoriesUseCase = mock()
    private val addCategoryUseCase: AddCategoryUseCase = mock()
    private val updateCategoryUseCase: UpdateCategoryUseCase = mock()
    private val deleteCategoryUseCase: DeleteCategoryUseCase = mock()
    private val context: Context = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(getCategoriesUseCase.invoke()).thenReturn(flowOf(listOf(MARVEL, ACTION)))
        whenever(context.getString(any())).thenReturn("message")
        word(R.string.category_added, "added")
        word(R.string.category_updated, "updated")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `adding a name another category has is refused, whatever the letters or the blanks`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)
        viewModel.processIntent(CategoriesIntent.CategoryAdd)

        listOf("Marvel", "  marvel ", "AÇÃO").forEach { name ->
            viewModel.processIntent(CategoriesIntent.SetNewCategoryName(name))
            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.TAKEN)
        }

        assertThat(effects).isEmpty()
        verifyNoInteractions(addCategoryUseCase, updateCategoryUseCase)
        assertThat(viewModel.uiState.value.showDialog).isTrue()
        assertThat(viewModel.uiState.value.newCategoryName).isEqualTo("AÇÃO")
        assertThat(viewModel.uiState.value.isSaving).isFalse()
    }

    @Test
    fun `renaming a category to another one's name is refused`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryEdit(MARVEL))
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("ação"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.TAKEN)
        assertThat(effects).isEmpty()
        verifyNoInteractions(updateCategoryUseCase)
        assertThat(viewModel.uiState.value.categoryToEdit).isEqualTo(MARVEL)
    }

    @Test
    fun `a category's own name is not taken, so its letters can be changed`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryEdit(MARVEL))
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("MARVEL"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        verify(updateCategoryUseCase).invoke(MARVEL.copy(name = "MARVEL"))
        assertThat(effects).containsExactly(toast("updated MARVEL"))
    }

    @Test
    fun `when the names cannot be read again, the ones on the screen are compared`() = runTest(testDispatcher) {
        withCrashlytics { crashlytics ->
            val failure = IllegalStateException("disk")
            val viewModel = newViewModel()
            val effects = collectEffects(viewModel)
            advanceUntilIdle()
            whenever(getCategoriesUseCase.invoke()).thenReturn(flow { throw failure })

            viewModel.processIntent(CategoriesIntent.CategoryAdd)
            viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel"))
            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.TAKEN)
            assertThat(effects).isEmpty()
            verify(crashlytics).recordException(failure)
        }
        verifyNoInteractions(addCategoryUseCase)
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
        val ACTION = Category(id = 8L, name = "Ação", createdAt = 2_000L)
    }
}
