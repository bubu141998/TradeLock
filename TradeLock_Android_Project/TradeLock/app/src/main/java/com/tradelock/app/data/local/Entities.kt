package com.tradelock.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tradelock.app.domain.model.AccountType
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.domain.model.LockMode
import com.tradelock.app.domain.model.SessionState

/**
 * Local-only metadata for a trading account.
 * NEVER stores MT5 passwords, investor passwords, or broker credentials.
 */
@Entity(tableName = "trading_accounts")
data class TradingAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val brokerOrFirmName: String,
    val nickname: String,
    val maskedAccountNumber: String, // e.g., "•••• 4821"
    val accountType: AccountType,
    val createdAtMillis: Long = System.currentTimeMillis()
)

/**
 * Represents a persistent lock session anchored to an absolute expiryTimestampMillis.
 * Restarting the app or phone never resets the countdown.
 */
@Entity(tableName = "lock_sessions")
data class LockSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val accountId: Long,
    val accountNickname: String,
    val brokerOrFirmName: String,
    val maskedAccountNumber: String,
    val lockMode: LockMode,
    val enforcementMode: EnforcementMode,
    val startTimestampMillis: Long,
    val expiryTimestampMillis: Long, // Absolute UTC epoch millis — NEVER reset on restart
    val emergencyUnlockUsed: Boolean = false,
    val emergencyUnlockTimestampMillis: Long? = null,
    val emergencyReLockedTimestampMillis: Long? = null,
    val state: SessionState = SessionState.LOCKED
)

/**
 * Daily automated lock schedule.
 * daysOfWeekCsv stores Calendar.DAY_OF_WEEK ints (1=Sun..7=Sat), e.g. "2,3,4,5,6" for Mon-Fri.
 */
@Entity(tableName = "lock_schedules")
data class LockScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val accountId: Long,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val daysOfWeekCsv: String,
    val enabled: Boolean = true
)
