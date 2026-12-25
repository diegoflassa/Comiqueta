package dev.diegoflassa.comiqueta

import android.content.Context
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.diegoflassa.comiqueta.core.data.timber.TimberLogger
import dev.diegoflassa.comiqueta.core.domain.usecase.preferences.ObserveUsageDataAllowedUseCase
import kotlinx.coroutines.flow.catch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * What Firebase Analytics and Performance collect about the app's use, which happens only while the user allows it in
 * Settings. The manifest turns both off, so nothing is collected before the first answer is read.
 *
 * Both keep the last value they were given, over the manifest's. So a no is handed over as well as a yes, at every
 * start: it also turns off what an older yes had turned on when the answer itself was lost.
 */
@Singleton
class UsageData @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val observeUsageDataAllowed: ObserveUsageDataAllowedUseCase,
) {
    /** Obeys the user's choice, now and on every change, until the caller's scope ends. */
    suspend fun follow() {
        observeUsageDataAllowed()
            .catch { ex ->
                // A choice that cannot be read is not a yes.
                FirebaseCrashlytics.getInstance().recordException(ex)
                TimberLogger.logE(TAG, "[Comiqueta][UsageData] The user's choice could not be read: not collecting", ex)
                emit(false)
            }
            .collect { isAllowed ->
                FirebaseAnalytics.getInstance(context).setAnalyticsCollectionEnabled(isAllowed)
                FirebasePerformance.getInstance().isPerformanceCollectionEnabled = isAllowed
                TimberLogger.logI(TAG, "[Comiqueta][UsageData] allowed=$isAllowed")
            }
    }

    private companion object {
        const val TAG = "UsageData"
    }
}
