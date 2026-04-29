// HMCLBoot 启动器模块
plugins {
    `java-library`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    
    withSourcesJar()
    withJavadocJar()
}

sourceSets {
    main {
        java {
            srcDirs("src/main/java")
        }
        resources {
            srcDirs("src/main/resources")
        }
    }
    test {
        java {
            srcDirs("src/test/java")
        }
    }
}

dependencies {
    // 依赖核心模块
    api(project(":HMCLCore"))
    
    // 依赖 CCL 公共库
    api(project(":CCL"))
    
    // 日志
    api(libs.slf4j.api)
    implementation(libs.logback.classic)
    
    // JSON
    api(libs.gson)
    
    // 测试
    testImplementation(libs.junit.jupiter)
}

tasks.test {
    useJUnitPlatform()
}

jar {
    manifest {
        attributes(
            "Implementation-Title" to "HMCLBoot",
            "Implementation-Version" to version,
            "Built-By" to System.getProperty("user.name"),
            "Build-JDK" to System.getProperty("java.version"),
            "Main-Class" to "org.jackhuang.hmcl.launch.Launcher"
        )
    }
}
