# TRADELOCK — Real-Device Testing Matrix

> **Important Safety Rule:** Run all tests below using **demo MT5 accounts only**. Never test on live funded or evaluation accounts.
> Because this project was authored in a headless Linux environment without a physical Android device or Android SDK, each test row below is ready for execution and sign-off on your test handset.

| # | Test Scenario | Expected Result | Status | Notes |
| :- | :--- | :--- | :--- | :--- |
| 1 | Add 3 MT5 account profiles (Funded A, B, C) | All 3 show `ACTIVE` with masked IDs and broker names | `[ ] Pending Device Test` | Verify zero password fields |
| 2 | Lock only Funded B for 3 Hours | Funded B shows `LOCKED`; A & C remain `ACTIVE` in TRADELOCK | `[ ] Pending Device Test` | Verify mode banner explains Whole-App vs PoC |
| 3 | Whole MT5 App Lock behavior | Opening MT5 triggers `LockOverlayActivity` | `[ ] Pending Device Test` | Confirm disclosure that entire app is blocked |
| 4 | Experimental Per-Account PoC | Blocks when locked account header is visible; check Chart/Order screen behavior | `[ ] Pending Device Test` | Document screens where MT5 hides account ID |
| 5 | One-Time Emergency Unlock | Grants temporary access; `emergencyUnlockUsed` permanently true | `[ ] Pending Device Test` | Confirm no second unlock button appears |
| 6 | LOCK AGAIN button | Immediately re-locks using **original `expiryTimestampMillis`** | `[ ] Pending Device Test` | Verify countdown did NOT reset |
| 7 | App kill & restart continuity | Reopening TRADELOCK shows exact remaining original time | `[ ] Pending Device Test` | Swipe away from Recents |
| 8 | Phone reboot continuity | `BootCompletedReceiver` restarts monitor; timer unchanged | `[ ] Pending Device Test` | Wait 1–2 min after unlock |
| 9 | Permission revocation | Revoking Usage Access stops overlay without crashing | `[ ] Pending Device Test` | Document bypass behavior |
| 10 | MT5 Mobile app update | Verify `WHOLE_APP_BLOCK` unaffected; re-check PoC node parsing | `[ ] Pending Device Test` | Compare package name & UI text |
| 11 | Multi-version Android check | Test on API 29, 31, 33, 34/35 for FGS & overlay rules | `[ ] Pending Device Test` | Verify notification permission on API 33+ |
