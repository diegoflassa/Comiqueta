package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.enums.BottomNavItems
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent

@StringRes
private fun BottomNavItems.emptyMessage(): Int = when (this) {
    BottomNavItems.HOME -> R.string.empty_state_message
    BottomNavItems.READ -> R.string.home_widgets_empty_read
    BottomNavItems.NEW -> R.string.home_widgets_empty_new
    BottomNavItems.FAVORITES -> R.string.home_widgets_empty_favorites
}

@Composable
fun EmptyStateContent(
    modifier: Modifier = Modifier,
    tab: BottomNavItems = BottomNavItems.HOME,
    addFolderInFlight: Boolean = false,
    onIntent: ((HomeIntent) -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp.scaled()),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.empty_state_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp.scaled()))
            Text(
                text = stringResource(tab.emptyMessage()),
                textAlign = TextAlign.Center,
            )
            // A tab that shows part of the library is not empty for want of a folder
            if (tab != BottomNavItems.HOME) return@Column
            Spacer(modifier = Modifier.height(16.dp.scaled()))
            // The early return is this button's `enabled` (an M3 FAB takes none), read from the phase of the
            // ViewModel's add-folder ActionGuard, which claims, blocks and logs (UI_RULES §19).
            ExtendedFloatingActionButton(
                onClick = {
                    if (addFolderInFlight) return@ExtendedFloatingActionButton
                    onIntent?.invoke(HomeIntent.AddFolderClicked)
                },
                icon = {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = stringResource(R.string.add_folder_button)
                    )
                },
                text = { Text(stringResource(R.string.add_folder_button)) }
            )
        }
    }
}
