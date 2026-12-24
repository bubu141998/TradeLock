package com.tradelock.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.tradelock.app.TradeLockApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Ensures active locks and expiry checks survive device restarts.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_LOCKED_BOOT_COMPLETED
        ) {
            val pendingResult = goAsync()
            val app = context.applicationContext as TradeLockApp
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    app.lockEngine.reconcileAfterRestart()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
