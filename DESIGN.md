# DESIGN.md — AndroidEasterEggs 设计规范

本文件沉淀 **AndroidEasterEggs** 现有的视觉与界面设计约定，供人类开发者与 AI 编码工具在新增页面、修改组件或评审界面时作为统一参考。

> **唯一真源**：当本文档与代码冲突时，以源码（尤其是 `:core:theme`、`:core:system-colors`、`:core:icon-shape`、`:core:settings-ui` 与 `:core:composable`）为准，并同步更新本文档。

---

## 1. 设计语言

- 基于 **Material Design 3**（并启用部分 **Material 3 Expressive** 试验性组件，如 `MaterialShapes` 与 `TooltipAnchorPosition`）。
- 整体视觉围绕 **动态配色 + 柔和圆角卡片 + 图标遮罩形状 + 可选毛玻璃（Haze）顶/底栏** 构建。
- 面向 **全面屏（edge-to-edge）** 与 **多窗口宽度分级** 设计。
- **例外边界**：源自 AOSP 的历史彩蛋界面保留原始视觉与交互，仅在必要兼容性或明确开启全局动态色（如 `AppSettings.dynamicEggColors`）时介入。

---

## 2. 颜色与主题系统

核心实现位于 `:core:theme`（`EasterEggsTheme`）与 `:core:system-colors`。

### 2.1 主题模式（`ThemePrefUtil` / `AppSettings.nightMode`）

| 模式 | 常量值 | 行为 |
| --- | --- | --- |
| 跟随系统（默认） | `FOLLOW_SYSTEM` | 随系统深浅色切换 |
| 浅色 | `LIGHT` | 强制浅色 |
| 深色 | `DARK` | 强制深色 |
| AMOLED 纯黑 | `AMOLED` (`-2`) | `background` 与 `surface` 置为 `#000000`，同时对其他强调色/前景/轮廓色执行 `darken()` 降低亮度 |

### 2.2 色彩来源（`ColorSourcePrefUtil` / `AppSettings.colorSource`）

| 来源 | 常量值 | 行为 |
| --- | --- | --- |
| 默认品牌色 | `SOURCE_DEFAULT` (`0`) | 以 `defaultSeedColor`（`0xFF4ADC8A`，薄荷绿）经 `materialkolor` `dynamicColorScheme` 生成 |
| 动态取色 | `SOURCE_DYNAMIC` (`1`) | Android 12+ 使用系统 `dynamicLightColorScheme` / `dynamicDarkColorScheme`；Android 8.1–11 使用启动期提取的壁纸种子色生成 |
| 自定义种子色 | `SOURCE_CUSTOM` (`2`) | 使用用户在颜色选择器中设定的 `AppSettings.seedColor` 生成 |

- 在支持动态取色的设备上，`ColorSourcePrefUtil.DEFAULT_SOURCE` 默认为 `SOURCE_DYNAMIC`；否则回退到 `SOURCE_DEFAULT`。
- `EasterEggsTheme` 会在组合阶段调用 `SystemTonalColors.syncWithSettings(baseContext)`，确保 Compose 主题色与 XML `@color/system_*`（通过 Android 11+ `ResourcesLoader` 覆盖）在同一帧保持一致。
- XML 兜底主题为 `Theme.AppColors`（继承 `Theme.Material3.DayNight.NoActionBar`），定义于 `core/theme/src/main/res/values/themes.xml`；静态颜色值（含 `mediumContrast` 与 `highContrast` 变体）位于 `values/colors.xml` 与 `values-night/colors.xml`。
  - 默认浅色主色示例：`md_theme_primary` = `#2D6A44`，`md_theme_surface` = `#F6FBF3`，`md_theme_surfaceContainer` = `#EAEFE8`。
  - 默认深色主色示例：`md_theme_primary` = `#95D5A7`，`md_theme_surface` = `#101510`，`md_theme_surfaceContainer` = `#1C211C`。

### 2.3 表面层级（Surface Elevation）

- **主界面彩蛋卡片**：`colorScheme.surfaceColorAtElevation(2.dp)`，内容色 `colorScheme.onSurface`。
- **设置项卡片（`SettingPrefCard`）**：`colorScheme.surfaceColorAtElevation(4.dp)`，内容色 `colorScheme.onSurface`。
- **设置项图标容器（`SettingPrefIcon`）**：`colorScheme.secondaryContainer` / `colorScheme.onSecondaryContainer`。
- **状态标签（如未可玩提示 `DEV` 标签）**：`colorScheme.secondaryContainer` / `colorScheme.onSecondaryContainer`。
- **悬浮胶囊容器（`HazeFloatingSurface`）**：关闭毛玻璃时为 `colorScheme.surfaceContainerHigh` + `elevation = 6.dp`；开启毛玻璃时为透明底 + `HazeMaterials.thin(containerColor)` + 空心外阴影（浅色透明黑 `0.16f`、深色透明黑 `0.42f`，`blurRadius = 10.dp`，`offsetY = 3.dp`）。

> 编写新 UI 时禁止硬编码业务前景色/背景色（AMOLED 纯黑与品牌种子色除外），统一从 `MaterialTheme.colorScheme` 获取。

---

## 3. 排版（Typography）

项目未自定义全局 `FontFamily` 或重写 `MaterialTheme.typography`，直接使用 Material 3 默认字阶。常用角色约定如下：

| 场景 | 样式 | 字重/截断 |
| --- | --- | --- |
| 顶栏标题（`HazeAppBar`） | 默认标题样式 | `FontWeight.Medium`，单行省略 |
| 顶栏副标题（`HazeAppBar`） | `labelSmall`（覆盖为 `9.sp`） | `FontWeight.Normal`，单行省略 |
| 彩蛋卡片标题 | `headlineSmall` | 默认 |
| 彩蛋卡片版本文案 | `bodyMedium` | 支持分组下拉选择，文字 `weight(1f, fill = false)` 保证箭头不被挤出 |
| 彩蛋卡片底部标签（`Chip`） | `labelMedium` | 默认 |
| 设置项标题（`SettingPref`） | `titleSmall` | `FontWeight.Medium` |
| 设置项描述（`SettingPref`） | `bodySmall` | 最多 5 行，`TextOverflow.Ellipsis` |

---

## 4. 形状与图标遮罩（Shapes & Icon Masks）

### 4.1 圆角层级

| 组件 | 形状 |
| --- | --- |
| 彩蛋卡片（`EasterEggHighestItem` / `EasterEggSimpleItem`） | `MaterialTheme.shapes.extraLarge` |
| 彩蛋卡片顶部预览图（`SnapshotView`） | 直角 `RoundedCornerShape(0f)`（由外层卡片裁剪） |
| 彩蛋卡片底部标签（`Chip`） | `CircleShape`（胶囊） |
| 彩蛋分组选择热区 | `MaterialTheme.shapes.extraSmall` |
| 设置项卡片（`SettingPref`） | `MaterialTheme.shapes.medium`（分组场景可用 `ShapesExt.kt` 的 `top` / `bottom` / `start` / `end` 组合） |
| 悬浮胶囊（`HazeFloatingSurface`） | `CircleShape` |

> 点击水波纹约束：卡片内部可点击区域（如 `SettingPrefCard` 中的 `Row`）必须在 `.clickable` / `.toggleable` **之前** 调用 `.clip(shape)`，以将水波纹限制在圆角内，并确保展开的附属内容位于主点击热区之外。

### 4.2 图标遮罩形状（`:core:icon-shape`）

- 统一通过 `IconShapePrefUtil.getIconShape()` 获取用户当前选择的遮罩形状（应用于桌面图标预览、设置项前置图标 `SettingPrefIcon`、卡片快捷方式按钮，以及新建或重构的弹窗/底部面板中的图标底托与头像/缩略图容器，如 `CatShareSheet` 等），不得在图标容器上硬编码 `CircleShape`。
- 文字胶囊标签（如状态 `Chip`、种子号标签）仍使用 `CircleShape`，与图标遮罩容器区分。
- **`shapeSpecs` 列表只允许在末尾追加**：当前选中的形状以列表下标形式持久化在 `AppSettings.iconShape`（`pref_key_override_icon_shape`），在中间插入新形状会导致后续索引漂移，静默改变已有用户安装的图标形状。

---

## 5. 布局、间距与自适应

### 5.1 窗口宽度分级（`WindowWidthPane`）

定义于 `core/composable/.../WindowPaneWidth.kt`，遵循 Material 3 断点：

- `COMPACT`：`< 600dp` — 主界面使用单列 `LazyColumn`（`EasterEggColumnList`）。
- `MEDIUM`：`600dp <= width < 840dp` — 主界面使用双列瀑布流 `LazyVerticalStaggeredGrid`（`EasterEggGrid`）。
- `EXPANDED`：`>= 840dp` — 同 `MEDIUM`，双列布局。

### 5.2 常用间距基准

| 位置 | 数值 |
| --- | --- |
| 主界面列表外边距（水平） | `12.dp` |
| 主界面列表外边距（垂直） | `top = 10.dp`，`bottom = 10.dp`（叠加搜索栏留白与输入法高度） |
| 主界面卡片间距 / 瀑布流间距 | `12.dp` |
| 彩蛋卡片主内容内边距 | `start = 18.dp, top = 14.dp, end = 18.dp` |
| 彩蛋卡片标签区（`FlowRow`） | 间距 `horizontal = 10.dp, vertical = 8.dp`；内边距 `start = 18.dp, top = 12.dp, bottom = 18.dp` |
| 彩蛋卡片标签（`Chip`）内边距 | `horizontal = 12.dp, vertical = 8.dp` |
| 设置页水平外边距 | `12.dp` |
| 设置页垂直外边距 | `top = 8.dp, bottom = 14.dp` |
| 设置项卡片垂直间距 | `8.dp` |
| 设置项最小行高 | `60.dp` |
| 设置项文本区内边距 / 标题描述间距 | `10.dp` / `2.dp` |
| 设置项前置图标 / 尾部图标外边距 | `start = 12.dp` / `end = 12.dp` |
| 彩蛋高亮卡片预览图比例 | 黄金比例 `PHI`（`aspectRatio(PHI)`） |

### 5.3 安全区与 Edge-to-Edge

- 统一使用 `WindowInsets.systemBars.union(WindowInsets.displayCutout)` 处理刘海与系统栏，并通过 `PaddingValuesExt.kt` 的 `only()` / `plus()` 区分水平与垂直留白：水平留白在滚动容器外层应用，垂直留白在滚动内容内层应用，避免内容被系统栏或圆角裁切。
- 涉及 `BottomSearchBar` 时叠加 `BottomSearchBarClearance` 与额外的输入法（`ime - navigationBars`）底部留白。

---

## 6. 顶栏与毛玻璃效果（Haze）

核心组件位于 `core/composable/.../appbar/`：

- **`HazeScaffold`**：承载页面背景内容与顶/底栏模糊源状态（`LocalHazeState`）。
- **`HazeAppBar`**：居中对齐顶栏（`CenterAlignedTopAppBar`）。开启 `LocalHazeEnabled` 时自动使用透明 `containerColor` 与 `scrolledContainerColor`，关闭时回退到默认不透明色。
- **`HazeAppBarDefaults.HazeAppBarBackButton`**：带 `PlainTooltip`（`label_back`）的返回按钮。
- **`HazeFloatingSurface`**：用于悬浮搜索栏/底部操作条等胶囊容器。
- 毛玻璃开关由 `AppSettings.hazeBlur`（默认 `false`）控制，所有新页面顶栏/悬浮栏应复用上述组件而非直接硬编码模糊修饰符。

---

## 7. 图标、资源与桌面小组件

- **图标来源**：Compose 界面优先使用 Material `Icons`（通常 `Rounded` 风格）或 `:core:icons` 中的 `ImageVector`；除非非 Compose View、`RemoteViews` 或源自 AOSP 的彩蛋需要，避免新增 XML 矢量图。
- **彩蛋卡片背景装饰**：`AppSettings.eggItemBackdropBlur` 开启时，在卡片右侧渲染 `EasterEggLogoBackdrop`（高 100%、`aspectRatio(1f)`）。
- **桌面小组件（`RemoteViews`）**：必须使用具体的 XML 资源值，禁止引用 Compose 主题属性。
- **本地化与资源归属**：通用文案放入 `:core:resources`，功能独占文案留在对应功能模块；新增文案需同步维护多语言目录（详见 [AGENTS.md](AGENTS.md)）。

---

## 8. 动效与交互反馈

- **布局切换**：`EasterEggList` 在单列浏览 / 双列网格 / 搜索结果 / 空态之间使用 `Crossfade` 过渡；列表项使用 `Modifier.animateItem()`。
- **内容展开**：`SettingPrefCard` 使用 `Modifier.animateContentSize()` 平滑处理展开/收起高度变化。
- **图标传感器视差**：`EasterEggLogo` 在可交互卡片（`interactive = true`）中默认启用传感器视差效果（预览/非交互场景关闭）。
- **无障碍提示**：纯图标交互按钮（如快捷方式按钮、返回按钮）应提供明确的 `contentDescription` 或 `TooltipBox`。

---

## 9. 彩蛋舞台（`EggLogoStage`）

共享组件位于 `core/composable/.../egg_stage/`（`EggLogoStage.kt`、`EggStageConfig.kt`），供 `:eggs:Base` 与 `:feature:my-eggs` 复用：

- **居中尺寸**：舞台核心目标区域尺寸固定为容器短边的 `60%`（`minOf(maxWidth, maxHeight) * 0.6f`），点击时禁用默认水波纹（`indication = null`），由动效本身提供反馈。
- **背景模式（`EggBackgroundMode`）**：支持 `WALLPAPER`（壁纸）、`THEME`（主题色）与 `SOLID_COLOR`（纯色）。
- **裁剪模式（`EggImageCropMode`）**：
  - `FIT`：按 `ContentScale.Fit` 完整显示。
  - `ICON_SHAPE`：通过 `clip(cropShape)` 按图标遮罩形状裁剪；若同时指定了 `cropBackgroundColor`，则在外层渲染背景并在内部以 `fillMaxSize(0.62f)` 居中展示前景图标（模拟自适应图标前景留白）。
- **点击揭示动效（`EggRevealEffect`）**：
  - `TOAST`：无额外舞台缩放/旋转动画。
  - `BOUNCE_ZOOM`：缩放瞬间跳至 `1.18f` 后弹性回弹（`DampingRatioMediumBouncy`、`StiffnessMediumLow`），并按点击次数奇偶在 `±6°` 交替轻抖后回正。
  - `CONFETTI`：触发彩带粒子（`Konfetti`，颜色由 `blendKonfettiColors(primary)` 生成），同时缩放跳至 `1.1f` 弹性回弹。
  - `RIPPLE_PULSE`：基于 `MaterialTheme.colorScheme.primary` 绘制双层径向波纹与描边（`750ms`，`FastOutSlowInEasing`），主波纹推进至 `22%` 后触发次波纹，并伴随 `1.06f` 轻弹缩放。

---

## 10. 猫编辑器与画廊（`:feature:cat-editor`）

核心界面位于 `feature/cat-editor/src/main/java/com/dede/android_eggs/cat_editor/`，详细种子对齐契约见 [feature/cat-editor/README.md](feature/cat-editor/README.md)。

- **页面骨架**：复用 `HazeScaffold`；顶栏动作包括猫画廊入口与分享。
- **浮动工具栏（`CatEditorFloatingToolbar`）**：
  - 采用 Material 3 Expressive `HorizontalFloatingToolbar`（`expanded = true`）搭配标准悬浮主操作按钮（`StandardFloatingActionButton`，随机生成猫）。
  - 为防止 `HorizontalFloatingToolbar` 内部的水平滚动向 `AppBarRow` 传递无限宽度，预留 `80.dp` 预算（FAB `56.dp` + 间距 `8.dp` + 工具栏默认左右内边距 `16.dp`）以正确触发自适应溢出菜单。
  - 溢出菜单通过局部覆盖 `shapes.copy(extraSmall = shapes.extraLarge)` 与主界面分组选择器圆角保持一致，同时显式保留 `PlainTooltip` 的 `shapes.extraSmall` 圆角。
- **参考网格（`CatEditorGridLine` / `CatEditorGridPoint`）**：默认颜色 `MaterialTheme.colorScheme.tertiary`，默认划分 `28` 格；网格线基础宽度 `1.dp`，每 `5` 格加粗为 `1.5×`；点阵半径 `1.25.dp`。
- **缩放反馈（`CatEditorZoomIndicator.kt`）**：
  - 触觉反馈（`ZoomHapticFeedback`）：缩放变化超过 `0.1f` 且间隔 `>= 80ms` 时触发 `HapticFeedbackType.SegmentFrequentTick`。
  - 数值气泡（`ZoomValuePopup`）：`CircleShape`、`surfaceColorAtElevation(4.dp)`、`labelMedium`、`padding(12.dp)`、`minWidth = 30.dp`，停留 `1s` 后以 `500ms` 淡入淡出。
- **外观与配色一致性**：
  - 猫的 27 槽颜色生成必须与四端彩蛋（`Nougat`、`R`、`S`、`Tiramisu`）的 AOSP `Cat` 构造函数保持完全一致的随机序列与色表；`CatPartColors.colors()` 必须保留隐藏的 `back` 抽取步骤以防止种子映射漂移。
  - 画廊（`CatGalleryScreen`）同时展示可删除的收藏记录（`remember_cats`，保存完整颜色数组）与四个只读 `*_mPrefs` 来源，统一复用 `CatPainter` 渲染。

---

## 11. 评审检查清单

改动界面后，可对照以下条目自查：

1. 颜色均取自 `MaterialTheme.colorScheme`，在浅色、深色、AMOLED 纯黑与自定义种子色下可读性正常。
2. 顶栏、底部悬浮栏与毛玻璃状态复用 `HazeScaffold` / `HazeAppBar` / `HazeFloatingSurface`。
3. 列表与设置页已适配 `COMPACT` / `MEDIUM` / `EXPANDED` 窗口宽度与系统栏/刘海/输入法 Insets。
4. 卡片水波纹被 `clip(shape)` 正确约束在圆角内；未修改 `IconShapePrefUtil.shapeSpecs` 中间项顺序。
5. 新增图标使用 Compose Material `Icons` 或 `:core:icons`；新增文案已按规范补齐多语言并无多余空行。
