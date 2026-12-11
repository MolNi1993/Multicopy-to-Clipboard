package app.multiclipboard.copy

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import app.multiclipboard.R
import app.multiclipboard.core.DebugLog
import app.multiclipboard.core.Languages
import app.multiclipboard.data.Prefs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground service that writes the prepared entries to the clipboard one after another.
 * Because it is a foreground service, the run continues while another app is on screen.
 */
class CopyService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private lateinit var localized: Context
    private lateinit var notifications: NotificationManager

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        localized = Languages.wrap(this, Prefs.language(this))
        notifications = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        // Creating the channel again only refreshes its name (e.g. after a language change).
        val channel = NotificationChannel(
            CHANNEL_ID,
            localized.getString(R.string.notif_channel),
            NotificationManager.IMPORTANCE_LOW,
        )
        channel.setShowBadge(false)
        notifications.createNotificationChannel(channel)
        CopyController.canceller = {
            val running = job
            if (running != null && running.isActive) {
                running.cancel()
                true
            } else {
                false
            }
        }
        DebugLog.d(TAG, "service created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            DebugLog.d(TAG, "cancel requested from the notification")
            val running = job
            CopyController.cancel()
            if (running == null || !running.isActive) stopSelf()
            return START_NOT_STICKY
        }

        val request = CopyController.takeRequest()
        // A service started with startForegroundService() has to show its notification in any case.
        enterForeground(progressNotification(0, request?.entries?.size ?: 0))

        if (job?.isActive == true) {
            DebugLog.w(TAG, "start ignored: a run is already active")
            return START_NOT_STICKY
        }
        if (request == null || request.entries.isEmpty()) {
            // Happens when the run was cancelled before the service came up.
            DebugLog.w(TAG, "start without entries")
            leaveForeground()
            stopSelf()
            return START_NOT_STICKY
        }
        job = scope.launch { run(request) }
        return START_NOT_STICKY
    }

    private suspend fun run(request: CopyRequest) {
        val total = request.entries.size
        var copied = 0
        var failed = 0
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        acquireWakeLock(total * request.intervalMs + WAKE_LOCK_MARGIN_MS)
        DebugLog.d(TAG, "run started: entries=$total, pause=${request.intervalMs} ms")
        val startedAt = SystemClock.elapsedRealtime()
        var lastNotification = 0L
        try {
            for ((index, entry) in request.entries.withIndex()) {
                try {
                    clipboard.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL, entry))
                    copied++
                    DebugLog.d(TAG, "entry ${index + 1}/$total copied (length ${entry.length})")
                } catch (e: Exception) {
                    failed++
                    DebugLog.e(TAG, "entry ${index + 1}/$total could not be copied", e)
                }
                CopyController.publish(CopyState.Running(index + 1, total))
                val now = SystemClock.elapsedRealtime()
                if (now - lastNotification >= NOTIFICATION_MIN_GAP_MS || index == total - 1) {
                    notifications.notify(NOTIFICATION_ID, progressNotification(index + 1, total))
                    lastNotification = now
                }
                if (index < total - 1) delay(request.intervalMs)
            }
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            DebugLog.d(TAG, "run finished: copied=$copied, failed=$failed, duration=$elapsed ms")
            CopyController.publish(CopyState.Finished(copied, total, failed))
            leaveForeground()
            if (!CopyController.appVisible && copied > 0) showDoneNotification(copied)
        } catch (e: CancellationException) {
            DebugLog.d(TAG, "run cancelled after $copied of $total entries")
            CopyController.publish(CopyState.Cancelled(copied, total))
            throw e
        } finally {
            releaseWakeLock()
            leaveForeground()
            stopSelf()
        }
    }

    private fun enterForeground(notification: Notification) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            // Copying still works while the app itself is visible.
            DebugLog.e(TAG, "could not enter the foreground state", e)
        }
    }

    private fun leaveForeground() {
        try {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } catch (e: Exception) {
            DebugLog.e(TAG, "could not leave the foreground state", e)
        }
    }

    private fun openAppIntent(): PendingIntent? {
        val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return null
        return PendingIntent.getActivity(
            this, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun progressNotification(done: Int, total: Int): Notification {
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, CopyService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val shown = done.coerceIn(if (total > 0) 1 else 0, total.coerceAtLeast(0))
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_copy)
            .setColor(getColor(R.color.notification_accent))
            .setContentTitle(localized.getString(R.string.app_name))
            .setContentText(localized.getString(R.string.status_copying, shown, total))
            .setProgress(total.coerceAtLeast(1), done, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(openAppIntent())
            .addAction(0, localized.getString(R.string.cancel), cancelIntent)
            .build()
    }

    private fun showDoneNotification(copied: Int) {
        try {
            if (!notifications.areNotificationsEnabled()) return
            val notification = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_copy)
                .setColor(getColor(R.color.notification_accent))
                .setContentTitle(localized.getString(R.string.app_name))
                .setContentText(localized.getString(R.string.status_done, copied))
                .setAutoCancel(true)
                .setTimeoutAfter(DONE_NOTIFICATION_TIMEOUT_MS)
                .setContentIntent(openAppIntent())
                .build()
            notifications.notify(DONE_NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            DebugLog.e(TAG, "could not show the result notification", e)
        }
    }

    private fun acquireWakeLock(timeoutMs: Long) {
        try {
            val power = getSystemService(Context.POWER_SERVICE) as PowerManager
            wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:copy").apply {
                setReferenceCounted(false)
                acquire(timeoutMs)
            }
        } catch (e: Exception) {
            DebugLog.e(TAG, "could not acquire the wake lock", e)
        }
    }

    private fun releaseWakeLock() {
        try {
            wakeLock?.let { if (it.isHeld) it.release() }
        } catch (ignored: Exception) {
        }
        wakeLock = null
    }

    override fun onDestroy() {
        DebugLog.d(TAG, "service destroyed")
        CopyController.canceller = null
        scope.cancel()
        releaseWakeLock()
        // If the system ends the service in the middle of a run, the screen must not stay on "copying".
        val state = CopyController.state.value
        if (state is CopyState.Running) {
            CopyController.publish(CopyState.Cancelled(state.done, state.total))
        }
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "app.multiclipboard.action.START"
        const val ACTION_CANCEL = "app.multiclipboard.action.CANCEL"

        private const val TAG = "CopyService"
        private const val CHANNEL_ID = "copy_progress"
        private const val CLIP_LABEL = "Clipboard"
        private const val NOTIFICATION_ID = 1
        private const val DONE_NOTIFICATION_ID = 2
        private const val NOTIFICATION_MIN_GAP_MS = 300L
        private const val WAKE_LOCK_MARGIN_MS = 15_000L
        private const val DONE_NOTIFICATION_TIMEOUT_MS = 6_000L
    }
}
