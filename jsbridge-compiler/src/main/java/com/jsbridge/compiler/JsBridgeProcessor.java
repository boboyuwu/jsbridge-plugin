package com.jsbridge.compiler;

import com.google.auto.service.AutoService;
import com.jsbridge.annotation.JsBridgeCommand;
import com.squareup.javapoet.ClassName;
import com.squareup.javapoet.CodeBlock;
import com.squareup.javapoet.JavaFile;
import com.squareup.javapoet.MethodSpec;
import com.squareup.javapoet.ParameterizedTypeName;
import com.squareup.javapoet.TypeSpec;
import com.squareup.javapoet.WildcardTypeName;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Filer;
import javax.annotation.processing.Messager;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.Processor;
import javax.annotation.processing.RoundEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.Modifier;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.util.Elements;
import javax.lang.model.util.Types;
import javax.tools.Diagnostic;

/**
 * JsBridge注解处理器
 * 在编译时扫描所有@JsBridgeCommand注解的类，生成JsBridgeRegistry类
 */
@AutoService(Processor.class)
public class JsBridgeProcessor extends AbstractProcessor {

    private static final String PACKAGE_NAME = "com.jsbridge.generated";
    private static final String CLASS_NAME = "JsBridgeRegistry";
    
    private Filer filer;
    private Messager messager;
    private Elements elementUtils;
    private Types typeUtils;
    
    // 存储命令名称和对应的处理类
    private Map<String, String> commandMap = new HashMap<>();

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        filer = processingEnv.getFiler();
        messager = processingEnv.getMessager();
        elementUtils = processingEnv.getElementUtils();
        typeUtils = processingEnv.getTypeUtils();
    }

    @Override
    public Set<String> getSupportedAnnotationTypes() {
        Set<String> annotations = new HashSet<>();
        annotations.add(JsBridgeCommand.class.getCanonicalName());
        return annotations;
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (annotations.isEmpty()) {
            return false;
        }

        // 获取IJsBridgeHandler接口的TypeMirror
        TypeElement handlerInterface = elementUtils.getTypeElement("com.jsbridge.runtime.IJsBridgeHandler");
        if (handlerInterface == null) {
            messager.printMessage(Diagnostic.Kind.ERROR, 
                "Cannot find IJsBridgeHandler interface. Make sure jsbridge-runtime is in the classpath.");
            return false;
        }
        TypeMirror handlerType = handlerInterface.asType();

        // 遍历所有被@JsBridgeCommand注解的元素
        for (Element element : roundEnv.getElementsAnnotatedWith(JsBridgeCommand.class)) {
            if (element.getKind() != ElementKind.CLASS) {
                messager.printMessage(Diagnostic.Kind.ERROR, 
                    "@JsBridgeCommand can only be applied to classes", element);
                continue;
            }

            TypeElement typeElement = (TypeElement) element;
            
            // 检查是否实现了IJsBridgeHandler接口
            if (!typeUtils.isAssignable(typeElement.asType(), handlerType)) {
                messager.printMessage(Diagnostic.Kind.ERROR,
                    "Class annotated with @JsBridgeCommand must implement IJsBridgeHandler interface",
                    element);
                continue;
            }

            // 获取注解信息
            JsBridgeCommand annotation = element.getAnnotation(JsBridgeCommand.class);
            String commandName = annotation.name();
            String className = typeElement.getQualifiedName().toString();

            // 检查命令名称是否重复
            if (commandMap.containsKey(commandName)) {
                messager.printMessage(Diagnostic.Kind.ERROR,
                    "Duplicate command name: " + commandName + 
                    ". Already registered by: " + commandMap.get(commandName),
                    element);
                continue;
            }

            commandMap.put(commandName, className);
            messager.printMessage(Diagnostic.Kind.NOTE, 
                "Found JsBridge command: " + commandName + " -> " + className);
        }

        // 生成注册类
        if (!commandMap.isEmpty()) {
            generateRegistryClass();
        }

        return true;
    }

    /**
     * 生成JsBridgeRegistry类
     */
    private void generateRegistryClass() {
        // 定义类型
        ClassName mapClass = ClassName.get("java.util", "Map");
        ClassName hashMapClass = ClassName.get("java.util", "HashMap");
        ClassName stringClass = ClassName.get(String.class);
        ClassName handlerClass = ClassName.get("com.jsbridge.runtime", "IJsBridgeHandler");
        ClassName classType = ClassName.get(Class.class);
        // 使用 WildcardTypeName.subtypeOf 创建 ? extends IJsBridgeHandler
        WildcardTypeName wildcardType = WildcardTypeName.subtypeOf(handlerClass);
        ParameterizedTypeName handlerClassType = ParameterizedTypeName.get(classType, wildcardType);
        ParameterizedTypeName mapType = ParameterizedTypeName.get(mapClass, stringClass, handlerClassType);

        // 构建getCommands方法
        CodeBlock.Builder codeBuilder = CodeBlock.builder()
            .addStatement("$T<$T, $T<? extends $T>> commands = new $T<>()", 
                mapClass, stringClass, classType, handlerClass, hashMapClass);

        for (Map.Entry<String, String> entry : commandMap.entrySet()) {
            codeBuilder.addStatement("commands.put($S, $L.class)", 
                entry.getKey(), entry.getValue());
        }

        codeBuilder.addStatement("return commands");

        MethodSpec getCommandsMethod = MethodSpec.methodBuilder("getCommands")
            .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
            .returns(mapType)
            .addCode(codeBuilder.build())
            .addJavadoc("获取所有注册的JsBridge命令\n@return 命令名称到处理类的映射\n")
            .build();

        // 构建register方法
        ClassName jsBridgeManagerClass = ClassName.get("com.jsbridge.runtime", "JsBridgeManager");
        MethodSpec registerMethod = MethodSpec.methodBuilder("register")
            .addModifiers(Modifier.PUBLIC, Modifier.STATIC)
            .addJavadoc("将所有命令注册到JsBridgeManager\n")
            .addStatement("$T.getInstance().registerAll(getCommands())", jsBridgeManagerClass)
            .build();

        // 构建类
        TypeSpec registryClass = TypeSpec.classBuilder(CLASS_NAME)
            .addModifiers(Modifier.PUBLIC, Modifier.FINAL)
            .addJavadoc("自动生成的JsBridge命令注册类\n此类由编译时注解处理器自动生成，请勿手动修改\n")
            .addMethod(getCommandsMethod)
            .addMethod(registerMethod)
            .build();

        // 写入文件
        try {
            JavaFile javaFile = JavaFile.builder(PACKAGE_NAME, registryClass)
                .addFileComment("此文件由JsBridge注解处理器自动生成，请勿手动修改")
                .build();
            javaFile.writeTo(filer);
            messager.printMessage(Diagnostic.Kind.NOTE, 
                "Generated " + PACKAGE_NAME + "." + CLASS_NAME);
        } catch (IOException e) {
            messager.printMessage(Diagnostic.Kind.ERROR, 
                "Failed to generate registry class: " + e.getMessage());
        }
    }
}
