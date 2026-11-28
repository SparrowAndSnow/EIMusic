# composeApp 跟进（TODO）

> 位置：`docs/composeApp-TODO.md` · 维护规矩见 [`PROJECT_RULES.md`](PROJECT_RULES.md)
> 持久化改造跟踪。terminalApp 已先迁移到 SQLDelight；composeApp 已完成歌单、最近播放/搜索历史的数据接入和会话恢复，`Settings` / `Auth` / `AppConfig` 仍使用 JSON。
> 更新：2026-11-28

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
  - 当前模块职责：`composeApp` 在 Android、iOS、Wasm、JVM Desktop 和 Desktop Native targets 持有共享页面、ViewModels、主题、资源、平台 UI actual，以及通用播放器栏和曲目列表布局；`shared` 持有业务状态和仓储。2026-11-28 起 `composeFeatures` 已并入 `composeApp`，单独的布局与特征 Gradle 模块均已移除。
  - `composeApp` 持有图形端共用的 Navigation 3 路由、根布局与全屏播放状态。Native 平台模块负责 SDL 窗口、Koin 生命周期及平台服务。搜索结果 ViewModel 与其他界面 ViewModel 一起由应用宿主管理。
  - Native 歌单创建和详情选择使用按调用返回的 suspending `PlaylistStore` API；详情选择按请求代次丢弃过期结果，Composable 离开或所选歌单变化会取消旧任务。Native 默认 `Typography()`，窗口宽度管理侧栏、内容和队列窗格。
  - Native 壳在已处于 Playlists 时重复点击该入口（含窄屏导航）会关闭队列覆盖、清除歌单选择并重置页面组合，取消旧详情任务后回到列表；不影响播放。首次进入列表行为不变。
  - 现有 Native 宿主能力沿用 `nativePlatform` 与 `desktopNativeApp`：SDL 音频引擎、原有数据库文件/路径、配置存储及已配置目录的本地曲目扫描。OS 通知音频未接线，更新链接也不能由 Native 壳打开。
  - 迁移前歌单原型的 Linux x64 链接及 Xvfb/临时 SQLite 运行记录：启动、空名称校验、创建后保存单条、缩放时保留草稿和选择、宽窗并排/窄窗单栏、播放本地 WAV 后返回歌单仍继续播放均通过。原型入口已移除。
  - 2026-11-21 壳迁移时 `:desktopNativeApp:linkDebugExecutableLinuxX64` 与 `:composeApp:compileKotlinDesktop` 通过。Xvfb 临时 SQLite 验证新壳默认启动、页面切换、设置主题、歌单草稿缩放与保存、宽屏并排详情、本地 WAV 播放与全屏播放器、重启恢复音乐库页和当前曲目。搜索验证到页面入口，一起听验证到连接界面，服务端结果与实际听音待验证。
  - 最终修复深色标题对比度及窄窗播放时间排版后，Linux x64 Debug 重新链接通过，Xvfb 复验深色标题和 640dp 播放栏。
  - `:composeFeatures:compileKotlinWasmJs` 通过。官方 Android 和 Wasm 编译受离线 Lifecycle 等依赖缓存缺口限制，iOS 与其他 Native 目标尚未执行本轮验证。
  - 2026-11-21 Native `Theme.isSystemInDarkTheme` 改为读取 Compose Foundation 的系统主题状态，接入已有「跟随系统」开关。限资源 `:desktopNativeApp:compileKotlinLinuxX64` 通过。桌面系统主题实时变化待运行验证。
  - 2026-11-28 Bitsycore `1.12.2-6` 成为默认后端。`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过，并在 Xvfb 的临时配置目录中验证窗口启动与渲染。目前配置 Linux x64。运行命令见 [README](../README.md#桌面客户端)。
  - 2026-11-28 Native 入口迁到共享导航壳。封面统一使用 Coil，单例采用 Koin Compose 注入，Native Navigation 3 runtime 对齐 Bitsycore 的 `1.1.7`。Linux x64 Debug 链接、JVM Desktop 和 Android Debug 编译通过。Xvfb 临时配置验证设置页、搜索结果进出、Esc 返回、队列打开与关闭、本地音乐页重启恢复，以及本地文件和 HTTP 封面渲染。
- [x] **共享壳结构梳理**（2026-11-28）
  - 删除不再被任何入口引用的旧布局：`composeApp/commonMain/layout/DefaultLayout.kt`、`layout/BottomBar.kt`、`components/Navigation.kt`，以及 android/desktop/ios/wasmJs/linuxX64 五个平台的 `Navigation.*.kt` actual 与 `navigationLayoutType()` expect/actual；`route/Route.kt` 中重复的 `routes` 列表一并移除。根壳唯一入口是 `layout/ExpressiveNavigationScaffold.kt`。
  - `ExpressiveApp.kt` 拆分：搜索落地页移到 `views/SearchLanding.kt`（`internal fun SearchLanding`），迷你播放器栏移到 `layout/ExpressivePlayerBar.kt`（`internal fun ExpressivePlayerBar`），根壳只保留 back stack、Scaffold、NavDisplay 以及队列/全屏播放状态。
  - 导航外壳保持 expect/actual：`standardMain`（Android/JVM/iOS/Wasm）继续用上游 `NavigationSuiteScaffold`，`linuxX64Main` 用 `NavigationRail`/`NavigationBar`，因为 `material3-adaptive-navigation-suite` 没有 Linux x64 构件；两端各自沿用原有宽度与折叠规则。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:androidApp:compileDebugKotlin`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过。Xvfb 下 Native 壳（临时 HOME）渲染出侧栏、顶栏、首页与底部播放器，无崩溃；JVM `:desktopApp:run` 渲染出 rail、首页、最近播放并恢复上次曲目，新的 `ExpressivePlayerBar` 显示封面/曲名/上一首/播放/下一首/队列/进度并正常布局；`import` 截图确认无渲染异常。Xvfb 无窗口管理器，未能把 JVM 窗口调到 600dp 以下，非 Native 窄窗（底栏 + 紧凑播放器）分支和 Android 真机待验证。
- [x] **Desktop Native 源集与平台差异归位**（2026-11-28）
  - 合并 `composeFeatures` 时把它的 `desktopNativeMain` 并进了 `linuxX64Main`，等于用 Kotlin target 名（linux x64）命名一个概念（Desktop Native）。现已恢复 `composeApp/src/desktopNativeMain`，`linuxX64Main.dependsOn(desktopNativeMain)`，Bitsycore 端口支持的 `macosArm64` / `mingwX64` / `linuxArm64` 加入 targets 后直接复用同一源集，不再按平台复制文件。
  - `targets` 里仍然只有 `linuxX64`：Kotlin target 名不能叫 nativeDesktop，且当前只在本机 Linux x64 构建验证；加 Windows/macOS 桌面端是 `targets` 里加一行 + 同一源集。
  - 平台差异改为数据：新增 `util/PlatformUi.kt`，用 shared 已有的 `getPlatform().type` 推导 `platformSupportsVolumeControl`（桌面/浏览器有音量，移动端交给系统）与 `platformShowsAdvancedSettings`（Android 设置页只留主题项）。删除 `FullScreenPlayer`、`DisplaySettingView` 两个 expect 和 10 个 actual 文件（android/desktop/ios/wasmJs/desktopNative 各两份），`SettingView`、`FullScreenPlayer` 直接渲染共享实现。
  - KMP 限制说明：`expect`/`actual` 必须在同一个 Gradle 模块内，所以 Native 的 UI actual 无法搬到 `desktopNativeApp`；已经在外面的部分是 SDL 窗口与启动（`desktopNativeApp`）、音频/存储/配置目录（`nativePlatform`）、Native 通知与 Koin 平台模块（`desktopNativeApp`）。留在 `composeApp/desktopNativeMain` 的 14 个文件是共享 composable 真正依赖的平台行为（主题/语言 CompositionLocal、返回键、目录选择、日志、剪贴板、代理、曲目扫描、主线程派发、列表滚动条、窗口拖拽、导航装饰器、搜索 ViewModel 宿主、导航外壳）。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:composeApp:compileKotlinLinuxX64`、`:androidApp:compileDebugKotlin`、`:composeApp:compileKotlinWasmJs`、`:wasmApp:compileKotlinWasmJs`、`:composeApp:compileKotlinIosSimulatorArm64`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过；Xvfb 复跑 Native 壳，侧栏/首页/播放器栏渲染与之前一致。设置页在 Android（简化版）与桌面差异只有编译验证。
- [x] **全屏播放器恢复打开动画并修复封面溢出**（2026-11-28）
  - 动画：`480c70a`（share Material 3 Expressive app shell）把全屏播放器改成 `zIndex(1f)` 遮罩时丢了 `51dd689` 引入的 `AnimatedVisibility` 过渡。现恢复 `slideInVertically(initialOffsetY = { it }) + fadeIn()` 进入、`slideOutVertically(targetOffsetY = { it }) + fadeOut()` 退出；遮罩与底层点击拦截仍包在动画内容里。
  - 封面溢出：`TrackImage(Modifier.fillMaxWidth(0.78f).widthIn(max = 320.dp).aspectRatio(1f))` 里 `fillMaxWidth` 先把宽度固定，后面的 `widthIn(max)` 无法再收窄（实测 1280 宽窗口下封面被拉到 960dp，且高度由宽度决定，超出可用高度而压到播放控制区）。改为 `BoxWithConstraints` 内按 `minOf(maxWidth * 0.78f, 320.dp, maxHeight - 96.dp)` 取正方形边长，封面不再越界，标题与艺术家两行恢复可见。
  - 验证：2026-11-28 `composeApp` 五个目标、`androidApp` Debug、`desktopApp`、`wasmApp`、`iosAppShared` 编译与 `desktopNativeApp` 链接通过；Xvfb 下把首屏强制进全屏播放器后截图确认封面 320dp 居中、标题可见、控制区不再被遮挡（验证后已还原）；Native 首屏截图与改动前逐字节相同。动画只有代码恢复，静态截图无法验证过渡效果。
- [x] **Desktop Native 跟随系统显示缩放**（2026-11-28）
  - SDL 窗口层使用 `SDL_GetWindowDisplayScale` 提供 Compose 内容密度，并保留原有字体缩放值。Linux x64 Debug 链接通过。在 Niri Wayland 的 1.5× 输出上确认 SDL 返回 1.5，在隔离 X11 中复验 96/144 DPI 下导航栏宽度从 80 px 变为 120 px。
- [x] **修复通知设置同步与搜索重试**（2026-11-28）
  - 设置页和通知服务共用应用级通知设置流。搜索失败后可重新提交同一个词，新查询只显示当前查询的结果或错误。
  - JVM Desktop、Android Debug 编译及 Linux x64 Native Debug 链接通过。Xvfb 使用临时配置验证通知开关写入；本机模拟音源验证同词失败后重试成功、换词失败时显示错误且清除旧结果。
- [x] **修复设置页主题切换**（2026-11-28）
  - 每次选择立即应用完整主题状态，并一次保存深浅模式和跟随系统选项。切回跟随系统时保留最后一次手动选择。
  - JVM Desktop、Android Debug 编译和 Linux x64 Native Debug 链接通过。Xvfb 使用临时配置验证浅色、深色和跟随系统切换，快速连点后的设置保存，以及重启后恢复浅色。
  - Native 桌面 ViewModel 改用 Bitsycore 注册的 `Dispatchers.Main.immediate`。`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过，Xvfb 复验启动、主题切换、快速连点和重启恢复。
- [x] **修复本地音乐路径的选择与输入**（2026-11-28）
  - Native 桌面通过 FileKit 打开系统目录选择器。选中的路径回填时光标置于末尾，取消保留已有输入。输入框保存文本和选区，选择器不可用时提示手动输入。
  - JVM Desktop、Android Debug 编译及 Linux x64 Native Debug 链接通过。Xvfb 下用 GTK Portal 验证目录选择、回填保存及取消保留草稿，并在 D-Bus 不可用时验证提示、中间插入和手输保存。
- [x] **ViewModel 全 App 共用一份**（2026-11-28）
  - 按需求把「页面销毁 VM」改成「全 App 一份」：`ExpressiveApp` 在没有上游 owner 时提供一个根 `ViewModelStore`，`NavDisplay` 不再挂 `rememberViewModelStoreNavEntryDecorator()`，条目内容继承根 owner，于是 `koinViewModel()` 按类型懒创建一次后跨页面复用，只在退出组合时 `viewModelStore.clear()`。
  - 收益：`SettingViewModel` 唯一（设置页改主题/语言实时生效）、`ChannelViewModel` 的 `incomingMessages` 收集不会因离开一起听页面而取消（后台通知不再中断）、`PlayerViewModel` 在迷你栏/全屏/页面内同一实例。代价：页面级 UI 状态不再随进出复位，搜索请求离开页面后不会自动取消。
  - `layout/NavEntryDecorators.kt` 删除：装饰器只剩 saveable 一个，`NavDisplay(entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()))` 就地写；`lifecycle-viewmodel-navigation3` 依赖从 `commonMain` 移除。
  - 验证：2026-11-28 `composeApp` 五个目标、`androidApp` Debug、`desktopApp`、`wasmApp`、`iosAppShared` 编译与 `desktopNativeApp` 链接通过；Xvfb 下 JVM 与 Native 首屏截图均与改动前**逐字节相同**。
- [x] **ViewModel 回归 Koin 的 viewModel DSL**（2026-11-28）
  - `viewModelModule` 全部改为 `viewModel { }`（原为 `single { }` + `createdAtStart`），ViewModel 由 `ViewModelStore` 持有，条目离开/宿主销毁时 `AppViewModel.onCleared()` 取消协程。
  - 10 个文件里的 `koinInject<XViewModel>()` 全部改为 `koinViewModel<X>()`；Store 与服务仍用 `koinInject`。
  - `ExpressiveApp` 提供根 `ViewModelStoreOwner`（仅在没有上游 owner 时创建），供导航条目之外的界面使用：`AppEnvironment`、底部播放器栏、全屏播放器、队列弹层；条目内部继续由 `rememberViewModelStoreNavEntryDecorator()` 提供各自的 store。
  - 连带修正一个顺序依赖：`SettingViewModel` 读取主题设置时用的是硬编码回退值，而 `Settings.DEFAULT` 是「跟随系统」。原先 `SettingViewModel` 是 `createdAtStart` 单例，在设置落盘前读到回退值（桌面端表现为固定浅色）；改成按需创建后读到 `Settings.DEFAULT`，同一份默认值现在与创建顺序无关，桌面端默认「跟随系统」。Xvfb 的系统主题为深色，因此容器内首屏由浅色变成深色；真机跟系统主题走。
  - 验证：`composeApp` 五个目标、`androidApp` Debug、`desktopApp`、`wasmApp`、`iosAppShared` 编译与 `desktopNativeApp` 链接通过；Xvfb 下 JVM 首屏截图与改动前**逐字节相同**（有曲目，`koinViewModel` 从根 store 取到播放器 VM）；Native 首屏为深色（见上条默认值修正）。
- [x] **Koin 装配收敛**（2026-11-28）
  - `FeatureModules.kt` 拆成两处：`AppEnvironment.kt`（语言/主题/代理的 CompositionLocal 包装）与 `di/Modules.kt`（全部 Koin 定义）。模块按职责拆分：`configModule` / `authModule` / `togetherModule`（原 `commonModule` 按职责拆开）、`networkModule`（并入原 `externalApiModule`）、`resolverModule`（曲目/分享解析器）、`repositoryModule`（数据源仓储与工厂引用）、`storeModule`（Playback/Search/Playlist/Local 状态容器）、`viewModelModule`，加平台存储的 `databaseModule` / `inMemoryModule`。
  - 5 个平台模块统一命名 `fun platformModule()`（原 `androidPlatformModule` / `desktopPlatformModule` / `iosPlatformModule` / `wasmPlatformModule` / `desktopNativePlatformModule`），每个 20 行左右，只声明 `IStorage`、`IMediaPlayerController`、`NotificationService`、`UpdateService` 与存储实现。入口统一 `initKoin(platformModule())`（Android 另传 `androidContext`）。
  - `SearchResultViewModel` 原来在 5 个平台各注册一次且作用域不一致（Android `viewModel`，其余 `factory`），现改为 `featureModule` 里唯一一处 `viewModel { }`，与导航条目作用域匹配。
  - 依赖去重：`koin-compose-viewmodel`、`lifecycle-viewmodel-navigation3` 只在 `commonMain` 声明，androidMain / desktopNativeMain 的重复项删除（Desktop Native 只保留 Ktor 与 SQLDelight 原生实现）。
  - 说明：`platformModule()` 不做成 `expect`/`actual`，因为 Desktop Native 的实现放在独立的 `desktopNativeApp` 模块（Bitsycore 服务在那里），KMP 不允许跨模块 actual。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:composeApp:compileKotlinLinuxX64`、`:androidApp:compileDebugKotlin`、`:composeApp:compileKotlinWasmJs`、`:composeApp:compileKotlinIosSimulatorArm64`、`:desktopApp:compileKotlin`、`:wasmApp:compileKotlinWasmJs`、`:iosAppShared:compileKotlinIosSimulatorArm64`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过；Xvfb 下 Native 首屏截图与上一轮一致；临时把首屏指到 `SearchResultRoute` 跑 JVM，`viewModel { }` 注册下的 `koinViewModel()` 正常解析并渲染结果页。
- [x] **搜索结果 ViewModel 回归 ViewModel 生命周期**（2026-11-28）
  - 删除 `SearchResultProvider`（1 个 expect + 5 个 actual）：它原先用「有没有 Lifecycle ViewModelOwner」把平台分成两桶，desktop/ios/wasm 靠 `KoinPlatform.get()` 取实例并手动 `releaseFromRoute()`。现统一为 `koinViewModel()`，释放交给 nav 条目作用域。
  - 根因修复：`rememberNavEntryDecorators()` 原来只有 android 和 Desktop Native 挂了 `rememberViewModelStoreNavEntryDecorator()`，desktop/ios/wasm 只有 saveableStateHolder，所以拿不到条目级 VM 作用域。现在装饰器实现整体收敛到 `commonMain`（5 份 actual 删除），五个端行为一致；`androidx.lifecycle:lifecycle-viewmodel-navigation3` 与 `koin-compose-viewmodel` 提到 `commonMain`（已验证 jvm/ios/wasm/linuxX64/android 均有构件）。
  - 历史（git 可查）：`ff4d7a0`（2026-11-21，share native platform services and Compose UI）之前 `NavDisplay` 完全没有 `entryDecorators`；该提交给 Android 加了 `entryDecorators = rememberNavEntryDecorators()` 与条目级 VM store，同时新建了 `SearchResultProvider` 的 6 个文件——因为同一提交里 desktop/ios/wasm 的 actual 只挂了 saveableStateHolder，靠 `KoinPlatform.get()` + `releaseFromRoute()` 手工释放来绕过缺失的作用域。`cb417c9` 之后三端仍是 0 处 VM store 装饰器。所以 `SearchResultProvider` 不是平台能力差异的抽象，而是那次只补了 android/native 的补丁；本次补齐装饰器后该抽象整体删除。
  - 连带删除 `SearchResultViewModel.releaseFromRoute()` 与 `SearchResultView` 的 `onViewModelDisposed` 参数（含其 `DisposableEffect`）。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:composeApp:compileKotlinLinuxX64`、`:androidApp:compileDebugKotlin`、`:composeApp:compileKotlinWasmJs`、`:composeApp:compileKotlinIosSimulatorArm64`、`:desktopApp:compileKotlin`、`:wasmApp:compileKotlinWasmJs`、`:iosAppShared:compileKotlinIosSimulatorArm64`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过。Xvfb 下 Native 首屏与改动前截图一致；临时把首屏路由指到 `SearchResultRoute` 后跑 JVM，`koinViewModel()` 正常创建 VM 并渲染搜索结果页（服务端离线故停在 Loading），无异常。
- [x] **入口统一为 ExpressiveApp**（2026-11-28）
  - 删除 `App()`（只是 `ExpressiveApp(windowFrame)` 的一行转发）与 `AndroidApp()`（`= ExpressiveApp()`）；iOS `MainViewController`、JVM `desktopApp/main.kt`、Wasm `main.kt`、Android `MainActivity` 现在都直接调用 `ExpressiveApp(...)`，与 Desktop Native 入口一致。
  - `App.kt` 改名 `Koin.kt`，只保留 `initKoin(platformModule)`，文件语义与内容对应。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:androidApp:compileDebugKotlin`、`:composeApp:compileKotlinLinuxX64`、`:composeApp:compileKotlinWasmJs`、`:composeApp:compileKotlinIosSimulatorArm64`、`:desktopApp:compileKotlin`、`:wasmApp:compileKotlinWasmJs`、`:iosAppShared:compileKotlinIosSimulatorArm64`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过；Xvfb 下 Native 壳截图与改动前逐字节一致。
- [x] **共享壳去掉 nativeDesktop 分支**（2026-11-28）
  - `ExpressiveShell` 不再有平台布尔：删除 `platformUsesWindowShell`、`playlistStore` 注入、`libraryCompositionKey`。顶层路由统一为首页/搜索/我的/一起听；本地音乐走「我的」页内的 `LibraryTab.Local`（与 Android 一致），设置走右上齿轮；`entry<LocalRoute>` 因此不可达，一并删除。
  - 返回逻辑统一为 `onBackHandler`（native 的 actual 本身就把 Esc 映射到 `onBackCompleted`，所以窗口级 `FocusRequester` + `onKeyEvent` 删除后 Esc 仍然有效）。旧 `lastTab` 映射归并为 `1,2 -> MyRoute, 3 -> TogetherRoute, else -> WelcomeRoute`。
  - 保留的唯一平台分叉是导航外壳实现：`standardMain`（上游 Navigation Suite）与 `desktopNativeMain`（NavigationRail/NavigationBar，端口无 Suite 构件），共享壳不感知平台。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:composeApp:compileKotlinLinuxX64`、`:androidApp:compileDebugKotlin`、`:composeApp:compileKotlinWasmJs`、`:wasmApp:compileKotlinWasmJs`、`:composeApp:compileKotlinIosSimulatorArm64`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过；Xvfb 下 Native 壳现在渲染 4 项导航 + 右上齿轮，与 Android 一致。真机/键盘交互（Esc、队列弹层）待运行验证。
- [x] **播放器栏统一为 CommonPlayerBar**（2026-11-28）
  - 删除 `layout/ExpressivePlayerBar.kt`（拆分 `ExpressiveApp` 时的错误版本），所有平台底部栏统一使用 `components/PlayerBarCommon.kt` 的 `CommonPlayerBar`，音量显隐由 `platformSupportsVolumeControl` 决定（Android/iOS 隐藏，桌面/浏览器显示）。
  - `CommonPlayerBar` 改为在没有当前曲目时直接返回，补齐原来 `ExpressivePlayerBar` 的空态行为；此前 Native 常驻一条空栏。
  - 顺带删除 `ExpressiveNavigationScaffold` 的 `content(isBottomNavigation: Boolean)` 参数：它只服务旧播放器栏的导航栏 inset，现在 expect/standard/native 三份实现都收窄为 `content: @Composable () -> Unit`，native 端仍用 `movableContent` 保留跨 820dp 的页面状态。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:composeApp:compileKotlinLinuxX64`、`:androidApp:compileDebugKotlin`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过；Xvfb 跑 Native 壳（空曲库，底部栏按新空态隐藏）与 JVM `:desktopApp:run`（有曲目，`CommonPlayerBar` 含音量滑块正常渲染）。
- [x] **过度封装清理**（2026-11-28）
  - 删除零引用代码：`FloatingActionButton`（expect + 5 个 actual，含 Android 180 行拖拽实现）、`PlayerBar`（expect + 5 个 actual，功能已被 `CommonPlayerBar`/`ExpressivePlayerBar` 取代）、`ArtistList`、`TrackName`、`LinkText`、`SideBar`（连同 `SidebarComponent`）、`TopBar`、`media/MediaPlayerListener`、`media/PlaybackContext`。
  - 内联只转一手的封装，`composeui` 包随之删除：`TrackListLayout`（等价于 `Column(modifier)`）并回 `TrackList`；`PlayerBarLayout`（7 参数 Surface+Row，仅一处调用且只用默认值）并回 `CommonPlayerBar`；`TrackRowLayout`（11 个参数全由唯一调用方 `TrackItem` 注入）并回 `TrackItem`。
  - 移除死通道：`Toast`（CompositionLocal + SharedFlow + 单例，只有 2 处 emit、没有任何宿主）连同 `ToastView` 与 `EIMusicTheme` 里的 provider 删除；`ConfigViewModel`、`TrackListViewModel` 的「配置已保存」「已复制歌曲 ID」提示一并删除，这两条此前从未显示。`UpdateSnackbar`、`pulsatingEffect`、`isWindows1122H2OrLater` 同样零引用，删除。
  - `DefaultLayoutViewModel`（`DefaultLayout` 时期遗留的 3 个 StateFlow + 3 个 state 类）实际只服务一个全屏开关，改为 `ExpressiveApp` 内 `var isFullScreen by remember { mutableStateOf(false) }`；`App.kt` 的 `viewModelModule` 与对应 Koin 注册删除，`Settings.navDrawerExpanded` 不再被读取（字段保留以兼容已存配置）。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:androidApp:compileDebugKotlin`、`:composeApp:compileKotlinWasmJs`、`:wasmApp:compileKotlinWasmJs`、`:composeApp:compileKotlinIosSimulatorArm64`、`:desktopNativeApp:linkDebugExecutableLinuxX64` 通过。Xvfb 复跑 Native 壳与 JVM `:desktopApp:run`，侧栏、首页、`CommonPlayerBar`、`ExpressivePlayerBar` 布局与清理前一致、无崩溃。窄窗分支、全屏播放器开关和 `TrackItem` 行布局只有编译验证，需在有真实曲库的环境补一次界面确认。
- [x] **composeFeatures 并入 composeApp**（2026-11-28）
  - 该模块已无独立消费方：只有 `composeApp` 通过 `api(projects.composeFeatures)` 引用它，其他应用壳都只依赖 `composeApp`。169 个源文件、74 个 Compose 资源和 `java-stream-player-10.0.0.jar` 全量 `git mv` 进 `composeApp`，模块目录与 `settings.gradle.kts` 的 include 一并移除；合并前检查路径冲突与同包顶层声明冲突均为 0。
  - 重映射：`desktopNativeMain`（14 个平台 actual）并入 `linuxX64Main`，自定义中间源集删除；`bitsyDesktopMain` 空目录删除；资源包统一为 `eimusic.composeapp.generated.resources`（保留 `publicResClass`，`desktopApp`/`desktopNativeApp` 直接引用该包），废弃的空声明 `eimusic.composeapp.shell.resources` 删除；`BuildConfig`、`osdetector`、`version.toml` 版本注入和 Desktop Native bridge 插件改由 `composeApp` 独自承担。
  - 依赖合并：保留 `api(projects.shared)` 与 `api(libs.koin.compose)` 以便下游继续可见；Coil loader 收进 `commonMain`，各平台重复声明删除；`linuxX64Main` 增加 `ktor-client-core`/`curl`、SQLDelight native driver 和 `koin-core`。
  - 验证：2026-11-28 `:composeApp:compileKotlinDesktop`、`:desktopNativeApp:linkDebugExecutableLinuxX64`、`:androidApp:compileDebugKotlin`（59 个任务，4m34s）、`:composeApp:compileKotlinWasmJs`、`:wasmApp:compileKotlinWasmJs`、`:composeApp:compileKotlinIosSimulatorArm64` 通过（iOS 需联网补齐 klib 缓存）。Xvfb 复跑 Native 壳与 JVM `:desktopApp:run`，侧栏/顶栏/首页/最近播放/`ExpressivePlayerBar` 渲染与合并前一致，无崩溃。 `:androidApp:assembleDebug` 通过（2m43s），APK 内单一 Compose 资源 collector 正常打包。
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
