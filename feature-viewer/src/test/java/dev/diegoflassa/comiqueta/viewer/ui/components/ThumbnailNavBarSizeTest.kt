package dev.diegoflassa.comiqueta.viewer.ui.components

import android.content.Context
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.viewer.R
import dev.diegoflassa.comiqueta.viewer.ui.ViewerUIState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** A thumbnail is as large on a tablet as on a phone: the sizes no longer grow with the area of the screen. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThumbnailNavBarSizeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w411dp-h960dp-mdpi")
    fun `a thumbnail on a phone`() = assertThumbnailSize()

    @Test
    @Config(qualifiers = "w800dp-h1280dp-mdpi")
    fun `a thumbnail on a tablet`() = assertThumbnailSize()

    private fun assertThumbnailSize() {
        composeRule.setContent {
            ComiquetaThemeContent {
                ThumbnailNavBar(uiState = ViewerUIState(pageCount = 3), onPageSelected = {}, onLoadThumbnail = {})
            }
        }
        val context = ApplicationProvider.getApplicationContext<Context>()

        composeRule.onNodeWithContentDescription(context.getString(R.string.viewer_components_thumbnail_page_desc, 1))
            .assertWidthIsEqualTo(80.dp)
            .assertHeightIsEqualTo(104.dp)
    }
}
