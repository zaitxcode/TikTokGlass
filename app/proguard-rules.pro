# TikTokGlass ProGuard Rules

# Keep Xposed/LSPosed annotations
-keep class de.robv.android.xposed.** { *; }
-keep class org.lsposed.lspapi.** { *; }

# Keep our module classes
-keep class com.zaitxcode.tiktokglass.** { *; }

# Keep reflection-used classes
-keepclassmembers class * {
    @de.robv.android.xposed.annotations.* *;
}

# Keep enum values
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep DataStore preferences keys
-keep class androidx.datastore.preferences.core.** { *; }

# Keep Compose runtime
-keep class androidx.compose.runtime.** { *; }
-keep class androidx.compose.ui.** { *; }

# Keep RenderScript for blur fallback
-keep class android.renderscript.** { *; }

# Keep Miuix components
-keep class com.github.miuix.** { *; }

# Keep Coil image loading
-keep class coil.** { *; }
-keep class io.coil.** { *; }

# Don't optimize Xposed hook methods
-keepclassmembers class * {
    <methods>;
}

# Preserve line numbers for debugging
-keepattributes SourceFile,LineNumberTable

# Don't warn about Xposed API
-dontwarn de.robv.android.xposed.**
-dontwarn org.lsposed.lspapi.**

# Don't warn about RenderScript (deprecated but still used)
-dontwarn android.renderscript.**