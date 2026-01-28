# ProGuard rules for SMS Bomb Blocker

# Keep Room entities
-keep class com.smsblocker.data.database.** { *; }

# Keep Kotlin metadata
-keepattributes *Annotation*
-keep class kotlin.Metadata { *; }
