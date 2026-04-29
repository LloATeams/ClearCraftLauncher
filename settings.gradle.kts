// HMCL 多模块项目配置
rootProject.name = "CCL1"

// 子模块注册
include(
    "CCL",
    "HMCLCore",
    "HMCLBoot",
    "HMCLTransformerDiscoveryService"
)

// Minecraft 库模块特殊路径映射
val minecraftLibraries = listOf("HMCLTransformerDiscoveryService")

for (library in minecraftLibraries) {
    project(":$library").projectDir = file("minecraft/libraries/$library")
}

// 模块配置
gradle.beforeProject {
    // 为每个子项目配置增量编译
    if (this != rootProject) {
        this.tasks.withType<JavaCompile> {
            options.isIncremental = true
            options.isFork = true
        }
    }
}
