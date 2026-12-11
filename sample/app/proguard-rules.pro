##############################################
# App - ProGuard / R8 rules
##############################################

# Crashlytics: keep line numbers for readable stacktraces
-keepattributes SourceFile,LineNumberTable

# Kotlinx Serialization
-keepattributes *Annotation*,InnerClasses,EnclosingMethod

-keep @kotlinx.serialization.Serializable class com.mihaicristiancondrea.android.apps.** { *; }

-keepclassmembers class com.mihaicristiancondrea.android.apps.** {
    public static ** Companion;
}

-keepclassmembers class **$Companion {
    public kotlinx.serialization.KSerializer serializer(...);
}

-keepclassmembers class **$$serializer { *; }

# Jetpack Glance ActionCallback subclasses are instantiated reflectively by Glance.
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Optional noise suppression (safe)
-dontwarn kotlinx.coroutines.**
-dontwarn io.ktor.**

# Cronet classes are optional at runtime for the ads stack. In CI/release shrinking
# environments where Cronet artifacts are not packaged, avoid failing R8 on these
# references.
-dontwarn org.chromium.net.**
-dontwarn org.chromium.net.apihelpers.**
-dontwarn org.chromium.net.impl.**
