# R8 code shrinking and optimization rules for Bhakti Sangrah release builds

# Strip verbose/debug/info/warn logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}

# Preserve AndroidViewModel(Application) constructors instantiated reflectively by ViewModelProvider
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Keep WebView client callbacks safe under R8 full mode
-keepclassmembers class * extends android.webkit.WebViewClient {
    public *;
}
-keepclassmembers class * extends android.webkit.WebChromeClient {
    public *;
}

# Optimize and repackage classes cleanly for smallest DEX size
-optimizationpasses 5
-repackageclasses 'o'
-allowaccessmodification
