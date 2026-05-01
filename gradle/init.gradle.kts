// Gradle 构建缓存配置
// 放置在 ~/.gradle/init.gradle 或 gradle/init.gradle

allprojects {
    // 依赖解析优化
    configurations.configureEach {
        resolutionStrategy {
            // 缓存时间
            cacheDynamicVersionsFor 24 * 60 * 60, "seconds"
            cacheChangingModulesFor 4 * 60 * 60, "seconds"
        }
    }

    // 任务执行优化
    tasks.configureEach {
        // 任务超时
        timeout.set(java.time.Duration.ofMinutes(30))
        
        // 增量输出
        outputs.cacheIf { true }
        outputs.upToDateWhen { false }
    }

    // 编译任务特殊优化
    tasks.withType<JavaCompile>().configureEach {
        options.apply {
            isIncremental = true
            isFork = true
            // 增量编译
            compilerArgs.addAll(listOf(
                "-Xlint:unchecked",
                "-Xlint:deprecation",
                "-Xlint:rawtypes"
            ))
        }
    }

    // 测试任务优化
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        maxParallelForks = 2
        setFailOnNoMatchingTests(false)
        
        // 测试报告优化
        reports {
            html.required.set(false)
            junitXml.required.set(true)
        }
    }

    // Jar 任务优化
    tasks.withType<Jar>().configureEach {
        // 禁用 manifest 的时间戳以提高缓存效果
        isPreserveFileTimestamps = false
        isReproducibleFileOrder = true
    }
}

// 模块特定配置
gradle.beforeProject { project ->
    if (project.name != rootProject.name) {
        // 禁用不必要的 checkstyle
        project.tasks.matching { it.name == "checkstyle" }.configureEach {
            enabled = false
        }
    }
}
