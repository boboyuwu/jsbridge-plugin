package com.jsbridge.plugin;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.artifacts.dsl.DependencyHandler;

/**
 * JsBridge Gradle插件
 * 自动配置注解处理器和运行时依赖
 */
public class JsBridgePlugin implements Plugin<Project> {
    
    private static final String JSBRIDGE_VERSION = "1.0.0";
    
    @Override
    public void apply(Project project) {
        // 创建扩展配置
        JsBridgeExtension extension = project.getExtensions()
            .create("jsbridge", JsBridgeExtension.class);
        
        // 在项目评估后配置依赖
        project.afterEvaluate(p -> {
            configureProject(p, extension);
        });
    }
    
    private void configureProject(Project project, JsBridgeExtension extension) {
        DependencyHandler dependencies = project.getDependencies();
        
        // 检查是否是Android项目
        boolean isAndroidApp = project.getPlugins().hasPlugin("com.android.application");
        boolean isAndroidLib = project.getPlugins().hasPlugin("com.android.library");
        
        if (!isAndroidApp && !isAndroidLib) {
            project.getLogger().warn("JsBridge plugin should be applied to an Android project");
            return;
        }
        
        if (extension.isUseLocalProjects()) {
            // 使用本地项目依赖
            configureLocalDependencies(project, dependencies);
        } else {
            // 使用Maven依赖
            configureMavenDependencies(project, dependencies, extension);
        }
    }
    
    private void configureLocalDependencies(Project project, DependencyHandler dependencies) {
        // 添加注解依赖
        dependencies.add("implementation", project.getRootProject().project(":jsbridge-annotation"));
        project.getLogger().lifecycle("JsBridge: Added local annotation dependency: :jsbridge-annotation");
        
        // 添加运行时依赖
        dependencies.add("implementation", project.getRootProject().project(":jsbridge-runtime"));
        project.getLogger().lifecycle("JsBridge: Added local runtime dependency: :jsbridge-runtime");
        
        // 添加注解处理器依赖
        String processorConfig = getProcessorConfiguration(project);
        dependencies.add(processorConfig, project.getRootProject().project(":jsbridge-compiler"));
        project.getLogger().lifecycle("JsBridge: Added local compiler dependency via " + processorConfig + ": :jsbridge-compiler");
    }
    
    private void configureMavenDependencies(Project project, DependencyHandler dependencies, JsBridgeExtension extension) {
        String groupId = extension.getGroupId();
        if (groupId == null || groupId.isEmpty()) {
            groupId = "com.jsbridge";
        }
        
        String version = extension.getVersion();
        if (version == null || version.isEmpty()) {
            version = JSBRIDGE_VERSION;
        }
        
        // 添加注解依赖
        String annotationDep = groupId + ":jsbridge-annotation:" + version;
        dependencies.add("implementation", annotationDep);
        project.getLogger().lifecycle("JsBridge: Added annotation dependency: " + annotationDep);
        
        // 添加运行时依赖
        String runtimeDep = groupId + ":jsbridge-runtime:" + version;
        dependencies.add("implementation", runtimeDep);
        project.getLogger().lifecycle("JsBridge: Added runtime dependency: " + runtimeDep);
        
        // 添加注解处理器依赖
        String compilerDep = groupId + ":jsbridge-compiler:" + version;
        String processorConfig = getProcessorConfiguration(project);
        dependencies.add(processorConfig, compilerDep);
        project.getLogger().lifecycle("JsBridge: Added compiler dependency via " + processorConfig + ": " + compilerDep);
    }
    
    private String getProcessorConfiguration(Project project) {
        // 检查是否使用kapt（Kotlin项目）
        boolean hasKapt = project.getPlugins().hasPlugin("kotlin-kapt");
        boolean hasKsp = project.getPlugins().hasPlugin("com.google.devtools.ksp");
        
        if (hasKsp) {
            return "ksp";
        } else if (hasKapt) {
            return "kapt";
        } else {
            return "annotationProcessor";
        }
    }
}
