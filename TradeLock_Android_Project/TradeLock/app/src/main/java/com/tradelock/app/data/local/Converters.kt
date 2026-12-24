package com.tradelock.app.data.local

import androidx.room.TypeConverter
import com.tradelock.app.domain.model.AccountType
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.domain.model.LockMode
import com.tradelock.app.domain.model.SessionState

class Converters {
    @TypeConverter fun fromAccountType(v: AccountType): String = v.name
    @TypeConverter fun toAccountType(v: String): AccountType = AccountType.valueOf(v)

    @TypeConverter fun fromLockMode(v: LockMode): String = v.name
    @TypeConverter fun toLockMode(v: String): LockMode = LockMode.valueOf(v)

    @TypeConverter fun fromSessionState(v: SessionState): String = v.name
    @TypeConverter fun toSessionState(v: String): SessionState = SessionState.valueOf(v)

    @TypeConverter fun fromEnforcementMode(v: EnforcementMode): String = v.name
    @TypeConverter fun toEnforcementMode(v: String): EnforcementMode = EnforcementMode.valueOf(v)
}
