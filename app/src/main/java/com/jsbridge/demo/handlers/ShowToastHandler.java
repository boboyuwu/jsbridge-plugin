package com.jsbridge.demo.handlers;

import android.content.Context;
import android.webkit.WebView;
import android.widget.Toast;

import com.jsbridge.annotation.JsBridgeCommand;
import com.jsbridge.runtime.IJsBridgeHandler;
import com.jsbridge.runtime.JsBridgeCallback;

import org.json.JSONObject;

/**
 * 显示Toast的命令处理器
 * JS调用示例: callNative('showToast', {message: 'Hello'}, successCallback, errorCallback)
 */
@JsBridgeCommand(name = "showToast")
public class ShowToastHandler implements IJsBridgeHandler {
    
    @Override
    public void exec(WebView webView, String data, JsBridgeCallback callback) {
        try {
            JSONObject json = new JSONObject(data);
            String message = json.optString("message", "");
            int duration = json.optInt("duration", Toast.LENGTH_SHORT);
            
            webView.post(() -> {
                Toast.makeText(webView.getContext(), message, duration).show();
                callback.onSuccess("{\"shown\": true}");
            });
        } catch (Exception e) {
            callback.onError(-1, "Invalid parameters: " + e.getMessage());
        }
    }
}
