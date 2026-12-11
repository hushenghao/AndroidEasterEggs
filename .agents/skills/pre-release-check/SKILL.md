---
name: pre-release-check
description: AndroidEasterEggs 发包前检查流程。当用户要求做发包前检查、准备发版、构建 Release 包（foss/market）或评估是否需要更新 Baseline Profile（预热文件）时使用。
---

# 发包前检查流程（Pre-Release Check）

在构建正式包（`fossProductRelease` / `marketProductRelease`）前，按以下顺序执行检查与确认。

## 1. 检查仓库状态与版本信息

1. 运行 `git status` 与 `git log -n 5 --oneline`，确认工作区变更与最近提交。
2. 核对 [app/build.gradle.kts](file:///Users/dede/Workspace/Android/AndroidEasterEggs/app/build.gradle.kts) 中的 `versionCode` 与 `versionName`。
3. 核对 [CHANGELOG.md](file:///Users/dede/Workspace/Android/AndroidEasterEggs/CHANGELOG.md) 与 [CHANGELOG_zh.md](file:///Users/dede/Workspace/Android/AndroidEasterEggs/CHANGELOG_zh.md) 中的版本号、发布日期及条目顺序是否一致。

## 2. 评估是否需要更新预热文件（Baseline Profile）

在正式打包前，检查自上次更新基准配置文件以来的代码变更，由用户决定是否更新：

1. 查看基准配置文件最近更新记录：
   ```sh
   git log -n 3 --oneline -- app/src/main/generated/baselineProfiles/ baselineprofile/
   ```
2. 向用户说明距离上次更新后的主要变更（如 UI 布局、启动路径、依赖或路由改动），让用户评估是否需要更新预热文件。
3. 若用户确认需要更新：
   - **默认使用托管模拟器**（`pixel6Api33`，避免使用真机导致预热文件包含设备内置配置而过大）：
     ```sh
     ./gradlew :app:generateBaselineProfile
     ```
   - 仅在用户明确要求使用已连接设备时，才附加 `-Peggs.baselineProfile.connected=true`。

## 3. 清单权限、单元测试与冒烟测试

1. **Release 清单权限校验**（必须通过）：
   ```sh
   ./gradlew :app:checkReleaseManifestPermissions
   ```
2. **单元测试**（按需运行相关模块，或全量运行并留意无测试类模块的 `failOnNoDiscoveredTests` 告警）：
   ```sh
   ./gradlew testDebugUnitTest
   ```
3. **冒烟测试（SmokeTest）**（验证核心页面、彩蛋入口及 AppFunctions，详见 [SmokeTest.kt](file:///Users/dede/Workspace/Android/AndroidEasterEggs/baselineprofile/src/main/kotlin/com/dede/android_eggs/baselineprofile/SmokeTest.kt)）：
   - 使用托管模拟器 `pixel6Api33` 运行：
     ```sh
     ./gradlew :baselineprofile:pixel6Api33BenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.dede.android_eggs.baselineprofile.SmokeTest
     ```
   - 或在已连接设备上运行：
     ```sh
     ./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.dede.android_eggs.baselineprofile.SmokeTest
     ```

## 4. 构建 Release 渠道包

根据用户需求构建对应渠道的 Release 包（均包含 `lintVital` 与 R8 混淆验证）：

- **FOSS 渠道**：
  ```sh
  ./gradlew :app:assembleFossProductRelease
  ```
- **Market 渠道**：
  ```sh
  ./gradlew :app:assembleMarketProductRelease
  ```

## 5. 汇报结果

向用户汇总以下内容：
- 版本号（`versionName` / `versionCode`）与 Changelog / Fastlane 日志生成状态
- 预热文件是否更新及规则变化（如有）
- 清单权限检查与单元测试结果
- Release APK 构建结果与产物状态
