import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeFeatureFlag
import java.io.FileInputStream
import org.tomlj.Toml

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    id("com.google.osdetector") version "1.7.3"
    id("com.github.gmazzo.buildconfig") version "6.1.2"
}

apply(plugin = "com.bitsycore.compose-desktop-native.bridge")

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

// 资源类同时被 composeApp 与各平台壳（desktopApp / desktopNativeApp）引用，保持 public
compose.resources {
    publicResClass = true
    packageOfResClass = "eimusic.composeapp.generated.resources"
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
    linuxX64()

    iosArm64()
    iosSimulatorArm64()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        val desktopMain by getting
        val wasmJsMain by getting

        // Navigation Suite 没有 Linux x64 构件，非 Native 端共用这套实现
        val standardNavigationMain = create("standardNavigationMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.compose.material3.adaptive)
                implementation(libs.compose.material3.adaptive.navigation.suite)
            }
        }
        listOf("androidMain", "desktopMain", "iosMain", "wasmJsMain").forEach {
            maybeCreate(it).dependsOn(standardNavigationMain)
        }

        commonMain.dependencies {
            api(projects.shared)
            api(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.bundles.compose)
            implementation(libs.kotlinx.datetime)
            implementation(libs.bundles.filekit)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.serialization.protobuf)
            implementation(libs.sqldelight.runtime)
            implementation(libs.bundles.koin)
            implementation(libs.coil.compose.image.loader)
            implementation(libs.coil.compose.image.loader.network.ktor)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.atomicfu)
            implementation(libs.bundles.navigation)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        androidMain.dependencies {
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.media3.common)
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.androidx.media3.session)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.navigation.event)
            implementation(libs.koin.android)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.lifecycle.process)
            implementation(libs.sqldelight.android.driver)
        }

        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.sqldelight.sqlite.driver)
            implementation(libs.jna.platform)
            implementation(libs.jna)
            implementation(files("libs/java-stream-player-10.0.0.jar"))
        }

        iosMain.dependencies {
            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.ktor.client.darwin)
            implementation(libs.sqldelight.native.driver)
        }
        sourceSets.getByName("iosMain").dependsOn(sourceSets.getByName("commonMain"))
        val iosArm64Main by getting { dependsOn(sourceSets.getByName("iosMain")) }
        val iosSimulatorArm64Main by getting { dependsOn(sourceSets.getByName("iosMain")) }

        wasmJsMain.dependencies {
            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.ktor.client.js)
        }

        // Desktop Native（Bitsycore SDL）共用的平台 actual。当前只启用 linuxX64；
        // macosArm64 / mingwX64 / linuxArm64 加入 targets 后同样依赖这一个源集。
        val desktopNativeMain = create("desktopNativeMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.koin.core)
                implementation(libs.koin.compose.viewmodel)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.curl)
                implementation(libs.sqldelight.native.driver)
            }
        }
        sourceSets.getByName("linuxX64Main").dependsOn(desktopNativeMain)
    }
}

composeCompiler {
    featureFlags.add(ComposeFeatureFlag.OptimizeNonSkippingGroups)
}

// Bitsycore's vendored Navigation 3 UI is built against this AndroidX runtime.
configurations.matching { it.name.contains("linuxX64", ignoreCase = true) }.configureEach {
    resolutionStrategy.force("androidx.navigation3:navigation3-runtime:1.1.7")
}
