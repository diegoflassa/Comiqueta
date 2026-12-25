package dev.diegoflassa.comiqueta.core.navigation

sealed interface NavigationIntent {
    data class NavigateTo(val screen: Screen) : NavigationIntent
    data class Restore(val backStack: List<Screen>) : NavigationIntent
    data object GoToHome : NavigationIntent
    data object GoBack : NavigationIntent
}
