# Preserve Kotlin Metadata for Moshi / Room / Compose reflection
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable
-keep class kotlin.Metadata { *; }

# Preserve Retrofit & Open-Meteo Moshi DTOs and generated adapters
-keep class com.example.data.remote.** { *; }
-keep interface com.example.data.remote.OpenMeteoApi { *; }

# Preserve Room entities, DAOs, and database
-keep class com.example.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase

# Preserve Domain models, Devotional Mantras, and Audio
-keep class com.example.domain.** { *; }
-keep class com.example.ui.audio.** { *; }

# Preserve UI screen enums and utility tools
-keep class com.example.ui.screens.UtilityTool { *; }
-keep class com.example.ui.screens.utilities.** { *; }

# Preserve Enums and their generated entries
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    public static ** getEntries();
}

# Preserve SensorEventListener (e.g., Digital Compass)
-keepclassmembers class * implements android.hardware.SensorEventListener { *; }

# Preserve ViewModels
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Preserve manifest-declared components and widgets
-keep class com.example.MainActivity { *; }
-keep class com.example.PonjikaApplication { *; }
-keep class com.example.widget.** { *; }
-keep class com.example.notifications.** { *; }

# Optional JVM TLS providers checked at runtime by OkHttp
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
