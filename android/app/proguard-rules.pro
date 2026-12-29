# PRISMA 2048 ProGuard / R8 Rules

# Preserve enum names used in SharedPreferences / JSON persistence
-keepclassmembers enum com.hdgagent.prisma2048.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Preserve ViewModel constructors invoked by AndroidViewModelFactory
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}
