package dev.diegoflassa.comiqueta.core.data.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.work.ForegroundInfo
import dev.diegoflassa.comiqueta.core.R

/** The notification a scan shows while it runs. */
internal class ScanNotification(private val context: Context) {

    /** @param total the files to go through, or 0 while they are still being counted. */
    fun info(progress: Int, comicName: String?, processed: Int, total: Int, comicsCount: Int): ForegroundInfo {
        val title = context.getString(R.string.scan_notification_title)
        val content = if (total > 0) {
            val resources = context.resources
            val files = resources.getQuantityString(R.plurals.common_scan_files_progress, total, processed, total)
            val comics = resources.getQuantityString(R.plurals.common_scan_comics_count, comicsCount, comicsCount)
            if (comicName != null) {
                context.getString(R.string.scanning_progress_detail, comicName, files, comics)
            } else {
                context.getString(R.string.scanning_progress_no_name, files, comics)
            }
        } else {
            if (comicName != null) {
                context.getString(R.string.scanning_current_comic, comicName)
            } else {
                context.getString(R.string.scan_notification_content)
            }
        }

        val channelName = context.getString(R.string.scan_notification_channel_name)
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            channelName,
            NotificationManager.IMPORTANCE_LOW
        )
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setOngoing(true)
            .setProgress(PERCENT, progress, false)
            .build()

        // The type is also declared in the manifest; from Android 14 the system asks for both.
        return ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
    }

    private companion object {
        const val PERCENT = 100
        const val NOTIFICATION_ID = 1001
        const val NOTIFICATION_CHANNEL_ID = "comic_scan_channel"
    }
}
