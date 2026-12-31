package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.SavedStateHandle
import com.google.common.truth.Truth.assertThat
import dev.diegoflassa.comiqueta.settings.data.model.PermissionDisplayStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.any
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A permission is "refused for good" only after a request came back refused with no rationale. Before any request it is
 * just not allowed yet, although Android answers both with the same two values.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsPermissionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val context: Context = mock()
    private val activity: Activity = mock()
    private val fixture = SettingsViewModelFixture(context)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(context.getString(any())).thenReturn("message")
        whenever(context.checkPermission(any(), any(), any())).thenReturn(PackageManager.PERMISSION_DENIED)
        whenever(fixture.getRelevantOsPermissions.invoke()).thenReturn(listOf(PERMISSION))
        whenever(context.getString(any(), anyVararg())).thenReturn("message")
        answerRefresh(isGranted = false, shouldShowRationale = false)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `before any request a permission is not refused for good`() = runTest(testDispatcher) {
        val viewModel = fixture.create()
        viewModel.processIntent(SettingsIntent.RefreshPermissionStatuses(activity))
        advanceUntilIdle()

        assertThat(viewModel.isRefusedForGood()).isFalse()
    }

    @Test
    fun `a refusal with no rationale lasts through a refresh and process death`() = runTest(testDispatcher) {
        val savedState = SavedStateHandle()
        val viewModel = fixture.create(savedState)
        advanceUntilIdle()

        viewModel.answerRequest(isGranted = false, shouldShowRationale = false)
        advanceUntilIdle()
        assertThat(viewModel.isRefusedForGood()).isTrue()

        viewModel.processIntent(SettingsIntent.RefreshPermissionStatuses(activity))
        advanceUntilIdle()
        assertThat(viewModel.isRefusedForGood()).isTrue()
        assertThat(fixture.create(savedState).isRefusedForGood()).isTrue()
    }

    @Test
    fun `a refusal that may be asked again is not for good`() = runTest(testDispatcher) {
        answerRefresh(isGranted = false, shouldShowRationale = true)
        val viewModel = fixture.create()
        advanceUntilIdle()

        viewModel.answerRequest(isGranted = false, shouldShowRationale = true)
        advanceUntilIdle()

        assertThat(viewModel.isRefusedForGood()).isFalse()
    }

    @Test
    fun `a grant from system settings forgets the refusal`() = runTest(testDispatcher) {
        val savedState = SavedStateHandle()
        val viewModel = fixture.create(savedState)
        advanceUntilIdle()
        viewModel.answerRequest(isGranted = false, shouldShowRationale = false)
        advanceUntilIdle()

        answerRefresh(isGranted = true, shouldShowRationale = false)
        viewModel.processIntent(SettingsIntent.RefreshPermissionStatuses(activity))
        advanceUntilIdle()

        assertThat(viewModel.isRefusedForGood()).isFalse()
        assertThat(SettingsSavedState(savedState).refusedPermissions).isEmpty()
    }

    private fun answerRefresh(isGranted: Boolean, shouldShowRationale: Boolean) {
        whenever(fixture.refreshPermissionDisplayStatus.invoke(activity))
            .thenReturn(mapOf(PERMISSION to PermissionDisplayStatus(isGranted, shouldShowRationale)))
    }

    private fun SettingsViewModel.answerRequest(isGranted: Boolean, shouldShowRationale: Boolean) =
        processIntent(
            SettingsIntent.PermissionResults(
                mapOf(PERMISSION to PermissionDisplayStatus(isGranted, shouldShowRationale)),
                activity
            )
        )

    private fun SettingsViewModel.isRefusedForGood() =
        uiState.value.permissionDisplayStatuses.getValue(PERMISSION).isRefusedForGood

    private companion object {
        const val PERMISSION = Manifest.permission.POST_NOTIFICATIONS
    }
}
