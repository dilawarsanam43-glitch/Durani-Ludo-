# Facebook SDK
-keep class com.facebook.** { *; }
-dontwarn com.facebook.**

# Firebase
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Retrofit & OkHttp
-keep class retrofit2.** { *; }
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**

# Serialization
-keep class kotlinx.serialization.** { *; }
-dontwarn kotlinx.serialization.**

# Room
-keep class androidx.room.** { *; }
-dontwarn androidx.room.**

# Keep your own classes
-keep class com.durani.aipi.** { *; }

# General rules
-keepattributes SourceFile,LineNumberTable,Signature
-renamesourcefileattribute SourceFile
