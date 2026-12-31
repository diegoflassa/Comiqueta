package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.navigation.Screen
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.core.ui.guard.rememberBounceGuard
import dev.diegoflassa.comiqueta.home.R
import dev.diegoflassa.comiqueta.home.ui.home.HomeIntent
import dev.diegoflassa.comiqueta.home.ui.home.HomeScreenTestTags

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomeTopBar(onIntent: ((HomeIntent) -> Unit)?) {
    TopAppBar(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        title = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(start = ComiquetaTheme.dimen.appBarHorizontalPadding),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    stringResource(R.string.app_name),
                    style = ComiquetaTheme.typography.comiquetaTitleText.scaled()
                )
            }
        },
        actions = { HomeTopBarActions(onIntent = onIntent) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ComiquetaTheme.colorScheme.background,
            titleContentColor = ComiquetaTheme.colorScheme.onBackground,
            actionIconContentColor = ComiquetaTheme.colorScheme.onBackground
        )
    )
}

@Composable
private fun HomeTopBarActions(onIntent: ((HomeIntent) -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .padding(end = ComiquetaTheme.dimen.appBarHorizontalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val statisticsGuard = rememberBounceGuard("[Comiqueta][Home] Statistics")
        val settingsGuard = rememberBounceGuard("[Comiqueta][Home] Settings")
        IconButton(
            onClick = { statisticsGuard.run { onIntent?.invoke(HomeIntent.NavigateTo(Screen.Statistics)) } },
            enabled = !statisticsGuard.isLocked,
            modifier = Modifier.testTag(HomeScreenTestTags.STATISTICS_BUTTON)
        ) {
            Icon(
                modifier = Modifier.size(ComiquetaTheme.dimen.iconSettings.scaled()),
                imageVector = Icons.Outlined.Analytics,
                contentDescription = stringResource(R.string.statistics_title)
            )
        }
        IconButton(
            onClick = { settingsGuard.run { onIntent?.invoke(HomeIntent.NavigateTo(Screen.Settings)) } },
            enabled = !settingsGuard.isLocked,
            modifier = Modifier.testTag(HomeScreenTestTags.SETTINGS_BUTTON)
        ) {
            Icon(
                modifier = Modifier.size(ComiquetaTheme.dimen.iconSettings.scaled()),
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.top_bar_settings_icon_desc)
            )
        }
    }
}

// region Previews
@Preview(name = "HomeTopBar · Default · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "HomeTopBar · Default · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun HomeTopBarDefaultPreview() {
    ComiquetaThemeContent { HomeTopBar(onIntent = null) }
}
// endregion
