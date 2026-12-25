package dev.diegoflassa.comiqueta.core.navigation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** Putting back the screens the app was on when Android closed it: at a fresh start only. */
class NavigationViewModelRestoreTest {

    private val viewModel = NavigationViewModel()
    private val backStack get() = viewModel.state.value.backStack

    @Test
    fun `a fresh start goes back to the saved screens, and back from there reaches Home`() {
        viewModel.restore(listOf(Screen.Home, Screen.Settings))
        assertThat(backStack).containsExactly(Screen.Home, Screen.Settings).inOrder()

        viewModel.goBack()
        assertThat(backStack).containsExactly(Screen.Home)
    }

    @Test
    fun `an app that has already moved stays where it is`() {
        viewModel.navigateTo(Screen.Statistics)

        viewModel.restore(listOf(Screen.Home, Screen.Settings))

        assertThat(backStack).containsExactly(Screen.Home, Screen.Statistics).inOrder()
    }

    @Test
    fun `an empty back stack leaves the app on Home`() {
        viewModel.restore(emptyList())

        assertThat(backStack).containsExactly(Screen.Home)
    }
}
