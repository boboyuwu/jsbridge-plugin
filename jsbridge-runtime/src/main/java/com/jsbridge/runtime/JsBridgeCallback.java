package com.jsbridge.runtime;

/**
 * JsBridge回调接口
 * 用于Native向JS返回执行结果
 */
public interface JsBridgeCallback {
    
    /**
     * 成功回调
     * @param data 返回给JS的数据
     */
    void onSuccess(String data);
    
    /**
     * 失败回调
     * @param errorCode 错误码
     * @param errorMessage 错误信息
     */
    void onError(int errorCode, String errorMessage);
}
