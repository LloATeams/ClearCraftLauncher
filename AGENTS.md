# HMCL (Hello Minecraft! Launcher)

## 项目概述
HMCL 是一个跨平台的 Minecraft 启动器，支持多版本管理、游戏配置、Mod 管理等功能。

## 技术栈
- **语言**：Java 11+
- **UI 框架**：JavaFX 17+
- **构建工具**：Gradle (Kotlin DSL)
- **架构**：Gradle 多模块项目

## 目录结构
```
/workspace/projects/
├── build.gradle.kts          # 根构建配置
├── settings.gradle.kts       # 子项目注册
├── gradlew / gradlew.bat     # Gradle 包装脚本
├── HMCL/                     # 主应用模块（未来）
├── HMCLCore/                 # 核心模块（未来）
├── CCL/                      # 公共库模块（未来）
├── HMCLTransformerDiscoveryService/  # Minecraft 库模块（未来）
└── minecraft/libraries/      # Minecraft 原生库
```

## 关键入口 / 核心模块
- **根构建**：`./gradlew build`
- **清理构建**：`./gradlew clean`
- **运行检查**：`./gradlew check`

## 运行与预览
- **运行环境**：Java 17+
- **JavaFX**：需要 JavaFX 17+（若 JDK 未集成，需设置 JAVAFX_HOME）
- **运行方式**：
  ```bash
  ./gradlew build
  java --module-path ${JAVAFX_HOME}/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics -jar HMCL.jar
  ```

## 用户偏好与长期约束
- 使用 Gradle Kotlin DSL 构建
- 支持多平台（Windows、Linux、macOS、FreeBSD 等）
- 支持多种 CPU 架构（x86、ARM64、RISC-V、LoongArch64 等）

## 常见问题和预防
1. **Java 版本**：必须使用 Java 11 或更高版本
2. **JavaFX**：如 JDK 未集成 JavaFX，需单独下载并设置 JAVAFX_HOME 环境变量
3. **跨平台**：注意不同平台的文件路径分隔符差异
