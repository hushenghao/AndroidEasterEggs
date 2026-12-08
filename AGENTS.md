# AndroidEasterEggs Project Map

This document is for AI coding tools. Use it to locate code, choose the right
module, and run the smallest useful verification command.

## Repository Rules

- Do not revert unrelated working tree changes.
- Prefer focused fixes in the module or method named by the task.
- Use `rg` / `rg --files` for code search.
- For Android changes, verify with the most relevant Gradle module task when possible.
- Every commit must carry a detailed message: a conventional-commit summary line
  (`feat:`, `fix:`, `docs:`, `chore:`, …) followed by a body that explains what
  changed and why, referencing the affected modules or issue numbers when relevant.
  Do not commit with a bare summary line or an empty body.
- Keep `CHANGELOG.md` and `CHANGELOG_zh.md` in the same order, grouped by change type
  (features, fixes, then other changes), and append the related issue/PR Markdown link
  to each entry. See `script/changelogs/README.md` for the full convention.

## Maintenance

- Treat source code and Gradle configuration as the source of truth when this
  document conflicts with the project.
- Update this document whenever modules are added, removed, renamed, or their
  responsibilities change.
- Keep this document focused on stable structure, ownership, search targets, and
  verification commands.
- Do not record temporary implementation details, one-off bug context, or
  volatile internal method behavior here.

## Project Shape

This is a multi-module Android project using Kotlin DSL Gradle files.

- Root project name: `AndroidEasterEggs`
- Main application module: `:app`
- Shared Android/Kotlin modules: `:core:*` (including `:core:basic`, `:core:provider`, `:core:system-colors`), `:jvm-basic`
- Feature modules: `:feature:*`
- Android Easter egg implementation modules: `:eggs:*`
- Build convention plugins: `build-logic`
- Baseline Profile, benchmark and smoke test module: `:baselineprofile`
- Utility script modules and scripts: `:script:*`, `script/`

Primary module registration lives in `settings.gradle.kts`.
Dependency versions and plugin aliases live in `gradle/libs.versions.toml`.

### Plugin Inheritance Hierarchy

Convention plugins build on each other in a tiered stack. Each tier
automatically injects certain dependencies:

```
easter.eggs.basic.library     →  :jvm-basic (api)
 ├─ easter.eggs.library       →  :core:basic (implementation) + Hilt + lintBaseline
 │    └─ easter.eggs.compose.library  →  all of above + Compose BOM/Foundation/UI
 └─ easter.eggs.app           →  all library + Compose + signing + packaging
```

| Plugin ID                      | Module Type | Hilt | Compose | Lint Baseline | Used By |
|-------------------------------|-------------|------|---------|---------------|---------|
| `easter.eggs.basic.library`   | LIBRARY     | No   | No      | No            | `:core:analog-clock`, `:core:basic`, `:core:provider`, `:core:system-colors` |
| `easter.eggs.library`         | LIBRARY     | Yes  | No      | Yes           | Older `:eggs:*` (Gingerbread–Tiramisu), `:eggs:RocketLauncher`, `:core:custom-tab-browser`, `:core:resources`, `:core:shortcut`, `:core:egg-stats` |
| `easter.eggs.compose.library` | LIBRARY     | Yes  | Yes     | Yes           | All `:core:*` except the four basic-library modules above, `:feature:*`, newer `:eggs:*` (UpsideDownCake+) |
| `easter.eggs.app`             | APP         | Yes  | Yes     | No            | `:app` only |
| `easter.eggs.benchmark`       | TEST        | No   | No      | No            | `:baselineprofile` only |

`easter.eggs.benchmark` stands outside the stack above. It is a small standalone plugin (not
an `AbsConfigurablePlugin`) that applies `com.android.test` with the shared SDK constants and
`minSdk = 28`, and injects none of the dependencies listed below.

Auto-injected dependencies (no explicit declaration needed in module build file):
- APP and LIBRARY modules → `:core:basic` (implementation)
- BASIC modules → `:jvm-basic` (api)
- Hilt-enabled → Hilt runtime + compiler (ksp)
- Compose-enabled → Compose BOM + `foundation` + `ui`
- All APP/LIBRARY/BASIC modules → core library desugaring enabled
  (`compileOptions.isCoreLibraryDesugaringEnabled = true`) + `coreLibraryDesugaring`
  (desugar_jdk_libs) so `java.time` works below API 26 — injected in
  `AbsConfigurablePlugin`, do not re-declare per module
- Lint-baseline-enabled → `<module>/lint-baseline.xml` is configured as the module's lint
  baseline. The plugin only points lint at that path; the file itself is per-module state
  and not every module has one — see Lint configuration below.

## Version & Environment Constants

| Constant     | Value  | Defined In                                              |
|-------------|--------|---------------------------------------------------------|
| compileSdk  | 37.2   | `build-logic/convention/src/main/kotlin/Versions.kt`   |
| targetSdk   | 37     | `build-logic/convention/src/main/kotlin/Versions.kt`   |
| minSdk      | 24     | `build-logic/convention/src/main/kotlin/Versions.kt`   |
| buildTools  | 37.0.0 | `build-logic/convention/src/main/kotlin/Versions.kt`   |
| Java        | 17     | `build-logic/convention/src/main/kotlin/Versions.kt`   |
| Kotlin      | 2.5.0  | `gradle/libs.versions.toml`                             |
| AGP         | 9.5.3  | `gradle/libs.versions.toml`                             |
| Hilt        | 2.60.1 | `gradle/libs.versions.toml`                             |
| Compose BOM | 2026.12.00 | `gradle/libs.versions.toml`                         |
| applicationId | `com.dede.android_eggs` | `app/build.gradle.kts`                      |
| versionName | 5.8.0  | `app/build.gradle.kts`                                  |
| versionCode | 84     | `app/build.gradle.kts`                                  |

## Build System

### Build Files

- `build.gradle.kts` — declares the top-level plugin aliases with `apply false`. Those
  lines are not redundant: they are also what puts AGP/KGP on `build-logic`'s runtime
  classpath (the convention plugins compile against them with `compileOnly`).
- `settings.gradle.kts` — includes all Gradle modules and the `build-logic` included build.
- `gradle/libs.versions.toml` — centralized version catalog for dependencies and plugins.
- `gradle.properties` — JVM args, parallel, configuration-cache, `android.useAndroidX=true`,
  `kotlin.code.style=official`, `android.nonTransitiveRClass=true`.

### Key Gradle Properties

| Property                     | Default | Purpose |
|------------------------------|---------|---------|
| `eggs.androidNext.enable`    | `true`  | Gates `:app`'s dependency on `:eggs:AndroidNext` (build-logic `EasterEggsApp.kt`). The module is always listed in `settings.gradle.kts`. |
| `eggs.baselineProfile.connected` | `false` | `:baselineprofile` generates Baseline Profiles on the attached device instead of its managed device (`-Peggs.baselineProfile.connected=true`). |
| `org.gradle.parallel`        | `true`  | Parallel project execution |
| `org.gradle.configuration-cache` | `true` | Enable configuration cache |
| `android.nonTransitiveRClass` | `true` | Non-transitive R class generation |
| `android.nonFinalResIds`     | `true`  | Non-final resource IDs (legacy eggs compatibility) |
| `android.enableR8.fullMode`  | `true`  | R8 full mode for minified builds |
| `kotlin.code.style`          | `official` | Kotlin coding style |

### Product Flavors

Two dimensions: `app` and `track`:

| Flavor   | Dimension | Description |
|----------|-----------|-------------|
| `foss`   | `app`     | FOSS variant |
| `market` | `app`     | Google Play variant (enabled only when track=`product`) |
| `beta`   | `track`   | Beta track, versionNameSuffix=`-beta` |
| `product` | `track`  | Production track |

Market-specific dependencies use the `marketImplementation()` extension function:
```kotlin
marketImplementation(libs.google.play.review)
marketImplementation(libs.google.play.update)
```

Lint configuration:
- `NewApi` and `InlinedApi` are treated as **fatal** (build-breaking). Core library
  desugaring (declared for every module in `AbsConfigurablePlugin`) makes lint accept
  desugared APIs such as `java.time` against `NewApi`.
- Modules using `easter.eggs.library` or `easter.eggs.compose.library` have a lint baseline
  path configured, but only some of them have committed the file (27 of 42 as of
  2026-12-02). The modules without one are the 11 `:core:*` modules other than
  `:core:activity-actions`, `:core:egg-stats`, `:core:shortcut` and `:core:theme`, plus
  `:eggs:AndroidNext`, `:eggs:CinnamonBun`, `:feature:analog-clock-widget` and
  `:feature:libraries-info`. Running `:module:lintDebug` on a module
  **without** the file makes AGP create a baseline and fail once — that is pre-existing state,
  not a regression. A baseline that pins real, intentionally-deferred issues should be
  committed; an empty one may be committed as an anchor so `lintDebug` stops failing once
  (what `:feature:crash` does). False positives belong in a `disable +=` in the module's
  `lint {}` block instead (see `:core:basic` and `:feature:crash` for
  `EnsureInitializerMetadata`).

Common verification commands:

```sh
./gradlew app:compileFossProductDebugKotlin
./gradlew app:assembleFossProductRelease
./gradlew :feature:analog-clock-widget:compileDebugKotlin
./gradlew :feature:neko-controls-widget:compileDebugKotlin
./gradlew :core:local-provider:compileDebugKotlin
./gradlew :baselineprofile:assembleBenchmarkRelease
./gradlew :app:checkReleaseManifestPermissions
```

Prefer the smallest module-specific compile/test command that covers the change.



## Coding Conventions

### Kotlin / Java

- Follow the **Kotlin official code style** (`kotlin.code.style=official` in `gradle.properties`).
- **4-space indentation.**
- **UTF-8** source files.
- **K&R bracing** (opening brace on same line as `if`, `for`, `while`, etc.).
- **Braces always required** after `if`, `for`, `while` — never omit single-statement braces.
- **One statement per line.**
- **Avoid non-local returns inside scope functions** (e.g. `foo()?.let { return it }`): returning from the enclosing function inside a lambda hurts readability; prefer an explicit `if` guard (`val value = foo(); if (value != null) { return value }`) or an Elvis expression (`return foo() ?: fallback`).
- **Import order**: static imports first, then non-static grouped by package prefix:
  `android`, `androidx`, `com`, `junit`, `net`, `org`, `java`, `javax`, all others.
  (Tools → Code Style → Java/Kotlin → Imports in Android Studio.)
- **No `.editorconfig`** exists; use IntelliJ's per-project settings in `.idea/codeStyles/`.
- **No ktlint / detekt / spotless** configured; rely on IDE formatting (Ctrl+Alt+L) and lint baselines.

### Resources

- Resource files: **UTF-8**, XML well-formed.
- Prefer Compose Material `Icons` (or `:core:icons` `ImageVector` assets) for UI icons; avoid adding new XML vector drawables unless required by non-Compose Views, RemoteViews, or AOSP-derived eggs.
- Egg modules use **resource prefixes** to avoid cross-module collisions
  (see Easter Egg Modules table below).
- Widget XML (RemoteViews) must use concrete resource values, not Compose theme
  references.
- Localized strings go in `core/resources` unless feature-specific.
- When adding a new string, also add AI translations to every `core/resources`
  locale directory, **except Latin** (`values-la-rLA`). Escape AAPT/XML special
  characters in the translated text: apostrophes as `\'` (e.g. French
  `l\'écran`), `&` as `&amp;`, and `<` as `&lt;`.
- Insert each new translation at the **same position** as in the source file
  (after the same preceding key) and do **not** add blank lines or group
  separators to `values-*` files. Crowdin exports Android XML in source order
  and strips blank lines, so appending entries to the end of a locale file or
  grouping them with blank lines makes the next sync reorder or delete lines
  and open a formatting-only pull request. Grouping blank lines belong to the
  source `values/` file only. The rule applies to every source in `crowdin.yml`
  (`core/resources` `strings.xml` and `languages.xml`, `eggs/AndroidNext`,
  `eggs/RocketLauncher`, `feature/analog-clock-widget`); Latin is exempt.

### Documentation & Comments

- Write comments in **English**.
- Do not commit secrets, keys, or tokens.
- Do not add comments unless they convey non-obvious intent.

### AOSP-derived Code

- Preserve original package structure and behavior.
- Only modify when necessary for compatibility (minSdk, API changes).

## App Module

Path: `app/`

### Purpose

- Android application entry point.
- Wires together core modules, feature modules, and all `eggs` modules.
- Defines application id `com.dede.android_eggs`.

### Module Dependency List

`app/build.gradle.kts` lists every `:core:*`, `:feature:*` and `:eggs:*` module, with
three exceptions:

- `:core:basic` — injected into every APP/LIBRARY module by the convention plugins.
- `:core:analog-clock` — reached transitively via `:eggs:S` and `:eggs:Tiramisu`.
- `:eggs:AndroidNext` — added by build-logic only when `eggs.androidNext.enable=true`.

`:baselineprofile` is wired in through `baselineProfile(project(":baselineprofile"))`, not
`implementation`.

### Flavor-specific Source Sets

| Source Set           | Purpose |
|---------------------|---------|
| `app/src/main/`     | Shared app code |
| `app/src/foss/`     | FOSS variant overrides |
| `app/src/market/`   | Market variant overrides (Play Review/Update APIs) |
| `app/src/debug/`    | Debug-only code (LeakCanary, Compose tooling) |
| `app/src/androidTest/` | Instrumentation tests |

### Important Paths

- `app/src/main/AndroidManifest.xml` — activities, launcher icon activity-aliases (`Android15/16/17IconAlias`), providers, receivers.
- `app/src/main/java/com/dede/android_eggs/EasterEggsApp.kt` — `Application` / Hilt entry point.
- `app/src/main/java/com/dede/android_eggs/views/main/` — main app navigation and home flow.
  - `EasterEggsActivity.kt` — the single launcher activity (splash activities live beside it).
  - `EasterEggsNavHost.kt` — top-level NavHost wiring.
  - `compose/` — home screen composables (`EasterEggScreen.kt` and its `EggScreenScaffold*`
    branches, `EasterEggList.kt`, `EasterEggItems.kt`, `MainTitleBar.kt`, `BottomSearchBar.kt`).
- `app/src/main/java/com/dede/android_eggs/views/settings/` — settings screen and preferences UI.
  - `SettingsScreen.kt` — settings screen entry.
  - `compose/prefs/` — one preference composable per setting (`AppIconPref.kt`, `IconShapePref.kt`, `DataBackupPref.kt`, …).
  - `backup/` — `DataBackupManager.kt`, `DefaultSettings.kt`.
- `app/src/main/java/com/dede/android_eggs/appfunctions/` — AppFunctions service
  (`EasterEggAppFunctionService.kt`), serializable request/response types, and the id/API-level
  egg lookup.
- `app/src/main/res/xml/app_metadata.xml` — app-level instructions for AppFunctions agents.
- `app/src/main/res/` — app resources, launcher icons (`mipmap-*`).
- `app/proguard-rules.pro` — release ProGuard/R8 rules.
- `app/manifest-permissions-allowlist.txt` — merged release manifest permission and `<queries>` allowlist checked by `:app:checkReleaseManifestPermissions`.
- `app/src/main/generated/baselineProfiles/` — the committed Baseline and Startup Profile
  rules, written by `:app:generateBaselineProfile`; do not edit them by hand.

## Core Modules

Path group: `core/`

All core modules use `easter.eggs.compose.library` except where noted.

| Module                            | Plugin                   | Namespace                                           | Purpose |
|-----------------------------------|--------------------------|-----------------------------------------------------|---------|
| `:core:activity-actions`          | compose.library          | `com.dede.android_eggs.activity_actions`            | Action definitions, launch helpers, and `RequestPermissionActivity` for Easter egg activities. Depends on ~12 `:eggs:*` modules. |
| `:core:alterable-adaptive-icon`   | compose.library          | `com.dede.android_eggs.alterable_adaptive_icon`     | Adaptive launcher icon switching with Compose UI preview. |
| `:core:color-picker`              | compose.library          | `com.dede.android_eggs.color_picker`                | Compose color picker: `ColorPickerDialog`, the square SV palette, linear/vertical gradient sliders, preset swatches, inline editable hex input, `Checkerboard` and `ColorPickerUtilities`. |
| `:core:composable`                | compose.library          | `com.dede.android_eggs.composable`                  | Shared Compose UI utilities, reusable composables (including `PermissionRequester`), and `egg_stage` (`EggLogoStage`, `EggRevealEffect`, `EggBackgroundMode`, `EggImageCropMode`) shared by `:eggs:Base` and `:feature:my-eggs`. |
| `:core:custom-tab-browser`        | library (non-Compose)    | `com.dede.android_eggs.browser`                     | AndroidX Custom Tabs browser integration. Keep this module browser-focused; do not add Compose UI here. |
| `:core:egg-stats`                 | library (non-Compose)    | `com.dede.android_eggs.egg_stats`                   | Easter egg play history in a Room 3 database (`egg_stats.db`). One `egg_play_events` row per launch stores the egg's stable string id (`egg_key`), timestamp and launch source; first opened, last played and play count are aggregated by SQL rather than persisted separately. `egg_key` is the stats identity, equal to `EasterEgg.id` / `AndroidVersion.id` and matching `EasterEgg.equals/hashCode` and `lazyItemKey`; do not switch it back to a public/range api level and do not add a separate eggs table. `Migration(1, 2)` backfills `egg_key` from the v1 `api_level_first` column by matching `AndroidVersion.fullApiLevel` (unmapped rows keep a `legacy_<first>_<last>` key) so beta installs upgrade without losing data. |
| `:core:icon-shape`                | compose.library          | `com.dede.android_eggs.icon_shape`                  | Launcher-icon masking shapes: `ShapeSpec` / `shapeSpecs`, the system icon mask (`SystemIconMaskUtil`) and path/polygon shape helpers. Reads `AppSettings.iconShape` via `:core:settings-state`, so icon renderers depend on this instead of on the settings UI kit. |
| `:core:icons`                     | compose.library          | `com.dede.android_eggs.ui.composes.icons`           | Compose Material icon assets and wrappers. Output target of `:script:compose-material-icons-generator` — keep hand-written or business code out of it. |
| `:core:local-provider`            | compose.library          | `com.dede.android_eggs.local_provider`              | CompositionLocal providers and URI handling (when Compose-dependent). |
| `:core:navigation`                | compose.library          | `com.dede.android_eggs.navigation`                  | Navigation3 route definitions and contracts. Uses `kotlinx.serialization`. |
| `:core:resources`                 | library (non-Compose)    | `com.dede.android_eggs.resources`                   | Shared strings, drawables, XML resources, localized values. |
| `:core:settings-state`            | compose.library          | `com.dede.android_eggs.settings_state`              | Reactive Compose state (`ProvideAppSettingsState`, read-only `rememberPrefValue`, and `rememberPrefIntState` / `rememberPrefBoolState` / `rememberPrefColorState`) over `PrefKey` / `AppSettingsStore` (`PrefMutableState`). `ProvideAppSettingsState` (mounted in `EasterEggsTheme`) holds a single shared `AppSettingsSnapshot` subscription from which readers derive per-key values via `derivedStateOf`. Has no dependencies on other `:core:*` modules except `:core:basic`, so `:core:icon-shape`, `:core:theme` and `:app` can share it without pulling in `:core:settings-ui`. |
| `:core:settings-ui`               | compose.library          | `com.dede.android_eggs.settings_ui`                 | Settings **UI** kit: the `SettingPref` / `SwitchPref` / `ExpandOptionsPref` composables and app-widget pin / preview helpers. Preference **storage** lives in `:core:basic` (`com.dede.android_eggs.preferences`), Compose preference state in `:core:settings-state`, and icon masking shapes in `:core:icon-shape` — do not move keys, defaults, state bridges or shape geometry here. |
| `:core:shortcut`                  | library (non-Compose)    | `com.dede.android_eggs.shortcut`                    | Launcher shortcut and app-icon shortcut support. |
| `:core:system-colors`             | basic.library (non-Compose) | `com.dede.android_eggs.system_colors`            | Wallpaper-seeded dynamic system colors: startup color extraction engine (App Startup, API 27–30), tonal palette cache, bundled static palette resources (`values`/`values-v31`), API 30+ `ResourcesLoader` runtime overlay (`SystemColorResourcesOverlay` + `ColorResourcesTableCreator`) so `@color/system_*` XML drawables/icons follow custom/wallpaper palettes, and the `SystemColors` helper (`getColor` / `getSurfaceContainerColor` / `createDrawable` / `loadTintedDrawable`). The resolver follows the app color source (`AppSettings.colorSource`): custom/brand seeds generate the palettes from materialkolor's TonalSpot scheme (the same spec as the Compose theme), the dynamic source keeps the framework colors on API 31+ and the wallpaper seed on 27–30. `SystemColors` falls back to manual `LayerDrawable` / drawable tinting only on API 24–29. Eggs using the system colors declare `implementation(project(":core:system-colors"))` explicitly, both for drawables referencing `@color/system_*` and for Java callers of `SystemColors` (eggs/S, eggs/Tiramisu, eggs/JellyBean, analog-clock-widget, core/custom-tab-browser, core/theme, app). |
| `:core:analog-clock`              | basic.library (non-Compose) | `com.dede.android_eggs.analog_clock`             | `AnalogClock` view using `@color/system_*` XML drawables (resolved via `ResourcesLoader` on API 30+, with `getSystemColor` manual tint fallback on API 24–29). Consumers: eggs/S, eggs/Tiramisu PlatLogo activities. |
| `:core:provider`                  | basic.library (non-Compose) | `com.dede.basic.provider`                        | Easter egg provider contracts (`EasterEggProvider`, `EggPrivacySpec`, `ComponentProvider`, `SnapshotProvider`, `TimelineEvent`). Package/namespace kept as `com.dede.basic.provider`. Exposed to consumers via `:core:basic` `api` dependency. |
| `:core:theme`                     | compose.library          | `com.dede.android_eggs.views.theme`                 | Material 3 theme, colors, typography, theme resources, plus the night-mode and color-source preference accessors in `views.theme.settings`. |

### Dependency Rules for Core

- **Do not** add circular dependencies between core modules.
- **Do not** put a package in two modules. A shared package makes a class's owner
  invisible to the reader: `app`'s `ThemePref.kt` and `:core:theme`'s `ThemePrefUtil`
  used to share `com.dede.android_eggs.views.settings.compose.prefs`, which let the
  former reference the latter with no import at all. Core-module code packages are
  named after the module (`com.dede.android_eggs.settings_ui`, `...icon_shape`,
  `...views.theme`). `com.dede.android_eggs.util` is the known remaining exception —
  six modules still share it (`:app`, `:core:basic`, `:core:activity-actions`,
  `:core:composable`, `:core:custom-tab-browser`, `:core:theme`), including a `Utils.kt`
  in two of them.
- **`custom-tab-browser`** is the only non-Compose core module with browser responsibility.
  Do not add Compose UI dependents to it.
- **`local-provider`** owns Compose provider logic and URI handling that needs Compose.
- **`settings-ui`** owns the settings screen widget kit, not preference storage. Persisted
  keys, defaults and `PrefKey` live in `:core:basic`
  (`core/basic/src/main/java/com/dede/android_eggs/preferences/`).
- **`icon-shape`** owns icon masking shapes. Its `shapeSpecs` list is **append-only**: the
  selected shape is stored as an index into it (`pref_key_override_icon_shape`), so
  inserting a shape in the middle renumbers every later entry and silently changes the
  shape of existing installs. Both `IconShapePrefUtil.getIconShape()` and `IconShapePref`
  read/write `AppSettings.iconShape` directly via `rememberPrefIntState` in `:core:settings-state`.
- **`resources`** owns shared non-code Android resources; avoid putting strings here
  that should be feature-local.

## Feature Modules

Path group: `feature/`

All feature modules use `easter.eggs.compose.library`.

| Module                        | Namespace                                          | Key Dependencies         | Purpose |
|-------------------------------|---------------------------------------------------|--------------------------|---------|
| `:feature:analog-clock-widget` | `com.dede.android_eggs.views.widget`              | DataStore                | Analog clock app widget, widget configuration activity, XML metadata, preview resources. |
| `:feature:cat-editor`          | `com.dede.android_eggs.cat_editor`                | Room, Navigation3, Capturable | Neko cat editor UI with local Room database, plus unified Cat Gallery (`gallery/`) combining editor favorites and read-only Neko egg collections. Seed→appearance generation must stay aligned with the AOSP Neko `Cat` implementations; the contract lives in `feature/cat-editor/README.md`. Schemas exported to `feature/cat-editor/schemas/`. |
| `:feature:crash`               | `com.dede.android_eggs.crash`                     | Curtains, Startup        | Crash test / display feature. Initialized at app startup. |
| `:feature:libraries-info`      | `com.dede.android_eggs.libraries_info`            | AboutLibraries compose-m3 | Open source libraries information UI, external link handling. |
| `:feature:my-eggs`             | `com.dede.android_eggs.my_eggs`                   | DataStore, ExifInterface, Navigation3 | User-created custom Easter egg editor, settings-drawer card list (`MyEggsPref` via `MyEggCard`), and wallpaper-themed `PlatLogoActivity` playback. |
| `:feature:neko-controls-widget` | `com.dede.android_eggs.neko_controls_widget`     | DataStore, Material       | Neko controls app widget with RemoteViews layouts and night-mode theming. |

### Key Paths for Common Tasks

- Analog clock widget:
  - `feature/analog-clock-widget/src/main/java/com/dede/android_eggs/views/widget/`
  - `feature/analog-clock-widget/src/main/res/xml/analog_clock_widget_info.xml`
  - `feature/analog-clock-widget/src/main/res/layout*/`
- Neko controls widget:
  - `feature/neko-controls-widget/src/main/java/`
  - `feature/neko-controls-widget/src/main/res/layout/`
  - `feature/neko-controls-widget/src/main/res/values/`
  - `feature/neko-controls-widget/src/main/res/values-night/`
  - `feature/neko-controls-widget/src/main/res/xml/`
- Cat editor:
  - `feature/cat-editor/src/main/java/`
  - `feature/cat-editor/schemas/` — Room schema exports for migration testing.
  - `feature/cat-editor/README.md` — seed→appearance parity contract with the Neko
    egg `Cat` implementations (`CatPartColors` RNG order and color tables).

## Base Utility Modules (`:core:basic`, `:jvm-basic`)

| Module      | Plugin                     | Namespace        | Purpose |
|-------------|----------------------------|------------------|---------|
| `:core:basic` | `easter.eggs.basic.library` | `com.dede.basic` | Shared Android utility code (namespace/package kept as `com.dede.basic`). `api`-depends on `:jvm-basic` and `:core:provider`. Uses DataStore, Okio, AppCompat, Lifecycle, ViewModel, Startup, Activity. Also hosts the settings key registry `com.dede.android_eggs.preferences.AppSettings` (see Settings Keys below), which is why it must stay free of `:core:theme` / `:core:system-colors` dependencies. |
| `:jvm-basic` | `java-library` + `kotlin.jvm` | (none)          | Shared JVM-only utility code. Used by script modules (e.g., `:script:emoji-svg-xml-convertor`). Java 17. |

## Settings Keys

`core/basic/src/main/java/com/dede/android_eggs/preferences/` is the single source of
truth for every setting persisted in the `app_settings` Preferences DataStore
(`AppSettingsStore`, migrated on first read via a key whitelist from `<packageName>_preferences`):

- `PrefKey<T>` — one setting: the storage key, the value used when nothing is
  written yet, and typed accessors (`get` / `isSet` / `set` / `flow`). Synchronous
  reads (`get` / `isSet`) hit `AppSettingsStore`'s in-memory snapshot cache (preloaded
  during `ApplicationInitializer`), while writes are serialized on `ioScope` with
  optimistic cache updates.
- `AppSettings` — all keys grouped by owning module, plus the extra SharedPreferences
  file names that backup has to flush. Its `init` block rejects duplicate key names.

Rules when adding or changing a setting:

- Declare the key in `AppSettings`; do not write a string literal at the call site.
- Read and write through `PrefKey.get` / `PrefKey.set` (or `AppSettings.edit` for
  multi-key transactions), so the declared default is always the one used:

  ```kotlin
  val enabled = AppSettings.retainInRecents.get(context)
  AppSettings.retainInRecents.set(context, true)
  ```

  Build keys with the `PrefKey.boolean` / `PrefKey.int` / `PrefKey.long` / `PrefKey.string`
  factories rather than the constructor: the stored type belongs to the key, not to a
  guess from the default value, which is what keeps a nullable default expressible.
  For Compose state use `rememberPrefValue` (read-only) or `rememberPrefBoolState` /
  `rememberPrefIntState` / `rememberPrefColorState` in `:core:settings-state`, which
  take a `PrefKey` too and share the single `ProvideAppSettingsState` subscription
  provided by `EasterEggsTheme`.
- Key names are part of the on-disk format. Renaming one resets that setting on every
  existing install, so a rename must ship with a migration.
- The registry lives in `:core:basic` because the convention plugins already inject that
  module into every APP and LIBRARY module. Keep it that way: it cannot reference
  `:core:theme` or `:core:system-colors`, so device-capability defaults stay in the
  owning module (see `ColorSourcePrefUtil.DEFAULT_SOURCE`).
- Long values use `PrefKey.long`. `SpEx.kt` keeps the string-keyed
  `Context.getLong` / `putLong` on `<packageName>_preferences` (`Context.pref`) for the
  AOSP-derived `PlatLogoActivity` classes (`SpUtils` in Java). Leave them alone.

Not in the registry: the AOSP-derived `N_mPrefs` / `R_mPrefs` / `S_mPrefs` / `T_mPrefs`
neko state, the two per-widget DataStore files, the launcher icon state
(`PackageManager` component state), the language (`AppCompatDelegate` locales) and the
easter egg play history (`egg_stats.db` in `:core:egg-stats`).

Resetting to defaults is `suspend fun AppSettings.reset(context)`: one DataStore
transaction that removes every registered key (preserving `isSet()` semantics), awaiting
disk commit before the settings screen restarts the process; `AppSettings.flush()`
similarly awaits pending writes before backup/restore. Settings outside the registry need
their own reset — `DefaultSettings.restore` in `:app` (`views/settings/backup/`) also
switches the launcher icon back and clears the app locale. Do not add a second, partial
reset path.

## Easter Egg Modules

Path group: `eggs/`

These modules preserve or adapt Android platform Easter egg implementations.
Prefer minimal changes when editing AOSP-derived code.

### Module Reference Table

| Module                   | Android Version  | API     | Egg Name         | Plugin            | Resource Prefix   | Build File Type     |
|--------------------------|-----------------|---------|------------------|-------------------|-------------------|---------------------|
| `:eggs:Gingerbread`      | 2.3             | 9–10    | —                | library           | `g_`              | Groovy `.gradle`    |
| `:eggs:Honeycomb`        | 3.0–3.2         | 11–13   | —                | library           | `h_`              | Groovy `.gradle`    |
| `:eggs:IceCreamSandwich` | 4.0             | 14–15   | Nyandroid        | library           | `i_`              | Groovy `.gradle`    |
| `:eggs:JellyBean`        | 4.1–4.3         | 16–18   | BeanBag          | library           | `j_`              | Groovy `.gradle`    |
| `:eggs:KitKat`           | 4.4–4.4W        | 19–20   | Dessert Case     | library           | `k_`              | Groovy `.gradle`    |
| `:eggs:Lollipop`         | 5.0–5.1         | 21–22   | L Land           | library           | `l_`              | Groovy `.gradle`    |
| `:eggs:Marshmallow`      | 6.0             | 23      | Marshmallow Land | library           | `m_`              | Groovy `.gradle`    |
| `:eggs:Nougat`           | 7.0–7.1         | 24–25   | Neko             | library           | `n_`              | Groovy `.gradle`    |
| `:eggs:Oreo`             | 8.0–8.1         | 26–27   | Octopus          | library           | `o_`              | Groovy `.gradle`    |
| `:eggs:Pie`              | 9               | 28      | PAINT.APK        | library           | `p_`              | Groovy `.gradle`    |
| `:eggs:Q`                | 10              | 29      | Icon Quiz        | library           | `q_`              | Groovy `.gradle`    |
| `:eggs:R`                | 11              | 30      | Cat Controls     | library           | `r_`              | Groovy `.gradle`    |
| `:eggs:S`                | 12–12L          | 31–32   | Paint Chips      | library           | `s_`              | Groovy `.gradle`    |
| `:eggs:Tiramisu`         | 13              | 33      | Paint Chips      | library           | `t_`              | Groovy `.gradle`    |
| `:eggs:UpsideDownCake`   | 14              | 34      | Landroid         | compose.library   | `u_`              | Kotlin `.gradle.kts` |
| `:eggs:VanillaIceCream`  | 15              | 35      | Landroid         | compose.library   | `v_`              | Kotlin `.gradle.kts` |
| `:eggs:Baklava`          | 16–16.1         | 36–36.1 | Landroid         | compose.library   | `baklava_`        | Kotlin `.gradle.kts` |
| `:eggs:CinnamonBun`      | 17–17.2         | 37–37.2 | Cinnamon Bun     | compose.library   | `cinnamon_bun_`   | Kotlin `.gradle.kts` |
| `:eggs:AndroidNext`      | (future)        | —       | —                | compose.library   | —                 | Kotlin `.gradle.kts` |
| `:eggs:Base`             | 1.0–2.2         | 1–8     | Shared base code | compose.library   | `b_`              | Kotlin `.gradle.kts` |
| `:eggs:RocketLauncher`   | —               | —       | Legacy launcher  | library           | —                 | Kotlin `.gradle.kts` |

### Key Notes

- **Plugin threshold**: Gingerbread through Tiramisu use `easter.eggs.library` (non-Compose).
  UpsideDownCake and later use `easter.eggs.compose.library` (Compose). All older eggs
  use Groovy `build.gradle`; newer eggs use Kotlin `build.gradle.kts`.
- `:eggs:AndroidNext` is always part of the Gradle build, but `:app` only depends on it
  when `eggs.androidNext.enable=true` in `gradle.properties`; build-logic
  (`EasterEggsApp.kt`) reads the flag.
- `:eggs:RocketLauncher` contains launcher/dream-related legacy code used by
  older Easter eggs.
- `:eggs:Base` is a shared base module for egg-internal utilities.
- Some eggs have local `README.md` files with version-specific context (17 eggs have them;
  AndroidNext, Base, CinnamonBun, RocketLauncher do not).

## Baseline Profile, Benchmark & Smoke Test Module

Path: `baselineprofile/` · plugin `easter.eggs.benchmark` · namespace
`com.dede.android_eggs.baselineprofile`

A self-instrumenting `com.android.test` module (`targetProjectPath = ":app"`, `minSdk = 28`)
that drives the app from the outside through UiAutomator and never sees its code.

| Class | Purpose |
|-------|---------|
| `BaselineProfileGenerator` | Journeys recorded into the Baseline and Startup Profile: cold start (with the first-launch dialog), home scroll, search, the settings drawer and a few eggs |
| `StartupBenchmarks` | Cold start without precompilation vs. with the Baseline Profile; run it on a physical device |
| `SmokeTest` | Minified `benchmarkRelease` build: home, search and settings work, every `egg://easter_egg/api/<level>` deep link resumes the expected egg Activity without a crash, and on API 36+ the six AppFunctions (list/search/launch/icon/cat/rocket launcher) remain registered and executable |

```sh
# Generate the profile on the managed device (pixel6Api33, downloads an AOSP image once)
./gradlew :app:generateBaselineProfile
# ... or on the attached device (API 33+, or rooted)
./gradlew :app:generateBaselineProfile -Peggs.baselineProfile.connected=true
# Benchmark or smoke test the minified build on the attached device
./gradlew :baselineprofile:connectedBenchmarkReleaseAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.dede.android_eggs.baselineprofile.SmokeTest
```

- The rules are class/method based, so one profile serves every flavor: only `fossProductRelease`
  is generated from, written to `app/src/main/generated/baselineProfiles/` and committed.
  Regenerate it before a release or after a large change to startup or the egg list.
- The first-launch dialog only shows on a fresh install, so generate the committed profile on the
  managed device (or after clearing the app data), not on a device the app was already used on.
- The app has no test tags, so controls are found by their English text. `EnglishAppRule` pins
  the app (not the device) to English through `cmd locale` (API 33+) and restores it afterwards.
- `Eggs.kt` is the hand-written table of the Activity each deep link API level opens, which
  `SmokeTest` asserts. Update it whenever an egg is added, renamed or re-pointed.
- The gradle property `android.injected.androidTest.leaveApksInstalledAfterRun=true` is set in
  `gradle.properties` to prevent AGP from uninstalling the app and test package at the end of
  connected tests, which would also wipe the app's data on the device.
- Benchmarks belong on physical devices; do not run them on emulators or on every pull request.

## Build Logic

Path: `build-logic/convention/`

### Key Files

| File | Purpose |
|------|---------|
| `src/main/kotlin/Versions.kt` | compileSdk, minSdk, targetSdk, Java version constants |
| `src/main/kotlin/com/dede/android_eggs/plugins/AbsConfigurablePlugin.kt` | Base plugin class for all convention plugins |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsApp.kt` | App plugin: signing, build types, packaging, AndroidNext conditional |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsLibrary.kt` | Non-Compose library plugin |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsComposeLibrary.kt` | Compose library plugin |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsBasicLibrary.kt` | Basic library plugin for `:core:basic` |
| `src/main/kotlin/com/dede/android_eggs/plugins/EasterEggsBenchmark.kt` | Standalone test-module plugin for `:baselineprofile` |
| `src/main/kotlin/com/dede/android_eggs/dls/Dls.kt` | DSL extensions: `keyprops`, `libs`, `marketImplementation()`, `android<>` accessor |
| `src/main/kotlin/com/dede/android_eggs/tasks/UpdateChangelogsTask.kt` | Task that runs `python3 changelogs.py` to update fastlane changelogs |
| `src/main/kotlin/com/dede/android_eggs/tasks/UpdateModularizationGraphTask.kt` | Task that auto-generates a Mermaid modularization graph |

### Custom Gradle Tasks

- `updateChangelogs` — runs `script/changelogs/changelogs.py` to generate fastlane metadata
  from `CHANGELOG.md` and `CHANGELOG_zh.md`.
- `updateModularizationGraph` — generates a Mermaid dependency graph in `BUILD.md`,
  color-coded by module group.

## Scripts & Assets

### Gradle Script Modules

| Module | Type | Purpose |
|--------|------|---------|
| `:script:compose-material-icons-generator` | JVM Kotlin | Generates Compose Material icon code. Depends on Guava, KotlinPoet, XmlPull. |
| `:script:emoji-svg-xml-convertor` | JVM Kotlin | Converts emoji SVG files to Android drawable XML. Depends on `:jvm-basic`. |

### Python Scripts (in `script/`)

| Directory | Purpose |
|-----------|---------|
| `script/blurhash/` | BlurHash image placeholder generation (`multi_blurhash.py`) |
| `script/changelogs/` | Fastlane changelog generation from `CHANGELOG.md` and `CHANGELOG_zh.md` |
| `script/pages/` | GitHub Pages site build (`build_pages.py`): converts the wiki submodule into MkDocs sources (`script/pages/pages-docs/`), strips the Home badge block and rewrites wiki URLs to site-relative links; `vector_to_svg.py` exports VectorDrawable / adaptive-icon drawables to SVG for the version-logo tables; configured by `script/pages/mkdocs.yml` and deployed by `.github/workflows/pages.yml`. All site paths (config, sources, output) live inside this directory |
| `script/icons/` | (Deprecated) Material Design Icons font subsetting using FontTools |

### Other Assets

- `assets/` — Design, image, and shapeshifter source assets.
  `assets/image/android-versions/` holds the per-version logos referenced by the wiki
  version tables; SVG files are generated by `script/pages/vector_to_svg.py` and the
  wiki embeds them through `raw.githubusercontent.com` absolute URLs so both the GitHub
  wiki and the MkDocs site render them.
- `fastlane/` — Store metadata and release assets.
- `wiki/` — Git submodule for documentation and localized wiki pages (remote: `git@github.com:hushenghao/AndroidEasterEggs.wiki.git`).
- `.agents/skills/` — Project-level agent skill definitions, one `<name>/SKILL.md` per skill
  (e.g. `sync-android-egg` referenced by the new-egg checklist above).

## Dependency Management

### Version Catalog

`gradle/libs.versions.toml` is the single source of truth for all dependency versions.

**Version groups:**
- `kotlin`, `ksp`, `agp` — core toolchain
- `hilt` — DI framework
- `compose-bom` — Compose UI versions (managed by BOM)
- `accompanist` — Compose accompanist utilities
- `lifecycle`, `activity` — AndroidX lifecycle/activity
- `room` — Room database. Note this is Room 3: the `androidx.room3` group plus the
  `androidx.room3` Gradle plugin, and the driver is `sqlite-framework` (not the bundled
  SQLite). `:feature:cat-editor` and `:core:egg-stats` are the users.
- `about-libraries` — OSS license UI
- `ktor` — HTTP client
- `nav3` — Navigation3
- `benchmark` — Macrobenchmark and the Baseline Profile Gradle plugin (one version)

### Adding Dependencies

1. Add the version/library to `gradle/libs.versions.toml` if not already present.
2. Reference via `libs.*` in Kotlin DSL build files.
3. For flavor-specific dependencies, use the `marketImplementation()` extension:
   ```kotlin
   marketImplementation(libs.google.play.review)
   ```
   This is equivalent to `add("marketImplementation", dependency)`.
4. Module dependency order in `app/build.gradle.kts`:
   - `:core:*` modules first, then `:feature:*`, then `:eggs:*`.

### Key Libraries by Layer

| Layer | Libraries |
|-------|-----------|
| DI | Hilt (dagger) |
| UI | Compose BOM, Material3, Navigation3, Konfetti, Squircle shapes |
| Data | Room, DataStore, Ktor, Okio |
| Images | BlurHash, Accompanist drawablepainter, Capturable (cat-editor capture) |
| Debug | LeakCanary, Curtains, Compose tooling |
| Build | desugar_jdk_libs (core library desugaring, injected by build-logic for `java.time`) |
| Performance | Baseline Profile Gradle plugin, Macrobenchmark, ProfileInstaller, UiAutomator |
| Market | Google Play Review, Play In-App Update |

## Adding a New Easter Egg Module

Follow this checklist when adding a new Android version Easter egg:

1. **Create the module directory**: `eggs/<NewVersion>/`
2. **Choose the convention plugin**:
   - Modern eggs (API 34+) → `easter.eggs.compose.library`
   - Legacy eggs → `easter.eggs.library`
3. **Create the build file**:
   - Modern: `build.gradle.kts` with `id("easter.eggs.compose.library")`
   - Legacy: `build.gradle` with `apply plugin: "easter.eggs.library"`
4. **Set namespace and resource prefix**:
   - Namespace: `com.android_<letter>.egg` for single-letter versions (e.g. `com.android_v.egg`);
     newer eggs use the version name (`com.android_baklava.egg`, `com.android_cinnamon_bun.egg`)
   - Resource prefix: single letter + underscore for older eggs (e.g. `v_` for VanillaIceCream),
     version name + underscore for newer ones (`baklava_`, `cinnamon_bun_`)
5. **Register in `settings.gradle.kts`**: add `":eggs:<NewVersion>"`
6. **Add to `app/build.gradle.kts`**: add `implementation(project(":eggs:<NewVersion>"))`
7. **Create `lint-baseline.xml`** in the module root (if using a plugin with baseline enabled)
8. **Wire up activity actions** in `:core:activity-actions` if the egg has launchable activities
9. **Use `sync-android-egg` skill** for AOSP-derived content fetch and adaptation
10. **Add the egg to the smoke test**: `baselineprofile/src/main/kotlin/com/dede/android_eggs/baselineprofile/Eggs.kt`
    maps every deep link API level to the Activity it opens

## Testing & Verification

### Quick Verification by Module Group

```sh
# Core modules
./gradlew :core:local-provider:compileDebugKotlin
./gradlew :core:navigation:compileDebugKotlin
./gradlew :core:composable:compileDebugKotlin
./gradlew :core:theme:compileDebugKotlin

# Feature modules
./gradlew :feature:analog-clock-widget:compileDebugKotlin
./gradlew :feature:neko-controls-widget:compileDebugKotlin
./gradlew :feature:cat-editor:compileDebugKotlin

# Eggs modules (Compose)
./gradlew :eggs:Baklava:compileDebugKotlin
./gradlew :eggs:VanillaIceCream:compileDebugKotlin
./gradlew :eggs:UpsideDownCake:compileDebugKotlin

# Eggs modules (non-Compose)
./gradlew :eggs:Tiramisu:compileDebugJavaWithJavac

# App module (full assemble)
./gradlew app:compileFossProductDebugKotlin
./gradlew app:assembleFossProductRelease

# App module (market variant — only works with product track)
./gradlew app:assembleMarketProductRelease
```

### Test Infrastructure

- **Instrumentation tests**: `app/src/androidTest/` using `AndroidJUnitRunner`.
- **Baseline Profile, benchmark and smoke tests**: `:baselineprofile` (see its section above);
  they need a connected or a managed device.
- **Unit tests**: only `:core:system-colors` has a `src/test/` source set
  (`ColorResourcesTableCreatorTest`); no other module has unit tests.
- **Room schemas** exported from `feature/cat-editor/schemas/` for migration verification.
- Test dependencies are in the `android-test` bundle in `libs.versions.toml`.

## Common Search Targets

Use these first for common tasks:

- **Launcher icons and aliases**:
  - `app/src/main/AndroidManifest.xml`
  - `app/src/main/res/mipmap-*`
  - `app/src/main/java/com/dede/android_eggs/views/settings/compose/prefs/AppIconPref.kt`
  - `core/basic/src/main/java/com/dede/basic/Utils.kt`
- **Icon masking shapes**:
  - `core/icon-shape/src/main/java/com/dede/android_eggs/icon_shape/` — the catalog and the live selection state
  - `app/src/main/java/com/dede/android_eggs/views/settings/compose/prefs/IconShapePref.kt` — the shape picker UI
- **Shortcuts**:
  - `core/shortcut/`
  - `core/shortcut/src/main/java/com/dede/android_eggs/views/main/util/EasterEggShortcutsHelp.kt`
- **App navigation**:
  - `app/src/main/java/com/dede/android_eggs/views/main/`
  - `app/src/main/java/com/dede/android_eggs/views/main/EasterEggsNavHost.kt`
  - `core/navigation/`
- **AppFunctions / AI agent entry points**:
  - `app/src/main/java/com/dede/android_eggs/appfunctions/`
  - `app/src/main/res/xml/app_metadata.xml`
  - `app/src/main/AndroidManifest.xml` — service registration and AppFunctions properties
- **Shared Compose UI**:
  - `core/composable/`
  - `core/theme/`
  - `core/local-provider/`
- **Custom Tabs / URI handling**:
  - `core/custom-tab-browser/`
  - `core/local-provider/`
  - `app/src/main/java/com/dede/android_eggs/views/main/EasterEggsNavHost.kt`
- **Analog clock widget**:
  - `feature/analog-clock-widget/`
- **Neko controls widget**:
  - `feature/neko-controls-widget/`
- **Cat editor / Neko cats**:
  - `feature/cat-editor/`
  - `feature/cat-editor/README.md` — seed→appearance parity contract with the egg `Cat` classes
  - `eggs/Nougat/` (original Neko implementation)
  - `eggs/R/` (Cat Controls)
  - `eggs/S/` (Cat Controls)
  - `eggs/Tiramisu/` (Cat Controls)
  - `feature/neko-controls-widget/` (Neko-themed widget, static cat icon)
  - `core/basic/src/main/java/com/dede/basic/utils/CatRandom.kt` — seed generation for the eggs
  - `core/basic/src/main/java/com/dede/basic/utils/ShareCatUtils.kt` — save/share rendered cat bitmaps
  - `app/src/main/java/com/dede/android_eggs/appfunctions/` — `generateRandomCat` seed entry point
- **Easter egg code by Android version**:
  - `eggs/<VersionName>/` — see Easter Egg Modules table for version mapping
- **Settings keys (persisted preferences)**:
  - `core/basic/src/main/java/com/dede/android_eggs/preferences/` — see Settings Keys section
  - `core/basic/src/main/java/com/dede/android_eggs/util/Pref.kt` — the default prefs file
  - `core/settings-state/src/main/java/com/dede/android_eggs/settings_state/PrefMutableState.kt` — Compose state over a `PrefKey`
- **Settings screen UI**:
  - `app/src/main/java/com/dede/android_eggs/views/settings/SettingsScreen.kt`
  - `app/src/main/java/com/dede/android_eggs/views/settings/compose/prefs/`
  - `core/settings-ui/src/main/java/com/dede/android_eggs/settings_ui/basic/`
- **Easter egg play statistics**:
  - `core/egg-stats/src/main/java/com/dede/android_eggs/egg_stats/` — Room event table, DAO and repository
  - `app/src/main/java/com/dede/android_eggs/views/stats/EggStatsDialog.kt` — statistics sheet
- **Baseline Profile / benchmark / smoke tests**:
  - `baselineprofile/src/main/kotlin/com/dede/android_eggs/baselineprofile/`
  - `app/src/main/generated/baselineProfiles/` — the committed profile rules
- **Build plugin logic**:
  - `build-logic/convention/src/main/kotlin/com/dede/android_eggs/plugins/`
- **Gradle version catalog**:
  - `gradle/libs.versions.toml`
- **Settings / module registration**:
  - `settings.gradle.kts`

## Resource Conventions

- Android resources live under each module's `src/main/res`.
- Shared app strings and localization mostly live in `core/resources`.
- Theme resources live in `core/theme` and feature-local `values` /
  `values-night` folders when the feature needs isolated widget resources.
- For RemoteViews widgets, prefer concrete resource values over runtime-only
  Compose or theme assumptions.
- Egg modules use **resource prefixes** to avoid collisions: `g_`, `h_`, `i_`,
  `j_`, `k_`, `l_`, `m_`, `n_`, `o_`, `p_`, `q_`, `r_`, `s_`, `t_`, `u_`,
  `v_`, `baklava_`, `cinnamon_bun_`, `b_`.

## Editing Guidance

- Keep feature-specific resources inside that feature module.
- Avoid adding cross-module `R` references when copying a small local resource
  is the existing pattern for ownership.
- Keep Compose-facing helpers in Compose-enabled modules.
- Keep non-Compose browser logic in `core/custom-tab-browser`.
- For AOSP-derived Easter egg code, preserve package structure and behavior
  unless the task explicitly asks for modernization.
- Keep `feature/cat-editor`'s seed→appearance generation RNG-aligned with the
  four Neko egg `Cat` implementations, including draws for parts that are never
  rendered; see `feature/cat-editor/README.md` before changing color tables or
  random consumption.
- When adding or changing XML-driven widget metadata, keep XML as the source of
  truth if the existing flow reads from XML.
- When adding a new library dependency, add it to `gradle/libs.versions.toml`
  first, then reference it via `libs.*` in build files.
- Do not introduce new build convention plugins without updating this document.
