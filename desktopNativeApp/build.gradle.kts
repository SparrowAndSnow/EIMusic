plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.desktop.native.compose)
}

val nativeAudioCinteropDir = project(":nativeAudio").file("src/nativeInterop/cinterop")

kotlin {
    desktopNative {
        binaries.executable {
            entryPoint = "com.eimsound.eimusic.main"
        }
    }

    linuxX64 {
        binaries.configureEach {
            linkerOpts("-L${nativeAudioCinteropDir.absolutePath}")
            linkerOpts("-lminiaudio")
            linkerOpts("-lm")
            linkerOpts("-ldl")
            linkerOpts("-lpthread")
            linkerOpts("-lsqlite3")
        }
    }

    mingwX64 {
        binaries.configureEach {
            linkerOpts("-L${nativeAudioCinteropDir.absolutePath}")
            linkerOpts("-lminiaudio")
            linkerOpts("-lsqlite3")
        }
    }

    macosArm64 {
        binaries.configureEach {
            linkerOpts("-L${nativeAudioCinteropDir.absolutePath}")
            linkerOpts("-lminiaudio")
            linkerOpts("-lm")
            linkerOpts("-lpthread")
            linkerOpts("-lsqlite3")
        }
    }

    sourceSets {
        desktopNativeMain.dependencies {
            implementation(projects.nativeAudio)
            implementation(projects.composeApp)
            implementation(libs.desktop.native.ui)
            implementation(libs.desktop.native.desktop)
            implementation(libs.koin.core)
        }
    }
}

tasks.matching { it.name.startsWith("link") && it.name.contains("LinuxX64") }.configureEach {
    dependsOn(":nativeAudio:compileMiniaudioLinux")
}
tasks.matching { it.name.startsWith("link") && it.name.contains("MacosArm64") }.configureEach {
    dependsOn(":nativeAudio:compileMiniaudioMacosArm64")
}
tasks.matching { it.name.startsWith("link") && it.name.contains("MingwX64") }.configureEach {
    dependsOn(":nativeAudio:compileMiniaudioMingwX64")
}
