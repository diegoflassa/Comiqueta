package dev.diegoflassa.comiqueta.home.ui.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * The home screen's previews draw the real screen from plain lists. A preview runs no effects, so the paged items have
 * to be there on the first composition, before anything has collected them.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PreviewPagingItemsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the items are there on the first composition`() {
        var firstCount: Int? = null

        composeRule.setContent {
            val items = rememberPreviewLazyPagingItems(listOf("Akira", "Monster"))
            if (firstCount == null) firstCount = items.itemCount
        }

        assertThat(firstCount).isEqualTo(2)
    }
}
