package dev.diegoflassa.comiqueta.core.data.timber

import android.util.Log
import com.google.common.truth.Truth.assertThat
import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import timber.log.Timber

/**
 * What a release build writes (LOGGING_RULES §8.6): the line reaches logcat under its own tag and with its own text,
 * and leaves a Crashlytics breadcrumb. An earlier version of the tree logged nothing but the tag.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CrashReportingTreeTest {

    private val crashlytics = mock<FirebaseCrashlytics>()
    private val tree = CrashReportingTree { crashlytics }

    @Before
    fun plant() {
        ShadowLog.clear()
        Timber.plant(tree)
    }

    @After
    fun uproot() = Timber.uproot(tree)

    @Test
    fun `a tagged warning reaches logcat with its tag and text`() {
        Timber.tag("Reader").w("page 3 failed to decode")

        val line = ShadowLog.getLogsForTag("Reader").single()
        assertThat(line.type).isEqualTo(Log.WARN)
        assertThat(line.msg).isEqualTo("page 3 failed to decode")
        verify(crashlytics).log("W/Reader: page 3 failed to decode")
    }

    @Test
    fun `an untagged line carries the app's name, not a class name`() {
        Timber.i("scan finished")

        assertThat(ShadowLog.getLogsForTag("Comiqueta").single().msg).isEqualTo("scan finished")
    }
}
