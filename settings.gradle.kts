pluginManagement {
    repositories {
        maven(uri("https://mirrors.cloud.tencent.com/repository/maven/"))
        maven(uri("https://maven.aliyun.com/repository/google"))
        maven(uri("https://maven.aliyun.com/repository/public"))
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        maven(uri("https://mirrors.cloud.tencent.com/repository/maven/"))
        maven(uri("https://maven.aliyun.com/repository/google"))
        maven(uri("https://maven.aliyun.com/repository/public"))
        google()
        mavenCentral()
    }
}
rootProject.name = "My Application1"
include(":app")