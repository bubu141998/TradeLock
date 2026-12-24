# TRADELOCK — Android Trading Discipline App

**Tagline:** Control Your Trading. Protect Your Funded Account.

## Build Instructions (APK via Android Studio)

1. Open the `TradeLock/` folder in **Android Studio Ladybug (2024.2+)** or newer.
2. Let Gradle sync (ensure JDK 17 is selected under **Settings → Build, Execution, Deployment → Build Tools → Gradle**).
3. Connect a test Android device (Android 8.0 / API 26 or higher) with **demo MT5 accounts only**.
4. Build Debug APK:
   ```bash
   ./gradlew assembleDebug
   ```
   Output APK: `app/build/outputs/apk/debug/app-debug.apk`
5. Or install directly from Android Studio using **Run (`Shift + F10`)**.

## Permissions Setup on Device

1. Open TRADELOCK → tap **Settings** (gear icon on Dashboard).
2. Grant **Usage Access** (required for Whole MT5 App Lock).
3. Grant **Display Over Other Apps** (required for the blocking overlay).
4. Optional only: Enable **Accessibility Service** if testing the Experimental Per-Account PoC.

## Safety Note

TRADELOCK never stores MT5 passwords, never closes trades, never modifies Stop Loss / Take Profit, and never disconnects broker servers.
