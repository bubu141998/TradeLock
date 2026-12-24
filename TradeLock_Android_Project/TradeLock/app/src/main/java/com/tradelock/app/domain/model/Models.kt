package com.tradelock.app.domain.model

enum class AccountType(val label: String) {
    CHALLENGE("Challenge"),
    EVALUATION("Evaluation"),
    FUNDED("Funded"),
    PERSONAL("Personal")
}

enum class AccountLockStatus(val label: String) {
    ACTIVE("ACTIVE"),
    LOCKED("LOCKED"),
    EMERGENCY_ACCESS("EMERGENCY ACCESS")
}

enum class EnforcementMode(val label: String, val summary: String) {
    WHOLE_APP_BLOCK(
        label = "Whole MT5 App Lock",
        summary = "Reliable default using UsageStatsManager. Restricts the entire MT5 Mobile app during any active lock. Does NOT isolate individual accounts."
    ),
    EXPERIMENTAL_ACCOUNT_POC(
        label = "Experimental Per-Account PoC",
        summary = "Uses AccessibilityService to inspect visible MT5 account text. May miss hidden account IDs on Chart/Order screens and can break after MT5 updates."
    )
}

enum class LockMode(val label: String) {
    MANUAL("Manual"),
    AUTOMATIC("Automatic")
}

enum class SessionState {
    LOCKED,
    EMERGENCY_ACCESS,
    COMPLETED
}

data class LockDurationOption(
    val label: String,
    val minutes: Int
)

val DEFAULT_DURATION_OPTIONS = listOf(
    LockDurationOption("30 Minutes", 30),
    LockDurationOption("1 Hour", 60),
    LockDurationOption("2 Hours", 120),
    LockDurationOption("3 Hours", 180),
    LockDurationOption("4 Hours", 240),
    LockDurationOption("6 Hours", 360),
    LockDurationOption("12 Hours", 720),
    LockDurationOption("24 Hours", 1440)
)
