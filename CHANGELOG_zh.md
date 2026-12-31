# 更新日志

### v5.8.3 (2026-12-31)

- 为 Android 10 添加 Material You 配色并修复关闭开关仍跟随系统配色 [#861](https://github.com/hushenghao/AndroidEasterEggs/issues/861)
- 为 Android 11-13 猫咪控件饮水碗添加点击随机水位 [#1066](https://github.com/hushenghao/AndroidEasterEggs/issues/1066)
- 未上线彩蛋添加“暂不可玩”标签，优化 Android 18 时间线弹窗 [#1068](https://github.com/hushenghao/AndroidEasterEggs/issues/1068)
- 猫咪编辑器与图鉴新增统一分享面板，支持网页链接、社区发帖、内联 SVG 与打印
- 修复 Android 7.1 及以下无夏令时切换时区的崩溃 [#1067](https://github.com/hushenghao/AndroidEasterEggs/issues/1067)
- 修复猫咪编辑器取消收藏失败，优化颜色解析容错与增量撤销记录

### v5.8.2 (2026-12-11)

- 为 Android 9 画板彩蛋添加随划动速度变化粗细的笔画与笔锋效果
- 修复 Android 9 画板彩蛋笔画过细或过粗，以及初始笔刷与笔刷按钮不一致的问题

### v5.8.1 (2026-12-11)

- 为 FOSS 检查更新弹窗添加轻量化 Markdown 渲染支持
- 优化 Android 18 时间线弹窗，新增轨道动效、点击节点查看阶段说明、版本状态标签及横屏适配
- 修复 FOSS 检查更新弹窗长日志无法垂直滚动的问题并限制最大高度
- FOSS 更新下载链接改为使用系统浏览器打开
- 修复 Android 18 时间线弹窗中 Logo 边缘被裁切的问题

### v5.8.0 (2026-12-08)

- 添加 Android 18 (Daifuku) 时间线
- 添加自定义彩蛋，支持图标、动效与背景样式 [#1012](https://github.com/hushenghao/AndroidEasterEggs/issues/1012)
- 猫咪编辑器新增图鉴，支持搜索 Neko 与收藏猫咪 [#1057](https://github.com/hushenghao/AndroidEasterEggs/issues/1057)
- 为 Jelly Bean 彩蛋添加 Material You 配色
- 颜色选择器支持输入 HEX 颜色值 [#1053](https://github.com/hushenghao/AndroidEasterEggs/issues/1053)
- 修复彩蛋颜色未跟随应用颜色来源的问题
- 修复预览版与 Beta 版彩蛋缺失发布日期的问题
- 修复快照视图小尺寸下失真与重叠的问题
- 主题色选择器改为仅选色相
- 优化隐私政策同意流程与权限管理 [#1058](https://github.com/hushenghao/AndroidEasterEggs/issues/1058)

### v5.7.0 (2026-11-24)

- 添加 Android App Functions 支持(Android 16+)
- 添加 GitHub Pages
- 添加彩蛋游玩统计
- 添加高亮彩蛋数量滑块
- 首页彩蛋卡片添加柔和的 Logo 背景
- 优化应用启动速度（基线配置文件）
- 修复 QPR 版本 API 级别区间显示（如 36–36.1），支持 Android 17.2
- 时钟与日期处理迁移到 java.time（核心库脱糖）
- 补全所有语言的翻译
- 升级项目依赖项

### v5.6.0 (2026-10-20)

- 数据备份与恢复添加「恢复默认设置」选项
- 首页设置抽屉大屏适配
- 快照预览使用全屏模糊背景
- 首页搜索栏添加语音搜索
- 搜索彩蛋支持乱序关键词
- 优化 Play 商店评价弹窗的弹出时机
- F-Droid 版新增 GitHub Star 引导弹窗
- 修复预览版彩蛋 API 级别显示错误问题
- 升级最小支持版本到 Android 7.0
- 颜色选择器换用方形色域并添加预设色卡
- 升级项目依赖项

### v5.5.0 (2026-09-08)

- 获取壁纸颜色用于不支持动态取色的设备
- 首页设置抽屉大屏适配
- Cat Editor 添加打印功能
- 修复 Cat Editor 收藏记录崩溃问题 [#688](https://github.com/hushenghao/AndroidEasterEggs/issues/688)
- Android 17 Landroid 同步上游 AOSP 文案词库
- Android 12下使用静态的splash图标来避免动画卡顿
- 同步应用内夜间模式到系统，Android 12+ 的splash背景跟随主题设置
- 代码清理和重构

### v5.4.0 (2026-08-04)

- Cat Editor 添加阴影/发光效果
- Base 彩蛋支持添加快捷方式
- Neko controls widget 使用系统颜色
- 更新 图片形状 排序
- 合并实验性通道和 Beta 通道，移除实验性版本入口
- 移除版本更新检查按钮的缩放动画
- 代码清理和重构

### v5.3.0 (2026-07-15)

- 新增自定义种子主题色生成
- 添加更多启动动画
- 新增数据备份与恢复功能
- 修复 landroid 自动驾驶退出后视角缩放未恢复的问题 [#913](https://github.com/hushenghao/AndroidEasterEggs/issues/913)

### v5.2.0 (2026-07-01)

- 添加 Android base 版本彩蛋 [#879](https://github.com/hushenghao/AndroidEasterEggs/issues/879)
- 修复 MIUI 黑色主题 [#898](https://github.com/hushenghao/AndroidEasterEggs/issues/898) [#899](https://github.com/hushenghao/AndroidEasterEggs/issues/899)
- 修复已知问题

### v5.1.0 (2026-06-26)

- 修复 Android 17 "In Space" 通知在退出游戏后不消失的问题 [#883](https://github.com/hushenghao/AndroidEasterEggs/issues/883)
- 修复已知问题

### v5.0.0 (2026-06-17)

- 同步 Android 17 彩蛋 [#791](https://github.com/hushenghao/AndroidEasterEggs/issues/791)
- 修复已知问题

### v4.5.1 (2026-05-07)

- 新增应用图标切换功能 [#828](https://github.com/hushenghao/AndroidEasterEggs/issues/828)
- 新增模拟时钟小部件表盘样式选择
- Neko controls 小部件添加日间模式
- 更新应用图标 [#826](https://github.com/hushenghao/AndroidEasterEggs/issues/826)
- 更新启动动画图标
- Android 16 Landroid 新增通知进度实时更新 [#829](https://github.com/hushenghao/AndroidEasterEggs/issues/829)
- 修复已知问题

### v4.5.0 (2026-04-20)

- 新增 Android 17 Platlogo (反编译版本) 🎉🎉🎉[#822](https://github.com/hushenghao/AndroidEasterEggs/issues/822)
- 新增 Neko Controls 小组件 [#804](https://github.com/hushenghao/AndroidEasterEggs/issues/804)
- 新增 Android T beta 版彩蛋 [#805](https://github.com/hushenghao/AndroidEasterEggs/issues/805)
- 新增 Android M 预览版彩蛋 [#790](https://github.com/hushenghao/AndroidEasterEggs/issues/790)
- 新增 Android N 预览版彩蛋 [#809](https://github.com/hushenghao/AndroidEasterEggs/issues/809)
- 新增 Android K 预览版彩蛋 [#801](https://github.com/hushenghao/AndroidEasterEggs/issues/801)
- 新增保加利亚语翻译 [#814](https://github.com/hushenghao/AndroidEasterEggs/issues/814)
- 模拟时钟小部件支持配置项
- Easter Egg 条目添加侧滑引导
- Cat Editor 添加缩放反馈
- 修复搜索栏软件键盘不自动显示
- 修复检查更新网络错误崩溃 [#797](https://github.com/hushenghao/AndroidEasterEggs/issues/797)
- 修复已知问题

### v4.4.4 (2026-03-24)

- 新增更多图标形状
- 新增 Android ICS 预览版彩蛋
- 新增 Android Honeycomb 新的 Platlogo
- 新增小部件显示
- 修复已知问题
- 升级项目依赖项
- 更新翻译

### v4.4.3 (2026-03-09)

- 新增 Android 17 预览
- 修复已知问题
- 升级项目依赖项
- 更新翻译

### v4.4.2 (2026-02-24)

- 修复 Quares 资源找不到异常
- 优化 Cat 随机数生成算法
- 升级项目依赖项
- 修复已知问题
- 更新翻译

### v4.4.1 (2026-02-06)

- 迁移到 Navigation3
- 修复黑色模式重启后失效 [#739](https://github.com/hushenghao/AndroidEasterEggs/issues/739)
- 更新翻译
- 升级项目依赖项

### v4.4.0 (2026-02-06)

- 新增 Android L 预览版彩蛋 [#714](https://github.com/hushenghao/AndroidEasterEggs/issues/714)
- 新增 Platlogo 快照预览
- 新增 App 更新检查
- 新增 图标形状
- 时间线添加 Android logo
- 优化 Cat Editor 选项面板
- 修复时间线列表滚动手势冲突 [#654](https://github.com/hushenghao/AndroidEasterEggs/issues/654)
- 升级最小支持版本到 Android 6.0
- 更新翻译
- 升级项目依赖项

### v4.3.1 (2025-12-01)

- Cat Editor 添加侧边栏
- 删除依赖 FreeReflection
- 修复 Cat Editor 数据库错误 [#688](https://github.com/hushenghao/AndroidEasterEggs/issues/688)
- 更新翻译

### v4.3.0 (2025-11-28)

- 新增 Android 2.2 无彩蛋提示
- 新增 Cat Editor 镜像模式，添加缩放控制
- 更新翻译
- 升级项目依赖项

### v4.2.0 (2025-08-25)

- 使用 Composable 波浪线
- 修复 Landroid
  着陆时进入行星内部 [#640](https://github.com/hushenghao/AndroidEasterEggs/issues/640)
- 修复 Android 16 Landroid 状态栏颜色
- 修复 Rocket Launcher 缩放进入动画
- 移除 Telegram 群聊入口
- 升级项目依赖项

### v4.1.0 (2025-07-07)

- SplashScreen 支持 Android 12 以下系统
- 修复 Android Q
  彩蛋文字“1”旋转动画 [#587](https://github.com/hushenghao/AndroidEasterEggs/issues/587)
- 修复 Android 16 彩蛋在 Android 8.1
  系统获取甜点代码崩溃 [#597](https://github.com/hushenghao/AndroidEasterEggs/issues/597)

### v4.0.0 (2025-06-19)

- 新增 Android 16 Easter Egg 🎉🎉🎉
- 新增 Cat Editor 种子输入 [#545](https://github.com/hushenghao/AndroidEasterEggs/issues/545)
- 新增 Cat Editor svg 导出
- 新增 Cat Editor 收藏功能
- 新增孟加拉语翻译，感谢 [@ChildishRifty7](https://github.com/childishrifty7) 的贡献
- Rocket Launcher 添加图标集选择 [#554](https://github.com/hushenghao/AndroidEasterEggs/issues/554)
- 添加 Cat Editor, Rocket Launcher
  快捷方式 [#550](https://github.com/hushenghao/AndroidEasterEggs/issues/550)
- Cat Editor 底部菜单栏优化
- Cat Editor
  问题修复 [#522](https://github.com/hushenghao/AndroidEasterEggs/issues/522) [#37138664](https://issuetracker.google.com/issues/37138664)
- 修复 NekoLand 安全区域 [#566](https://github.com/hushenghao/AndroidEasterEggs/issues/566)
- 升级项目依赖项

### v3.4.0 (2025-04-23)

- 添加 Cat Editor 🎉🎉🎉
- 更新 Android 12，13 模拟时钟 时钟实现
- 彩蛋相关页面开启了 EdgeToEdge 模式
- 项目导航图迁移
- 修复 Android 15 Landroid
  不全屏显示 [#505](https://github.com/hushenghao/AndroidEasterEggs/issues/505)
- 修复 Platlogo 壁纸主题关闭动画
- 升级项目依赖项
- 修复已知问题

### v3.3.0 (2024-12-20)

- 添加 Rocket Launcher 彩蛋 [#286](https://github.com/hushenghao/AndroidEasterEggs/issues/286)
- 优化设置主题逻辑
- 优化 APK 文件大小
- 项目模块化
- 升级项目依赖项

### v3.2.0 (2024-12-03)

- 添加 Android 16 预览
- 添加 ‘Animator 时长缩放’ 检查弹框
- 新的 欢迎弹框 样式
- 更新 App 主题色
- 更新 App 单色图标
- 更新 Android 发布时间线弹框
- 修复 Android U 彩蛋图标
- 项目模块化
- 升级项目依赖项

### v3.1.0 (2024-10-17)

- 添加 Beta 版本渠道
- 修复 Android MLand 安全距离
- 修复 Android M 彩蛋玩家的颜色 [#387](https://github.com/hushenghao/AndroidEasterEggs/issues/387)
- 修复 Android K Dessert Case
  不全屏显示 [#349](https://github.com/hushenghao/AndroidEasterEggs/issues/349)
- 升级项目依赖项

### v3.0.1 (2024-09-26)

- 修复 Android 8.1 系统 Android 15
  彩蛋添加旗帜时崩溃 [#384](https://github.com/hushenghao/AndroidEasterEggs/issues/384)
- 升级项目依赖项

### v3.0.0 (2024-09-18)

- 新增 Android 15 彩蛋 Landroid
- 更新应用图标，使用 Android 15 彩蛋图标
- 更新 Android 14 彩蛋名称
- 更新 EasterEggs
  模拟时钟小部件点击行为 [#348](https://github.com/hushenghao/AndroidEasterEggs/issues/348)
- 更新 SplashScreen 图标
- 修复了时间线缺失 Android JellyBean
- 更新翻译
- 升级项目依赖项

### v2.6.3 (2024-08-09)

- 新增 Android 15 预览彩蛋 (内部调用了 Android 14 彩蛋)
- 新增缅甸语翻译
- 升级项目依赖项

### v2.6.2 (2024-07-22)

- 修复平板大屏设备崩溃 [#349857231](https://issuetracker.google.com/issues/349857231)
- 更新土耳其语翻译

### v2.6.1 (2024-07-17)

- 删除 App 更新检查 [#317](https://github.com/hushenghao/AndroidEasterEggs/issues/317)
- 修复已知问题

### v2.6.0 (2024-07-16)

- 新增 App 更新检查
- 新增 BuildType 气泡显示
- 修复 DateFormatter pattern
- 更新模拟时钟小组件表盘
- 升级项目依赖项

### v2.5.1 (2024-05-27)

- 修复时间线 BottomModalSheet
  崩溃 [#250](https://github.com/hushenghao/AndroidEasterEggs/issues/250)
- 修复 JellyBean 和 IceCreamSandwich
  图像显示密度 [#256](https://github.com/hushenghao/AndroidEasterEggs/issues/256)
- 升级项目依赖项
- 修复其他已知问题

### v2.5.0 (2024-04-30)

- 新增 Github 讨论入口
- 新增 Telegram 群聊入口
- 修复 Android 5 矢量图显示
- 修复设置抽屉安全距离 [#212](https://github.com/hushenghao/AndroidEasterEggs/issues/212)
- 修复按下设置项时的水波纹动画

### v2.4.1 (2024-03-14)

- 新的设置页面样式 🎉
- 等待 Android Vanilla Ice Cream
- 修复设置抽屉宽度 [#211](https://github.com/hushenghao/AndroidEasterEggs/issues/211)

### v2.4.0 (2024-03-14)

- 新的设置页面样式 🎉
- 等待 Android Vanilla Ice Cream
- 新增 Android U 彩蛋 随机显示 Platlogo
- 新增泰米尔语翻译
- 新增罗马尼亚语翻译
- 新增瑞典语翻译
- 统一 PlatLogo 页面主题样式
- 优化了 Android M 彩蛋的性能问题 [#164](https://github.com/hushenghao/AndroidEasterEggs/issues/164)

### v2.3.0 (2024-01-30)

- 新的卡片样式
- 添加保留最近彩蛋任务的开关
- 新增捷克语翻译
- 优化设置选项 [#142](https://github.com/hushenghao/AndroidEasterEggs/issues/142)
- 优化语言选择弹框
- 修复搜索框键盘崩溃 [#135](https://github.com/hushenghao/AndroidEasterEggs/issues/135)
- 修复Neko Cats列表索引越界 [#150](https://github.com/hushenghao/AndroidEasterEggs/issues/150)

### v2.2.2 (2023-12-23)

- 修复引导页布局 [#116](https://github.com/hushenghao/AndroidEasterEggs/issues/116)
- 迁移kapt到KSP
- 修复Android ICS彩蛋异常关闭
- 修复 F-Droid 可重复构建

### v2.2.1 (2023-11-25)

- 修复F-Droid可重复构建
- 修复主题背景色 [#112](https://github.com/hushenghao/AndroidEasterEggs/issues/112)

### v2.2.0 (2023-11-25)

- 新增崩溃上报
- 使用Compose重构
- 新增组件管理设置
- 新增葡萄牙语（巴西）翻译
- 优化彩蛋搜索功能
- 修复已知问题

### v2.1.0 (2023-10-25)

- Android Q 使用内部命名
- 新增日语翻译
- 新增法语翻译
- 新增韩语翻译
- 新增荷兰语翻译
- 新增希腊语翻译
- 新增越南语翻译
- 新增匈牙利语翻译
- 新增芬兰语翻译
- 新增泰语翻译
- 新增挪威语翻译
- 新增菲律宾语翻译
- 新增老挝语翻译
- 修复Android O彩蛋

### v2.0.0 (2023-10-08)

- 新增Android 14彩蛋
- 新增葡萄牙语翻译
- 新增印度尼西亚语翻译
- 新增阿拉伯语翻译
- 新增克罗地亚语翻译
- 新增波兰语翻译
- 新增乌克兰语翻译
- 新增土耳其语翻译
- 修复西班牙语翻译错误问题
- 修复Egg Group图标动效
- 一些功能优化

### v1.9.7 (2023-09-02)

- 新增意大利语翻译
- 新增德语翻译
- 新增西班牙语翻译
- 新增模拟时钟小组件
- 新增欢迎页面
- 新增APP分享功能
- 一些功能优化
- 修复 Android 7.1 矢量图显示

### v1.9.6 (2023-08-05)

- Android 14 新图标
- 新增语言地区切换功能
- 新增俄语翻译
- 新增彩蛋搜索功能
- 新增OLED夜间主题
- 优化Android事件线
- 优化侧滑添加快捷方式功能
- 优化彩蛋任务栈逻辑
- 优化APK文件大小
- 修复Android Q egg 在 Android 5设备的问题

### v1.9.5 (2023-07-13)

- 添加Android 14 Easter Egg (反编译) 🎉
- 添加快捷方式支持到 Android 5.0
- 添加繁体中文
- 优化预测性返回手势动画
- 修复已知问题及优化性能

### v1.9.4 (2023-06-17)

- 新增图标视觉动效 🎉
- 添加Android时间线
- 新增预测性返回手势动画
- 优化折叠屏设备 💻
- 其他功能优化

### v1.9.3 (2023-04-04)

- 全新的UI 🎉
- 增强设置功能
- 优化APK大小
- 其他功能优化

### v1.9.2 (2023-03-07)

- 优化彩蛋图标
- 增强设置功能
- 精简了 T-Rex Run!
- 其他功能优化

### v1.9.1 (2023-03-05)

- 优化彩蛋图标
- 增强设置功能
- 精简了 T-Rex Run!
- 其他功能优化

### v1.9.0 (2023-02-06)

- 修复已知问题
- 上传F-Droid
- 添加 Google Chrome T-Rex Run! in 3D

### v1.8.0 (2022-11-09)

- 配置 fastlane
- 修复已知问题