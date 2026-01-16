package com.jsbridge.demo.handlers;

import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;

import com.jsbridge.annotation.JsBridgeCommand;
import com.jsbridge.runtime.IJsBridgeHandler;
import com.jsbridge.runtime.JsBridgeCallback;

import org.json.JSONObject;

/**
 * 打开URL的命令处理器
 * JS调用示例: callNative('openUrl', {url: 'https://example.com'}, successCallback, errorCallback)
 */
@JsBridgeCommand(name = "openUrl")
public class OpenUrlHandler implements IJsBridgeHandler {
    
    @Override
    public void exec(WebView webView, String data, JsBridgeCallback callback) {
        try {
            JSONObject json = new JSONObject(data);
            String url = json.optString("url", "");
            
            if (url.isEmpty()) {
                callback.onError(-1, "URL is required");
                return;
            }
            
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            webView.getContext().startActivity(intent);
            
            callback.onSuccess("{\"opened\": true}");
        } catch (Exception e) {
            callback.onError(-1, "Failed to open URL: " + e.getMessage());
        }
    }
}
