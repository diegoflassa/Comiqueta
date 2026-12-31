package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import dev.diegoflassa.comiqueta.core.theme.ComiquetaThemeContent
import dev.diegoflassa.comiqueta.settings.R
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What the Settings screen keeps and re-reads: an open question survives the screen being built again, permissions are
 * read again on every return, and each of their states says what is true.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsScreenReturnTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val fixture = SettingsViewModelFixture(context)

    @Test
    fun `an open question is still there after the screen is rebuilt, and confirms once`() {
        val viewModel = fixture.create()
        val tester = StateRestorationTester(composeRule)
        tester.setContent { Screen(viewModel) }
        composeRule.waitForIdle()
        scrollTo(R.string.settings_data_rescan_folders_title).performClick()
        composeRule.waitForIdle()

        tester.emulateSavedInstanceStateRestore()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(SettingsScreenTestTags.CONFIRM_DIALOG).assertExists()
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText(context.getString(R.string.confirm_rescan_folders_action)).performTouchInput {
            click()
            click()
        }
        composeRule.mainClock.autoAdvance = true
        composeRule.waitForIdle()

        verify(fixture.enqueueScan, times(1)).invoke(null)
    }

    @Test
    fun `a permission changed while away is shown on return`() {
        whenever(fixture.refreshPermissionDisplayStatus.invoke(any())).thenReturn(
            mapOf(PERMISSION to PermissionDisplayStatus(isGranted = false, shouldShowRationale = false)),
            mapOf(PERMISSION to PermissionDisplayStatus(isGranted = true, shouldShowRationale = false))
        )
        val viewModel = fixture.create()
        val owner = ResumableOwner()
        composeRule.runOnUiThread { owner.move(Lifecycle.Event.ON_RESUME) }
        composeRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) { Screen(viewModel) }
        }
        composeRule.waitForIdle()
        scrollTo(R.string.settings_permission_status_not_allowed).assertExists()

        composeRule.runOnUiThread {
            owner.move(Lifecycle.Event.ON_PAUSE)
            owner.move(Lifecycle.Event.ON_RESUME)
        }
        composeRule.waitForIdle()

        scrollTo(R.string.settings_permissions_all_allowed).assertExists()
        assertAbsent(R.string.settings_permission_status_not_allowed)
    }

    @Test
    fun `a refusal found on return opens the folded permissions`() {
        whenever(fixture.refreshPermissionDisplayStatus.invoke(any())).thenReturn(
            mapOf(PERMISSION to PermissionDisplayStatus(isGranted = true, shouldShowRationale = false)),
            mapOf(PERMISSION to PermissionDisplayStatus(isGranted = false, shouldShowRationale = false))
        )
        val viewModel = fixture.create()
        val owner = ResumableOwner()
        composeRule.runOnUiThread { owner.move(Lifecycle.Event.ON_RESUME) }
        composeRule.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) { Screen(viewModel) }
        }
        composeRule.waitForIdle()
        scrollTo(R.string.settings_permissions_all_allowed).assertExists()

        composeRule.runOnUiThread {
            owner.move(Lifecycle.Event.ON_PAUSE)
            owner.move(Lifecycle.Event.ON_RESUME)
        }
        composeRule.waitForIdle()

        scrollTo(R.string.settings_permission_status_not_allowed).assertExists()
    }

    @Test
    fun `a permission never asked for says it is not allowed yet and offers Allow`() {
        show(PermissionDisplayStatus(isGranted = false, shouldShowRationale = false))

        assertShown(R.string.settings_permission_status_not_allowed, R.string.settings_button_grant_permission)
        assertAbsent(
            R.string.settings_permission_denied_permanently_message,
            R.string.settings_button_open_app_settings
        )
    }

    @Test
    fun `a permission that may be asked again offers Allow with its reason`() {
        show(PermissionDisplayStatus(isGranted = false, shouldShowRationale = true))

        assertShown(
            R.string.settings_permission_status_not_allowed,
            R.string.settings_button_grant_permission,
            R.string.permission_notifications_rationale
        )
        assertAbsent(R.string.settings_permission_denied_permanently_message)
    }

    @Test
    fun `a permission refused for good offers the app settings`() {
        show(PermissionDisplayStatus(isGranted = false, shouldShowRationale = false, isRefusedForGood = true))

        assertShown(
            R.string.settings_button_open_app_settings,
            R.string.settings_permission_denied_permanently_message
        )
        assertAbsent(R.string.settings_button_grant_permission)
    }

    @Test
    fun `allowed permissions are one line that opens to them and closes again`() {
        show(PermissionDisplayStatus(isGranted = true, shouldShowRationale = false))
        val allAllowed = scrollTo(R.string.settings_permissions_all_allowed)
        assertAbsent(R.string.settings_permission_status_granted)

        allAllowed.performClick()
        composeRule.waitForIdle()

        assertShown(R.string.settings_permission_status_granted)
        // The button reads like the screen's title, so it is told apart by being clickable.
        composeRule.onNode(hasText(text(R.string.settings_button_app_settings)) and hasClickAction()).assertExists()
        assertAbsent(R.string.settings_button_grant_permission)

        scrollTo(R.string.settings_permissions_all_allowed).performClick()
        composeRule.waitForIdle()

        assertAbsent(R.string.settings_permission_status_granted)
    }

    @Composable
    private fun Screen(viewModel: SettingsViewModel) {
        ComiquetaThemeContent {
            SettingsScreen(
                navigationViewModel = null,
                settingsViewModel = viewModel,
                privacyViewModel = privacyViewModel(),
                appChoicesViewModel = appChoicesViewModel()
            )
        }
    }

    private fun show(status: PermissionDisplayStatus) {
        val state = SettingsUIState(isLoading = false, permissionDisplayStatuses = mapOf(PERMISSION to status))
        composeRule.setContent {
            ComiquetaThemeContent { SettingsScreenContent(uiState = state, onBack = {}, onIntent = {}) }
        }
        composeRule.waitForIdle()
    }

    private fun text(id: Int) = context.getString(id)

    private fun assertShown(vararg ids: Int) =
        ids.forEach { scrollTo(it).assertExists() }

    private fun assertAbsent(vararg ids: Int) =
        ids.forEach { composeRule.onAllNodesWithText(text(it)).assertCountEquals(0) }

    /** The settings list is lazy, so an entry below the fold is not composed until it is scrolled to. */
    private fun scrollTo(textId: Int) = context.getString(textId).let { label ->
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(label))
        composeRule.onNodeWithText(label)
    }

    /** A lifecycle the test walks by hand, as the system does when the user leaves the app and comes back. */
    private class ResumableOwner : LifecycleOwner {
        private val registry = LifecycleRegistry.createUnsafe(this)
        override val lifecycle: Lifecycle get() = registry
        fun move(event: Lifecycle.Event) = registry.handleLifecycleEvent(event)
    }

    private companion object {
        const val PERMISSION = Manifest.permission.POST_NOTIFICATIONS
    }
}
