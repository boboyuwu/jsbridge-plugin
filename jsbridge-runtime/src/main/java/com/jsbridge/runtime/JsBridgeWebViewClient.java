package com.jsbridge.runtime;

import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * JsBridge WebViewClient
 * 在页面加载完成后注入JS桥接代码
 */
public class JsBridgeWebViewClient extends WebViewClient {
    
    private static final String JS_BRIDGE_SCRIPT = 
        "(function() {" +
        "  if (window.JsBridgeReady) return;" +
        "  window.JsBridgeReady = true;" +
        "  " +
        "  var callbacks = {};" +
        "  " +
        "  window.JsBridgeCallback = function(response) {" +
        "    var callbackId = response.callbackId;" +
        "    var callback = callbacks[callbackId];" +
        "    if (callback) {" +
        "      if (response.success) {" +
        "        callback.success && callback.success(response.data);" +
        "      } else {" +
        "        callback.error && callback.error(response.errorCode, response.errorMessage);" +
        "      }" +
        "      delete callbacks[callbackId];" +
        "    }" +
        "  };" +
        "  " +
        "  window.callNative = function(command, data, success, error) {" +
        "    var callbackId = window.JsBridge.generateCallbackId();" +
        "    callbacks[callbackId] = { success: success, error: error };" +
        "    var dataStr = typeof data === 'string' ? data : JSON.stringify(data || {});" +
        "    window.JsBridge.call(command, dataStr, callbackId);" +
        "  };" +
        "  " +
        "  window.hasNativeCommand = function(command) {" +
        "    return window.JsBridge.hasCommand(command);" +
        "  };" +
        "  " +
        "  var event = new CustomEvent('JsBridgeReady');" +
        "  document.dispatchEvent(event);" +
        "})();";
    
    @Override
    public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        // 注入JS桥接代码
        view.evaluateJavascript(JS_BRIDGE_SCRIPT, null);
    }
}
