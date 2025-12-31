---
description: How to build the sharable APK for Smart Charge Alert
---

1. Open a terminal in the root directory: `g:/BatteryPercentage`.
2. Ensure you have the Android SDK path set. You can create a `local.properties` file:
   ```properties
   sdk.dir=C\:\\Users\\YourUser\\AppData\\Local\\Android\\Sdk
   ```
3. Run the following command to build the release APK:
   ```bash
   .\gradlew.bat assembleRelease
   ```
4. The signed APK will be generated at:
   `app/build/outputs/apk/release/app-release.apk`
5. To build a debug APK (faster for testing):
   ```bash
   .\gradlew.bat assembleDebug
   ```
   The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.
