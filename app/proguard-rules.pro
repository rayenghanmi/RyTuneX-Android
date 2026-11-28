# ===================================================================
# RyTuneX Android — ProGuard / R8 Rules
# ===================================================================

# --- Shizuku reflection-based newProcess() ---
-keepclassmembers class rikka.shizuku.Shizuku {
    public static java.lang.Process newProcess(java.lang.String[], java.lang.String[], java.lang.String);
}
-keep class rikka.shizuku.** { *; }

# --- Android internal PowerProfile reflection (battery capacity) ---
-keepclassmembers class com.android.internal.os.PowerProfile {
    public <init>(android.content.Context);
    public double getBatteryCapacity();
}

# --- org.json used for GitHub API / UAD database parsing ---
-keep class org.json.** { *; }

# --- Compose: keep metadata for Compose runtime ---
-keepclassmembers class ** {
    @androidx.compose.runtime.Composable <methods>;
}

# --- MaterialKolor ---
-keep class com.materialkolor.** { *; }

# --- Keep RyTuneX engine data classes for reflection safety ---
-keep class com.rayenghanmi.rytunex.model.** { *; }
-keep class com.rayenghanmi.rytunex.engine.CommandResult { *; }
-keep class com.rayenghanmi.rytunex.engine.AppReleaseInfo { *; }
-keep class com.rayenghanmi.rytunex.engine.DownloadState** { *; }
-keep class com.rayenghanmi.rytunex.engine.BatchActionResult { *; }
-keep class com.rayenghanmi.rytunex.engine.SystemTuningState { *; }

# --- Kotlin coroutines ---
-dontwarn kotlinx.coroutines.**
-keep class kotlinx.coroutines.** { *; }

# --- Suppress warnings for hidden API bypass ---
-dontwarn org.lsposed.hiddenapibypass.**

# --- Standard Android suppressions ---
-dontwarn javax.annotation.**
-dontwarn kotlin.reflect.jvm.internal.**
