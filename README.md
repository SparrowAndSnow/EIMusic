# EIMusic

开源音乐播放器，基于 Kotlin Multiplatform / Compose Multiplatform 构建。

## 平台支持

| 平台/组件 | 状态 | 说明 |
| --- | --- | --- |
| Android | ✅ | `:androidApp:assembleDebug` 通过；CI 构建 debug APK，Release 使用签名 release APK |
| iOS | 🚧 | Kotlin 模拟器目标编译通过，Xcode 链接和运行待验证 |
| Desktop (JVM) | ✅ | `:desktopApp:run`，不发布 Desktop 发行包 |
| Desktop Native | 🚧 | 独立壳迁移后 Linux x64 Kotlin 编译通过；链接与启动待人工验收，音频通过共享 `nativePlatform` 接入 miniaudio |
| Web（wasmJs） | 🚧 | Kotlin 编译通过，浏览器运行待验证 |
| Terminal Linux | ✅ | Release 二进制已构建；Debug 链接已加入 CI |
| Terminal Windows | ✅ | Release workflow 曾成功构建；MSYS2 shell 下 Debug/Release 链接路径待新 workflow 实际运行验证 |
| Terminal macOS | 🚧 | Apple Silicon Debug/Release 链接已加入 CI/Release workflow，待 CI 实际运行验证 |
| Server | ✅ | fat jar 已构建；暂无测试 |

> 状态为当前仓库实测结果；“✅”不代表已经发布。

## 模块

- `composeApp` — Android、iOS、Wasm 与 JVM Desktop 的官方应用壳（Navigation 3 路由、平台宿主与应用装配）
- `composeFeatures` — 跨 Android、iOS、Wasm、JVM Desktop 与 Desktop Native 的共享页面、ViewModel、主题、资源和 UI 适配
- `composeUi` — 无业务依赖的公共 Compose 布局模块；当前承载播放器栏与曲目列表布局，由 `composeFeatures` 组合业务状态和交互
- `desktopApp` — JVM 桌面应用入口与 Compose Desktop 打包
- `desktopNativeApp` — 独立 Compose Native 桌面应用入口、原生导航壳与 Native-only DI、数据库、文件存储、配置路径和 SDL UI dispatcher
- `nativePlatform` — GUI/TUI 共用的 Kotlin/Native 音频、原生存储、SQLite 工厂和平台配置目录实现
- `androidApp` — Android 应用入口
- `wasmApp` — wasmJs 浏览器应用入口
- `iosAppShared` — iOS framework 入口（导出 `ComposeApp` framework）
- `iosApp` — Xcode iOS 应用工程
- iOS framework 由 `:iosAppShared` 生成，名称为 `ComposeApp`；Xcode 的 framework search path 指向 `iosAppShared/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)`。
- `shared` — 共享核心代码（模型、网络、认证、SQLDelight 仓储）
- `server` — Ktor 服务端（认证、房间同步、网易云接口代理）
- `terminalApp` — 基于 Mosaic 的终端（TUI）客户端

依赖注入：`composeFeatures` 提供可由官方壳与 Native 壳共同装配的业务 bindings 和 SQLDelight 数据库模块；启动入口及平台服务仍由各应用壳负责。Desktop Native 入口创建独立 Koin 容器，在初始化共享 ViewModel 前把 SDL `ComposeWindow` dispatcher 注入 `appMainDispatcher` actual；播放状态与会话恢复复用 `shared`。

Desktop Native 默认直接运行自己的窗口导航壳，提供首页、歌单与播放队列、搜索、本地音乐、一起听、设置和全屏播放器。它直接依赖 `composeFeatures`、`composeUi`、`shared` 与 `nativePlatform`，不依赖 `composeApp`。Native OS 通知音频尚未接线。

## 技术栈

- [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html) / [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)
- Android 媒体播放：[ExoPlayer](https://developer.android.com/media/media3/exoplayer)
- 桌面媒体播放：[Java Stream Player](https://github.com/goxr3plus/java-stream-player)
- 服务端：[Ktor](https://ktor.io/)
- 本地存储：[SQLDelight](https://sqldelight.github.io/sqldelight/)
- TUI：[Mosaic miniaudio](https://github.com/SparrowAndSnow/mosaic)

## 构建须知

- JDK 25（`server` 使用 `jvmToolchain(25)`，CI 也使用 JDK 25；Gradle 可通过 foojay resolver 自动下载）
- Android SDK platform 37（构建 Android 端时需要）
- terminalApp 使用 JitPack 仓库中的 `com.github.SparrowAndSnow.mosaic:mosaic-runtime:0.19.1`，无需单独检出 Mosaic。
- `nativePlatform` 按需下载 miniaudio 0.11.25 头文件，并负责 Windows SQLite 3.54.1 amalgamation；terminalApp 按需下载 AnyAscii 固定提交的 C 源码/头文件。下载文件通过 SHA-256 校验并缓存到 Gradle 用户目录。
- 可先联网执行 `./gradlew :nativePlatform:prepareMiniaudioSources :terminalApp:prepareAnyasciiSources` 预热缓存。构建 Windows 可执行文件时，还可运行 `./gradlew :nativePlatform:prepareSqliteSources`。缓存有效后可用 `--offline` 构建。

- Release 的 Android 签名依赖仓库 Secrets：`ANDROID_KEYSTORE_BASE64`、`ANDROID_KEYSTORE_PASSWORD`、`ANDROID_KEY_ALIAS`、`ANDROID_KEY_PASSWORD`；未配置时 release workflow 会直接失败。
  - `ANDROID_KEYSTORE_BASE64` 可用 `base64 -w0 release.keystore` 生成；keystore 生成后请离线备份，不要提交到仓库。

## 构建与运行

### 服务端

```bash
./gradlew :server:run
```

### 桌面客户端

```bash
./gradlew :desktopApp:run
```

JVM 桌面入口位于 `:desktopApp`。Native 桌面应用单独位于 `:desktopNativeApp`，Linux x64 构建与运行命令：

```bash
./gradlew :desktopNativeApp:linkDebugExecutableLinuxX64
./desktopNativeApp/build/bin/linuxX64/debugExecutable/desktopNativeApp.kexe
```

Native 仍属实验性目标，打包与 Windows/macOS 运行待验证。桌面发行包暂不发布。

### Android

```bash
./gradlew :androidApp:assembleDebug
```

### 终端客户端

Linux：

```bash
./gradlew :terminalApp:linkReleaseExecutableLinuxX64
```

macOS（Apple Silicon）：

```bash
./gradlew :terminalApp:linkReleaseExecutableMacosArm64
```

Windows：

```bash
./gradlew :terminalApp:linkReleaseExecutableMingwX64
```

产物位于 `terminalApp/build/bin/<target>/releaseExecutable/`。

### Web

Web 开发中：

```bash
./gradlew :wasmApp:wasmJsBrowserDevelopmentRun
```

## 配置

- 服务端：`server/src/main/resources/application.conf`
- 服务端音乐源：持久化在 SQLite 的 `source_urls` 表；首次启动写入默认 NETEASE 源，后续通过 `/admin/sources` 管理
- 管理端：`/admin`；首次访问会进入初始化页面，创建第一个管理员账号（写入 `users` 表），之后使用该账号登录。生产环境可选设置 `EIMUSIC_ADMIN_SESSION_SECRET` 固定 Session 密钥，HTTPS 下设置 `EIMUSIC_ADMIN_SECURE_COOKIE=true`
- 服务端数据库：SQLite + Exposed，默认放在平台配置目录下的 `server.db`（Linux `~/.config/eimusic/server.db`；macOS `~/Library/Application Support/eimusic/server.db`；Windows `%APPDATA%\eimusic\server.db`），可用 `EIMUSIC_DB` 指定路径
- 客户端配置目录（JVM、terminalApp、Desktop Native 共用；存放 `settings.json` / `eimusic.db`）：
  - Linux：`~/.config/eimusic/`
  - macOS：`~/Library/Application Support/eimusic/`
  - Windows：`%APPDATA%\eimusic\`

## 测试

- `./gradlew :nativePlatform:linuxX64Test`：本地 WAV 播放、暂停/恢复/seek smoke test。
- 设置 `EIMUSIC_TEST_STREAM_URL=http://127.0.0.1:8765/01%20LATIN%20VIBES.flac` 可额外测试网络流（需本地 HTTP 服务）。

## CI / Release

- CI：push `main` / PR 构建 shared、server、desktop、Android debug APK，并在 Linux/Windows/macOS ARM64 链接 terminal Debug；macOS job 也链接 Release 并检查产物路径。PR workflow 仅有 `contents: read` 权限，不使用 secrets。
- Release：推送 `v<version.toml 的 version.name>` tag 触发；构建签名 release APK、server fat jar、Linux/Windows/macOS ARM64 terminal，检查全部发布产物并成功推送 GHCR 镜像后，再发布 GitHub Release。
- 更新检查：客户端直接读取 GitHub Releases 最新版本；服务端不再提供版本检查接口。

## 已知限制

- Web（wasmJs）的设置、歌单、历史和播放会话暂存内存，刷新页面会清空。
- 已发布 [v0.1.0 测试 Release](https://github.com/SparrowAndSnow/EIMusic/releases/tag/v0.1.0)；客户端版本检查可直接读取 GitHub Releases。
- terminal Release 资产名为 `eimusic-linux-x64.kexe`、`eimusic-windows-x64.exe` 和 `eimusic-macos-arm64.kexe`；更新器优先按平台精确匹配新名称，并兼容旧版 `eimusic.kexe` / `eimusic.exe`，缺少对应资产时回退到 Release 页面。
- server 没有测试；`nativePlatform` 有 Linux x64 音频 smoke test；composeApp/terminalApp 缺少平台级测试（shared 已有 JVM 测试）。
- terminalApp 更新检查只显示下载地址，不自动替换二进制。

## License

本项目基于 [MIT](LICENSE) 协议开源。
