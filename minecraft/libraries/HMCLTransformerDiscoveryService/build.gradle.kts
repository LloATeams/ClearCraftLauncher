// HMCLTransformerDiscoveryService Minecraft 库发现服务模块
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
}

dependencies {
    // 依赖 CCL 公共库
    api(project(":CCL"))
    
    // 日志
    api(libs.slf4j.api)
    
    // JSON
    api(libs.gson)
    
    // ASM
    implementation(libs.asm)
    
    // 测试
    testImplementation(libs.junit.jupiter)
}

tasks.test {
    useJUnitPlatform()
}

jar {
    manifest {
        attributes(
            "Implementation-Title" to "HMCLTransformerDiscoveryService",
            "Implementation-Version" to version,
            "Built-By" to System.getProperty("user.name"),
            "Build-JDK" to System.getProperty("java.version")
        )
    }
}
