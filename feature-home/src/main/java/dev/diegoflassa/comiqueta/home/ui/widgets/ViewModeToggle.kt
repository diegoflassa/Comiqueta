package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.ViewMode
import dev.diegoflassa.comiqueta.core.R as CoreR

/** The list and grid choice of a section's header: one control, with the view in use filled and ticked. */
@Composable
internal fun ViewModeToggle(choice: ViewModeChoice, modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        ViewMode.entries.forEachIndexed { index, mode ->
            val (icon, description) = when (mode) {
                ViewMode.LIST -> CoreR.drawable.ic_list to R.string.view_as_list_description
                ViewMode.GRID -> CoreR.drawable.ic_grid to R.string.view_as_grid_description
            }
            val isSelected = choice.current == mode
            // §19 exempt: picks a view mode, and does nothing when it is already the current one.
            SegmentedButton(
                selected = isSelected,
                onClick = { if (!isSelected) choice.onChange?.invoke(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = ViewMode.entries.size)
            ) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = stringResource(description),
                    modifier = Modifier.size(SegmentedButtonDefaults.IconSize)
                )
            }
        }
    }
}
