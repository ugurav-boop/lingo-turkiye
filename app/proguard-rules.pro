# WebView JS interface sınıflarını koru
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Kotlin reflection için
-keep class kotlin.** { *; }
-keep class kotlin.Metadata { *; }
