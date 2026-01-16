package com.jsbridge.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 用于标注JSBridge命令处理类的注解
 * 被此注解标注的类需要实现 IJsBridgeHandler 接口
 * 
 * 使用示例:
 * <pre>
 * {@code
 * @JsBridgeCommand(name = "showToast")
 * public class ShowToastHandler implements IJsBridgeHandler {
 *     @Override
 *     public void exec(WebView webView, String data, JsBridgeCallback callback) {
 *         // 处理JS调用
 *     }
 * }
 * }
 * </pre>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.CLASS)
public @interface JsBridgeCommand {
    /**
     * 命令名称，WebView中JS通过此名称调用对应的处理类
     * @return 命令名称
     */
    String name();

}
