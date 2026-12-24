package com.tradelock.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tradelock.app.domain.model.SessionState
import kotlinx.coroutines.flow.Flow

@Dao
interface TradingAccountDao {
    @Query("SELECT * FROM trading_accounts ORDER BY createdAtMillis ASC")
    fun observeAll(): Flow<List<TradingAccountEntity>>

    @Query("SELECT * FROM trading_accounts WHERE id = :id")
    suspend fun getById(id: Long): TradingAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: TradingAccountEntity): Long

    @Update
    suspend fun update(account: TradingAccountEntity)

    @Delete
    suspend fun delete(account: TradingAccountEntity)
}

@Dao
interface LockSessionDao {
    @Query("SELECT * FROM lock_sessions ORDER BY startTimestampMillis DESC")
    fun observeAll(): Flow<List<LockSessionEntity>>

    @Query("SELECT * FROM lock_sessions WHERE state != 'COMPLETED' ORDER BY expiryTimestampMillis ASC")
    fun observeActiveSessions(): Flow<List<LockSessionEntity>>

    @Query("SELECT * FROM lock_sessions WHERE state != 'COMPLETED'")
    suspend fun getActiveSessionsOnce(): List<LockSessionEntity>

    @Query("SELECT * FROM lock_sessions WHERE accountId = :accountId AND state != 'COMPLETED' LIMIT 1")
    suspend fun getActiveSessionForAccount(accountId: Long): LockSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: LockSessionEntity): Long

    @Update
    suspend fun update(session: LockSessionEntity)

    @Query("UPDATE lock_sessions SET state = :newState WHERE id = :sessionId")
    suspend fun updateState(sessionId: Long, newState: SessionState)
}

@Dao
interface LockScheduleDao {
    @Query("SELECT * FROM lock_schedules ORDER BY id ASC")
    fun observeAll(): Flow<List<LockScheduleEntity>>

    @Query("SELECT * FROM lock_schedules WHERE enabled = 1")
    suspend fun getEnabledOnce(): List<LockScheduleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: LockScheduleEntity): Long

    @Update
    suspend fun update(schedule: LockScheduleEntity)

    @Delete
    suspend fun delete(schedule: LockScheduleEntity)
}
