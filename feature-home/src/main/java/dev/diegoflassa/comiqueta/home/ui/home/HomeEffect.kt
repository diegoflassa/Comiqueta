package dev.diegoflassa.comiqueta.home.ui.home

import android.net.Uri
import dev.diegoflassa.comiqueta.core.navigation.Screen

sealed interface HomeEffect {
    /** Something to tell the user once, in Home's snackbar. */
    data class ShowMessage(val message: String) : HomeEffect
    data object OpenFolderPicker : HomeEffect
    data class NavigateTo(val screen: Screen) : HomeEffect
    data object RequestNotificationPermission : HomeEffect
    data class NavigateToComicDetail(val comicPath: Uri?) : HomeEffect
}
