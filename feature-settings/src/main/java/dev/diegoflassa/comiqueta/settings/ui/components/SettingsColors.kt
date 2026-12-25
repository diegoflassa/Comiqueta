package dev.diegoflassa.comiqueta.settings.ui.components

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme

// Each scheme mixes a white ground with a near-black one, so a colour here is chosen for what it is drawn on.
// SettingsScreenContrastTest measures the result.

/** How far a secondary line is faded from the colour of the title above it. */
private const val SECONDARY_ALPHA = 0.8f

/** Secondary text drawn on the page itself. */
internal val pageSecondaryText: Color
    @Composable @ReadOnlyComposable
    get() = ComiquetaTheme.colorScheme.onBackground.copy(alpha = SECONDARY_ALPHA)

/**
 * A Settings row is drawn on `surface`, and Material gives its second line, icon and trailing content
 * `onSurfaceVariant`. This palette pairs that one with its white `surfaceVariant`: on the near-black row of the dark
 * scheme it cannot be seen.
 */
@Composable
internal fun settingsRowColors(): ListItemColors {
    val onRow = ComiquetaTheme.colorScheme.onSurface
    return ListItemDefaults.colors(
        leadingContentColor = onRow,
        trailingContentColor = onRow,
        supportingContentColor = onRow.copy(alpha = SECONDARY_ALPHA),
    )
}

/**
 * Material fills the track of a switch that is on with `primary`, which is the colour of the row itself in the dark
 * scheme and a light grey on a light row in the other. `secondary` stands out from the row in both.
 */
@Composable
internal fun settingsSwitchColors(): SwitchColors = SwitchDefaults.colors(
    checkedTrackColor = ComiquetaTheme.colorScheme.secondary,
    checkedThumbColor = ComiquetaTheme.colorScheme.onSecondary,
)
