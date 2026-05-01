# HMCL (Hello Minecraft! Launcher)

## 项目概述
HMCL 是一个跨平台的 Minecraft 启动器，支持多版本管理、游戏配置、Mod 管理、资源包处理等功能。

## 技术栈
- **语言**：Java 17+
- **UI 框架**：JavaFX 17+（未来）
- **构建工具**：Gradle 8.x (Kotlin DSL)
- **架构**：Gradle 多模块项目

## 目录结构
```
/workspace/projects/
├── build.gradle.kts          # 根构建配置（优化版）
├── settings.gradle.kts       # 子项目注册
├── gradle.properties          # Gradle 性能配置
├── gradlew / gradlew.bat     # Gradle 包装脚本
├── gradle/
│   ├── libs.versions.toml    # 版本目录（依赖版本管理）
│   ├── publishing.gradle.kts # Maven 发布配置
│   └── init.gradle.kts       # Gradle 初始化脚本
├── scripts/
│   ├── build.sh              # 优化构建脚本
│   └── profile.sh            # 性能分析脚本
├── CCL/                      # 公共库模块
│   ├── build.gradle.kts
│   └── src/main/java/org/jackhuang/ccl/
│       ├── util/             # 工具类
│       ├── io/               # IO 操作
│       ├── log/              # 日志框架
│       └── diagnose/         # 诊断工具
├── HMCLCore/                 # 核心模块
│   ├── build.gradle.kts
│   └── src/main/java/org/jackhuang/hmcl/
│       ├── auth/             # 认证系统
│       ├── config/           # 配置管理
│       ├── download/         # 下载服务
│       ├── game/             # 游戏配置
│       ├── mod/              # Mod 管理
│       ├── resource/         # 资源处理
│       └── util/             # 工具类
├── HMCLBoot/                 # 启动器模块
│   ├── build.gradle.kts
│   └── src/main/java/org/jackhuang/hmcl/launch/
│       ├── Launcher.java     # 启动器核心
│       ├── HMCLBootstrap.java # 入口类
│       └── LauncherState.java # 状态管理
└── minecraft/libraries/
    └── HMCLTransformerDiscoveryService/  # Minecraft 库发现服务
```

## 关键入口 / 核心模块
- **根构建**：`./gradlew build`
- **清理构建**：`./gradlew clean`
- **运行检查**：`./gradlew check`
- **优化构建**：`./scripts/build.sh build`
- **完整构建**：`./scripts/build.sh full`
- **性能分析**：`./scripts/profile.sh`

## 构建优化特性
- **并行构建**：Gradle 并行执行任务
- **增量编译**：Java 增量编译优化
- **构建缓存**：启用 Gradle 缓存
- **版本目录**：集中管理依赖版本（libs.versions.toml）
- **优化脚本**：提供快速构建和性能分析脚本
- **守护进程**：Gradle 守护进程优化

## 模块依赖关系
```
HMCLBoot
    └── HMCLCore
        └── CCL
HMCLTransformerDiscoveryService
    └── CCL
```

## 核心功能模块

### CCL 公共库
- **util**: Result, StringUtils, Optional
- **io**: FileUtils
- **log**: ILogger, LoggerFactory, SimpleLoggerAdapter
- **diagnose**: Diagnostics, BugReporter

### HMCLCore 核心模块
- **auth**: Account, Authenticator, OfflineAuthenticator, AuthResult
- **config**: ConfigManager, AccountStore
- **download**: Downloader, DownloadCacheManager, MirrorManager
- **game**: GameConfiguration, GameVersion, VersionParser, VersionManager
- **mod**: ModInfo
- **resource**: IntegrityChecker, ResourcePackProcessor

### HMCLBoot 启动器
- **Launcher**: 游戏启动核心
- **HMCLBootstrap**: 启动入口
- **LauncherState**: 状态管理

## 运行与预览
- **运行环境**：Java 17+
- **JavaFX**：需要 JavaFX 17+（若 JDK 未集成，需设置 JAVAFX_HOME）
- **运行方式**：
  ```bash
  ./gradlew build
  java -jar HMCL.jar
  ```

## 用户偏好与长期约束
- 使用 Gradle Kotlin DSL 构建
- 支持多平台（Windows、Linux、macOS、FreeBSD 等）
- 支持多种 CPU 架构（x86、ARM64、RISC-V、LoongArch64 等）
- 模块间依赖通过 `api` 声明，隐藏实现细节

## 常见问题和预防
1. **Java 版本**：必须使用 Java 17 或更高版本
2. **JavaFX**：如 JDK 未集成 JavaFX，需单独下载并设置 JAVAFX_HOME 环境变量
3. **跨平台**：注意不同平台的文件路径分隔符差异
4. **Gradle 缓存**：首次构建较慢，后续构建会显著加速
