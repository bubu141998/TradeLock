package com.tradelock.app.domain.lock

import com.tradelock.app.data.local.LockSessionEntity

/**
 * Technical Proof of Concept (PoC):
 * Scans visible, non-password UI strings captured from MT5 Mobile (net.metaquotes.metatrader5)
 * via AccessibilityService to check whether a locked account's masked identifier or broker
 * name appears on screen.
 *
 * LIMITATIONS:
 * 1. MT5 Chart and Order screens often omit the account number completely.
 * 2. MetaQuotes UI updates can rename or hide header nodes without warning.
 * 3. Cannot cryptographically guarantee per-account isolation.
 * Use WHOLE_APP_BLOCK as the reliable default discipline mode.
 */
object Mt5AccessibilityPocParser {

    fun findMatchingLockedSession(
        visibleTexts: List<String>,
        lockedSessions: List<LockSessionEntity>
    ): LockSessionEntity? {
        if (visibleTexts.isEmpty() || lockedSessions.isEmpty()) return null
        val combined = visibleTexts.joinToString(separator = " ").lowercase()

        return lockedSessions.firstOrNull { session ->
            val lastDigits = session.maskedAccountNumber.filter { it.isDigit() }
            val brokerMatch = session.brokerOrFirmName.isNotBlank() &&
                combined.contains(session.brokerOrFirmName.lowercase())
            val digitMatch = lastDigits.length >= 3 && combined.contains(lastDigits)
            val nicknameMatch = session.accountNickname.length >= 4 &&
                combined.contains(session.accountNickname.lowercase())

            // Prefer matching suffix digits; require broker match if suffix is short.
            when {
                lastDigits.length >= 4 && digitMatch -> true
                digitMatch && brokerMatch -> true
                nicknameMatch && brokerMatch -> true
                else -> false
            }
        }
    }
}
