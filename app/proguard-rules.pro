# ProGuard rules for SubTracker

# Keep Room entities
-keep class com.subtracker.app.data.db.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }

# Keep coroutines
-keepnames class kotlinx.coroutines.** { *; }
