plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.desktop.native.compose)
}

val nativePlatformLibDir = project(":nativePlatform").layout.buildDirectory.dir("native-libs")

kotlin {
    desktopNative {
        binaries.executable {
            entryPoint = "com.eimsound.eimusic.main"
        }
    }

    linuxX64 {
        binaries.configureEach {
            linkerOpts("-L${nativePlatformLibDir.get().dir("linuxX64").asFile.absolutePath}")
            linkerOpts("-lminiaudio")
            linkerOpts("-lm")
            linkerOpts("-ldl")
            linkerOpts("-lpthread")
            linkerOpts("-lsqlite3")
        }
    }

    mingwX64 {
        binaries.configureEach {
            linkerOpts("-L${nativePlatformLibDir.get().dir("mingwX64").asFile.absolutePath}")
            linkerOpts("-lminiaudio")
            linkerOpts("-lsqlite3")
        }
    }

    macosArm64 {
        binaries.configureEach {
            linkerOpts("-L${nativePlatformLibDir.get().dir("macosArm64").asFile.absolutePath}")
            linkerOpts("-lminiaudio")
            linkerOpts("-lm")
            linkerOpts("-lpthread")
            linkerOpts("-lsqlite3")
        }
    }

    sourceSets {
        desktopNativeMain.dependencies {
            implementation(projects.nativePlatform)
            implementation(projects.shared)
            implementation(projects.composeFeatures)
            implementation(projects.composeUi)
            implementation(libs.desktop.native.foundation)
            implementation(libs.desktop.native.material3)
            implementation(libs.desktop.native.ui)
            implementation(libs.desktop.native.desktop)
            implementation(libs.koin.core)
            implementation(libs.atomicfu)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.io)
            implementation(libs.sqldelight.native.driver)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.curl)
            implementation(libs.filekit.dialogs)
        }
    }
}

tasks.matching { it.name.startsWith("link") && it.name.contains("LinuxX64") }.configureEach {
    dependsOn(":nativePlatform:compileMiniaudioLinux")
}
tasks.matching { it.name.startsWith("link") && it.name.contains("MacosArm64") }.configureEach {
    dependsOn(":nativePlatform:compileMiniaudioMacosArm64")
}
tasks.matching { it.name.startsWith("link") && it.name.contains("MingwX64") }.configureEach {
    dependsOn(":nativePlatform:compileMiniaudioMingwX64")
    dependsOn(":nativePlatform:compileSqliteMingwX64")
}
