# MintLoupe R8 Full-Mode Keep Rules

-keepattributes Signature,*Annotation*,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.mintloupe.**$$serializer { *; }
-keepclassmembers class com.northfield.mintloupe.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.mintloupe.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room entities and DAOs
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class com.northfield.mintloupe.** { *; }
-keep @androidx.room.Dao interface com.northfield.mintloupe.** { *; }

# Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.**

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keepclassmembers class com.northfield.mintloupe.data.firebase.** { *; }

# Credential Manager & GoogleId
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# CameraX
-keep class androidx.camera.** { *; }
