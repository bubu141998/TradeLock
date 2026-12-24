package com.tradelock.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        TradingAccountEntity::class,
        LockSessionEntity::class,
        LockScheduleEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class TradeLockDatabase : RoomDatabase() {
    abstract fun accountDao(): TradingAccountDao
    abstract fun lockSessionDao(): LockSessionDao
    abstract fun lockScheduleDao(): LockScheduleDao

    companion object {
        @Volatile
        private var INSTANCE: TradeLockDatabase? = null

        fun getInstance(context: Context): TradeLockDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TradeLockDatabase::class.java,
                    "tradelock.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
