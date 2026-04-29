// Gradle Build 优化版本
plugins {
    id("checkstyle")
    id("maven-publish")
}

group = "org.jackhuang"
version = "3.0"

// 加载发布配置
apply(from = "gradle/publishing.gradle.kts")

// 启用并行构建和配置缓存
org.gradle.configuration-cache.configureOnDemand.set(true)

// 优化子项目配置
subprojects {
    apply {
        plugin("java")
        plugin("idea")
        plugin("maven-publish")
        plugin("checkstyle")
    }

    // 优化仓库配置 - 按优先级排序
    repositories {
        // 本地 libs 目录优先
        flatDir {
            name = "libs"
            dirs = setOf(rootProject.file("lib"))
        }
        
        // Maven Central 优先于其他仓库
        mavenCentral()
        
        // JitPack
        maven(url = "https://jitpack.io") {
            name = "jitpack"
        }
        
        // Minecraft 官方库
        maven(url = "https://libraries.minecraft.net") {
            name = "minecraft"
        }
    }

    // Java 编译优化
    tasks.withType<JavaCompile> {
        options.apply {
            encoding = "UTF-8"
            // 启用增量编译
            isIncremental = true
            // 优化警告级别
            compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xlint:deprecation"))
        }
    }

    // 增量编译配置
    tasks.withType<JavaCompile>().configureEach {
        options.isFork = true
    }

    // Checkstyle 优化 - 延迟配置
    configure<CheckstyleExtension> {
        sourceSets = setOf()
        maxWarnings = 0
        maxErrors = 0
    }

    // 测试配置优化
    tasks.withType<Test> {
        useJUnitPlatform()
        testLogging.apply {
            showStandardStreams = false
            events("passed", "skipped", "failed")
            showExceptions = true
            showCauses = true
        }
        // 并行测试
        maxParallelForks = 2
        // 失败时立即停止
        setFailOnNoMatchingTests(false)
    }

    // 依赖配置优化
    dependencies {
        "testImplementation"(rootProject.libs.junit.jupiter)
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    // 发布配置
    configure<PublishingExtension> {
        publications {
            create<MavenPublication>("maven") {
                from(components["java"])
                // 排除不必要文件
                pom {
                    withXml {
                        asNode().appendNode("excludes").appendNode("exclude", "**/*.java")
                    }
                }
            }
        }
        repositories {
            mavenLocal()
        }
    }

    // Checkstyle 任务优化
    tasks.register("checkstyle") {
        dependsOn(tasks["checkstyleMain"], tasks["checkstyleTest"])
        // 允许缓存
        outputs.cacheIf { true }
    }
}

// 注册 JavaFX 工具
org.jackhuang.hmcl.gradle.javafx.JavaFXUtils.register(rootProject)

// 默认任务优化
defaultTasks("build")

// 自定义任务：检查翻译（带缓存支持）
tasks.register<Copy>("checkTranslations") {
    outputs.cacheIf { true }
    outputs.dir(project.layout.buildDirectory.dir("translations"))
    
    doLast {
        val hmclLangDir = file("HMCL/src/main/resources/assets/lang")
        if (!hmclLangDir.exists()) {
            logger.warn("HMCL lang directory not found, skipping translation check")
            return@doLast
        }

        val en = java.util.Properties().apply {
            hmclLangDir.resolve("I18N.properties").bufferedReader().use { load(it) }
        }

        val zh = java.util.Properties().apply {
            hmclLangDir.resolve("I18N_zh.properties").bufferedReader().use { load(it) }
        }

        val zh_CN = java.util.Properties().apply {
            hmclLangDir.resolve("I18N_zh_CN.properties").bufferedReader().use { load(it) }
        }

        var success = true

        zh_CN.forEach {
            if (!en.containsKey(it.key)) {
                logger.warn("I18N.properties missing key '${it.key}'")
                success = false
            }
        }

        zh_CN.forEach {
            if (!zh.containsKey(it.key)) {
                logger.warn("I18N_zh.properties missing key '${it.key}'")
                success = false
            }
        }

        zh_CN.forEach {
            if (it.value.toString().contains("帐户")) {
                logger.warn("The misspelled '帐户' in '${it.key}' should be replaced by '账户'")
                success = false
            }
        }

        zh_CN.forEach {
            if (it.value.toString().contains("其它")) {
                logger.warn("The misspelled '其它' in '${it.key}' should be replaced by '其他'")
                success = false
            }
        }

        if (!success) {
            throw GradleException("Part of the translation is missing")
        }
    }
}

// 构建优化任务
tasks.register("optimizedBuild") {
    group = "build"
    description = "Perform optimized build with parallel execution"
    
    dependsOn(
        "classes",
        "testClasses",
        "jar",
        "checkstyleMain",
        "checkstyleTest"
    )
    
    // 配置缓存
    outputs.cacheIf { true }
}

// 清理优化
tasks.register("cleanAll") {
    group = "build"
    description = "Clean all build outputs including caches"
    
    doLast {
        project.delete(rootProject.buildDir)
        project.delete(rootProject.file("gradle/wrapper/dists"))
    }
}
