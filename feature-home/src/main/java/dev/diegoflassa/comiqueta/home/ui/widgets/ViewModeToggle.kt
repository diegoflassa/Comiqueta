package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import kotlin.math.sqrt
import dev.diegoflassa.comiqueta.core.R as CoreR

/** The list and grid buttons of a section's header. The one in use says that it is selected. */
@Composable
internal fun RowScope.ViewModeToggle(choice: ViewModeChoice) {
    // The icons grow with the screen, and the round button grows with them once their corners would reach its edge: a
    // square fits in a circle up to its diagonal. Below that it keeps Material's size.
    val iconSize = 21.dp.scaled()

    // §19 exempt, both buttons: each picks a view mode and does nothing when it is already the current one.
    Spacer(modifier = Modifier.width(ComiquetaTheme.dimen.spacerSmall.scaled()))
    ViewModeButton(ViewMode.LIST, choice, iconSize)
    Spacer(modifier = Modifier.width(ComiquetaTheme.dimen.spacerSmall.scaled()))
    ViewModeButton(ViewMode.GRID, choice, iconSize)
}

@Composable
private fun ViewModeButton(mode: ViewMode, choice: ViewModeChoice, iconSize: Dp) {
    val isSelected = choice.current == mode
    val buttonSize = iconSize * sqrt(2f)
    val (icon, description) = when (mode) {
        ViewMode.LIST -> CoreR.drawable.ic_list to R.string.view_as_list_description
        ViewMode.GRID -> CoreR.drawable.ic_grid to R.string.view_as_grid_description
    }
    IconButton(
        modifier = Modifier
            .sizeIn(minWidth = buttonSize, minHeight = buttonSize)
            .semantics { selected = isSelected },
        onClick = { if (!isSelected) choice.onChange?.invoke(mode) }
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = stringResource(description),
            modifier = Modifier.size(iconSize),
            tint = if (isSelected) ComiquetaTheme.colorScheme.primary else ComiquetaTheme.colorScheme.onSurfaceVariant
        )
    }
}
