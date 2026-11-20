import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.desktop.native.compose)
}

kotlin {
    android {
        namespace = "com.eimsound.eimusic.composeui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    jvm("desktop")
    iosArm64()
    iosSimulatorArm64()
    desktopNative()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
        }

        desktopNativeMain.dependencies {
            implementation(libs.desktop.native.ui)
            implementation(libs.desktop.native.foundation)
            implementation(libs.desktop.native.material3)
        }
    }
}
