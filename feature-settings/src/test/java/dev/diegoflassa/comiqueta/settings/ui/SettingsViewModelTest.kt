package dev.diegoflassa.comiqueta.settings.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import dev.diegoflassa.comiqueta.core.domain.model.ReadingDirection
import dev.diegoflassa.comiqueta.core.domain.model.ReadingMode
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferenceUpdate
import dev.diegoflassa.comiqueta.core.domain.model.ViewerPreferences
import dev.diegoflassa.comiqueta.core.domain.usecase.IEnqueueSafFolderScanWorkerUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.comic.ClearLibraryUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddFolderResult
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.AddMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.GetMonitoredFoldersUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.folder.RemoveMonitoredFolderUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.permission.IGetRelevantOsPermissionsUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.GetViewerPreferencesUseCase
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.UpdateViewerPreferenceUseCase
import dev.diegoflassa.comiqueta.settings.ui.permission.RefreshPermissionDisplayStatusUseCase
import dev.diegoflassa.comiqueta.settings.ui.permission.SettingsPermissions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.anyVararg
import org.mockito.kotlin.doSuspendableAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import timber.log.Timber
import java.io.IOException

/**
 * Covers what `SettingsViewModel.init` promises the screen - the reading-mode preferences it mirrors
 * out of the saved viewer preferences, the monitored folders it loads, and the permission rows it
 * seeds - and that every preference, folder and library change goes through its use case. What a
 * preference reads as before it was ever saved is the repository's answer, pinned in
 * `ViewerPreferencesRepositoryTest`.
 *
 * Runs under Robolectric because the monitored folders cross the domain as strings and become `Uri`s
 * in this ViewModel, and the stub android.jar parses no `Uri`. The `Context` stays a mock: the
 * permission rows are seeded from `Context.checkPermission`, which a mock answers per test.
 */
@ExperimentalCoroutinesApi
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val context: Context = mock()
    private val getMonitoredFoldersUseCase: GetMonitoredFoldersUseCase = mock()
    private val addMonitoredFolderUseCase: AddMonitoredFolderUseCase = mock()
    private val removeMonitoredFolderUseCase: RemoveMonitoredFolderUseCase = mock()
    private val getRelevantOsPermissionsUseCase: IGetRelevantOsPermissionsUseCase = mock()
    private val refreshPermissionDisplayStatusUseCase: RefreshPermissionDisplayStatusUseCase =
        mock()
    private val clearLibraryUseCase: ClearLibraryUseCase = mock()
    private val enqueueSafFolderScanWorkerUseCase: IEnqueueSafFolderScanWorkerUseCase = mock()
    private val getViewerPreferencesUseCase: GetViewerPreferencesUseCase = mock()
    private val updateViewerPreferenceUseCase: UpdateViewerPreferenceUseCase = mock()

    /** What a release would log: redaction is on by default, and its tree drops everything below info. */
    private val logged = mutableListOf<String>()
    private val tree = object : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority >= Log.INFO) logged += message
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        Timber.plant(tree)
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(ViewerPreferences()))
        whenever(getMonitoredFoldersUseCase.invoke()).thenReturn(flowOf(emptyList()))
        whenever(getRelevantOsPermissionsUseCase.invoke()).thenReturn(emptyList())
    }

    @After
    fun tearDown() {
        Timber.uproot(tree)
        Dispatchers.resetMain()
    }

    /**
     * Built per test rather than in [setUp]: `init` reads every stub straight away, so each test has
     * to finish arranging before the ViewModel exists.
     */
    private fun createViewModel() = SettingsViewModel(
        context,
        SettingsLibraryActions(
            context,
            getMonitoredFoldersUseCase,
            addMonitoredFolderUseCase,
            removeMonitoredFolderUseCase,
            clearLibraryUseCase,
            enqueueSafFolderScanWorkerUseCase
        ),
        SettingsPermissions(context, getRelevantOsPermissionsUseCase, refreshPermissionDisplayStatusUseCase),
        getViewerPreferencesUseCase,
        updateViewerPreferenceUseCase,
        SavedStateHandle()
    )

    @Test
    fun `leaving Settings while the folders load reports nothing`() = runTest(testDispatcher) {
        whenever(getMonitoredFoldersUseCase.invoke()).thenReturn(flow { awaitCancellation() })
        val viewModel = createViewModel()
        runCurrent()

        // A cancellation caught as a failure goes to Crashlytics, which has no Firebase app here.
        viewModel.viewModelScope.cancel()
        runCurrent()
    }

    @Test
    fun `leaving Settings while the preload count is saved reports nothing`() = runTest(testDispatcher) {
        whenever(updateViewerPreferenceUseCase.invoke(any())).doSuspendableAnswer { awaitCancellation() }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.StepViewerPagesToPreload(1))
        runCurrent()
        verify(updateViewerPreferenceUseCase).invoke(ViewerPreferenceUpdate.PagesToPreloadAhead(ViewerPreferences().pagesToPreloadAhead + 1))

        viewModel.viewModelScope.cancel()
        runCurrent()
    }

    @Test
    fun `reading mode preferences are mirrored into the state`() = runTest(testDispatcher) {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(
            flowOf(ViewerPreferences(readingMode = ReadingMode.AUTOMATIC, isPageFlipSoundEnabled = true, pageFlipSoundVolume = 80))
        )

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.readingMode).isEqualTo(ReadingMode.AUTOMATIC)
        assertThat(state.isPageFlipSoundEnabled).isTrue()
        assertThat(state.pageFlipSoundVolume).isEqualTo(80)
    }

    @Test
    fun `each reading preference is read from its own`() = runTest(testDispatcher) {
        // One changed at a time: a control wired to the wrong preference, or to a constant, shows the
        // wrong one or none, which preferences that are all changed or all untouched would never show.
        val onlyOne = listOf(
            ViewerPreferences(readingMode = ReadingMode.WEBTOON) to
                listOf(ReadingMode.WEBTOON, false, false, ReadingDirection.LEFT_TO_RIGHT),
            ViewerPreferences(isPageFlipSoundEnabled = true) to
                listOf(ReadingMode.SINGLE, true, false, ReadingDirection.LEFT_TO_RIGHT),
            ViewerPreferences(isEdgeMatchingEnabled = true) to
                listOf(ReadingMode.SINGLE, false, true, ReadingDirection.LEFT_TO_RIGHT),
            ViewerPreferences(readingDirection = ReadingDirection.RIGHT_TO_LEFT) to
                listOf(ReadingMode.SINGLE, false, false, ReadingDirection.RIGHT_TO_LEFT),
        )
        for ((preferences, expected) in onlyOne) {
            whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(preferences))
            val viewModel = createViewModel()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            val shown = listOf(
                state.readingMode,
                state.isPageFlipSoundEnabled,
                state.isEdgeMatchingEnabled,
                state.readingDirection
            )
            assertThat(shown)
                .containsExactlyElementsIn(expected).inOrder()
        }
    }

    @Test
    fun `each preference change is saved as that preference and nothing else`() = runTest(testDispatcher) {
        stubMessages()
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.UpdateReadingMode(ReadingMode.DOUBLE))
        viewModel.processIntent(SettingsIntent.UpdateReadingDirection(ReadingDirection.RIGHT_TO_LEFT))
        viewModel.processIntent(SettingsIntent.UpdatePageFlipSoundEnabled(true))
        viewModel.processIntent(SettingsIntent.UpdateEdgeMatching(true))
        viewModel.processIntent(SettingsIntent.UpdatePageFlipSoundVolume(70))
        viewModel.processIntent(SettingsIntent.StepViewerPagesToPreload(1))
        advanceUntilIdle()

        verify(updateViewerPreferenceUseCase).invoke(ViewerPreferenceUpdate.Reading(ReadingMode.DOUBLE))
        verify(updateViewerPreferenceUseCase).invoke(ViewerPreferenceUpdate.Direction(ReadingDirection.RIGHT_TO_LEFT))
        verify(updateViewerPreferenceUseCase).invoke(ViewerPreferenceUpdate.PageFlipSound(true))
        verify(updateViewerPreferenceUseCase).invoke(ViewerPreferenceUpdate.EdgeMatching(true))
        verify(updateViewerPreferenceUseCase).invoke(ViewerPreferenceUpdate.PageFlipSoundVolume(70))
        verify(updateViewerPreferenceUseCase).invoke(ViewerPreferenceUpdate.PagesToPreloadAhead(ViewerPreferences().pagesToPreloadAhead + 1))
        verifyNoMoreInteractions(updateViewerPreferenceUseCase)
    }

    @Test
    fun `a switch that cannot be saved says so and leaves the app running`() = runTest(testDispatcher) {
        whenever(context.getString(any())).thenReturn("not saved")
        whenever(updateViewerPreferenceUseCase.invoke(any())).doSuspendableAnswer { throw IOException("disk full") }
        val effects = mutableListOf<SettingsEffect>()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val viewModel = createViewModel()
            backgroundScope.launch { viewModel.effect.collect { effects += it } }
            viewModel.processIntent(SettingsIntent.UpdateReadingMode(ReadingMode.WEBTOON))
            advanceUntilIdle()
            // The collector is background work, which advanceUntilIdle does not wait for
            runCurrent()
        }

        assertThat(effects).containsExactly(SettingsEffect.ShowMessage("not saved"))
    }

    @Test
    fun `a direction that cannot be saved says so and the switch stays as it was`() = runTest(testDispatcher) {
        whenever(context.getString(any())).thenReturn("not saved")
        whenever(updateViewerPreferenceUseCase.invoke(any())).doSuspendableAnswer { throw IOException("disk full") }
        val effects = mutableListOf<SettingsEffect>()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val viewModel = createViewModel()
            backgroundScope.launch { viewModel.effect.collect { effects += it } }
            viewModel.processIntent(SettingsIntent.UpdateReadingDirection(ReadingDirection.RIGHT_TO_LEFT))
            advanceUntilIdle()
            // The collector is background work, which advanceUntilIdle does not wait for
            runCurrent()

            assertThat(viewModel.uiState.value.readingDirection).isEqualTo(ReadingDirection.LEFT_TO_RIGHT)
        }

        assertThat(effects).containsExactly(SettingsEffect.ShowMessage("not saved"))
    }

    @Test
    fun `a volume that cannot be saved puts the slider back on the saved level`() = runTest(testDispatcher) {
        whenever(context.getString(any())).thenReturn("not saved")
        whenever(updateViewerPreferenceUseCase.invoke(any())).doSuspendableAnswer {
            delay(1)
            throw IOException("disk full")
        }

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.processIntent(SettingsIntent.UpdatePageFlipSoundVolume(90))
            runCurrent()
            assertThat(viewModel.uiState.value.pageFlipSoundVolume).isEqualTo(90)

            advanceUntilIdle()
            assertThat(viewModel.uiState.value.pageFlipSoundVolume).isEqualTo(50)
        }
    }

    @Test
    fun `preferences that can no longer be read leave Settings running, as last read`() = runTest(testDispatcher) {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(
            flow {
                emit(ViewerPreferences(readingMode = ReadingMode.DOUBLE))
                throw IOException("disk gone")
            }
        )
        val crashlytics: FirebaseCrashlytics = mock()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
            val viewModel = createViewModel()
            advanceUntilIdle()

            assertThat(viewModel.uiState.value.readingMode).isEqualTo(ReadingMode.DOUBLE)
        }
        verify(crashlytics).recordException(any<IOException>())
    }

    @Test
    fun `the preload count is taken from the saved preferences`() = runTest(testDispatcher) {
        whenever(getViewerPreferencesUseCase.invoke()).thenReturn(flowOf(ViewerPreferences(pagesToPreloadAhead = 4)))

        val viewModel = createViewModel()
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.viewerPagesToPreloadAhead).isEqualTo(4)
    }

    @Test
    fun `monitored folders are loaded and the loading flag is cleared`() = runTest(testDispatcher) {
        val folders = listOf(COMICS_FOLDER, MANGA_FOLDER)
        whenever(getMonitoredFoldersUseCase.invoke()).thenReturn(flowOf(folders))

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.comicsFolders.map { it.toString() }).containsExactlyElementsIn(folders).inOrder()
        // The screen shows a spinner while this is true; leaving it set strands the user on it.
        assertThat(state.isLoading).isFalse()
    }

    @Test
    fun `each relevant OS permission is seeded with the grant the system actually reports`() =
        runTest(testDispatcher) {
            val granted = Manifest.permission.POST_NOTIFICATIONS
            val denied = Manifest.permission.READ_MEDIA_IMAGES
            whenever(getRelevantOsPermissionsUseCase.invoke()).thenReturn(listOf(granted, denied))
            whenever(context.checkPermission(eq(granted), any(), any()))
                .thenReturn(PackageManager.PERMISSION_GRANTED)
            whenever(context.checkPermission(eq(denied), any(), any()))
                .thenReturn(PackageManager.PERMISSION_DENIED)

            val viewModel = createViewModel()
            advanceUntilIdle()

            val statuses = viewModel.uiState.value.permissionDisplayStatuses
            assertThat(statuses.keys).containsExactly(granted, denied)
            // A row seeded as granted when it is not sends the user to a settings screen they do
            // not need, and the reverse hides the prompt they do need.
            assertThat(statuses.getValue(granted).isGranted).isTrue()
            assertThat(statuses.getValue(denied).isGranted).isFalse()
            // Rationale is only knowable from an Activity, so the seed must not claim otherwise.
            assertThat(statuses.values.map { it.shouldShowRationale }).containsExactly(false, false)
        }

    @Test
    fun `a picked folder goes to the add use case once, as its URI string`() = runTest(testDispatcher) {
        stubMessages()
        whenever(addMonitoredFolderUseCase.invoke(COMICS_FOLDER)).thenReturn(AddFolderResult.ADDED)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.FolderSelected(COMICS_FOLDER.toUri()))
        advanceUntilIdle()

        // The use case is the one place that keeps the picker's access; the screen hands the URI
        // over and takes nothing itself, so exactly one call reaches the repository.
        verify(addMonitoredFolderUseCase).invoke(COMICS_FOLDER)
    }

    @Test
    fun `the messages about a folder name it and hide its address`() = runTest(testDispatcher) {
        whenever(context.getString(any(), anyVararg())).thenAnswer { "about ${it.getArgument<Any?>(1)}" }
        whenever(addMonitoredFolderUseCase.invoke(COMICS_FOLDER))
            .thenReturn(AddFolderResult.ADDED, AddFolderResult.REFUSED)
        whenever(removeMonitoredFolderUseCase.invoke(COMICS_FOLDER)).thenReturn(true, false)
        val effects = mutableListOf<SettingsEffect>()
        val viewModel = createViewModel()
        backgroundScope.launch { viewModel.effect.collect { effects += it } }

        repeat(2) {
            viewModel.processIntent(SettingsIntent.FolderSelected(COMICS_FOLDER.toUri()))
            advanceUntilIdle()
            viewModel.confirmRemoving(COMICS_FOLDER)
            advanceUntilIdle()
        }

        assertThat(effects).isEqualTo(List(4) { SettingsEffect.ShowMessage("about Comics") })
    }

    @Test
    fun `tapping remove asks first, about that folder, and removes nothing`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.RemoveFolderClicked(COMICS_FOLDER.toUri()))
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.pendingConfirmation)
            .isEqualTo(PendingConfirmation.RemoveFolder(COMICS_FOLDER.toUri()))
        verify(removeMonitoredFolderUseCase, never()).invoke(any())
    }

    @Test
    fun `removing a folder releases it through the remove use case`() = runTest(testDispatcher) {
        stubMessages()
        whenever(removeMonitoredFolderUseCase.invoke(MANGA_FOLDER)).thenReturn(true)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.confirmRemoving(MANGA_FOLDER)
        advanceUntilIdle()

        verify(removeMonitoredFolderUseCase).invoke(MANGA_FOLDER)
    }

    @Test
    fun `a folder that could not be removed is logged without its address`() = runTest(testDispatcher) {
        stubMessages()
        whenever(removeMonitoredFolderUseCase.invoke(MANGA_FOLDER)).thenReturn(false)
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.confirmRemoving(MANGA_FOLDER)
        advanceUntilIdle()

        assertThat(logged.filter { "Failed to remove folder" in it }).hasSize(1)
        assertThat(logged.filter { MANGA_FOLDER in it }).isEmpty()
    }

    @Test
    fun `a folder that fails to be added is told without the exception's text`() = runTest(testDispatcher) {
        whenever(context.getString(any())).thenReturn("not added")
        whenever(context.getString(any(), anyVararg())).thenAnswer { "not added: ${it.getArgument<Any?>(1)}" }
        whenever(addMonitoredFolderUseCase.invoke(COMICS_FOLDER)).thenThrow(IllegalStateException("disk"))
        val effects = mutableListOf<SettingsEffect>()

        Mockito.mockStatic(FirebaseCrashlytics::class.java).use { sdk ->
            sdk.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(mock())
            val viewModel = createViewModel()
            backgroundScope.launch { viewModel.effect.collect { effects += it } }
            viewModel.processIntent(SettingsIntent.FolderSelected(COMICS_FOLDER.toUri()))
            advanceUntilIdle()
        }

        assertThat(effects).containsExactly(SettingsEffect.ShowMessage("not added"))
    }

    @Test
    fun `the library is cleared only once the user confirms`() = runTest(testDispatcher) {
        stubMessages()
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.processIntent(SettingsIntent.ClearLocalDatabaseClicked)
        advanceUntilIdle()
        verify(clearLibraryUseCase, never()).invoke()

        viewModel.processIntent(SettingsIntent.ConfirmPending)
        advanceUntilIdle()
        verify(clearLibraryUseCase).invoke()
    }

    /** The row's remove button, then the dialog's Confirm. */
    private fun SettingsViewModel.confirmRemoving(folder: String) {
        processIntent(SettingsIntent.RemoveFolderClicked(folder.toUri()))
        processIntent(SettingsIntent.ConfirmPending)
    }

    /** The toasts read their text through the mocked `Context`; any text will do here. */
    private fun stubMessages() {
        whenever(context.getString(any())).thenReturn("message")
        whenever(context.getString(any(), anyVararg())).thenReturn("message")
    }

    private companion object {
        const val COMICS_FOLDER = "content://com.android.externalstorage.documents/tree/primary%3AComics"
        const val MANGA_FOLDER = "content://com.android.externalstorage.documents/tree/primary%3ADownload%2FManga"
    }
}
