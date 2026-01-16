package com.jsbridge.demo;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;

import androidx.appcompat.app.AppCompatActivity;

import com.jsbridge.generated.JsBridgeRegistry;
import com.jsbridge.runtime.JsBridgeManager;
import com.jsbridge.runtime.JsBridgeWebViewClient;

/**
 * 示例Activity
 * 演示如何使用JsBridge
 */
public class MainActivity extends AppCompatActivity {
    
    private WebView webView;
    
    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // 注册所有JsBridge命令（编译时自动生成的代码）
        JsBridgeRegistry.register();
        
        // 初始化WebView
        webView = findViewById(R.id.webView);
        setupWebView();
        
        // 加载测试页面
        webView.loadUrl("file:///android_asset/test.html");
    }
    
    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        
        // 设置WebViewClient，用于注入JS桥接代码
        webView.setWebViewClient(new JsBridgeWebViewClient());
        // 注入JsBridge
        JsBridgeManager.getInstance().inject(webView);
    }
    
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
    
    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
