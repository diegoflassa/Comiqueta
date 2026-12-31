package dev.diegoflassa.comiqueta.categories.ui

import android.content.Context
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.Category
import dev.diegoflassa.comiqueta.core.domain.usecase.category.GetCategoriesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

/**
 * Loading the categories again after a failure. Pins the defect Retry would otherwise have brought: each load started
 * a collector of its own and left the one before it running.
 */
@ExperimentalCoroutinesApi
class CategoriesViewModelRetryTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getCategoriesUseCase: GetCategoriesUseCase = mock()
    private val context: Context = mock()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(context.getString(any())).thenReturn("message")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loading again leaves one collector`() = runTest(testDispatcher) {
        val stored = MutableStateFlow(listOf(MARVEL))
        whenever(getCategoriesUseCase.invoke()).thenReturn(stored)
        val viewModel = newViewModel()
        advanceUntilIdle()

        viewModel.processIntent(CategoriesIntent.LoadCategories)
        viewModel.processIntent(CategoriesIntent.LoadCategories)
        advanceUntilIdle()

        assertThat(stored.subscriptionCount.value).isEqualTo(1)
        assertThat(viewModel.uiState.value.categories).containsExactly(MARVEL)
    }

    @Test
    fun `loading again after a failure lists the categories and takes the error away`() = runTest(testDispatcher) {
        whenever(getCategoriesUseCase.invoke())
            .thenReturn(flow { throw IllegalStateException("disk") })
            .thenReturn(flowOf(listOf(MARVEL)))

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            val crashlytics: FirebaseCrashlytics = mock()
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
            val viewModel = newViewModel()
            advanceUntilIdle()
            assertThat(viewModel.uiState.value.error).isEqualTo("message")

            viewModel.processIntent(CategoriesIntent.LoadCategories)
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.error).isNull()
            assertThat(viewModel.uiState.value.categories).containsExactly(MARVEL)
        }
    }

    private fun newViewModel() = CategoriesViewModel(getCategoriesUseCase, mock(), mock(), mock(), context)

    private companion object {
        val MARVEL = Category(id = 7L, name = "Marvel", createdAt = 1_000L)
    }
}
