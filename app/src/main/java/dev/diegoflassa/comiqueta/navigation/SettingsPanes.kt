package dev.diegoflassa.comiqueta.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.PaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.LocalListDetailSceneScope
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toRect
import androidx.navigation3.scene.SceneStrategy
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.ui.adaptive.Fold
import dev.diegoflassa.comiqueta.core.ui.adaptive.WidthClass
import dev.diegoflassa.comiqueta.core.ui.adaptive.WindowLayout
import dev.diegoflassa.comiqueta.settings.ui.components.SettingsDetailPlaceholder

/**
 * Settings and Categories side by side, from 840 dp: Settings keeps the start of the window, and Categories has the
 * rest once it is opened. In a narrower window this gives no scene, and each screen has the window to itself. The back
 * stack is the same list either way.
 *
 * Back belongs to the screens and their guard. The scene's own handler stays off because the default
 * `backNavigationBehavior` only answers a back that changes which panes show, and here both always do. With `PopLatest`
 * it would answer above Settings, unguarded, in a window that widened with Settings open.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun rememberSettingsPanes(windowLayout: WindowLayout): SceneStrategy<Screen> =
    rememberListDetailSceneStrategy(
        directive = remember(windowLayout) { directiveFor(windowLayout) },
    )

/** Decided from the app's one [WindowLayout], so that the panes agree with everything else on the screen. */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
private fun directiveFor(windowLayout: WindowLayout): PaneScaffoldDirective = PaneScaffoldDirective.Default.copy(
    maxHorizontalPartitions = if (windowLayout.widthClass >= WidthClass.EXPANDED) 2 else 1,
    // The list's width; the detail takes what is left
    defaultPanePreferredWidth = when (windowLayout.widthClass) {
        WidthClass.EXTRA_LARGE -> 480.dp
        WidthClass.LARGE -> 420.dp
        else -> 360.dp
    },
    // A hinge running down the window is where the panes meet
    excludedBounds = listOfNotNull((windowLayout.fold as? Fold.Book)?.hinge?.toRect()),
)

/** Marks Settings as the list, with what shows beside it until Categories is opened. */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun settingsPane(): Map<String, Any> = ListDetailSceneStrategy.listPane {
    SettingsDetailPlaceholder(Modifier.meetingOtherPaneAt(WindowInsetsSides.Start))
}

/** Marks Categories as the detail. */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
internal fun categoriesPane(): Map<String, Any> = ListDetailSceneStrategy.detailPane()

/** Whether the screen asking is one of the two panes, and so not alone in the window. */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
internal fun isInPane(): Boolean = LocalListDetailSceneScope.current != null

/**
 * Leaves out the system bars and the camera on [side], where the other pane is: they are at the edge of the window,
 * not of this pane.
 */
@Composable
internal fun Modifier.meetingOtherPaneAt(side: WindowInsetsSides): Modifier =
    if (isInPane()) consumeWindowInsets(WindowInsets.safeDrawing.only(side)) else this
