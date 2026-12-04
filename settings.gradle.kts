pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        // AGP 9 compiles Kotlin itself ("built-in Kotlin"), so no Kotlin plugin is needed.
        id("com.android.application") version "9.4.0"
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "wallpaper-changer"
include(":app")
