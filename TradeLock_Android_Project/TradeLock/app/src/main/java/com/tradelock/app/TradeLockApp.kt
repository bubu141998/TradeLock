package com.tradelock.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.tradelock.app.data.local.TradeLockDatabase
import com.tradelock.app.data.preferences.LockPreferencesDataStore
import com.tradelock.app.data.repository.TradeLockRepository
import com.tradelock.app.domain.lock.LockEngine

class TradeLockApp : Application() {

    lateinit var database: TradeLockDatabase
        private set
    lateinit var preferences: LockPreferencesDataStore
        private set
    lateinit var repository: TradeLockRepository
        private set
    lateinit var lockEngine: LockEngine
        private set

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        database = TradeLockDatabase.getInstance(this)
        preferences = LockPreferencesDataStore(this)
        repository = TradeLockRepository(
            accountDao = database.accountDao(),
            sessionDao = database.lockSessionDao(),
            scheduleDao = database.lockScheduleDao(),
            preferences = preferences
        )
        lockEngine = LockEngine(this, repository)
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_LOCK_MONITOR,
                "Active Lock Protection",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays status while a TRADELOCK discipline session is active."
            }
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_LOCK_MONITOR = "tradelock_monitor_channel"
        const val MT5_PACKAGE_NAME = "net.metaquotes.metatrader5"
        const val SAFETY_WARNING =
            "Make sure you have no open positions requiring manual management. Existing positions may remain active on the broker server while mobile access is restricted."
    }
}
