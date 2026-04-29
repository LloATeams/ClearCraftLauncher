// Maven Publishing 配置
subprojects {
    publishing {
        publications {
            create<MavenPublication>("mavenJava") {
                from(components["java"])
                
                groupId = "org.jackhuang"
                artifactId = project.name.lowercase()
                version = version
                
                pom {
                    name.set(project.name)
                    description.set("HMCL Component: ${project.name}")
                    url.set("https://github.com/huangyuhui/hmcl")
                    
                    licenses {
                        license {
                            name.set("GPL-3.0")
                            url.set("https://www.gnu.org/licenses/gpl-3.0.html")
                        }
                    }
                    
                    developers {
                        developer {
                            id.set("jack")
                            name.set("Jack Huang")
                            email.set("hmcl@jackhuang.com")
                        }
                    }
                    
                    scm {
                        url.set("https://github.com/huangyuhui/hmcl")
                        connection.set("scm:git@github.com:huangyuhui/hmcl.git")
                        developerConnection.set("scm:git@github.com:huangyuhui/hmcl.git")
                    }
                }
            }
        }
        
        repositories {
            maven {
                name = "MavenCentral"
                val releasesRepoUrl = uri("https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/")
                val snapshotsRepoUrl = uri("https://s01.oss.sonatype.org/content/repositories/snapshots/")
                url = if (version.toString().endsWith("SNAPSHOT")) snapshotsRepoUrl else releasesRepoUrl
                
                credentials {
                    username = System.getenv("OSSRH_USERNAME") ?: ""
                    password = System.getenv("OSSRH_PASSWORD") ?: ""
                }
            }
        }
    }
}
