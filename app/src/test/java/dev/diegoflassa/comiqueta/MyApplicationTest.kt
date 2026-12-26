package dev.diegoflassa.comiqueta

import android.app.Application
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ApplicationInfo
import android.os.StrictMode
import androidx.work.Configuration
import androidx.work.impl.WorkManagerImpl
import coil3.memory.MemoryCache
import com.google.common.truth.Truth.assertThat
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.microsoft.clarity.Clarity
import dev.diegoflassa.comiqueta.core.data.archive.ComicCopies
import dev.diegoflassa.comiqueta.core.data.timber.CrashReportingTree
import dev.diegoflassa.comiqueta.core.data.timber.LogRedaction
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.MockedStatic
import org.mockito.Mockito
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import timber.log.Timber
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * What the app sets up before its first screen, in `MyApplication.onCreate`: WorkManager with the worker factory Hilt
 * injected, without which a Hilt-built worker such as the library scan cannot be created; Firebase; and, by whether the
 * app is debuggable, StrictMode, the Timber tree and log redaction (LOGGING_RULES §8.3 and §8.6). And what it must not
 * set up: Clarity, which records only once the user allows it (`SessionRecordingTest`).
 *
 * The real class runs, with Hilt's real graph injected into it. Each SDK it starts is reached through a static entry
 * point and stubbed here, so nothing leaves the machine: Clarity, Firebase, Crashlytics, and
 * `WorkManagerImpl.initialize`, which `WorkManager.initialize` hands over to. Robolectric starts a plain [Application],
 * as for [ComiquetaRootBackTest]: started as the application, `MyApplication` would run before any stub was in place.
 *
 * The SDK is pinned one below `compileSdk` because Robolectric ships no runtime for API 37 yet.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class MyApplicationTest {

    private val crashlytics = mock<FirebaseCrashlytics>()
    private lateinit var clarity: MockedStatic<Clarity>
    private lateinit var firebase: MockedStatic<FirebaseApp>
    private lateinit var crashlyticsEntry: MockedStatic<FirebaseCrashlytics>
    private lateinit var workManager: MockedStatic<WorkManagerImpl>

    @Before
    fun setUp() {
        clarity = Mockito.mockStatic(Clarity::class.java)
        firebase = Mockito.mockStatic(FirebaseApp::class.java)
        crashlyticsEntry = Mockito.mockStatic(FirebaseCrashlytics::class.java)
        crashlyticsEntry.`when`<FirebaseCrashlytics> { FirebaseCrashlytics.getInstance() }.thenReturn(crashlytics)
        workManager = Mockito.mockStatic(WorkManagerImpl::class.java)
    }

    @After
    fun tearDown() {
        workManager.close()
        crashlyticsEntry.close()
        firebase.close()
        clarity.close()
        Timber.uprootAll()
        LogRedaction.configure(isDebugBuild = false)
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX)
        StrictMode.setVmPolicy(StrictMode.VmPolicy.LAX)
    }

    @Test
    fun `WorkManager starts with the worker factory Hilt injected`() {
        val app = start()

        val configuration = argumentCaptor<Configuration>()
        workManager.verify { WorkManagerImpl.initialize(eq(app), configuration.capture()) }
        assertThat(configuration.firstValue.workerFactory).isSameInstanceAs(app.workerFactory)
        assertThat(app.workManagerConfiguration.workerFactory).isSameInstanceAs(app.workerFactory)
    }

    @Test
    fun `the covers may take half the memory they take when the app does not say`() {
        val app = start()

        val covers = app.newImageLoader(app).memoryCache!!.maxSize

        assertThat(covers).isGreaterThan(0)
        assertThat(covers).isAtMost(MemoryCache.Builder().maxSizePercent(app).build().maxSize / 2)
    }

    @Test
    fun `the app's own start-up is what starts WorkManager`() {
        // The package as Robolectric parsed it from the merged manifest. Robolectric 4.18 answers no
        // getProviderInfo that takes flags, and the overload that takes an int is deprecated.
        val context = RuntimeEnvironment.getApplication()
        val providers = shadowOf(context.packageManager).getInternalMutablePackageInfo(context.packageName).providers
        val startup = checkNotNull(providers).single { it.name == "androidx.startup.InitializationProvider" }

        val initializers = checkNotNull(startup.metaData) { "InitializationProvider lists no initializer" }.keySet()
        // Another library's initializer is listed, so the list was read; WorkManager's is removed, or App Startup would
        // start WorkManager first and the app's own initialize would throw.
        assertThat(initializers).contains("androidx.lifecycle.ProcessLifecycleInitializer")
        assertThat(initializers).doesNotContain("androidx.work.WorkManagerInitializer")
    }

    @Test
    fun `a comic's copy left by a killed run is deleted at start`() {
        val copies = File(RuntimeEnvironment.getApplication().cacheDir, ComicCopies.DIRECTORY_NAME).apply { mkdirs() }
        val left = File(copies, "comic_1.tmp").apply { writeText("a whole comic") }

        start()

        // Deleted on a background thread, so the test waits for it, up to a limit.
        val limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
        while (left.exists() && System.nanoTime() < limit) Thread.sleep(10)
        assertThat(left.exists()).isFalse()
    }

    @Test
    fun `Firebase starts with the app`() {
        val app = start()

        firebase.verify { FirebaseApp.initializeApp(app) }
    }

    @Test
    fun `the app's start-up records nobody's session`() {
        start()

        clarity.verifyNoInteractions()
    }

    @Test
    fun `a debuggable app turns StrictMode on, logs to logcat and logs values whole`() {
        start(debuggable = true)

        assertThat(StrictMode.getThreadPolicy().toString())
            .isEqualTo(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build().toString())
        assertThat(StrictMode.getVmPolicy().toString())
            .isEqualTo(StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build().toString())
        assertThat(Timber.forest().single()).isInstanceOf(Timber.DebugTree::class.java)
        assertThat(LogRedaction.text("Batman")).isEqualTo("Batman")
    }

    @Test
    fun `a release app leaves StrictMode off, reports through Crashlytics and redacts`() {
        start(debuggable = false)

        assertThat(StrictMode.getThreadPolicy().toString()).isEqualTo(StrictMode.ThreadPolicy.LAX.toString())
        assertThat(StrictMode.getVmPolicy().toString()).isEqualTo(StrictMode.VmPolicy.LAX.toString())
        assertThat(Timber.forest().single()).isInstanceOf(CrashReportingTree::class.java)
        assertThat(LogRedaction.text("Batman")).isEqualTo("[REDACTED len=6]")
    }

    /**
     * Starts a [MyApplication] on Robolectric's context, as [debuggable] or not.
     * Whether the app is debuggable is read from its `ApplicationInfo` flags, not from the build variant, so both
     * cases run in the debug and in the release unit-test variant alike.
     */
    private fun start(debuggable: Boolean = true): MyApplication {
        val base = RuntimeEnvironment.getApplication().baseContext
        val info = checkNotNull(
            shadowOf(base.packageManager).getInternalMutablePackageInfo(base.packageName).applicationInfo
        )
        info.flags = if (debuggable) {
            info.flags or ApplicationInfo.FLAG_DEBUGGABLE
        } else {
            info.flags and ApplicationInfo.FLAG_DEBUGGABLE.inv()
        }
        val app = MyApplication()
        ATTACH_BASE_CONTEXT.invoke(app, base)
        app.onCreate()
        return app
    }

    private companion object {
        /** What the system calls to give an `Application` its context; protected, so reached by reflection. */
        val ATTACH_BASE_CONTEXT = ContextWrapper::class.java
            .getDeclaredMethod("attachBaseContext", Context::class.java)
            .apply { isAccessible = true }
    }
}
