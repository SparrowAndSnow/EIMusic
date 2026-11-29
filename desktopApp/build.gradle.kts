import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import java.io.File

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    id("com.google.osdetector") version "1.7.3"
}

group = "com.eimsound.eimusic"

val versionText = rootProject.file("version.toml").readText()
val versionSection = versionText.substringAfter("[version]")
val appVersionName = Regex("""name\s*=\s*"([^"]+)"""")
    .find(versionSection)?.groupValues?.get(1)
    ?: error("version.name is not defined in version.toml")

version = appVersionName

dependencies {
    implementation(projects.composeApp)
    implementation(compose.desktop.currentOs)
    implementation(libs.bundles.compose)
    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.filekit.dialogs)
    implementation(libs.koin.core)
}

compose.desktop {
    application {
        mainClass = "com.eimsound.eimusic.MainKt"
        jvmArgs(
            "--enable-native-access=ALL-UNNAMED"
        )
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = rootProject.name
            packageVersion = appVersionName
            linux {
                packageName = rootProject.name
            }
            windows {
                menuGroup = rootProject.name
                shortcut = true
                console = false
            }
            macOS {
                bundleID = "com.eimsound.eimusic"
                packageName = rootProject.name
                signing {
                    sign.set(true)
                    identity.set("Developer ID Application: <>")
                }
                notarization {
                    appleID.set(System.getenv("APPLE_ID") ?: "")
                    password.set(System.getenv("APP_PASSWORD") ?: "")
                    teamID.set("H53Q22J4T3")
                }
            }
        }
        buildTypes.release {
            proguard {
                version.set("7.8.2")
                configurationFiles.from(rootProject.file("composeApp/proguard-config.pro"))
                configurationFiles.from(rootProject.file("composeApp/proguard-rules.desktop.pro"))
                configurationFiles.from(rootProject.file("composeApp/proguard-rules-javastream.desktop.pro"))
            }
        }
    }

    val createReleaseDistributableWithStartupShell = tasks.register("createReleaseDistributableWithStartupShell") {
        group = "compose desktop"
        description = "打包并压缩 Release 分发添加启动 shell 文件"
        dependsOn("createReleaseDistributable")
        doLast {
            val buildDirectory = layout.buildDirectory.get().asFile
            val binDir = File(buildDirectory, "compose/binaries/main-release/app/${rootProject.name}/bin")
            val shell = File(binDir, "startup.sh")
            val wrapperScript = rootProject.file("scripts/startup.sh")
            wrapperScript.copyTo(shell, overwrite = true)
            println("脚本已成功包装到 bin 目录中！")
        }
    }

    tasks.register<Zip>("createReleaseDistributableZip") {
        group = "compose desktop"
        description = "打包并压缩 Release 分发包为 ZIP 文件"
        archiveFileName.set("${rootProject.name}-${appVersionName}-${osdetector.classifier}.zip")
        destinationDirectory.set(layout.buildDirectory.dir("compose/binaries/main-release/app"))
        from(layout.buildDirectory.dir("compose/binaries/main-release/app/${rootProject.name}"))
        dependsOn("createReleaseDistributable")
    }
}
