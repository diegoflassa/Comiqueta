package dev.diegoflassa.comiqueta.home.ui.widgets

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.bottomAppBarSelectedIcon
import dev.diegoflassa.comiqueta.core.theme.bottomAppBarSelectedText
import dev.diegoflassa.comiqueta.core.theme.bottomAppBarUnselectedIcon
import dev.diegoflassa.comiqueta.core.theme.bottomAppBarUnselectedText
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard

@Composable
fun BottomNavItem(
    look: BottomNavItemLook,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val navGuard = rememberBounceGuard("[Comiqueta][Home] Nav")
    Column(
        modifier = modifier
            .fillMaxSize()
            .selectable(selected = isSelected, enabled = !navGuard.isLocked, role = Role.Tab) {
                navGuard.run(onClick)
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            modifier = Modifier.size(look.iconSize),
            imageVector = look.icon,
            // The label says it, and a reader would hear it twice
            contentDescription = null,
            tint = if (isSelected) ComiquetaTheme.colorScheme.bottomAppBarSelectedIcon else ComiquetaTheme.colorScheme.bottomAppBarUnselectedIcon
        )
        Text(
            text = look.label,
            color = if (isSelected) ComiquetaTheme.colorScheme.bottomAppBarSelectedText else ComiquetaTheme.colorScheme.bottomAppBarUnselectedText,
            style = look.textStyle
        )
    }
}

// --- BottomNavItem Previews ---

@Composable
private fun PreviewItem(icon: ImageVector, label: String, isSelected: Boolean) {
    val look = BottomNavItemLook(icon, label, ComiquetaTheme.dimen.bottomAppBarIconSize.scaled(), ComiquetaTheme.typography.bottomAppBarText)
    BottomNavItem(look = look, isSelected = isSelected, onClick = {})
}

@Preview(name = "BottomNavItem · Home Selected · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "BottomNavItem · Home Selected · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun BottomNavItemHomeSelectedPreview() {
    ComiquetaThemeContent {
        Surface { PreviewItem(Icons.Filled.Home, "Home", isSelected = true) }
    }
}

@Preview(name = "BottomNavItem · Home Selected · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BottomNavItemHomeSelectedDarkPreview() {
    ComiquetaThemeContent {
        Surface { PreviewItem(Icons.Filled.Home, "Home", isSelected = true) }
    }
}

@Preview(name = "BottomNavItem · Favorites Unselected · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "BottomNavItem · Favorites Unselected · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun BottomNavItemFavoritesUnselectedPreview() {
    ComiquetaThemeContent {
        Surface { PreviewItem(Icons.Filled.Favorite, "Favorites", isSelected = false) }
    }
}

@Preview(name = "BottomNavItem · Favorites Unselected · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BottomNavItemFavoritesUnselectedDarkPreview() {
    ComiquetaThemeContent {
        Surface { PreviewItem(Icons.Filled.Favorite, "Favorites", isSelected = false) }
    }
}

@Preview(name = "BottomNavItem · Settings Unselected · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "BottomNavItem · Settings Unselected · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun BottomNavItemSettingsUnselectedPreview() {
    ComiquetaThemeContent {
        Surface { PreviewItem(Icons.Filled.Settings, "Settings", isSelected = false) }
    }
}

@Preview(name = "BottomNavItem · Settings Unselected · Phone · Dark", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BottomNavItemSettingsUnselectedDarkPreview() {
    ComiquetaThemeContent {
        Surface { PreviewItem(Icons.Filled.Settings, "Settings", isSelected = false) }
    }
}
