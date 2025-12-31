---
description: How to run the Smart Charge Alert project
---

### Running on a Physical Phone

1. **Enable Developer Options on your Phone:**
   - Go to **Settings** > **About Phone**.
   - Tap **Build Number** 7 times until you see "You are now a developer!".
   - Go back to **Settings** > **System** (or **Additional Settings**) > **Developer Options**.
   - Enable **USB Debugging**.

2. **Connect your Phone to PC:**
   - Use a high-quality USB cable.
   - Accept the "Allow USB Debugging?" prompt on your phone screen.

3. **Option A: Run via Android Studio (REQUIRED the first time)**
   - **Important:** Android Studio will automatically generate missing "Wrapper" files (like `gradle-wrapper.jar`) which are needed for the command line to work.
   - Open Android Studio.
   - Select **Open** and choose the `g:/BatteryPercentage` folder.
   - Wait for the "Gradle Sync" to finish.
   - Select your physical phone from the device dropdown.
   - Click the **Run** (green play) button.

4. **Option B: Install via Command Line (After Sync in Android Studio)**
   - Open a terminal in the root directory: `g:/BatteryPercentage`.
   - Run:
     ```bash
     .\gradlew.bat installDebug
     ```
   - The app will be installed and launched on your phone.

### Transferring the APK Directly
If you just want to install the app without setting up debugging:
1. Build the debug APK (from the root directory): `.\gradlew.bat assembleDebug`.
2. Find the APK at `app/build/outputs/apk/debug/app-debug.apk`.
3. Transfer this file to your phone (via USB, WhatsApp, or Drive).
4. On your phone, open the file and tap **Install**.
