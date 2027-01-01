package dev.diegoflassa.comiqueta.navigation

import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import dev.diegoflassa.comiqueta.categories.ui.CategoriesPaneSample
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.ui.adaptive.LocalWindowLayout
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaBookPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaTabletopPreviews
import dev.diegoflassa.comiqueta.core.ui.preview.ComiquetaWidePreviews
import dev.diegoflassa.comiqueta.core.ui.preview.PreviewFold
import dev.diegoflassa.comiqueta.core.ui.preview.ScreenPreview
import dev.diegoflassa.comiqueta.settings.ui.SettingsPaneSample

// Settings and Categories side by side (PREVIEW_STANDARD.md §1.2)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun Panes(backStack: List<Screen>, fold: PreviewFold = PreviewFold.NONE) {
    ScreenPreview(fold) {
        NavDisplay(
            backStack = backStack,
            onBack = {},
            sceneStrategies = listOf(rememberSettingsPanes(LocalWindowLayout.current)),
            entryProvider = entryProvider {
                entry<Screen.Settings>(metadata = settingsPane()) {
                    SettingsPaneSample(Modifier.meetingOtherPaneAt(WindowInsetsSides.End))
                }
                entry<Screen.Categories>(metadata = categoriesPane()) {
                    CategoriesPaneSample(
                        modifier = Modifier.meetingOtherPaneAt(WindowInsetsSides.Start),
                        isBesideSettings = isInPane()
                    )
                }
            }
        )
    }
}

@ComiquetaWidePreviews
@Composable
private fun SettingsPanesBothPreview() {
    Panes(listOf(Screen.Settings, Screen.Categories))
}

@ComiquetaWidePreviews
@Composable
private fun SettingsPanesAlonePreview() {
    Panes(listOf(Screen.Settings))
}

@ComiquetaBookPreviews
@Composable
private fun SettingsPanesBookPreview() {
    Panes(listOf(Screen.Settings, Screen.Categories), PreviewFold.BOOK)
}

@ComiquetaTabletopPreviews
@Composable
private fun SettingsPanesTabletopPreview() {
    Panes(listOf(Screen.Settings, Screen.Categories), PreviewFold.TABLETOP)
}
