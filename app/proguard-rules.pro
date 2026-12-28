# TonPave R8 Full-Mode Keep Rules

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
-keep,includedescriptorclasses class com.northfield.tonpave.**$$serializer { *; }
-keepclassmembers class com.northfield.tonpave.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.tonpave.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room entities, DAOs, and generated database constructors
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.northfield.tonpave.data.local.** { *; }
-dontwarn androidx.room.paging.**

# ViewModel constructors
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}

# Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Auth, Firestore & Credential Manager
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
