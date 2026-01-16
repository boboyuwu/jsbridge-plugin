package com.jsbridge.runtime;

import android.webkit.WebView;

/**
 * JsBridge命令处理器接口
 * 所有被@JsBridgeCommand注解的类都必须实现此接口
 */
public interface IJsBridgeHandler {
    
    /**
     * 执行JS调用的命令
     * 
     * @param webView 调用此命令的WebView实例
     * @param data JS传递的数据，通常是JSON字符串
     * @param callback 回调接口，用于向JS返回结果
     */
    void exec(WebView webView, String data, JsBridgeCallback callback);
}
