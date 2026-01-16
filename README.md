# JsBridge Plugin

一个Android JSBridge插件，支持通过注解在编译时自动收集和注册WebView的JS调用处理器。

## 项目结构

```
jsbridge-plugin/
├── jsbridge-annotation/     # 注解模块
├── jsbridge-compiler/       # 注解处理器模块
├── jsbridge-runtime/        # 运行时库模块
├── jsbridge-gradle-plugin/  # Gradle插件模块
└── app/                     # 示例应用
```

## 快速开始

### 1. 添加依赖

在项目的 `build.gradle` 中添加：

```groovy
dependencies {
    implementation 'com.jsbridge:jsbridge-annotation:1.0.0'
    implementation 'com.jsbridge:jsbridge-runtime:1.0.0'
    annotationProcessor 'com.jsbridge:jsbridge-compiler:1.0.0'
}
```

或者使用Gradle插件（自动添加所有依赖）：

```groovy
plugins {
    id 'com.jsbridge.plugin' version '1.0.0'
}

jsbridge {
    groupId = "com.jsbridge"
    version = "1.0.0"
}
```

### 2. 创建命令处理器

使用 `@JsBridgeCommand` 注解创建命令处理器：

```java
@JsBridgeCommand(name = "showToast", description = "显示Toast提示")
public class ShowToastHandler implements IJsBridgeHandler {
    
    @Override
    public void exec(WebView webView, String data, JsBridgeCallback callback) {
        try {
            JSONObject json = new JSONObject(data);
            String message = json.optString("message", "");
            
            webView.post(() -> {
                Toast.makeText(webView.getContext(), message, Toast.LENGTH_SHORT).show();
                callback.onSuccess("{\"shown\": true}");
            });
        } catch (Exception e) {
            callback.onError(-1, "Invalid parameters: " + e.getMessage());
        }
    }
}
```

### 3. 初始化JsBridge

在Application或Activity中注册命令：

```java
// 注册所有命令（编译时自动生成的代码）
JsBridgeRegistry.register();

// 将JsBridge注入到WebView
JsBridgeManager.getInstance().inject(webView);

// 设置WebViewClient以注入JS桥接代码
webView.setWebViewClient(new JsBridgeWebViewClient());
```

### 4. 在JS中调用

```javascript
// 等待JsBridge初始化完成
document.addEventListener('JsBridgeReady', function() {
    console.log('JsBridge已就绪');
});

// 调用Native方法
callNative('showToast', 
    { message: 'Hello from WebView!' },
    function(data) {
        console.log('成功:', data);
    },
    function(code, msg) {
        console.log('失败:', code, msg);
    }
);

// 检查命令是否可用
if (hasNativeCommand('showToast')) {
    console.log('showToast命令可用');
}
```

## API说明

### @JsBridgeCommand 注解

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | String | 是 | 命令名称，JS通过此名称调用 |
| description | String | 否 | 命令描述 |

### IJsBridgeHandler 接口

```java
public interface IJsBridgeHandler {
    void exec(WebView webView, String data, JsBridgeCallback callback);
}
```

### JsBridgeCallback 接口

```java
public interface JsBridgeCallback {
    void onSuccess(String data);
    void onError(int errorCode, String errorMessage);
}
```

### JsBridgeManager 方法

| 方法 | 说明 |
|------|------|
| `getInstance()` | 获取单例实例 |
| `register(name, handlerClass)` | 注册单个命令 |
| `registerAll(commands)` | 批量注册命令 |
| `unregister(name)` | 取消注册命令 |
| `clearAll()` | 清除所有命令 |
| `hasCommand(name)` | 检查命令是否存在 |
| `inject(webView)` | 将JsBridge注入WebView |

### JS API

| 方法 | 说明 |
|------|------|
| `callNative(command, data, success, error)` | 调用Native方法 |
| `hasNativeCommand(command)` | 检查命令是否可用 |

### JS事件

| 事件 | 说明 |
|------|------|
| `JsBridgeReady` | JsBridge初始化完成时触发 |

## 工作原理

1. **编译时**：注解处理器扫描所有 `@JsBridgeCommand` 注解的类
2. **代码生成**：自动生成 `JsBridgeRegistry` 类，包含所有命令的注册逻辑
3. **运行时**：调用 `JsBridgeRegistry.register()` 将所有命令注册到 `JsBridgeManager`
4. **JS调用**：WebView中的JS通过 `callNative()` 调用对应的命令处理器

## 编译项目

```bash
# 编译所有模块
./gradlew build

# 发布到本地仓库
./gradlew publishToMavenLocal
```

## License

MIT License
