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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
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
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever

/**
 * What the categories screen loads, what each write sends on, and how each one reports, a failure included.
 *
 * The categories writes fire once per deliberate activation (UI_RULES §19): a second Save while the first is written,
 * or a second delete while the first runs, reaches nothing, and each flag the controls read `enabled` from follows its
 * guard. The two deletes - by category and by id - are one action and share one guard.
 *
 * Also pins a defect fixed with them: closing the dialog, by Cancel or by a save, used to leave the screen, so adding
 * two categories took two trips through Settings. The list is the screen; only the back arrow leaves it.
 *
 * The writes are held open on a gate, so the second activation lands while the first is in flight.
 *
 * A failure also goes to Crashlytics, which has no app on the JVM: those cases mock its static entry point. A static
 * mock holds on the thread that opened it, which the test dispatcher shares, so the ViewModel is built and run inside.
 */
@ExperimentalCoroutinesApi
class CategoriesViewModelGuardTest {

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
    fun `typing takes the refusal off the field, and so does opening the dialog again`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.EMPTY)

        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("M"))
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.nameError).isNull()

        viewModel.processIntent(CategoriesIntent.SetNewCategoryName(""))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()
        viewModel.processIntent(CategoriesIntent.DismissDialog)
        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.nameError).isNull()
    }

    @Test
    fun `a dialog whose name is being written cannot be closed`() = runTest(testDispatcher) {
        val written = CompletableDeferred<Long>()
        whenever(addCategoryUseCase.invoke(any())).doSuspendableAnswer { written.await() }
        val viewModel = newViewModel()
        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        runCurrent()

        viewModel.processIntent(CategoriesIntent.DismissDialog)
        runCurrent()
        assertThat(viewModel.uiState.value.showDialog).isTrue()
        assertThat(viewModel.uiState.value.newCategoryName).isEqualTo("Marvel")

        written.complete(1L)
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.showDialog).isFalse()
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
        assertThat(effects).containsExactly(CategoriesEffect.ShowMessage("message"))
    }

    @Test
    fun `the screen lists the stored categories, and follows them as they change`() = runTest(testDispatcher) {
        val stored = MutableStateFlow(listOf(MARVEL))
        whenever(getCategoriesUseCase.invoke()).thenReturn(stored)
        val viewModel = newViewModel()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.categories).containsExactly(MARVEL)
        assertThat(viewModel.uiState.value.isLoading).isFalse()
        assertThat(viewModel.uiState.value.error).isNull()

        stored.value = listOf(DC, MARVEL)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.categories).containsExactly(DC, MARVEL).inOrder()
    }

    @Test
    fun `a list that cannot be read is reported, and loading ends`() = runTest(testDispatcher) {
        word(R.string.error_loading_categories, "not loaded")
        val failure = IllegalStateException("disk")
        whenever(getCategoriesUseCase.invoke()).thenReturn(flow { throw failure })

        withCrashlytics { crashlytics ->
            val viewModel = newViewModel()
            val effects = collectEffects(viewModel)
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.isLoading).isFalse()
            assertThat(viewModel.uiState.value.error).isEqualTo("not loaded")
            assertThat(effects).containsExactly(toast("not loaded"))
            verify(crashlytics).recordException(failure)
        }
    }

    @Test
    fun `save with no name says so, writes nothing and keeps the dialog open`() = runTest(testDispatcher) {
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)
        viewModel.processIntent(CategoriesIntent.CategoryAdd)

        listOf("", "   ").forEach { name ->
            viewModel.processIntent(CategoriesIntent.SetNewCategoryName(name))
            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.nameError).isEqualTo(CategoryNameError.EMPTY)
        }

        assertThat(effects).isEmpty()
        assertThat(viewModel.uiState.value.showDialog).isTrue()
        verifyNoInteractions(addCategoryUseCase, updateCategoryUseCase)
    }

    @Test
    fun `a new name is trimmed before it is added`() = runTest(testDispatcher) {
        word(R.string.category_added, "added")
        whenever(addCategoryUseCase.invoke(any())).thenReturn(1L)
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryAdd)
        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("  Marvel "))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        verify(addCategoryUseCase).invoke("Marvel")
        verifyNoInteractions(updateCategoryUseCase)
        assertThat(effects).containsExactly(toast("added Marvel"))
    }

    @Test
    fun `editing writes the new name on the category that was picked`() = runTest(testDispatcher) {
        word(R.string.category_updated, "updated")
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryEdit(MARVEL))
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.showDialog).isTrue()
        assertThat(viewModel.uiState.value.newCategoryName).isEqualTo("Marvel")

        viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel Comics"))
        viewModel.processIntent(CategoriesIntent.SaveCategory)
        advanceUntilIdle()

        verify(updateCategoryUseCase).invoke(MARVEL.copy(name = "Marvel Comics"))
        verifyNoInteractions(addCategoryUseCase)
        assertThat(effects).containsExactly(toast("updated Marvel Comics"))
    }

    @Test
    fun `a save that fails keeps the dialog and the name, and a second Save works`() = runTest(testDispatcher) {
        word(R.string.category_updated, "updated")
        val failure = IllegalStateException("disk")
        doAnswer { throw failure }.doAnswer { }.whenever(updateCategoryUseCase).invoke(any())

        withCrashlytics { crashlytics ->
            val viewModel = newViewModel()
            val effects = collectEffects(viewModel)
            viewModel.processIntent(CategoriesIntent.CategoryEdit(MARVEL))
            viewModel.processIntent(CategoriesIntent.SetNewCategoryName("Marvel Comics"))
            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()

            val failed = viewModel.uiState.value
            assertThat(failed.showDialog).isTrue()
            assertThat(failed.categoryToEdit).isEqualTo(MARVEL)
            assertThat(failed.newCategoryName).isEqualTo("Marvel Comics")
            assertThat(failed.isSaving).isFalse()
            assertThat(failed.nameError).isEqualTo(CategoryNameError.NOT_SAVED)
            verify(crashlytics).recordException(failure)

            viewModel.processIntent(CategoriesIntent.SaveCategory)
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.showDialog).isFalse()
            assertThat(viewModel.uiState.value.newCategoryName).isEmpty()
            assertThat(effects).containsExactly(toast("updated Marvel Comics"))
        }
    }

    @Test
    fun `a delete is reported with the category's name, or without one when asked by id`() = runTest(testDispatcher) {
        word(R.string.category_deleted_named, "deleted")
        word(R.string.category_deleted_generic, "one deleted")
        val viewModel = newViewModel()
        val effects = collectEffects(viewModel)

        viewModel.processIntent(CategoriesIntent.CategoryDelete(MARVEL))
        advanceUntilIdle()
        viewModel.processIntent(CategoriesIntent.DeleteCategoryById(DC.id))
        advanceUntilIdle()

        verify(deleteCategoryUseCase).invoke(MARVEL)
        verify(deleteCategoryUseCase).byId(DC.id)
        assertThat(effects).containsExactly(toast("deleted Marvel"), toast("one deleted")).inOrder()
        assertThat(viewModel.uiState.value.isLoading).isFalse()
    }

    @Test
    fun `a delete that fails is reported, by category and by id, and loading ends`() = runTest(testDispatcher) {
        word(R.string.error_deleting_category, "not deleted")
        val byCategory = IllegalStateException("built in")
        val byId = IllegalStateException("locked")
        whenever(deleteCategoryUseCase.invoke(any())).thenThrow(byCategory)
        whenever(deleteCategoryUseCase.byId(any())).thenThrow(byId)

        withCrashlytics { crashlytics ->
            val viewModel = newViewModel()
            val effects = collectEffects(viewModel)

            viewModel.processIntent(CategoriesIntent.CategoryDelete(MARVEL))
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.isLoading).isFalse()
            viewModel.processIntent(CategoriesIntent.DeleteCategoryById(DC.id))
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.isLoading).isFalse()

            assertThat(effects)
                .containsExactly(toast("not deleted"), toast("not deleted"))
                .inOrder()
            verify(crashlytics).recordException(byCategory)
            verify(crashlytics).recordException(byId)
        }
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
        val DC = Category(id = 8L, name = "DC", createdAt = 2_000L)
    }
}
