# Media3 ExoPlayer & HLS
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep custom layout-inflated PlayerView constructors
-keepclassmembers class androidx.media3.ui.PlayerView {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Kotlin & Coroutines metadata
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-dontwarn kotlinx.coroutines.**
-dontwarn kotlin.**

# Coil / OkHttp optional warnings
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**
