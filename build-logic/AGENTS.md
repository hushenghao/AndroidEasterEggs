# Build Logic, Conventions & Dependencies

Path: `build-logic/convention/`

Do not introduce new build convention plugins without updating this document.

## Plugin Inheritance Hierarchy

```
easter.eggs.basic.library     →  :jvm-basic (api)
 ├─ easter.eggs.library       →  :core:basic (implementation) + Hilt + lintBaseline
 │    └─ easter.eggs.compose.library  →  all of above + Compose BOM/Foundation/UI
 └─ easter.eggs.app           →  all library + Compose + signing + packaging
```

| Plugin ID | Module Type | Hilt | Compose | Lint Baseline | Used By |
|-----------|-------------|------|---------|---------------|---------|
| `easter.eggs.basic.library` | LIBRARY | No | No | No | `:core:analog-clock`, `:core:basic`, `:core:provider`, `:core:system-colors` |
| `easter.eggs.library` | LIBRARY | Yes | No | Yes | Older `:eggs:*` (Gingerbread–Tiramisu), `:eggs:RocketLauncher`, `:core:custom-tab-browser`, `:core:resources`, `:core:shortcut`, `:core:egg-stats` |
| `easter.eggs.compose.library` | LIBRARY | Yes | Yes | Yes | All `:core:*` except the 4 basic-library modules above, `:feature:*`, newer `:eggs:*` (UpsideDownCake+) |
| `easter.eggs.app` | APP | Yes | Yes | No | `:app` only |
| `easter.eggs.benchmark` | TEST | No | No | No | `:baselineprofile` only |

`easter.eggs.benchmark` stands outside the stack above (`com.android.test` with shared SDK
constants and `minSdk = 28`, injecting none of the shared dependencies below).

Auto-injected dependencies (do not re-declare per module):
- APP and LIBRARY modules → `:core:basic` (`implementation`)
- BASIC modules → `:jvm-basic` (`api`)
- Hilt-enabled → Hilt runtime + compiler (`ksp`)
- Compose-enabled → Compose BOM + `foundation` + `ui`
- All APP/LIBRARY/BASIC modules → `isCoreLibraryDesugaringEnabled = true` +
  `desugar_jdk_libs` in `AbsConfigurablePlugin` (so `java.time` works below API 26)
- Lint-baseline-enabled → `<module>/lint-baseline.xml` configured as the module's baseline

## Key Files & Custom Gradle Tasks

| File | Purpose |
|------|---------|
| `src/main/kotlin/Versions.kt` | `compileSdk`, `minSdk`, `targetSdk`, Java version constants |
| `src/main/kotlin/com/dede/android_eggs/plugins/AbsConfigurablePlugin.kt` | Base plugin class for all convention plugins |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsApp.kt` | App plugin: signing, build types, packaging, `AndroidNext` conditional |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsLibrary.kt` | Non-Compose library plugin |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsComposeLibrary.kt` | Compose library plugin |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsBasicLibrary.kt` | Basic library plugin |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsBenchmark.kt` | Standalone test-module plugin for `:baselineprofile` |
| `src/main/kotlin/com/dede/android_eggs/dls/Dls.kt` | DSL extensions: `loadProperties()`, `libs`, `marketImplementation()`, `android<>` accessor |
| `src/main/kotlin/com/dede/android_eggs/tasks/UpdateChangelogsTask.kt` | Runs `script/changelogs/changelogs.py` (`updateChangelogs` task) |
| `src/main/kotlin/com/dede/android_eggs/tasks/UpdateModularizationGraphTask.kt` | Generates Mermaid modularization graph in `BUILD.md` (`updateModularizationGraph` task; requires `-Dorg.gradle.isolated-projects=false`) |

## Build System & Gradle Properties

- Root `build.gradle.kts` declares top-level plugin aliases with `apply false` — these lines
  also put AGP/KGP on `build-logic`'s runtime classpath (`compileOnly` dependencies).
- `settings.gradle.kts` registers all modules and `build-logic`.
- `gradle/libs.versions.toml` is the single source of truth for dependency and plugin versions.

| Property (`gradle.properties`) | Default | Purpose |
|--------------------------------|---------|---------|
| `eggs.androidNext.enable` | `true` | Gates `:app`'s dependency on `:eggs:AndroidNext` |
| `eggs.baselineProfile.connected` | `false` | Runs `:baselineprofile` on the attached device instead of the managed device |
| `org.gradle.parallel` | `true` | Parallel project execution |
| `org.gradle.configuration-cache` | `true` | Configuration cache |
| `org.gradle.configuration-cache.parallel` | `true` | Parallel configuration cache store/load |
| `org.gradle.caching` | `true` | Build cache for task output reuse |
| `org.gradle.tooling.parallel` | `true` | Parallel Tooling API model building (IDE sync) |
| `org.gradle.isolated-projects` | `true` | Gradle Isolated Projects (parallel/incremental project configuration) |
| `kotlin.code.style` | `official` | Kotlin coding style |

## Lint Configuration

- `NewApi` and `InlinedApi` are treated as **fatal**. Core library desugaring makes lint
  accept desugared APIs such as `java.time` against `NewApi`.
- Modules with `easter.eggs.library` or `easter.eggs.compose.library` point lint at
  `<module>/lint-baseline.xml`, though not every module has committed one (modules without
  a committed file include most `:core:*` modules except `:core:activity-actions`,
  `:core:egg-stats`, `:core:shortcut`, `:core:theme`, plus `:eggs:AndroidNext`,
  `:eggs:CinnamonBun`, `:feature:analog-clock-widget`, `:feature:libraries-info`).
- Running `:module:lintDebug` on a module **without** `lint-baseline.xml` makes AGP create
  a baseline and fail once (pre-existing state, not a regression).
- Commit a baseline that pins intentionally deferred issues (or an empty anchor like
  `:feature:crash`); put false positives in `lint { disable += ... }` (see `:core:basic`
  and `:feature:crash` for `EnsureInitializerMetadata`).

## Dependency Management

- Add new versions/libraries to `gradle/libs.versions.toml` first and reference via `libs.*`.
- **Room 3**: uses the `androidx.room3` group, `androidx.room3` Gradle plugin, and
  `sqlite-framework` driver (not bundled SQLite). Consumers: `:feature:cat-editor` and
  `:core:egg-stats`.
- **Flavor-specific dependencies**: use `marketImplementation(libs....)` (equivalent to
  `add("marketImplementation", ...)`).
- **Module order in `app/build.gradle.kts`**: `:core:*` first, then `:feature:*`, then
  `:eggs:*`.
