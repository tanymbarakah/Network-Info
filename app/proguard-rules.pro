# OSMDroid Keep Rules
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**

# Room Database Keep Rules
-keep class androidx.room.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# Telephony & Location Keep Rules
-keep class android.telephony.** { *; }
-keep class com.google.android.gms.location.** { *; }

# Kotlin Coroutines Keep Rules
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class kotlinx.coroutines.** { *; }
