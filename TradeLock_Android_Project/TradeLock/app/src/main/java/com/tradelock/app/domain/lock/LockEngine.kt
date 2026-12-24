package com.tradelock.app.domain.lock

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.tradelock.app.data.local.LockSessionEntity
import com.tradelock.app.data.local.TradingAccountEntity
import com.tradelock.app.data.repository.TradeLockRepository
import com.tradelock.app.domain.model.LockMode
import com.tradelock.app.domain.model.SessionState
import com.tradelock.app.service.LockMonitorService
import java.util.concurrent.TimeUnit

class LockEngine(
    private val context: Context,
    private val repository: TradeLockRepository
) {
    suspend fun startManualLock(
        account: TradingAccountEntity,
        durationMinutes: Int
    ): LockSessionEntity {
        val enforcement = repository.getEnforcementModeOnce()
        val session = repository.createLockSession(
            account = account,
            durationMinutes = durationMinutes,
            mode = LockMode.MANUAL,
            enforcementMode = enforcement
        )
        scheduleExpiryCheck(session.expiryTimestampMillis)
        startMonitorService()
        return session
    }

    suspend fun triggerEmergencyUnlock(session: LockSessionEntity): LockSessionEntity? {
        val updated = repository.consumeEmergencyUnlock(session) ?: return null
        // Monitor remains aware so expiry still completes on time
        scheduleExpiryCheck(updated.expiryTimestampMillis)
        return updated
    }

    suspend fun lockAgain(session: LockSessionEntity): LockSessionEntity? {
        val updated = repository.lockAgain(session) ?: return null
        if (updated.state == SessionState.LOCKED) {
            scheduleExpiryCheck(updated.expiryTimestampMillis)
            startMonitorService()
        }
        return updated
    }

    suspend fun reconcileAfterRestart() {
        repository.completeExpiredSessions()
        val remainingActive = repository.getActiveSessionsOnce()
        if (remainingActive.isNotEmpty()) {
            val soonestExpiry = remainingActive.minOf { it.expiryTimestampMillis }
            scheduleExpiryCheck(soonestExpiry)
            startMonitorService()
        } else {
            stopMonitorService()
        }
        ensureScheduleEvaluatorRunning()
    }

    fun startMonitorService() {
        val intent = Intent(context, LockMonitorService::class.java)
        ContextCompat.startForegroundService(context, intent)
    }

    fun stopMonitorService() {
        context.stopService(Intent(context, LockMonitorService::class.java))
    }

    private fun scheduleExpiryCheck(expiryTimestampMillis: Long) {
        val delayMillis = (expiryTimestampMillis - System.currentTimeMillis()).coerceAtLeast(1_000L)
        val request = OneTimeWorkRequestBuilder<LockExpiryWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            WORK_EXPIRY_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun ensureScheduleEvaluatorRunning() {
        val periodic = PeriodicWorkRequestBuilder<ScheduleCheckWorker>(15, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_SCHEDULE_CHECK,
            ExistingPeriodicWorkPolicy.KEEP,
            periodic
        )
    }

    companion object {
        private const val WORK_EXPIRY_NAME = "tradelock_expiry_work"
        private const val WORK_SCHEDULE_CHECK = "tradelock_schedule_check"
    }
}
