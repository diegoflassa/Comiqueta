package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import dev.diegoflassa.comiqueta.core.theme.ComiquetaTheme
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.theme.getOutlinedTextFieldDefaultsColors
import dev.diegoflassa.comiqueta.core.ui.extensions.scaled
import dev.diegoflassa.comiqueta.home.R

// Material closes up the text's 16 dp start padding by the 12 dp its 48 dp leaves to each side of a 24 dp icon. With
// that minimum overridden it closes up nothing, so the 12 dp are taken off here.
private val TextStartPadding = 4.dp

/**
 * The library's search box. The design makes it lower than Material's text field, whose 16 dp of padding above and
 * below the text left no room for the text in a short window, so that padding is taken away and the text is centred
 * in the design's height. That height is a minimum: a larger font grows the box.
 */
@Composable
internal fun ComicSearchField(state: TextFieldState) {
    // Material gives a leading icon 48 dp each way. The search icon is not a button, so it keeps only the width: the
    // height would set the box's.
    val iconSlotWidth = LocalMinimumInteractiveComponentSize.current
    val iconSize = ComiquetaTheme.dimen.iconSize.scaled()
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
        // §19 exempt: the search field accumulates; a guard would drop typed characters.
        OutlinedTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = ComiquetaTheme.dimen.searchTopPadding,
                    bottom = ComiquetaTheme.dimen.searchBottomPadding,
                    start = ComiquetaTheme.dimen.searchHorizontalPadding,
                    end = ComiquetaTheme.dimen.searchHorizontalPadding
                )
                .heightIn(min = ComiquetaTheme.dimen.inputHeight.scaled())
                .clip(RoundedCornerShape(ComiquetaTheme.dimen.searchRoundedCorner.scaled())),
            placeholder = {
                Text(
                    text = stringResource(R.string.search_comics_placeholder),
                    style = ComiquetaTheme.typography.searchText.scaled()
                )
            },
            leadingIcon = {
                Icon(
                    modifier = Modifier
                        .padding(horizontal = ((iconSlotWidth - iconSize) / 2).coerceAtLeast(0.dp))
                        .size(iconSize),
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.search_icon_description),
                    tint = ComiquetaTheme.colorScheme.onSurfaceVariant
                )
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            colors = getOutlinedTextFieldDefaultsColors(),
            contentPadding = OutlinedTextFieldDefaults.contentPaddingWithoutLabel(
                start = TextStartPadding,
                top = 0.dp,
                bottom = 0.dp
            ),
        )
    }
}

// region Previews
@Preview(name = "ComicSearchField · Empty · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicSearchField · Empty · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicSearchFieldEmptyPreview() {
    ComiquetaThemeContent {
        ComicSearchField(state = rememberTextFieldState())
    }
}

@Preview(name = "ComicSearchField · Typed · Phone", showBackground = true, locale = "en", device = "spec:width=1080px,height=2520px,dpi=420")
@Preview(name = "ComicSearchField · Typed · Tablet", showBackground = true, locale = "en", device = "spec:width=1200px,height=2000px,dpi=240")
@Composable
private fun ComicSearchFieldTypedPreview() {
    ComiquetaThemeContent {
        ComicSearchField(state = rememberTextFieldState("Spider-Man"))
    }
}
// endregion
