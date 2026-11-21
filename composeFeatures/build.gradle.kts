import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import org.tomlj.Toml

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.desktop.native.compose)
    id("com.google.osdetector") version "1.7.3"
    id("com.github.gmazzo.buildconfig") version "6.1.2"
}

val versionToml = Toml.parse(FileInputStream(rootProject.file("version.toml")))
val appVersionName = versionToml.getString("version.name") ?: error("version.name is not defined in version.toml")
val appVersionCode = versionToml.getLong("version.code")?.toInt() ?: error("version.code is not defined in version.toml")

version = appVersionName

buildConfig {
    useKotlinOutput()
    packageName("com.eimsound.eimusic")
    buildConfigField("VERSION_NAME", appVersionName)
    buildConfigField("VERSION_CODE", appVersionCode)
    buildConfigField("APP_NAME", rootProject.name)
    buildConfigField("OS", osdetector.classifier)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "eimusic.composeapp.generated.resources"
}

kotlin {
    android {
        namespace = "com.eimsound.eimusic.composefeatures"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        androidResources { enable = true }
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }
    jvm("desktop")
    iosArm64()
    iosSimulatorArm64()
    desktopNative()
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs { browser() }

    sourceSets {
        val desktopMain by getting
        commonMain.dependencies {
            api(projects.shared)
            implementation(libs.bundles.compose)
            implementation(libs.kotlinx.datetime)
            implementation(libs.bundles.filekit)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.serialization.protobuf)
            implementation(libs.sqldelight.runtime)
            implementation(libs.bundles.koin)
            implementation(libs.atomicfu)
            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies { implementation(kotlin("test")) }
        androidMain.dependencies {
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.core.ktx)
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.sqldelight.android.driver)
            implementation(libs.androidx.activity.compose)
            implementation(libs.navigation.event)
        }
        desktopMain.dependencies {
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.sqldelight.sqlite.driver)
            implementation(libs.jna.platform)
            implementation(libs.jna)
            implementation(files("../composeFeatures/libs/java-stream-player-10.0.0.jar"))
        }
        desktopNativeMain.dependencies {
            implementation(libs.desktop.native.ui)
            implementation(libs.desktop.native.foundation)
            implementation(libs.desktop.native.material3)
            implementation(libs.desktop.native.desktop)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.curl)
            implementation(libs.sqldelight.native.driver)
            implementation(libs.koin.core)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.sqldelight.native.driver)
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
        }
        sourceSets.getByName("iosMain").dependsOn(sourceSets.getByName("commonMain"))
        val iosArm64Main by getting { dependsOn(sourceSets.getByName("iosMain")) }
        val iosSimulatorArm64Main by getting { dependsOn(sourceSets.getByName("iosMain")) }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
        }
    }
}
