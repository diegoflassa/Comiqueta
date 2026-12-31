package dev.diegoflassa.comiqueta.home.ui.widgets

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidth
import dev.diegoflassa.comiqueta.core.ui.widgets.ReadableWidths
import dev.diegoflassa.comiqueta.home.R

/**
 * The library's search box: Material's text field, 56 dp high and at most as wide as a form. While it holds text it
 * offers to clear it. The keyboard's Search key puts the keyboard away, the list already showing what was found.
 */
@Composable
internal fun ComicSearchField(state: TextFieldState, modifier: Modifier = Modifier, onClear: () -> Unit = {}) {
    val focusManager = LocalFocusManager.current
    ReadableWidth(maxWidth = ReadableWidths.text, modifier = modifier) {
        // §19 exempt: the search field accumulates; a guard would drop typed characters.
        OutlinedTextField(
            state = state,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = stringResource(R.string.search_comics_placeholder),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.search_icon_description)
                )
            },
            trailingIcon = if (state.text.isEmpty()) {
                null
            } else {
                {
                    // §19 exempt: clearing an empty box changes nothing, so a second tap has nothing to repeat.
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.home_widgets_clear_search)
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = { focusManager.clearFocus() },
            lineLimits = TextFieldLineLimits.SingleLine,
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
