import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeFeatureFlag

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)

}

compose.resources {
    packageOfResClass = "eimusic.composeapp.shell.resources"
}

kotlin {
    android {
        namespace = "com.eimsound.eimusic.composeapp"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        androidResources { enable = true }
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }

    jvm("desktop")

    iosArm64()
    iosSimulatorArm64()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        val desktopMain by getting
        val wasmJsMain by getting

        commonMain.dependencies {
            api(projects.composeFeatures)
            implementation(projects.shared)
            implementation(libs.bundles.compose)
            implementation(libs.kotlinx.datetime)
            implementation(libs.bundles.filekit)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.serialization.protobuf)
            implementation(libs.sqldelight.runtime)

            implementation(libs.bundles.koin)
            implementation(libs.atomicfu)
            implementation(libs.bundles.navigation)
            implementation(libs.compose.material3.adaptive)
            implementation(libs.compose.material3.adaptive.layout)
            implementation(libs.compose.material3.adaptive.navigation)
            implementation(libs.compose.material3.adaptive.navigation.suite)
        }

        wasmJsMain.dependencies {
            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.ktor.client.js)
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        androidMain.dependencies {
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.media3.common)
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.navigation.event)
            implementation(libs.androidx.media3.session)
            implementation(libs.koin.android)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.lifecycle.process)
            implementation(libs.sqldelight.android.driver)
        }

        desktopMain.dependencies {
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.sqldelight.sqlite.driver)

            implementation(libs.jna.platform)
            implementation(libs.jna)
            implementation(files("../composeFeatures/libs/java-stream-player-10.0.0.jar"))
        }

        iosMain.dependencies {
            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.ktor.client.darwin)
            implementation(libs.sqldelight.native.driver)
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
        }
        sourceSets.getByName("iosMain").dependsOn(sourceSets.getByName("commonMain"))
        val iosArm64Main by getting { dependsOn(sourceSets.getByName("iosMain")) }
        val iosSimulatorArm64Main by getting { dependsOn(sourceSets.getByName("iosMain")) }
    }
}
composeCompiler {
    featureFlags.add(ComposeFeatureFlag.OptimizeNonSkippingGroups)
}
