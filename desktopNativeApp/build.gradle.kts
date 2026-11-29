import org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

apply(plugin = "com.bitsycore.compose-desktop-native.bridge")

val bitsyVersion = extra["composeDesktopNative.version"] as String
val nativePlatformLibDir = project(":nativePlatform").layout.buildDirectory.dir("native-libs/linuxX64")
val lowMemoryRelease = providers.gradleProperty("desktopNative.lowMemoryRelease").orNull == "true"

kotlin {
    linuxX64 {
        binaries.executable {
            entryPoint = "com.eimsound.eimusic.main"
            if (lowMemoryRelease && buildType == NativeBuildType.RELEASE) {
                optimized = false
            }
            linkerOpts(
                "-L${nativePlatformLibDir.get().asFile.absolutePath}",
                "-L/usr/lib/x86_64-linux-gnu", "-L/usr/lib",
                "-lminiaudio", "-lm", "-ldl", "-lpthread", "-lsqlite3",
                // Host shared libraries can use newer glibc symbols than the Kotlin/Native sysroot.
                "--allow-shlib-undefined",
            )
        }
    }

    sourceSets.linuxX64Main {
        kotlin.srcDir("src/desktopNativeMain/kotlin")
        dependencies {
            implementation(projects.composeApp)
            implementation(projects.nativePlatform)
            implementation("com.bitsycore.compose:desktop-native-window:$bitsyVersion")
            implementation(libs.bundles.compose)
            implementation(libs.koin.core)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.curl)
            implementation(libs.filekit.dialogs)
        }
    }
}

tasks.matching { it.name.startsWith("link") && it.name.endsWith("ExecutableLinuxX64") }.configureEach {
    dependsOn(":nativePlatform:compileMiniaudioLinux")
}

configurations.matching { it.name.contains("linuxX64", ignoreCase = true) }.configureEach {
    resolutionStrategy.force("androidx.navigation3:navigation3-runtime:1.1.7")
}
