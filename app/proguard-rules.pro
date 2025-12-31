# ProGuard rules for Smart Battery Charging Controller App

# Keep SharedPreferences and Room entities
-keepclassmembers class * extends androidx.room.RoomDatabase
-keep class com.smartcharge.alert.model.** { *; }

# Keep UI Binding
-keep class com.smartcharge.alert.databinding.** { *; }

# General Android ProGuard rules are usually included by default
