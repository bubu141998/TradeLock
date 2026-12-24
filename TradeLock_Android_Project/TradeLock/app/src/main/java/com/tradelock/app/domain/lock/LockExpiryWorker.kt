package com.tradelock.app.domain.lock

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.tradelock.app.TradeLockApp
import com.tradelock.app.domain.model.LockMode
import java.util.Calendar

class LockExpiryWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as TradeLockApp
        app.repository.completeExpiredSessions()
        if (app.repository.getActiveSessionsOnce().isEmpty()) {
            app.lockEngine.stopMonitorService()
        }
        return Result.success()
    }
}

class ScheduleCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as TradeLockApp
        val nowCal = Calendar.getInstance()
        val today = nowCal.get(Calendar.DAY_OF_WEEK)
        val nowMinutes = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)

        val enabled = app.repository.getEnabledSchedulesOnce()
        val enforcement = app.repository.getEnforcementModeOnce()

        enabled.forEach { schedule ->
            val days = schedule.daysOfWeekCsv.split(",").mapNotNull { it.trim().toIntOrNull() }
            if (today !in days) return@forEach

            val startMin = schedule.startHour * 60 + schedule.startMinute
            val endMin = schedule.endHour * 60 + schedule.endMinute
            val durationMin = if (endMin > startMin) endMin - startMin else (1440 - startMin + endMin)

            if (nowMinutes in startMin until (startMin + 15)) {
                val existing = app.repository.getActiveSessionForAccount(schedule.accountId)
                if (existing == null) {
                    val account = app.repository.getAccountById(schedule.accountId) ?: return@forEach
                    app.repository.createLockSession(
                        account = account,
                        durationMinutes = durationMin,
                        mode = LockMode.AUTOMATIC,
                        enforcementMode = enforcement
                    )
                    app.lockEngine.startMonitorService()
                }
            }
        }
        return Result.success()
    }
}
