package com.tradelock.app.data.repository

import com.tradelock.app.data.local.LockScheduleDao
import com.tradelock.app.data.local.LockScheduleEntity
import com.tradelock.app.data.local.LockSessionDao
import com.tradelock.app.data.local.LockSessionEntity
import com.tradelock.app.data.local.TradingAccountDao
import com.tradelock.app.data.local.TradingAccountEntity
import com.tradelock.app.data.preferences.LockPreferencesDataStore
import com.tradelock.app.domain.model.AccountType
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.domain.model.LockMode
import com.tradelock.app.domain.model.SessionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TradeLockRepository(
    private val accountDao: TradingAccountDao,
    private val sessionDao: LockSessionDao,
    private val scheduleDao: LockScheduleDao,
    private val preferences: LockPreferencesDataStore
) {
    val accounts: Flow<List<TradingAccountEntity>> = accountDao.observeAll()
    val sessions: Flow<List<LockSessionEntity>> = sessionDao.observeAll()
    val activeSessions: Flow<List<LockSessionEntity>> = sessionDao.observeActiveSessions()
    val schedules: Flow<List<LockScheduleEntity>> = scheduleDao.observeAll()
    val enforcementMode: Flow<EnforcementMode> = preferences.enforcementMode
    val defaultDurationMinutes: Flow<Int> = preferences.defaultDurationMinutes

    suspend fun addAccount(
        brokerOrFirmName: String,
        nickname: String,
        maskedAccountNumber: String,
        accountType: AccountType
    ): Long {
        val normalizedMask = if (maskedAccountNumber.startsWith("•")) {
            maskedAccountNumber.trim()
        } else {
            val digitsOnly = maskedAccountNumber.filter { it.isDigit() }.takeLast(4)
            if (digitsOnly.isNotEmpty()) "•••• $digitsOnly" else maskedAccountNumber.trim()
        }
        return accountDao.insert(
            TradingAccountEntity(
                brokerOrFirmName = brokerOrFirmName.trim(),
                nickname = nickname.trim(),
                maskedAccountNumber = normalizedMask,
                accountType = accountType
            )
        )
    }

    suspend fun updateAccount(account: TradingAccountEntity) = accountDao.update(account)

    suspend fun deleteAccount(account: TradingAccountEntity) = accountDao.delete(account)

    suspend fun getActiveSessionsOnce(): List<LockSessionEntity> = sessionDao.getActiveSessionsOnce()

    suspend fun getActiveSessionForAccount(accountId: Long): LockSessionEntity? =
        sessionDao.getActiveSessionForAccount(accountId)

    suspend fun createLockSession(
        account: TradingAccountEntity,
        durationMinutes: Int,
        mode: LockMode,
        enforcementMode: EnforcementMode
    ): LockSessionEntity {
        val now = System.currentTimeMillis()
        val expiry = now + durationMinutes * 60_000L
        val session = LockSessionEntity(
            accountId = account.id,
            accountNickname = account.nickname,
            brokerOrFirmName = account.brokerOrFirmName,
            maskedAccountNumber = account.maskedAccountNumber,
            lockMode = mode,
            enforcementMode = enforcementMode,
            startTimestampMillis = now,
            expiryTimestampMillis = expiry,
            emergencyUnlockUsed = false,
            state = SessionState.LOCKED
        )
        val id = sessionDao.insert(session)
        preferences.setLastActiveLockExpiry(expiry)
        return session.copy(id = id)
    }

    /**
     * One-time emergency unlock.
     * Permanently consumes emergencyUnlockUsed while preserving expiryTimestampMillis.
     */
    suspend fun consumeEmergencyUnlock(session: LockSessionEntity): LockSessionEntity? {
        if (session.emergencyUnlockUsed || session.state != SessionState.LOCKED) return null
        val updated = session.copy(
            emergencyUnlockUsed = true,
            emergencyUnlockTimestampMillis = System.currentTimeMillis(),
            state = SessionState.EMERGENCY_ACCESS
        )
        sessionDao.update(updated)
        return updated
    }

    /**
     * Immediately restores restriction for the remaining ORIGINAL duration.
     * Never resets expiryTimestampMillis.
     */
    suspend fun lockAgain(session: LockSessionEntity): LockSessionEntity? {
        if (session.state != SessionState.EMERGENCY_ACCESS) return null
        val now = System.currentTimeMillis()
        val newState = if (now >= session.expiryTimestampMillis) SessionState.COMPLETED else SessionState.LOCKED
        val updated = session.copy(
            emergencyReLockedTimestampMillis = now,
            state = newState
        )
        sessionDao.update(updated)
        return updated
    }

    suspend fun completeExpiredSessions(now: Long = System.currentTimeMillis()): List<Long> {
        val active = sessionDao.getActiveSessionsOnce()
        val completed = mutableListOf<Long>()
        active.forEach { session ->
            if (now >= session.expiryTimestampMillis) {
                sessionDao.updateState(session.id, SessionState.COMPLETED)
                completed.add(session.id)
            }
        }
        return completed
    }

    suspend fun addSchedule(
        accountId: Long,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        daysOfWeekCsv: String
    ): Long = scheduleDao.insert(
        LockScheduleEntity(
            accountId = accountId,
            startHour = startHour,
            startMinute = startMinute,
            endHour = endHour,
            endMinute = endMinute,
            daysOfWeekCsv = daysOfWeekCsv,
            enabled = true
        )
    )

    suspend fun toggleSchedule(schedule: LockScheduleEntity, enabled: Boolean) =
        scheduleDao.update(schedule.copy(enabled = enabled))

    suspend fun deleteSchedule(schedule: LockScheduleEntity) = scheduleDao.delete(schedule)

    suspend fun getEnabledSchedulesOnce(): List<LockScheduleEntity> = scheduleDao.getEnabledOnce()

    suspend fun getAccountById(id: Long): TradingAccountEntity? = accountDao.getById(id)

    suspend fun getEnforcementModeOnce(): EnforcementMode = preferences.enforcementMode.first()

    suspend fun setEnforcementMode(mode: EnforcementMode) = preferences.setEnforcementMode(mode)
}
