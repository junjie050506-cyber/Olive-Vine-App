# Olive & Vine — Production R8 / ProGuard Rules

# Preserve line numbers for readable crash reports while stripping original file paths
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Room entities, DAOs, and Database implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class com.example.data.local.** { *; }

# Keep BroadcastReceiver registered in AndroidManifest
-keep class com.example.notifications.DailyReminderReceiver { *; }

# Keep ViewModels and custom factories
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
