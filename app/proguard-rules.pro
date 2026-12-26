# Keep Room database schema & generated classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }

# Keep Media3 / ExoPlayer reflection hooks
-keep class androidx.media3.exoplayer.hls.HlsMediaSource$Factory { *; }
-dontwarn androidx.media3.**

# Keep Retrofit & Moshi models
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep class com.example.data.network.** { *; }
-keep class com.squareup.moshi.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# Keep Paging 3 runtime safe
-keep class androidx.paging.** { *; }

# Keep Coil safe
-dontwarn coil.**

# Preserve source line numbers for debugging crashes
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
