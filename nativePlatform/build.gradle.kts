import java.io.FileInputStream
import java.net.URI
import java.net.HttpURLConnection
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.zip.ZipInputStream
import java.nio.channels.FileChannel
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.TaskAction

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    linuxX64()
    macosArm64()
    mingwX64()

    sourceSets {
        nativeMain.dependencies {
            api(projects.shared)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.io)
            implementation(libs.ktor.client.core)
            implementation(libs.atomicfu)
            implementation(libs.sqldelight.native.driver)
        }

        linuxX64Test.dependencies {
            implementation(libs.ktor.client.cio)
        }
    }
}

abstract class FetchNativeSource : DefaultTask() {
    @get:Input @get:Optional abstract val archiveUrl: org.gradle.api.provider.Property<String>
    @get:Input @get:Optional abstract val archiveSha256: org.gradle.api.provider.Property<String>
    @get:Input @get:Optional abstract val archiveName: org.gradle.api.provider.Property<String>
    @get:Input @get:Optional abstract val filesInArchive: org.gradle.api.provider.ListProperty<String>
    @get:Input abstract val outputSha256: org.gradle.api.provider.MapProperty<String, String>
    @get:Input abstract val directFiles: org.gradle.api.provider.MapProperty<String, String>
    @get:OutputDirectory abstract val destination: DirectoryProperty
    @get:Input abstract val offline: org.gradle.api.provider.Property<Boolean>

    @TaskAction
    fun fetch() {
        val dest = destination.get().asFile.toPath()
        val parent = dest.parent
        Files.createDirectories(parent)
        val lockPath = parent.resolve(".${dest.fileName}.lock")
        FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE).use { channel ->
            channel.lock().use {
                if (hasValidCache(dest)) return
                check(!offline.get()) {
                    "Pinned native source cache is missing or invalid for ${dest.fileName}. " +
                        "Run ${path} once online, then retry with --offline."
                }
                val stage = Files.createTempDirectory(parent, ".${dest.fileName}.stage-")
                try {
                    val expected = filesInArchive.get().toSet()
                    if (directFiles.get().isNotEmpty()) {
                        directFiles.get().forEach { (name, url) ->
                            download(url, stage.resolve(name))
                        }
                    } else {
                        val archive = stage.resolve(archiveName.get())
                        download(archiveUrl.get(), archive)
                        val actual = sha256(archive)
                        check(actual.equals(archiveSha256.get(), ignoreCase = true)) {
                            "SHA-256 mismatch for ${archiveUrl.get()}: expected ${archiveSha256.get()}, got $actual"
                        }
                        ZipInputStream(Files.newInputStream(archive)).use { zip ->
                            while (true) {
                                val entry = zip.nextEntry ?: break
                                val name = entry.name.substringAfterLast('/')
                                if (!entry.isDirectory && name in expected) {
                                    Files.copy(zip, stage.resolve(name))
                                }
                                zip.closeEntry()
                            }
                        }
                    }
                    check(expectedOutputsValid(stage)) {
                        "Downloaded files failed SHA-256 validation for $path"
                    }
                    archiveName.orNull?.let { Files.deleteIfExists(stage.resolve(it)) }
                    if (Files.exists(dest)) dest.toFile().deleteRecursively()
                    try {
                        Files.move(stage, dest, StandardCopyOption.ATOMIC_MOVE)
                    } catch (_: Exception) {
                        Files.move(stage, dest)
                    }
                } finally {
                    if (Files.exists(stage)) stage.toFile().deleteRecursively()
                }
            }
        }
    }

    private fun download(url: String, destination: java.nio.file.Path) {
        val connection = URI(url).toURL().openConnection().apply {
            connectTimeout = 15_000
            readTimeout = 60_000
        }
        if (connection is HttpURLConnection) {
            connection.instanceFollowRedirects = true
            connection.connect()
        }
        connection.getInputStream().use { input -> Files.copy(input, destination) }
    }

    private fun sha256(path: java.nio.file.Path): String = MessageDigest.getInstance("SHA-256")
        .digest(Files.readAllBytes(path)).joinToString("") { "%02x".format(it) }

    private fun expectedOutputsValid(directory: java.nio.file.Path): Boolean = outputSha256.get().all { (name, hash) ->
        val file = directory.resolve(name)
        Files.isRegularFile(file) && sha256(file).equals(hash, ignoreCase = true)
    }

    private fun hasValidCache(directory: java.nio.file.Path): Boolean = expectedOutputsValid(directory)
}

val cinteropDir = project.file("src/nativeInterop/cinterop")
val nativeLibRoot = layout.buildDirectory.dir("native-libs")
fun nativeLibDir(target: String) = nativeLibRoot.get().dir(target).asFile
val nativeCacheRoot = gradle.gradleUserHomeDir.resolve("caches/eimusic-native")
val miniaudioCacheDir = nativeCacheRoot.resolve("miniaudio/0.11.25")
val sqliteCacheDir = nativeCacheRoot.resolve("sqlite/3.54.1")
val prepareSqliteSources = tasks.register("prepareSqliteSources", FetchNativeSource::class) {
    archiveUrl.set("https://www.sqlite.org/2026/sqlite-amalgamation-3540100.zip")
    archiveSha256.set("0a9c8e34352dad46006aa82836d5383bff9dc6bc9ce5a60553c05aa30e6ad1f9")
    archiveName.set("sqlite-amalgamation-3540100.zip")
    filesInArchive.set(listOf("sqlite3.c", "sqlite3.h"))
    directFiles.set(emptyMap())
    outputSha256.set(mapOf(
        "sqlite3.c" to "0c657666d819f261cc4007526ad57e1669de9949df7a8ea847aa284a2bf0ee52",
        "sqlite3.h" to "d6c84557261893439b341d2e6c35187ae3ea24fbfd843ad94616f72d89242b8c"
    ))
    destination.set(sqliteCacheDir)
    offline.set(gradle.startParameter.isOffline)
}



val prepareMiniaudioSources = tasks.register("prepareMiniaudioSources", FetchNativeSource::class) {
    directFiles.set(mapOf("miniaudio.h" to "https://raw.githubusercontent.com/mackron/miniaudio/0.11.25/miniaudio.h"))
    filesInArchive.set(emptyList())
    outputSha256.set(mapOf("miniaudio.h" to "ac7af4de748b7e26b777f37e01cee313a308a7296a3eb080e2906b320cc55c89"))
    destination.set(miniaudioCacheDir)
    offline.set(gradle.startParameter.isOffline)
}

fun compileMiniaudioTask(name: String, platform: String, toolchain: String, cflags: String) =
    tasks.register(name, Exec::class) {
        val dir = cinteropDir
        val target = when { name.contains("Macos") -> "macosArm64"; name.contains("Mingw") -> "mingwX64"; else -> "linuxX64" }
        val out = nativeLibDir(target)
        description = "Compiles miniaudio.c into libminiaudio.a ($platform)"
        doFirst { out.mkdirs() }
        workingDir = dir
        val command = "$toolchain -I\"${miniaudioCacheDir.absolutePath}\" -c -O2 $cflags miniaudio.c -o \"${out.resolve("miniaudio.o").absolutePath}\" && ar rcs \"${out.resolve("libminiaudio.a").absolutePath}\" \"${out.resolve("miniaudio.o").absolutePath}\""
        if (name.contains("Mingw")) commandLine("cmd", "/c", command) else commandLine("sh", "-c", command)
        inputs.file(dir.resolve("miniaudio.c"))
        inputs.file(miniaudioCacheDir.resolve("miniaudio.h"))
        outputs.file(out.resolve("libminiaudio.a"))
    }

/** Compile the downloaded SQLite amalgamation into a static library for Windows. */
val compileSqliteMingwX64 = tasks.register("compileSqliteMingwX64", Exec::class) {
    val dir = nativeLibDir("mingwX64")
    doFirst { dir.mkdirs() }
    workingDir = dir
    description = "Compiles sqlite3.c into libsqlite3.a (Windows)"
    commandLine(
        "cmd", "/c",
        "x86_64-w64-mingw32-gcc -c -O2 -DSQLITE_THREADSAFE=1 -DSQLITE_ENABLE_COLUMN_METADATA " +
            "\"${sqliteCacheDir.resolve("sqlite3.c").absolutePath}\" -o sqlite3.o && " +
            "ar rcs \"${dir.resolve("libsqlite3.a").absolutePath}\" sqlite3.o"
    )
    inputs.files(sqliteCacheDir.resolve("sqlite3.c"), sqliteCacheDir.resolve("sqlite3.h"))
    outputs.files(dir.resolve("libsqlite3.a"), dir.resolve("sqlite3.o"))
    dependsOn(prepareSqliteSources)
}

val compileMiniaudioLinux = compileMiniaudioTask("compileMiniaudioLinux", "Linux", "gcc", "-fPIC")
val compileMiniaudioMacosArm64 = compileMiniaudioTask("compileMiniaudioMacosArm64", "macOS", "clang", "")
val compileMiniaudioMingwX64 = compileMiniaudioTask("compileMiniaudioMingwX64", "Windows", "x86_64-w64-mingw32-gcc", "")

kotlin {
linuxX64().apply {
    binaries.getTest("DEBUG").apply {
            linkerOpts("-L${nativeLibDir("linuxX64").absolutePath}")
        linkerOpts("-lminiaudio")
        linkerOpts("-lm")
        linkerOpts("-ldl")
        linkerOpts("-lpthread")
    }
    compilations["main"].cinterops {
        create("miniaudio") {
        definitionFile.set(cinteropDir.resolve("miniaudio.def"))
            compilerOpts.add("-I${miniaudioCacheDir.absolutePath}")
        }
    }
}

macosArm64().apply {
    compilations["main"].cinterops {
        create("miniaudio") {
            definitionFile.set(cinteropDir.resolve("miniaudio.def"))
            compilerOpts.add("-I${miniaudioCacheDir.absolutePath}")
        }
    }
}

mingwX64().apply {
    compilations["main"].cinterops {
        create("miniaudio") {
            definitionFile.set(cinteropDir.resolve("miniaudio.def"))
            compilerOpts.add("-I${miniaudioCacheDir.absolutePath}")
        }
    }
}

}

tasks.matching { it.name.startsWith("cinteropMiniaudio") }.configureEach {
    dependsOn(prepareMiniaudioSources)
    inputs.file(miniaudioCacheDir.resolve("miniaudio.h"))
}

tasks.matching { it.name.startsWith("compileMiniaudio") }.configureEach {
    dependsOn(prepareMiniaudioSources)
}

tasks.matching { it.name.startsWith("link") && it.name.contains("LinuxX64") }.configureEach {
    dependsOn(compileMiniaudioLinux)
}

tasks.matching { it.name.startsWith("link") && it.name.contains("MingwX64") }.configureEach { dependsOn(compileSqliteMingwX64) }
