plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
}
buildscript {
    repositories {
        maven("https://maven.bitsycore.com/releases") {
            content { includeGroup("com.bitsycore.compose.sdl") }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("org.tomlj:tomlj:2.2.0")
        classpath("com.bitsycore.compose.sdl:compose-desktop-native-bridge:1.12.2-6")
    }
}
