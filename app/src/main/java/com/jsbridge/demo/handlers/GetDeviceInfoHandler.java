package com.jsbridge.demo.handlers;

import android.os.Build;
import android.webkit.WebView;

import com.jsbridge.annotation.JsBridgeCommand;
import com.jsbridge.runtime.IJsBridgeHandler;
import com.jsbridge.runtime.JsBridgeCallback;

import org.json.JSONObject;

/**
 * 获取设备信息的命令处理器
 * JS调用示例: callNative('getDeviceInfo', {}, successCallback, errorCallback)
 */
@JsBridgeCommand(name = "getDeviceInfo")
public class GetDeviceInfoHandler implements IJsBridgeHandler {
    
    @Override
    public void exec(WebView webView, String data, JsBridgeCallback callback) {
        try {
            JSONObject deviceInfo = new JSONObject();
            deviceInfo.put("brand", Build.BRAND);
            deviceInfo.put("model", Build.MODEL);
            deviceInfo.put("sdkVersion", Build.VERSION.SDK_INT);
            deviceInfo.put("release", Build.VERSION.RELEASE);
            deviceInfo.put("manufacturer", Build.MANUFACTURER);
            deviceInfo.put("device", Build.DEVICE);
            
            callback.onSuccess(deviceInfo.toString());
        } catch (Exception e) {
            callback.onError(-1, "Failed to get device info: " + e.getMessage());
        }
    }
}
