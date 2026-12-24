package com.tradelock.app.service

import android.app.Notification
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.tradelock.app.TradeLockApp
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.domain.model.SessionState
import com.tradelock.app.ui.screens.LockOverlayActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Foreground service implementing the reliable WHOLE_APP_BLOCK enforcement mode
 * using UsageStatsManager. Checks every 1.2s whether MT5 Mobile entered foreground
 * while any lock session is active and not in EMERGENCY_ACCESS.
 */
class LockMonitorService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, buildNotification("Monitoring active lock protection"))
        startMonitoringLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startMonitoringLoop() {
        val app = application as TradeLockApp
        val usageStats = getSystemService(UsageStatsManager::class.java)

        scope.launch {
            while (isActive) {
                app.repository.completeExpiredSessions()
                val active = app.repository.getActiveSessionsOnce()

                if (active.isEmpty()) {
                    stopSelf()
                    break
                }

                val locked = active.filter { it.state == SessionState.LOCKED }
                val mode = app.repository.getEnforcementModeOnce()

                if (locked.isNotEmpty() && mode == EnforcementMode.WHOLE_APP_BLOCK) {
                    val fgPkg = queryCurrentForegroundPackage(usageStats)
                    if (fgPkg == TradeLockApp.MT5_PACKAGE_NAME) {
                        val firstLocked = locked.minByOrNull { it.expiryTimestampMillis }
                        if (firstLocked != null) {
                            launchOverlay(firstLocked.id, firstLocked.accountNickname, firstLocked.expiryTimestampMillis)
                        }
                    }
                }
                delay(1200L)
            }
        }
    }

    private fun queryCurrentForegroundPackage(usageStats: UsageStatsManager): String? {
        val endTime = System.currentTimeMillis()
        val startTime = endTime - 10_000L
        val events = usageStats.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()
        var lastPkg: String? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                lastPkg = event.packageName
            }
        }
        return lastPkg
    }

    private fun launchOverlay(sessionId: Long, nickname: String, expiryMillis: Long) {
        val overlayIntent = Intent(this, LockOverlayActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(LockOverlayActivity.EXTRA_SESSION_ID, sessionId)
            putExtra(LockOverlayActivity.EXTRA_ACCOUNT_NICKNAME, nickname)
            putExtra(LockOverlayActivity.EXTRA_EXPIRY_MILLIS, expiryMillis)
        }
        startActivity(overlayIntent)
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, TradeLockApp.CHANNEL_LOCK_MONITOR)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("TRADELOCK Active")
            .setContentText(text)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        private const val NOTIFICATION_ID = 7401
    }
}
