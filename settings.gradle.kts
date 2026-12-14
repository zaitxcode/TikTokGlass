pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://maven.carlop.dev/releases") }
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "TikTokGlass"
include(":app")