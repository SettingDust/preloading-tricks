pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.msrandom.net/repository/cloche")
        maven("https://settingdust-maven.web.app/maven/") {
            name = "SettingDust's Maven"
        }
        mavenLocal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "PreloadingTricks"