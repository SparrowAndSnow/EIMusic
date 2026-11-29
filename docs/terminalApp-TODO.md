# terminalApp 跟进（TODO）

> 位置：`docs/terminalApp-TODO.md` · 维护规矩见 [`PROJECT_RULES.md`](PROJECT_RULES.md)
> 更新：2026-10-30 · 范围：terminalApp（TUI）
> 状态标记：`[ ]` 未开始 · `[~]` 进行中 · `[x]` 完成
> 约定：每项先 debug + pty 验证，最后重建 release 一次；不改变现有键位语义。

## 已完成（2026-10）

- [x] terminalApp 设置页（外观/网络/音源/关于；Header 齿轮 + s）
  - 外观：主题、语言；网络：服务器 HTTP/WS、代理开关与地址
  - 音源：按 TrackSource 分类的子页，逗号分隔多地址
  - 关于：版本（来自 version.toml）、GitHub Release 更新检查
  - 已移除播放模式/账号/本地路径（本地路径移到 Local 页 Manage paths）

- [x] terminalApp 适配重构后的 mosaic（画布/约束、BasicTextField、鼠标、备用屏）
- [x] 列表单击选中 / 双击打开、hover、滚轮惯性渐停
- [x] 底部页面 tabs（1-5 / Tab / 点击切换）；Search 从 tabs 移到 Header 搜索图标（f 仍可用）
- [x] Header 显示当前曲目（单行 TextOverflow.Ellipsis，窄窗口按列数隐藏次要控件）
- [x] 中英文 i18n（`i18n/I18n.kt`，设置页切换并持久化 Settings::language）
- [x] Login / Help 改为库版 OverlayHost + Dialog（模态输入屏障）；Search 为 Header 入口的整页路由
- [x] Local/Playlist/Queue/Together 的键位回调收口为 Actions 对象

## P0 / 交互体验

- [x] **Header 与播放控制可点击**
  - HeaderBar / PlayerControls 从整行 AnnotatedString 改成 Row 分段
  - 已支持：播放/暂停、上一首/下一首（Main 控件）、模式、音量静音、队列、主题、登录、Together
  - 每段 clickable + hover 高亮；Header 未加 prev/next
  - 保持键盘快捷键不变
- [x] **通用曲目右键菜单**
  - `ContextMenu` + `TrackActionHost` 全局 overlay 渲染
  - Search/Queue/Playlist/Local 的曲目右键：添加到歌单、下一首播放、歌曲信息、列表额外操作
  - `ListView`/`TrackTable` 支持 onItemSecondaryClick
- [~] **进度条点击/拖动 seek**（已实现，待真机播放验证）
  - [x] ProgressBar 拆成 bar + 时间；bar 按列映射时间，Press/Drag 调用 seek
  - [-] hover 目标时间 / buffered 进度（决定暂不做）

## P1 / 功能

- [x] **搜索历史 + 最近播放**
  - [x] SearchStore 持久化最近查询（SearchViewModel 为薄壳）；空查询显示历史，点击可直接搜索
  - [x] PlaybackStore 记录最近播放（最近 12 首，PlayerViewModel 为薄壳）；Main 空状态 ListView 展示，回车/点击播放
- [~] **队列增强**
  - [x] 上移/下移（K/J）、播放已存在曲目不再重排、移动/删除后选择跟随
  - [x] `g` 跳到当前播放
  - [ ] 队列另存为歌单
- [x] **歌单编辑（仅本地歌单）**
  - [x] 导入歌单只读，本地歌单可编辑
  - [x] 从 Search/Queue 通过通用 PlaylistPicker 加入本地歌单
  - [x] 歌单内 `d` 删除、`K/J` 排序；`r` 刷新导入歌单
  - [x] 仓储层支持混合来源（测试覆盖 Spotify 曲目）；terminalApp 当前仅接入网易云与本地，Spotify 尚未注册/接入
- [x] **会话恢复**
  - [x] 重启恢复上次 tab、队列、当前曲目（暂停，不恢复位置）；首次播放时才打开音频/网络流

## P1 / 布局与图标

- [~] **窄终端响应式布局**
  - [x] Header：曲目 `weight(1f)` + `softWrap=true`/`maxLines=1`/`Ellipsis`；按列宽隐藏主题/模式/音量/用户名/频道
  - [ ] 其余页面断点按列宽（如 <80 / <100）切换紧凑模式
  - [ ] TabRow 窄屏只显示编号 + 短名，hint 截断
  - [ ] TrackTable 列优先级：名称优先，窄屏隐藏艺术家/时长；列宽按显示宽度算
  - [ ] Dialog 宽度 clamp 到终端宽度，内容超高时滚动或截断
  - [ ] Main 高度不足时缩小/隐藏专辑图，控制条与进度条始终可见
- [~] **图标体系统一**（Font Awesome 图标集中，ASCII 回退/字形清理待做）
  - [x] `Icon.Together` 从 emoji 👥（双宽）换成 Nerd Font 单宽 `\uF0C0`
  - [x] Font Awesome 图标集中在 `ui/Icon.kt`，统一用单宽码位
  - [ ] `♪`、`▶`、`▸`、`▓/░` 等页面字形仍为硬编码，后续统一/替换
  - [ ] 无 Nerd Font / 不支持 PUA 的终端提供 ASCII 回退（配置或环境变量）
  - [ ] Header、按钮、空状态、列表标记的图标与文字基线对齐；CJK/emoji 列宽按显示宽度
- [ ] **间距与对齐规范**
  - spacer/内边距常量统一；标题、列表头、对话框边框与内容对齐
  - 长标题统一 Ellipsis 截断（Header 已做，其余页面与响应式一起做）

## P2 / 美化与增强

- [~] **更新检查**
  - 关于页读取 GitHub Releases 最新版本，显示当前/最新/失败状态与下载地址
  - 只读检查，不自动替换二进制；复用 shared GitHubUpdateApi
  - 版本号由 Gradle 从 version.toml 注入 BuildConfig
  - [x] 平台参数改为实际 OS（`currentOsName()`）；Native 按 `.kexe` / `.exe` 选择资产
  - [x] WASM/未知 OS 不再返回第一个 asset，而是回退 Release 页面
  - [~] 更新器优先按 `eimusic-linux-x64.kexe`、`eimusic-windows-x64.exe`、`eimusic-macos-arm64.kexe` 精确匹配，并兼容旧版 Linux/Windows 资产名；缺少对应资产时回退 Release 页面
  - [ ] Windows/macOS 实机验证

- [ ] **主题预设**
  - 在 dark/light 之外加 3–4 套中性命名配色，`t` 循环或设置页选择
- [ ] **歌词**
  - LRC 读取/缓存，Main 切换显示当前行；无歌词回退专辑图
  - 先确定歌词来源与缓存策略
- [x] **MPRIS / 媒体键完善**
  - LoopStatus/Shuffle 可写，Volume 设置解除静音
  - Metadata 使用 Track.duration 兜底，artUrl 本地路径补 file://
  - SetPosition 校验 trackid；Seeked 信号（>2s 跳转）
  - MPRIS 仍不提供 Quit/Raise

## 工程

- [x] 按需下载 SQLite 3.54.1 和 miniaudio 0.11.25，并校验 SHA-256。miniaudio 已提取到共享 `nativePlatform` 模块，terminalApp 与 desktopNativeApp 共用；2026-11-20 在 Linux 验证下载、cinterop、C 编译和 Debug 链接。Windows 链接待验证。
- [x] AnyAscii C 源码和头文件按需从固定提交下载，逐文件校验 SHA-256。2026-11-20 在 Linux 验证 `:terminalApp:prepareAnyasciiSources` 联网下载，以及 `:terminalApp:cinteropAnyasciiLinuxX64 :terminalApp:compileAnyasciiLinux` 离线构建。
- [~] **CI**
  - [x] push workflow 曾配置 `:terminalApp:compileKotlinLinuxX64`；现由独立 Linux `linkDebugExecutableLinuxX64` job 覆盖编译/链接，故移除重复步骤。历史配置记录保留。
  - [~] PR/main CI 已配置 Linux/Windows/macOS ARM64 terminal Debug 链接；macOS 同一 job 也链接 Release 并检查产物路径。Linux 安装 SQLite/systemd 链接依赖，Windows 使用 MSYS2 下的 `cmd.exe` 验证 gcc 与 `ar` 命令可见，并通过 `gradlew.bat` 链接。静态检查通过，待 CI job 验证。
  - 2026-10-29 前 27 次 CI run 全部失败在第 5 步 `Set up Android SDK`：`setup-android@v3` 默认安装已被 Google 移除的 `tools` 包；已改 `@v4`
  - [x] 2026-10-30 Release run `41004387700` 成功：签名 APK、Linux/Windows terminal、GitHub Release、GHCR 镜像均已发布
  - [x] 同日修复 `platforms;android-37` 包名（应为 `platforms;android-37.0`）、Ubuntu 26.04 的 `libsqlite3`/`libsystemd` 链接路径、Windows `setenv` 编译错误
  - [x] CI 的 Gradle wrapper 改为官方分发地址，规避腾讯镜像超时；run `41006839469` 已通过
  - [~] Release 纳入 macOS ARM64 terminal；stage 资产名为 `eimusic-linux-x64.kexe`、`eimusic-windows-x64.exe`、`eimusic-macos-arm64.kexe`，发布前逐项检查存在。Windows 链接已同步改为 MSYS2 shell，并通过 `cmd.exe` 检查 gcc 与 `ar` 命令可见，构建使用 `gradlew.bat`。静态检查通过，待 Release workflow 验证。
  - [~] GitHub Release 发布步骤已移到 GHCR 镜像 build/push 成功之后；发布产物检查及原有权限保留。静态检查通过，尚未实际运行；下一步等待 Release workflow 验证。
  - [ ] wasm 编译未加入 CI（当前 wasm 编译失败）
- [ ] **terminalApp 测试基建**
  - 增加 commonTest；先覆盖列表窗口、格式化、Actions 映射等纯逻辑
- [~] **安装/打包**
  - [x] README 已补平台支持/构建说明
  - [x] Release 改为签名 release APK；4 个 GitHub Secrets 已配置，v0.1.0 APK 签名验证通过（SHA-256 `F1:68:E5:AE:...:12:E6`）
  - [ ] 终端使用说明（键位/设置页）与 Linux 安装脚本待做

## 已知问题 / 待查

- [ ] **主页 PlayerControls 在空状态→播放切换后尺寸错误（kitty）**
  - 现象：Main 从空状态切到播放状态后，播放/音量控件看起来变小；鼠标悬停一次后恢复。仅在 kitty 复现，alacritty 正常。
  - 已排除：不是图标字形（同一套 Icon 在 Header 正常）；hover 前后控件 cell 内容完全一致。
  - 临时规避方案（尚未落地）：去掉 `PlayerControls` 所在的 if/else 空状态分支，让控件常驻/不参与分支切换。
  - 当前代码仍保留空状态 if/else 分支（`MainScreen.kt:69`，`PlayerControls` 在 `:187`）。
  - 怀疑：Mosaic 在 if/else 分支替换时布局/测量缓存未正确失效，控件复用了旧的测量结果；hover 触发重绘后重新测量。
  - 下一步：在 Mosaic 做最小复现（分支前后同位置同控件），或临时用 `key(...)` 强制重建验证。

## 存储演进

- [x] **SQLDelight 接入（基础）**
  - `shared` 增加 `app.cash.sqldelight` 2.4.1，schema：track / playlist / playlist_track
  - `DbPlaylistRepository`：本地歌单 CRUD、混合来源曲目、导入歌单只读/同步替换
  - terminalApp native 使用 `NativeSqliteDriver`，写入 `defaultConfigDir()/eimusic.db`
  - JVM 测试覆盖本地顺序/移动/删除、导入只读、混合来源
- [x] **接入 UI**：PlaylistViewModel/Screen 改用 DbPlaylistRepository；URL 导入写库；旧 Settings.playlists 迁移
  - [x] `n` 新建本地歌单；`a` 导入 URL；`d` 删除记录；本地歌单持久化已验证
  - [x] Search/Queue 通过右键菜单或 `m` 添加曲目到本地歌单
  - [x] 本地歌单内 `d` 删除、`K/J` 排序；导入歌单只读
- [x] **最近播放/搜索历史迁 DB**：recent / search_history 表；`Settings.recentSearches` / `recentTracks` 已移除，旧 JSON 迁移代码删除
- [x] **会话恢复（DB session）**：lastTab / 队列 / 当前曲目（暂停恢复，不记录位置）

- 当前：
  - `Settings` JSON 只存偏好/认证/配置；`settings.json` 仍是偏好主存储。
  - 歌单、最近播放、搜索历史、会话/队列已迁 SQLDelight；`Settings` 中仅剩 `playlists` 用于一次性迁移兼容，`recentSearches` / `recentTracks` 已删除。
  - SQLDelight 表：track / playlist / playlist_track / recent / search_history / session / queue_item。
- 仍待做：
  - 队列另存为歌单。
  - 播放位置恢复（当前只恢复 lastTab/队列/当前曲目，不恢复位置）。
  - 如需进一步拆分 Settings，可按领域拆文件并加原子写/节流；目前未做。
- 歌单模型：`playlist.source`（LOCAL / NETEASE / SPOTIFY…）即“本地歌单”标记；只有 `source=LOCAL` 可增删/排序曲目；导入歌单只读。
- 曲目模型：`track.id` 全局唯一（如 `netease:123`、`spotify:...`、`local:<hash>`），本地歌单可混合加入各来源曲目。

## 暂不做

- 进度条 hover 目标时间 / buffered 进度
- Loading / Scanning 动画
- backdrop dim/invert（已决定保持 Solid 全擦）
- 非 modal Popup 点击外部关闭（语义未定）
