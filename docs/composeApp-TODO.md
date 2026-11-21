# composeApp 跟进（TODO）

> 位置：`docs/composeApp-TODO.md` · 维护规矩见 [`PROJECT_RULES.md`](PROJECT_RULES.md)
> 持久化改造跟踪。terminalApp 已先迁移到 SQLDelight；composeApp 已完成歌单、最近播放/搜索历史的数据接入和会话恢复，`Settings` / `Auth` / `AppConfig` 仍使用 JSON。
> 更新：2026-11-21

## 背景

- `shared` 已包含 SQLDelight schema 与仓储：
  - `EIMusicDatabase`
  - `DbPlaylistRepository`（本地/导入歌单、只读导入、混合来源曲目）
  - `DbLibraryRepository`（最近播放、搜索历史）
  - `DbSessionRepository`（lastTab、队列、当前曲目，不记录位置）
- terminalApp 使用 native driver，DB 位于平台配置目录的 `eimusic.db`。
- composeApp 已接入：
  - Android：`AndroidSqliteDriver`（构建通过，待设备验证）
  - Desktop/JVM：`JdbcSqliteDriver`，DB 位于 `~/.config/eimusic/eimusic.db`
  - iOS：`NativeSqliteDriver`（Kotlin 模拟器目标编译通过，待 Xcode 运行验证）
  - wasmJs：启动时注入内存仓储，歌单、历史和会话在当前页面内可用。刷新页面会清空数据。
- shared schema 迁移：`1.sqm`（recent/search_history）、`2.sqm`（session/queue_item）。

## 已完成

- [x] **Playlist 迁移**
  - `MyViewModel` → `PlaylistStore` → `DbPlaylistRepository`，旧 `Settings.playlists` 一次性导入
  - 导入歌单（网易等）只读
  - 本地歌单 UI（创建/加曲/删除/排序）已完成（`My.kt`、`PlaylistDetailPane.kt`）
  - 仓储支持混合来源曲目
- [x] **会话恢复**
  - `PlayerViewModel`/`PlaybackStore` 保存队列和当前曲目（不记录位置）
  - `App.kt` 用 `DbSessionRepository.load().lastTab` 恢复上次页面；`PlaybackStore` 恢复队列/当前曲目
- [x] **旧数据迁移**
  - `Settings.playlists` 已接入一次性迁移；`Settings.recentTracks` / `recentSearches` 已从 Settings 删除，对应迁移代码移除

## 进行中

- [~] **Driver 接入**
  - [x] Desktop/JVM：`JdbcSqliteDriver`，建库路径 `~/.config/eimusic/eimusic.db`
  - [x] Android：`AndroidSqliteDriver`，构建通过，待设备验证
  - [~] iOS：`NativeSqliteDriver` 和 AVPlayer 播放已接入。2026-11-20 验证 `:composeApp:compileKotlinIosSimulatorArm64`，待用 Xcode 链接并验证建库、队列恢复和播放。
  - [~] wasmJs：启动接入内存仓储，跨页面刷新持久化待实现。
  - [x] schema 版本/migration 与 terminalApp 共用
  - 建库路径：Desktop 与 terminalApp 一致；Android 为应用私有目录，iOS 为 `NSHomeDirectory()/.config/eimusic`
- [~] **最近播放 / 搜索历史**
  - [x] `PlaybackStore` 记录最近播放，`SearchStore` 记录搜索词
  - [x] 搜索历史 UI 已在 TopBar 显示
  - [ ] 最近播放 UI 仍待做（composeApp 目前没有 `recentTracks` 展示）
- [~] **UI 对齐**
  - [x] 本地歌单创建、添加曲目、删除/排序
  - [ ] 曲目右键菜单：Add to playlist / Play next / Track info（当前只有 kebab `DropdownMenu`，与 terminalApp 的 TrackActionHost 语义尚未完全对齐）
  - [ ] 窄屏/响应式等 UI 差异后置

## 待做

- [~] **Desktop Native 独立应用壳切换**（2026-11-21）
  - 当前模块职责：`composeFeatures` 在 Android、iOS、Wasm、JVM Desktop 和 Desktop Native targets 持有共享页面、ViewModels、主题、资源、平台 UI actual，以及通用播放器栏和曲目列表布局；`shared` 持有业务状态和仓储。通用布局已并入 `composeFeatures`，单独的布局 Gradle 模块已移除。
  - Android、iOS、Wasm 与 JVM Desktop 仍由 `composeApp` 持有 Navigation 3、路由、state decorators、根布局和 Android ViewModel lifecycle 装配。Native 壳独立持有窗口、Koin 生命周期、导航状态与全屏播放状态，并复用共享页面、播放器、设置和业务 bindings。
  - Native 歌单创建和详情选择使用按调用返回的 suspending `PlaylistStore` API；详情选择按请求代次丢弃过期结果，Composable 离开或所选歌单变化会取消旧任务。Native 默认 `Typography()`，窗口宽度管理侧栏、内容和队列窗格。
  - Native 壳在已处于 Playlists 时重复点击该入口（含窄屏导航）会关闭队列覆盖、清除歌单选择并重置页面组合，取消旧详情任务后回到列表；不影响播放。首次进入列表行为不变。
  - 现有 Native 宿主能力沿用 `nativePlatform` 与 `desktopNativeApp`：SDL 音频引擎、原有数据库文件/路径、配置存储及已配置目录的本地曲目扫描。`openDirectoryPicker()` 的 Native actual 目前返回 `null`，因此 Native 设置页暂不能通过文件选择器新增路径；OS 通知音频未接线，更新链接也不能由 Native 壳打开，不伪报成功。
  - 迁移前歌单原型的 Linux x64 链接及 Xvfb/临时 SQLite 运行记录：启动、空名称校验、创建后保存单条、缩放时保留草稿和选择、宽窗并排/窄窗单栏、播放本地 WAV 后返回歌单仍继续播放均通过。原型入口已移除。
  - 2026-11-21 壳迁移时 `:desktopNativeApp:linkDebugExecutableLinuxX64` 与 `:composeApp:compileKotlinDesktop` 通过。Xvfb 临时 SQLite 验证新壳默认启动、页面切换、设置主题、歌单草稿缩放与保存、宽屏并排详情、本地 WAV 播放与全屏播放器、重启恢复音乐库页和当前曲目。搜索验证到页面入口，一起听验证到连接界面，服务端结果与实际听音待验证。
  - 最终修复深色标题对比度及窄窗播放时间排版后，Linux x64 Debug 重新链接通过，Xvfb 复验深色标题和 640dp 播放栏。
  - `:composeFeatures:compileKotlinWasmJs` 通过。官方 Android 和 Wasm 编译受离线 Lifecycle 等依赖缓存缺口限制，iOS 与其他 Native 目标尚未执行本轮验证。
  - 2026-11-21 Native `Theme.isSystemInDarkTheme` 改为读取 Compose Foundation 的系统主题状态，接入已有「跟随系统」开关。限资源 `:desktopNativeApp:compileKotlinLinuxX64` 通过。桌面系统主题实时变化待运行验证。
- [~] **Android Material 3 Expressive 应用壳首批接线**（2026-11-21）
  - 已完成：Android 显式 `AndroidApp()` / `AndroidExpressiveApp()` 入口、四项自适应 Navigation Suite、单根 back stack 和合法旧 lastTab 映射；跳根替换栈、重选回根，根返回首页。搜索输入只在 `SearchLandingRoute`，查询可保存，结果/设置/本地音乐有可见及系统返回。设置齿轮、本地音乐 TextButton、双语音乐库标签就位。
  - 播放器全屏以遮罩覆盖但保留 `NavDisplay` 和其页面 owner；遮罩屏蔽底层点击与语义，导航和迷你播放器不可见。compact 迷你栏不重复导航栏 inset，expanded rail 下加底部 inset；Scaffold content padding 和 IME padding 正常传递。Android BackHandler 现在尊重 `isBackEnabled`。
  - Android 入口 `MainActivity` 调为 `AndroidApp()`；`AndroidApp()` 只是共享 `ExpressiveApp()` 的薄包装，common `App()` 也委托同一共享壳。保留 AppCompat Android 依赖与 composeApp 独立资源类包名，分别解决 `AppCompatDelegate` 缺依赖和 Android dex 重复 resource collector。
  - 验证：2026-11-21 在 user systemd scope 限额下，`:androidApp:assembleDebug` 通过；命令使用 `MemoryHigh=1500M`、`MemoryMax=1800M`、`MemorySwapMax=0`、`CPUQuota=100%`、Gradle `-Xmx1000m`/单 worker。产物 `androidApp/build/outputs/apk/debug/EIMusic-0.1.0.apk`。`git diff --check` 通过。未通过 ADB 安装、卸载或清数据。
  - 待完成：真机验证返回手势、IME/edge-to-edge、TalkBack 及迷你播放器/队列布局。
  - 涉及 AndroidApp、composeApp 导航壳、Android `onBackHandler` actual、Navigation Suite 与 AppCompat 依赖、资源类包配置及本 TODO。更新日期：2026-11-21。
- [x] **共享 Material 3 Expressive 应用壳**（2026-11-21）
  - 将 Android 已验证的 Expressive 壳上移为 `composeApp/commonMain/ExpressiveApp.kt`，common `App()`、iOS、Wasm、JVM 入口统一使用同一套自适应 Navigation Suite、根 back stack、搜索落地页、设置/本地音乐入口和全屏播放器遮罩。
  - `AndroidApp()` 变为薄包装，仅保留 Android 入口名；JVM 的自定义 `WindowFrame` 通过 `ExpressiveApp(windowFrame)` 注入并应用窗口 inset。
  - Navigation Suite 依赖改为 commonMain 提供，移除 androidMain 重复声明；新增 `SearchLandingRoute` 由共享壳使用。
  - 验证：2026-11-21 `:composeApp:compileKotlinDesktop`、`:androidApp:compileDebugKotlin`、`:wasmApp:compileKotlinWasmJs`、`:iosAppShared:compileKotlinIosSimulatorArm64` 通过；`:desktopApp:run` 启动无崩溃（timeout 退出）。
  - 待完成：JVM/Wasm/iOS 视觉与交互回归，Android 真机验证。
- [x] **共享界面精修**（2026-11-21）
  - 首页：Hero 卡片加入封面、播放按钮和刷新入口；新增最近播放横向卡片区，保留每日推荐 TrackList。
  - 音乐库：加入歌单/收藏/本地音乐筛选标签；本地音乐复用现有 LocalView，收藏提供空状态。
  - 搜索落地页：增加标题、带搜索/清空图标的输入框、最近搜索 AssistChip 和空状态，并改为可滚动布局。
  - 一起听：未加入状态改为两张 Expressive 操作卡片（加入/创建），宽窗并排、窄窗堆叠。
  - 播放器：全屏播放器加入顶部“正在播放”栏和返回按钮；迷你播放器增加上一首/下一首、播放暂停、可拖动进度和队列入口。
  - 新增字符串资源 `action_play`、`welcome_recently_played`、`player_now_playing`、音乐库筛选与收藏空状态文案。
  - 验证：2026-11-21 `:composeApp:compileKotlinDesktop`、`:androidApp:compileDebugKotlin`、`:wasmApp:compileKotlinWasmJs`、`:iosAppShared:compileKotlinIosSimulatorArm64`、`:desktopNativeApp:compileKotlinLinuxX64` 均通过；`:desktopApp:run` 在 Xvfb 软件渲染下启动并截图。
- [x] **Android 界面精修**（2026-11-21）
  - 首页 Hero 在手机宽度改为封面在上、文案和播放按钮在下，桌面/平板保持左右布局。
  - 搜索落地页加入全部/歌曲/专辑/艺术家/歌单筛选、最近搜索 FlowRow 和“此刻推荐”横向卡片；搜索结果按筛选类型过滤。
  - 音乐库手机宽度使用紧凑标题栏和新建歌单入口，保留歌单/收藏/本地音乐标签。
  - 迷你播放器在手机宽度隐藏上一首/下一首和进度条，只保留封面、信息、播放暂停和队列，避免拥挤。
  - 全屏播放器封面按屏幕宽度自适应，设置页为外观/通知项补充说明文案并统一圆角分组。
  - 验证：2026-11-21 `:androidApp:assembleDebug`、`:androidApp:compileDebugKotlin` 通过；产物 `androidApp/build/outputs/apk/debug/EIMusic-0.1.0.apk`。JVM/Wasm/iOS/Desktop Native 编译回归通过。
- [x] **Android 界面第二轮精修**（2026-11-21）
  - 音乐库手机宽度歌单改为横向卡片，选中后进入详情；保留紧凑标题栏和新建歌单入口。
  - 全屏播放器顶部增加队列按钮，关闭全屏后打开播放队列；播放器封面继续按宽度自适应。
  - 设置页外观改为「跟随系统 / 浅色 / 深色」三选一 FilterChip，通知项保留说明文案。
  - 首页顶部增加 EIMusic 品牌图标；搜索落地页继续使用筛选、最近搜索和推荐卡片。
  - 修复 Android 资源打包缓存问题：`:composeApp:clean :androidApp:assembleDebug` 后 APK 内 CVR 与生成资源一致，避免字符串资源损坏崩溃。
  - 验证：`:androidApp:compileDebugKotlin`、`:androidApp:assembleDebug` 通过；JVM/Wasm/iOS/Desktop Native 编译回归通过。APK：`androidApp/build/outputs/apk/debug/EIMusic-0.1.0.apk`。
- [x] **Android 真机回归与本地化修正**（2026-11-21）
  - 在 RMX8899（1080×2354，474dpi）安装并启动 APK；首页、搜索、音乐库、一起听、设置、全屏播放器和队列弹层均可打开。
  - 修复音乐库手机横向歌单 `LazyRow` 的 key 类型：`MediaListId` 不是 Android Bundle 可保存类型，改为 `id.toString()`，避免 `SaveableStateHolder` 崩溃。
  - 搜索落地页、一起听卡片、页面标题和图标描述改用 Compose 字符串资源，不再依赖系统 `Locale` 判断，解决中文界面中混入英文文案的问题。
  - 重新执行 `:composeApp:clean :androidApp:assembleDebug`，确保 APK 内 Compose 字符串资源与生成资源一致。
  - 播放队列标题/清空描述、一起听返回/成员/发送/在线状态也改用字符串资源，中文界面不再混入英文。
  - 验证：`:androidApp:compileDebugKotlin`、`:androidApp:assembleDebug` 通过；真机无新 FATAL 崩溃。APK：`androidApp/build/outputs/apk/debug/EIMusic-0.1.0.apk`。
- [~] **wasmJs 平台**
  - 2026-11-20 使用 `:composeApp:compileKotlinWasmJs` 验证音频控制、平台日志、通知接口和内存仓储的 Kotlin 编译。
  - 浏览器启动、选曲和播放待验证。当前设置和仓储数据均为页面内存态。
  - CI 已加入 `:composeApp:wasmJsBrowserDevelopmentWebpack`，并检查 `composeApp/build/kotlin-webpack/wasmJs/developmentExecutable` 中的 JS/Wasm 产物，以及 `composeApp/build/processedResources/wasmJs/main` 中的 HTML/CSS。使用仓库跟踪的 `kotlin-js-store/wasm/yarn.lock`。
  - iOS CI 在 `macos-15` 使用 JDK 25 和 Xcode 对 `iosApp` 执行无签名 Debug Simulator build；包含 `embedAndSignAppleFrameworkForXcode` Gradle 脚本调用，并关闭 user script sandboxing。两项新增平台 CI 均待 GitHub Actions 远程运行验证；不涉及 Release 或 secrets。
- [ ] **composeApp 测试**
  - JVM 覆盖 repository CRUD / 导入只读 / 迁移（shared 已有 18 个 JVM 测试）
  - 各平台建库/迁移 smoke test

## 注意

- 不要提交本地 `gradle.properties` / `settings.gradle.kts` 的环境改动。
- 改动 shared schema 时同步更新 terminalApp 与 composeApp 两个 TODO。
- 数据库迁移只前进不回滚；迁移文件编号与 schema 版本保持一致。
