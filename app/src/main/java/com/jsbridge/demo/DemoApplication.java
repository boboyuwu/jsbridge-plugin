package com.jsbridge.demo;

import android.app.Application;

import com.jsbridge.generated.JsBridgeRegistry;

/**
 * 示例Application
 * 在应用启动时注册所有JsBridge命令
 */
public class DemoApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // 注册所有JsBridge命令
        // JsBridgeRegistry是编译时自动生成的类
        JsBridgeRegistry.register();
    }
}
