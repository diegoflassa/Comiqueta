package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeUIState

/** The round button that adds a folder of comics: in the cut-out of the bottom bar, or at the head of the rail. */
@Composable
internal fun AddFolderButton(
    uiState: HomeUIState?,
    diameter: Dp,
    iconSize: Dp,
    modifier: Modifier = Modifier,
    onIntent: ((HomeIntent) -> Unit)? = null,
) {
    FloatingActionButton(
        // The early return is this FAB's `enabled` (an M3 FAB takes none), read from the phase of the
        // ViewModel's add-folder ActionGuard, which claims, blocks and logs (UI_RULES §19).
        onClick = {
            if (uiState?.isAddFolderInFlight == true) return@FloatingActionButton
            onIntent?.invoke(HomeIntent.AddFolderClicked)
        },
        modifier = modifier
            .size(diameter)
            .testTag(HomeBottomAppBarTestTags.ACTION),
        shape = CircleShape,
        containerColor = ComiquetaTheme.colorScheme.primary,
        contentColor = ComiquetaTheme.colorScheme.onPrimary,
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
        ),
    ) {
        Icon(
            modifier = Modifier.size(iconSize),
            imageVector = Icons.Filled.Add,
            contentDescription = stringResource(R.string.add_fab_description)
        )
    }
}

// region Previews
@Preview(name = "AddFolderButton · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "AddFolderButton · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun AddFolderButtonDefaultPreview() {
    ComiquetaThemeContent {
        Surface { AddFolderButton(uiState = null, diameter = 56.dp, iconSize = 24.dp) }
    }
}
// endregion
