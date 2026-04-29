// CCL 公共库模块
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
    // 日志
    api(libs.slf4j.api)
    implementation(libs.logback.classic)
    
    // JSON
    api(libs.gson)
    implementation(libs.jackson.databind)
    
    // HTTP
    api(libs.okhttp)
    
    // 通用工具
    api(libs.commons.lang3)
    api(libs.commons.io)
    
    // 网络解析
    implementation(libs.jsoup)
    
    // 加密
    implementation(libs.bouncycastle)
    
    // 测试
    testImplementation(libs.junit.jupiter)
}

tasks.test {
    useJUnitPlatform()
}

jar {
    manifest {
        attributes(
            "Implementation-Title" to "CCL",
            "Implementation-Version" to version,
            "Built-By" to System.getProperty("user.name"),
            "Build-JDK" to System.getProperty("java.version")
        )
    }
}
