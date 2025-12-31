# Smart Charge Alert

Smart Charge Alert is a native Android application designed to promote battery longevity by preventing overcharging. The app monitors the battery level in real-time and alerts the user with a custom alarm when a pre-defined charging target is reached.

## Features

- Real-time Battery Monitoring: Accurate percentage tracking and charging status display.
- Customizable Charging Limits: Set your desired charging target (e.g., 80% or 85%) via a slider or quick preset buttons.
- Robust Alert System: Loud alarm, vibration, and screen wake to ensure the notification is noticed.
- Background Service: Runs as a persistent foreground service to maintain monitoring even when the application is minimized.
- Smart Logic: Prevents setting a target lower than the current battery level to avoid immediate false alarms.
- Custom Sound Selection: Choose any system ringtone or custom audio for the alert.
- Battery Health Tips: Professional suggestions integrated into the UI to help users maintain battery health.
- Dark/Light Mode Support: Clean, material design interface that adapts to system settings.

## Technical Stack

- Language: Kotlin
- UI Framework: XML Layouts with Material Design Components
- Architecture: Model-View-ViewModel (MVVM) principles
- Local Persistence: 
    - Room Database for logging charging sessions
    - SharedPreferences for user settings
- Key Android APIs:
    - BatteryManager for status tracking
    - Foreground Services for background reliability
    - NotificationManager for persistent monitoring status
    - MediaPlayer for custom alerts

## Setup and Installation

### Prerequisites
- Android Studio Hedgehog or newer
- Android SDK 21 (Lollipop) or higher

### Build Instructions
1. Clone the repository:
   ```bash
   git clone https://github.com/ChAbdulWahhab/chargealert-android.git
   ```
2. Open the project in Android Studio.
3. Wait for Gradle to sync and download dependencies.
4. Connect your Android device via USB (ensure USB Debugging is enabled).
5. Click the "Run" button in Android Studio or use the command line:
   ```bash
   ./gradlew installDebug
   ```

## Development

The project follows standard Android directory structures:
- `app/src/main/kotlin`: Contains the functional code separated into UI, Service, Receiver, and Repository packages.
- `app/src/main/res`: Contains all UI layouts, drawables, and theme definitions.

## License

This project is for personal use and portfolio purposes.
