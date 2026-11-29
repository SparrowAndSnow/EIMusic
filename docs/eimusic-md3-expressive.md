# EIMusic Material 3 Expressive 界面原型

原型以 Android 手机为基准，同时定义官方 Compose 应用壳在平板及宽窗口上的布局。Android、iOS、Wasm 和 JVM Desktop 共用页面结构。Desktop Native 共用设计规范和已验证的组件，由自己的应用壳组织导航、窗口和布局。

[打开可点击原型](prototypes/eimusic-md3-expressive.html)。曲目、歌词和房间使用样例数据，播放和服务端交互为界面模拟。

## 信息架构

| 入口 | 页面内容与操作 |
| --- | --- |
| **首页** | 提供一个主推播放入口、最近播放和发现内容。主推卡片直接播放，最近播放项可重新打开曲目或歌单。顶栏齿轮进入设置。 |
| **搜索** | 聚焦搜索框后展示历史和建议，提交后展示结果。曲目、专辑、艺人和歌单是同一搜索页的筛选。列表点曲目播放，点集合进入对应详情。 |
| **音乐库** | 用筛选整理歌单、收藏和本地音乐。列表里显示封面、名称和必要的曲目数。库内提供一个显眼的「新建歌单」入口，导入和更多操作收在工具栏或菜单。 |
| **一起听** | 未加入时提供加入与创建，已加入时显示房间、成员、聊天和同步状态。只有房间内才展示聊天输入框。 |
| **设置** | 从侧栏、导航抽屉或底栏进入。账号、外观、本地音乐、播放与通知、网络和关于分组。系统、浅色、深色三种外观模式互斥。 |

手机上保持四个一级目的地。底部导航保留图标与文字；宽窗口侧栏用克制的纯图标入口，选中项采用主题色容器，侧栏与应用背景融为一体，图标仍提供路由的无障碍名称。设置、歌单详情、专辑和艺人进入浏览历史。宽窗口把一级导航移到侧边，歌单列表和详情并排。切换宽窄后继续显示当前选中歌单，保留浏览位置、搜索词和表单草稿。 [Android 自适应导航](https://developer.android.com/develop/adaptive-apps/guides/build-adaptive-navigation) · [短导航栏](https://developer.android.com/develop/ui/compose/components/navigation-bar) · [标准布局](https://developer.android.com/develop/adaptive-apps/guides/canonical-layouts)

## 播放和主要动作

- 有当前曲目时，在主要导航上方显示迷你播放器，提供播放暂停和展开。播放状态跨页面保留。全屏播放时收起迷你播放器和导航栏，关闭后回到原浏览位置。
- 正在播放页突出封面、曲名和主播放键。上一首、下一首、进度、播放模式、队列、歌词分组排列。播放键在播放和暂停时改变形状与图标；进度支持直接拖动。队列从播放器或迷你栏菜单打开，宽窗口可以成为支持窗格。 [Material 3 Expressive 组件](https://developer.android.com/jetpack/androidx/releases/compose-material3)
- 手机音乐库的主动作是「新建歌单」，可用扩展 FAB。平板与桌面把该动作放到工具区。点击后进入同一份表单，容器根据窗口选择弹层或对话框，保存成功后返回列表并定位新歌单。 [扩展 FAB](https://developer.android.com/develop/ui/compose/components/fab) · [底部弹层](https://developer.android.com/develop/ui/compose/components/bottom-sheets)
- 返回优先关闭当前弹层或全屏播放器，再回退浏览历史。打开歌单或关闭详情时保留播放会话。歌单详情可滚动，列表项的更多操作独立于播放热区。

## 视觉规范

- 采用系统默认字体与 Material 字阶。页面标题用大标题，曲名和关键动作强调，艺人、时长与同步状态退到次一级。封面提供大部分视觉变化。
- 原型使用紫色种子与有色阶的中性表面；正式设计让 Android 动态色可选，保留产品配色和浅深两套色彩角色。专辑色可以在播放页强化氛围，文字和进度控件保持可读。
- 形状和动效集中在选中态、播放切换和层级过渡。连续曲目采用成组列表，首尾圆角定义边界。滚动定位、加载、错误、空状态和保存结果应能直接辨认。 [Material 3 Compose 主题](https://developer.android.com/develop/ui/compose/designsystems/material3) · [Expressive Theme](https://developer.android.com/reference/kotlin/androidx/compose/material3/MaterialExpressiveTheme.composable)
- 页面色块延伸至系统栏，标题、导航和可触控元素应用安全内边距。交互热区至少 48dp。图标操作带可访问名称，选中和播放状态也用文本或形状表达。 [Android Edge-to-edge](https://developer.android.com/design/ui/mobile/guides/layout-and-content/edge-to-edge) · [Android 无障碍](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility) · [搜索栏](https://developer.android.com/develop/ui/compose/components/search-bar)

## Compose 组件选型

- **播放进度与音量**使用 Material 3 的 `Slider`。拖动播放进度时显示预览时间，结束时提交定位；有焦点时保留键盘和无障碍调整能力。 [Slider](https://developer.android.com/develop/ui/compose/components/slider)
- **加载与任务进度**按语义选组件。已知比例的导入或扫描优先使用 `LinearWavyProgressIndicator`；短暂且无法量化的等待优先使用 `LoadingIndicator`。 [波形进度](https://developer.android.com/reference/kotlin/androidx/compose/material3/LinearWavyProgressIndicator.composable) · [LoadingIndicator](https://developer.android.com/develop/ui/compose/components/loading-indicator)
- **相关操作组**优先用 Expressive `ButtonGroup`。上一首、播放暂停和下一首属于操作组；系统、浅色、深色属于互斥选择，使用 `ToggleButton` 与连接组形状，保留单选语义。 [按钮组](https://developer.android.com/develop/ui/compose/components/button-group)
- 实现时按各目标实际解析到的 Material 3 API 选最新版可用组件，核对官方 Compose 与 Compose Native 的签名和可用性。组件行为以 Compose 官方规范为准，网页原型用于确认页面结构和交互流程。

原型验收关注四条链路。首页选曲并展开播放器；搜索、筛选并返回；音乐库打开详情并在宽窄切换后保留选择；新建歌单以及切换浅深色。正式实现时，再在 Android 真机检查手势返回、软键盘、系统栏、字体放大与 TalkBack。
