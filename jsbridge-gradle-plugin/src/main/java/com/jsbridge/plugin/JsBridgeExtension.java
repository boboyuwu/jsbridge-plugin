package com.jsbridge.plugin;

/**
 * JsBridge Gradle插件扩展配置
 * 
 * 使用示例:
 * <pre>
 * jsbridge {
 *     // 使用本地项目依赖（默认）
 *     useLocalProjects = true
 *     
 *     // 或者使用Maven依赖
 *     useLocalProjects = false
 *     groupId = "com.jsbridge"
 *     version = "1.0.0"
 * }
 * </pre>
 */
public class JsBridgeExtension {
    
    private boolean useLocalProjects = true;
    private String groupId = "com.jsbridge";
    private String version = "1.0.0";
    
    public boolean isUseLocalProjects() {
        return useLocalProjects;
    }
    
    public void setUseLocalProjects(boolean useLocalProjects) {
        this.useLocalProjects = useLocalProjects;
    }
    
    public String getGroupId() {
        return groupId;
    }
    
    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
}
