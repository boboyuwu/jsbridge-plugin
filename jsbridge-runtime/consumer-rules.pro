# JsBridge Runtime ProGuard Rules

# 保留JsBridge接口
-keep class com.jsbridge.runtime.IJsBridgeHandler { *; }
-keep class com.jsbridge.runtime.JsBridgeCallback { *; }
-keep class com.jsbridge.runtime.JsBridgeManager { *; }
-keep class com.jsbridge.runtime.JsBridgeWebViewClient { *; }

# 保留JavaScript接口方法
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# 保留所有实现IJsBridgeHandler的类
-keep class * implements com.jsbridge.runtime.IJsBridgeHandler { *; }

# 保留生成的注册类
-keep class com.jsbridge.generated.** { *; }
