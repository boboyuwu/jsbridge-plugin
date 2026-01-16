package com.jsbridge.runtime;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * JsBridge管理器
 * 负责管理所有注册的命令处理器，并处理JS调用
 */
public class JsBridgeManager {
    
    private static final String TAG = "JsBridgeManager";
    private static final String JS_BRIDGE_NAME = "JsBridge";
    
    private static volatile JsBridgeManager instance;
    
    // 存储命令名称到处理器类的映射
    private final Map<String, Class<? extends IJsBridgeHandler>> commandRegistry = new ConcurrentHashMap<>();
    
    // 存储处理器实例缓存
    private final Map<String, IJsBridgeHandler> handlerCache = new ConcurrentHashMap<>();
    
    // 回调ID生成器
    private final AtomicLong callbackIdGenerator = new AtomicLong(0);
    
    // 主线程Handler
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    
    private JsBridgeManager() {
    }
    
    public static JsBridgeManager getInstance() {
        if (instance == null) {
            synchronized (JsBridgeManager.class) {
                if (instance == null) {
                    instance = new JsBridgeManager();
                }
            }
        }
        return instance;
    }
    
    /**
     * 注册单个命令处理器
     * @param name 命令名称
     * @param handlerClass 处理器类
     */
    public void register(String name, Class<? extends IJsBridgeHandler> handlerClass) {
        if (name == null || name.isEmpty()) {
            Log.e(TAG, "Command name cannot be null or empty");
            return;
        }
        if (handlerClass == null) {
            Log.e(TAG, "Handler class cannot be null");
            return;
        }
        commandRegistry.put(name, handlerClass);
        Log.d(TAG, "Registered command: " + name + " -> " + handlerClass.getName());
    }
    
    /**
     * 批量注册命令处理器
     * @param commands 命令映射表
     */
    public void registerAll(Map<String, Class<? extends IJsBridgeHandler>> commands) {
        if (commands == null) {
            return;
        }
        for (Map.Entry<String, Class<? extends IJsBridgeHandler>> entry : commands.entrySet()) {
            register(entry.getKey(), entry.getValue());
        }
    }
    
    /**
     * 取消注册命令
     * @param name 命令名称
     */
    public void unregister(String name) {
        commandRegistry.remove(name);
        handlerCache.remove(name);
    }
    
    /**
     * 清除所有注册的命令
     */
    public void clearAll() {
        commandRegistry.clear();
        handlerCache.clear();
    }
    
    /**
     * 检查命令是否已注册
     * @param name 命令名称
     * @return 是否已注册
     */
    public boolean hasCommand(String name) {
        return commandRegistry.containsKey(name);
    }
    
    /**
     * 获取处理器实例
     * @param name 命令名称
     * @return 处理器实例，如果不存在则返回null
     */
    private IJsBridgeHandler getHandler(String name) {
        // 先从缓存获取
        IJsBridgeHandler handler = handlerCache.get(name);
        if (handler != null) {
            return handler;
        }
        
        // 创建新实例
        Class<? extends IJsBridgeHandler> handlerClass = commandRegistry.get(name);
        if (handlerClass == null) {
            return null;
        }
        
        try {
            handler = handlerClass.newInstance();
            handlerCache.put(name, handler);
            return handler;
        } catch (Exception e) {
            Log.e(TAG, "Failed to create handler instance for: " + name, e);
            return null;
        }
    }
    
    /**
     * 将JsBridge注入到WebView
     * @param webView 目标WebView
     */
    public void inject(WebView webView) {
        if (webView == null) {
            Log.e(TAG, "WebView cannot be null");
            return;
        }
        webView.addJavascriptInterface(new JsBridgeInterface(webView), JS_BRIDGE_NAME);
        Log.d(TAG, "JsBridge injected to WebView");
    }
    
    /**
     * 执行命令
     * @param webView WebView实例
     * @param commandName 命令名称
     * @param data 数据
     * @param callbackId 回调ID
     */
    private void executeCommand(WebView webView, String commandName, String data, String callbackId) {
        IJsBridgeHandler handler = getHandler(commandName);
        if (handler == null) {
            Log.e(TAG, "No handler found for command: " + commandName);
            sendErrorToJs(webView, callbackId, -1, "Command not found: " + commandName);
            return;
        }
        
        JsBridgeCallback callback = new JsBridgeCallback() {
            @Override
            public void onSuccess(String responseData) {
                sendSuccessToJs(webView, callbackId, responseData);
            }
            
            @Override
            public void onError(int errorCode, String errorMessage) {
                sendErrorToJs(webView, callbackId, errorCode, errorMessage);
            }
        };
        
        try {
            handler.exec(webView, data, callback);
        } catch (Exception e) {
            Log.e(TAG, "Error executing command: " + commandName, e);
            sendErrorToJs(webView, callbackId, -2, "Execution error: " + e.getMessage());
        }
    }
    
    /**
     * 向JS发送成功响应
     */
    private void sendSuccessToJs(WebView webView, String callbackId, String data) {
        if (callbackId == null || callbackId.isEmpty()) {
            return;
        }
        
        try {
            JSONObject response = new JSONObject();
            response.put("callbackId", callbackId);
            response.put("success", true);
            response.put("data", data);
            
            String js = String.format("javascript:window.JsBridgeCallback && window.JsBridgeCallback(%s)", 
                response.toString());
            
            runOnMainThread(() -> webView.evaluateJavascript(js, null));
        } catch (JSONException e) {
            Log.e(TAG, "Failed to create success response", e);
        }
    }
    
    /**
     * 向JS发送错误响应
     */
    private void sendErrorToJs(WebView webView, String callbackId, int errorCode, String errorMessage) {
        if (callbackId == null || callbackId.isEmpty()) {
            return;
        }
        
        try {
            JSONObject response = new JSONObject();
            response.put("callbackId", callbackId);
            response.put("success", false);
            response.put("errorCode", errorCode);
            response.put("errorMessage", errorMessage);
            
            String js = String.format("javascript:window.JsBridgeCallback && window.JsBridgeCallback(%s)", 
                response.toString());
            
            runOnMainThread(() -> webView.evaluateJavascript(js, null));
        } catch (JSONException e) {
            Log.e(TAG, "Failed to create error response", e);
        }
    }
    
    /**
     * 在主线程执行
     */
    private void runOnMainThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            mainHandler.post(runnable);
        }
    }
    
    /**
     * JavaScript接口类
     * 提供给JS调用的方法
     */
    private class JsBridgeInterface {
        private final WebView webView;
        
        JsBridgeInterface(WebView webView) {
            this.webView = webView;
        }
        
        /**
         * JS调用Native的入口方法
         * @param commandName 命令名称
         * @param data 数据（JSON字符串）
         * @param callbackId 回调ID
         */
        @JavascriptInterface
        public void call(String commandName, String data, String callbackId) {
            Log.d(TAG, "JS call: " + commandName + ", data: " + data + ", callbackId: " + callbackId);
            executeCommand(webView, commandName, data, callbackId);
        }
        
        /**
         * 检查命令是否可用
         * @param commandName 命令名称
         * @return 是否可用
         */
        @JavascriptInterface
        public boolean hasCommand(String commandName) {
            return JsBridgeManager.this.hasCommand(commandName);
        }
        
        /**
         * 生成回调ID
         * @return 新的回调ID
         */
        @JavascriptInterface
        public String generateCallbackId() {
            return String.valueOf(callbackIdGenerator.incrementAndGet());
        }
    }
}
