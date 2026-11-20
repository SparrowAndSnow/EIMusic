import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeFeatureFlag
import java.io.FileInputStream
import org.tomlj.Toml
import org.tomlj.TomlParseResult

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.desktop.native.compose)
    alias(libs.plugins.kotlin.serialization)

    id("com.google.osdetector") version "1.7.3"

    // 添加 KMP BuildConfig 插件支持
    id("com.github.gmazzo.buildconfig") version "6.1.2"
}

kotlin {
    android {
        namespace = "com.eimsound.eimusic.composeapp"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        androidResources { enable = true }
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    jvm("desktop")

    iosArm64()
    iosSimulatorArm64()

    desktopNative()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        val desktopMain by getting
        val wasmJsMain by getting

        commonMain.dependencies {
            implementation(projects.composeUi)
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
            implementation(files("./libs/java-stream-player-10.0.0.jar"))
        }

        desktopNativeMain.dependencies {
            implementation(libs.desktop.native.ui)
            implementation(libs.desktop.native.foundation)
            implementation(libs.desktop.native.material3)
            implementation(libs.desktop.native.desktop)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.curl)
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
fun loadVersionToml(): TomlParseResult {
    val file = file("../version.toml")
    file.exists() || throw Error("version.toml is not found")
    val toml = Toml.parse(FileInputStream(file)) ?: throw Error("version.toml is not valid")
    return toml
}

val versionToml = loadVersionToml()
val appVersionName =
    versionToml.getString("version.name") ?: throw Error("version.name is not defined in version.properties")

version = appVersionName
val appVersionCode = versionToml.getLong("version.code")?.toInt()
    ?: throw Error("version.code is not defined in version.properties")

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
}

composeCompiler {
    featureFlags.add(ComposeFeatureFlag.OptimizeNonSkippingGroups)
}
