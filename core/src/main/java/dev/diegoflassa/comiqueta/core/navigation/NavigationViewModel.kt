
@file:Suppress("unused")

package dev.diegoflassa.comiqueta.core.navigation

import android.net.Uri
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private const val TAG = "NavigationViewModel"

@HiltViewModel
class NavigationViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow(NavigationUIState()) // Uses NavigationUIState
    val state: StateFlow<NavigationUIState> = _state.asStateFlow() // Uses NavigationUIState

    /**
     * Processes the given navigation intent and updates the state accordingly.
     * This is the central logic for handling all navigation actions.
     *
     * @param intent The navigation intent to process.
     */
    fun processIntent(intent: NavigationIntent) {
        _state.update { currentState -> // currentState is of type NavigationUIState
            when (intent) {
                is NavigationIntent.NavigateTo -> {
                    // Avoid adding duplicate screen if it's already at the top
                    if (currentState.backStack.lastOrNull() != intent.screen) {
                        currentState.copy(backStack = currentState.backStack + intent.screen)
                    } else {
                        TimberLogger.logD(
                            TAG,
                            "[Comiqueta][Navigation] NavigateTo ignored: ${intent.screen::class.simpleName} is already on top"
                        )
                        currentState // No change
                    }
                }

                is NavigationIntent.GoToHome -> {
                    // Navigate to Home.
                    // Current logic adds Home to the stack if not already at the top.
                    // Change to if a true "clear stack and go home" is needed, e.g.,
                    // currentState.copy(backStack = listOf(Screen.Home))
                    if (currentState.backStack.lastOrNull() != Screen.Home) {
                        currentState.copy(backStack = currentState.backStack + Screen.Home)
                    } else {
                        currentState // No change
                    }
                }

                is NavigationIntent.GoBack -> {
                    // Go back if there's more than one screen in the stack
                    if (currentState.backStack.size > 1) {
                        currentState.copy(backStack = currentState.backStack.dropLast(1))
                    } else {
                        // The app's back is off on the first screen (ComiquetaRoot), so the system back leaves the app
                        // there; a goBack() that still lands here changes nothing.
                        TimberLogger.logD(TAG, "[Comiqueta][Navigation] GoBack ignored: already on the first screen")
                        currentState
                    }
                }

                is NavigationIntent.ReplaceAll -> {
                    // Replace the entire back stack with the new screen
                    currentState.copy(backStack = listOf(intent.screen))
                }
            }
        }
    }

    // --- Convenience functions that dispatch intents ---
    // These maintain a similar API to the previous version for ease of use from the UI,
    // but now delegate to the MVI pattern's intent processing.

    /**
     * Navigates to a new screen by sending a [NavigationIntent.NavigateTo].
     * Adds the screen to the top of the back stack.
     *
     * @param screen The destination screen to navigate to.
     */
    fun navigateTo(screen: Screen) {
        processIntent(NavigationIntent.NavigateTo(screen))
    }

    /**
     * Navigates to the Categories screen.
     */
    fun navigateToViewer(comicPath: Uri) {
        processIntent(NavigationIntent.NavigateTo(Screen.Viewer(comicPath)))
    }

    /**
     * Navigates to the Categories screen.
     */
    fun navigateToCategories() {
        processIntent(NavigationIntent.NavigateTo(Screen.Categories))
    }

    /**
     * Navigates to the Settings screen.
     */
    fun navigateToSettings() {
        processIntent(NavigationIntent.NavigateTo(Screen.Settings))
    }

    /**
     * Goes to the Home screen by sending a [NavigationIntent.GoToHome].
     * (Current implementation adds Home to stack if not already at top).
     */
    fun goToHome() {
        processIntent(NavigationIntent.GoToHome)
    }

    /**
     * Goes back to the previous screen by sending a [NavigationIntent.GoBack].
     * Removes the current screen from the top of the back stack.
     * On the first screen it changes nothing.
     */
    fun goBack() {
        processIntent(NavigationIntent.GoBack)
    }

    /**
     * Clears the entire back stack and navigates to the given screen
     * by sending a [NavigationIntent.ReplaceAll].
     *
     * @param screen The screen to become the new single entry in the back stack.
     */
    fun replaceAll(screen: Screen) {
        processIntent(NavigationIntent.ReplaceAll(screen))
    }
}
