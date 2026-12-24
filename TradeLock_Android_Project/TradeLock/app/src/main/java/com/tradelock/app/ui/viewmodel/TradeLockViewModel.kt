package com.tradelock.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tradelock.app.data.local.LockScheduleEntity
import com.tradelock.app.data.local.LockSessionEntity
import com.tradelock.app.data.local.TradingAccountEntity
import com.tradelock.app.data.repository.TradeLockRepository
import com.tradelock.app.domain.lock.LockEngine
import com.tradelock.app.domain.model.AccountLockStatus
import com.tradelock.app.domain.model.AccountType
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.domain.model.SessionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccountWithStatus(
    val account: TradingAccountEntity,
    val status: AccountLockStatus,
    val activeSession: LockSessionEntity?
)

data class TradeLockUiState(
    val accounts: List<AccountWithStatus> = emptyList(),
    val activeSessions: List<LockSessionEntity> = emptyList(),
    val historySessions: List<LockSessionEntity> = emptyList(),
    val schedules: List<LockScheduleEntity> = emptyList(),
    val enforcementMode: EnforcementMode = EnforcementMode.WHOLE_APP_BLOCK,
    val nowMillis: Long = System.currentTimeMillis(),
    val totalProtectedHours: Double = 0.0
)

class TradeLockViewModel(
    private val repository: TradeLockRepository,
    private val lockEngine: LockEngine
) : ViewModel() {

    private val ticker = MutableStateFlow(System.currentTimeMillis())

    init {
        viewModelScope.launch {
            lockEngine.reconcileAfterRestart()
            while (true) {
                ticker.value = System.currentTimeMillis()
                repository.completeExpiredSessions(ticker.value)
                delay(1000L)
            }
        }
    }

    val uiState: StateFlow<TradeLockUiState> = combine(
        repository.accounts,
        repository.sessions,
        repository.schedules,
        repository.enforcementMode,
        ticker
    ) { accounts, sessions, schedules, mode, now ->
        val active = sessions.filter { it.state != SessionState.COMPLETED && now < it.expiryTimestampMillis }
        val activeByAccount = active.associateBy { it.accountId }

        val mapped = accounts.map { acc ->
            val sess = activeByAccount[acc.id]
            val status = when (sess?.state) {
                SessionState.LOCKED -> AccountLockStatus.LOCKED
                SessionState.EMERGENCY_ACCESS -> AccountLockStatus.EMERGENCY_ACCESS
                else -> AccountLockStatus.ACTIVE
            }
            AccountWithStatus(acc, status, sess)
        }

        val totalMillis = sessions.sumOf { s ->
            val effectiveEnd = minOf(s.expiryTimestampMillis, now)
            (effectiveEnd - s.startTimestampMillis).coerceAtLeast(0L)
        }

        TradeLockUiState(
            accounts = mapped,
            activeSessions = active,
            historySessions = sessions,
            schedules = schedules,
            enforcementMode = mode,
            nowMillis = now,
            totalProtectedHours = totalMillis / 3_600_000.0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TradeLockUiState()
    )

    fun addAccount(broker: String, nickname: String, maskedNo: String, type: AccountType) {
        viewModelScope.launch {
            repository.addAccount(broker, nickname, maskedNo, type)
        }
    }

    fun updateAccount(account: TradingAccountEntity) {
        viewModelScope.launch { repository.updateAccount(account) }
    }

    fun deleteAccount(account: TradingAccountEntity) {
        viewModelScope.launch { repository.deleteAccount(account) }
    }

    fun startManualLock(account: TradingAccountEntity, durationMinutes: Int, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val session = lockEngine.startManualLock(account, durationMinutes)
            onStarted(session.id)
        }
    }

    fun useEmergencyUnlock(session: LockSessionEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            lockEngine.triggerEmergencyUnlock(session)
            onDone()
        }
    }

    fun lockAgain(session: LockSessionEntity, onDone: () -> Unit) {
        viewModelScope.launch {
            lockEngine.lockAgain(session)
            onDone()
        }
    }

    fun addSchedule(
        accountId: Long,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        daysCsv: String
    ) {
        viewModelScope.launch {
            repository.addSchedule(accountId, startHour, startMinute, endHour, endMinute, daysCsv)
            lockEngine.ensureScheduleEvaluatorRunning()
        }
    }

    fun toggleSchedule(schedule: LockScheduleEntity, enabled: Boolean) {
        viewModelScope.launch { repository.toggleSchedule(schedule, enabled) }
    }

    fun deleteSchedule(schedule: LockScheduleEntity) {
        viewModelScope.launch { repository.deleteSchedule(schedule) }
    }

    fun setEnforcementMode(mode: EnforcementMode) {
        viewModelScope.launch { repository.setEnforcementMode(mode) }
    }

    class Factory(
        private val repository: TradeLockRepository,
        private val lockEngine: LockEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TradeLockViewModel(repository, lockEngine) as T
        }
    }
}
