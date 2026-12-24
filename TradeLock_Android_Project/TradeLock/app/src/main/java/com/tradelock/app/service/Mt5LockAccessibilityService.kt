package com.tradelock.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.tradelock.app.TradeLockApp
import com.tradelock.app.domain.lock.Mt5AccessibilityPocParser
import com.tradelock.app.domain.model.EnforcementMode
import com.tradelock.app.domain.model.SessionState
import com.tradelock.app.ui.screens.LockOverlayActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Optional, read-only AccessibilityService for the EXPERIMENTAL_ACCOUNT_POC mode.
 * Scoped exclusively to net.metaquotes.metatrader5 via accessibility_service_config.xml.
 * Explicitly skips password fields and never injects clicks or reads credentials.
 */
class Mt5LockAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.packageName?.toString() != TradeLockApp.MT5_PACKAGE_NAME) return
        val root = rootInActiveWindow ?: return
        val app = application as TradeLockApp

        val visibleTexts = mutableListOf<String>()
        collectSafeTexts(root, visibleTexts, depth = 0)

        scope.launch {
            val mode = app.repository.getEnforcementModeOnce()
            if (mode != EnforcementMode.EXPERIMENTAL_ACCOUNT_POC) return@launch

            app.repository.completeExpiredSessions()
            val locked = app.repository.getActiveSessionsOnce()
                .filter { it.state == SessionState.LOCKED }
            if (locked.isEmpty()) return@launch

            val matched = Mt5AccessibilityPocParser.findMatchingLockedSession(visibleTexts, locked)
            if (matched != null) {
                val intent = Intent(this@Mt5LockAccessibilityService, LockOverlayActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra(LockOverlayActivity.EXTRA_SESSION_ID, matched.id)
                    putExtra(LockOverlayActivity.EXTRA_ACCOUNT_NICKNAME, matched.accountNickname)
                    putExtra(LockOverlayActivity.EXTRA_EXPIRY_MILLIS, matched.expiryTimestampMillis)
                }
                startActivity(intent)
            }
        }
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun collectSafeTexts(node: AccessibilityNodeInfo?, out: MutableList<String>, depth: Int) {
        if (node == null || depth > 8 || node.isPassword) return
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let { out.add(it) }
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { out.add(it) }
        for (i in 0 until node.childCount) {
            collectSafeTexts(node.getChild(i), out, depth + 1)
        }
    }
}
