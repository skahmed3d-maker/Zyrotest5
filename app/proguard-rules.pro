# Add project specific ProGuard rules here.
# Preserve stack trace attributes for crash debugging.
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# Keep @Keep annotated classes and members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# ZYRO Data Models & Firestore serialization
-keep class com.example.data.** { *; }
-keepclassmembers class com.example.data.** { *; }

# Firebase Auth / Firestore / Storage / Functions
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Google Play Services & Credential Manager (Google Sign-In)
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# LiveKit Android SDK & WebRTC audio
-keep class io.livekit.** { *; }
-keep class livekit.** { *; }
-keep class org.webrtc.** { *; }
-dontwarn io.livekit.**
-dontwarn org.webrtc.**

# OkHttp / JSON / Kotlinx Serialization
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}

# Media3 / ExoPlayer & Coil
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**
-keep class coil.** { *; }
-dontwarn coil.**

# WebView JS bridge (YouTube IFrame player inside Video Room)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
