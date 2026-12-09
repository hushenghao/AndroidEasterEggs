# Core Modules (`:core:*` & `:jvm-basic`)

All `:core:*` modules use `easter.eggs.compose.library` unless noted below.

## Core Modules

| Module | Plugin | Namespace | Purpose |
|--------|--------|-----------|---------|
| `:core:activity-actions` | compose.library | `com.dede.android_eggs.activity_actions` | Action definitions, launch helpers, and `RequestPermissionActivity` for Easter egg activities. Depends on ~12 `:eggs:*` modules. |
| `:core:alterable-adaptive-icon` | compose.library | `com.dede.android_eggs.alterable_adaptive_icon` | Adaptive launcher icon switching with Compose UI preview. |
| `:core:color-picker` | compose.library | `com.dede.android_eggs.color_picker` | Compose color picker: `ColorPickerDialog`, square SV palette, linear/vertical gradient sliders, preset swatches, inline editable hex input, `Checkerboard`, and `ColorPickerUtilities`. |
| `:core:composable` | compose.library | `com.dede.android_eggs.composable` | Shared Compose UI utilities, reusable composables (including `PermissionRequester` and `ComposeSnapshotProvider`), `markdown` (`MarkdownParser`, `MarkdownText`), and `egg_stage` (`EggLogoStage`, `EggRevealEffect`, `EggBackgroundMode`, `EggImageCropMode`) shared by `:eggs:Base` and `:feature:my-eggs`. |
| `:core:custom-tab-browser` | library (non-Compose) | `com.dede.android_eggs.browser` | AndroidX Custom Tabs browser integration. Keep this module browser-focused; do not add Compose UI here. |
| `:core:egg-stats` | library (non-Compose) | `com.dede.android_eggs.egg_stats` | Easter egg play history in a Room 3 database (`egg_stats.db`). One `egg_play_events` row per launch stores the egg's stable string id (`egg_key`), timestamp, and launch source; first opened, last played, and play count are aggregated by SQL rather than persisted separately. `egg_key` is the stats identity, equal to `EasterEgg.id` / `AndroidVersion.id` and matching `EasterEgg.equals/hashCode` and `lazyItemKey`; do not switch it back to a public/range api level and do not add a separate eggs table. `Migration(1, 2)` backfills `egg_key` from the v1 `api_level_first` column by matching `AndroidVersion.fullApiLevel` (unmapped rows keep a `legacy_<first>_<last>` key) so beta installs upgrade without losing data. |
| `:core:icon-shape` | compose.library | `com.dede.android_eggs.icon_shape` | Launcher-icon masking shapes: `ShapeSpec` / `shapeSpecs`, the system icon mask (`SystemIconMaskUtil`), and path/polygon shape helpers. Reads `AppSettings.iconShape` via `:core:settings-state`, so icon renderers depend on this instead of on the settings UI kit. |
| `:core:icons` | compose.library | `com.dede.android_eggs.ui.composes.icons` | Compose Material icon assets and wrappers. Output target of `:script:compose-material-icons-generator` — keep hand-written or business code out of it. |
| `:core:local-provider` | compose.library | `com.dede.android_eggs.local_provider` | CompositionLocal providers and URI handling (when Compose-dependent). |
| `:core:navigation` | compose.library | `com.dede.android_eggs.navigation` | Navigation3 route definitions and contracts. Uses `kotlinx.serialization`. |
| `:core:resources` | library (non-Compose) | `com.dede.android_eggs.resources` | Shared strings, drawables, XML resources, localized values. |
| `:core:settings-state` | compose.library | `com.dede.android_eggs.settings_state` | Reactive Compose state (`ProvideAppSettingsState`, read-only `rememberPrefValue`, and `rememberPrefIntState` / `rememberPrefBoolState` / `rememberPrefColorState`) over `PrefKey` / `AppSettingsStore` (`PrefMutableState`). `ProvideAppSettingsState` (mounted in `EasterEggsTheme`) holds a single shared `AppSettingsSnapshot` subscription from which readers derive per-key values via `derivedStateOf`. Has no dependencies on other `:core:*` modules except `:core:basic`, so `:core:icon-shape`, `:core:theme`, and `:app` can share it without pulling in `:core:settings-ui`. |
| `:core:settings-ui` | compose.library | `com.dede.android_eggs.settings_ui` | Settings **UI** kit: `SettingPref` / `SwitchPref` / `ExpandOptionsPref` composables and app-widget pin / preview helpers. Preference **storage** lives in `:core:basic`, Compose preference state in `:core:settings-state`, and icon masking shapes in `:core:icon-shape` — do not move keys, defaults, state bridges, or shape geometry here. |
| `:core:shortcut` | library (non-Compose) | `com.dede.android_eggs.shortcut` | Launcher shortcut and app-icon shortcut support. |
| `:core:system-colors` | basic.library (non-Compose) | `com.dede.android_eggs.system_colors` | Wallpaper-seeded dynamic system colors: startup color extraction engine (App Startup, API 27–30), tonal palette cache, bundled static palette resources (`values`/`values-v31`), API 30+ `ResourcesLoader` runtime overlay (`SystemColorResourcesOverlay` + `ColorResourcesTableCreator`) so `@color/system_*` XML drawables/icons follow custom/wallpaper palettes, and the `SystemColors` helper (`getColor` / `getSurfaceContainerColor` / `createDrawable` / `loadTintedDrawable`). Follows `AppSettings.colorSource`: custom/brand seeds generate palettes from materialkolor's TonalSpot scheme; dynamic keeps framework colors on API 31+ and wallpaper seed on 27–30. `SystemColors` falls back to manual `LayerDrawable` / drawable tinting only on API 24–29. Consumers using `@color/system_*` or `SystemColors` must declare `implementation(project(":core:system-colors"))` explicitly (`eggs/S`, `eggs/Tiramisu`, `eggs/JellyBean`, `analog-clock-widget`, `core/custom-tab-browser`, `core/theme`, `app`). Only module with unit tests (`src/test/`, `ColorResourcesTableCreatorTest`). |
| `:core:analog-clock` | basic.library (non-Compose) | `com.dede.android_eggs.analog_clock` | `AnalogClock` view using `@color/system_*` XML drawables (resolved via `ResourcesLoader` on API 30+, with `getSystemColor` manual tint fallback on API 24–29). Consumers: `eggs/S`, `eggs/Tiramisu` PlatLogo activities. |
| `:core:provider` | basic.library (non-Compose) | `com.dede.basic.provider` | Easter egg provider contracts (`EasterEggProvider`, `EggPrivacySpec`, `ComponentProvider`, `SnapshotProvider`, `TimelineEvent`). Package/namespace kept as `com.dede.basic.provider`. Exposed to consumers via `:core:basic` `api` dependency. |
| `:core:theme` | compose.library | `com.dede.android_eggs.views.theme` | Material 3 theme, colors, typography, theme resources, plus night-mode and color-source preference accessors in `views.theme.settings`. |

## Base Utility Modules (`:core:basic`, `:jvm-basic`)

| Module | Plugin | Namespace | Purpose |
|--------|--------|-----------|---------|
| `:core:basic` | `easter.eggs.basic.library` | `com.dede.basic` | Shared Android utility code (namespace/package kept as `com.dede.basic`). `api`-depends on `:jvm-basic` and `:core:provider`. Uses DataStore, Okio, AppCompat, Lifecycle, ViewModel, Startup, Activity. Hosts `com.dede.android_eggs.preferences.AppSettings`, so it must stay free of `:core:theme` / `:core:system-colors` dependencies. |
| `:jvm-basic` | `java-library` + `kotlin.jvm` | (none) | Shared JVM-only utility code. Used by script modules (e.g., `:script:emoji-svg-xml-convertor`). Java 17. |

## Dependency Rules for Core

- **Do not** add circular dependencies between core modules.
- **Do not** split a package across two modules. Core-module packages are named after the
  module (`com.dede.android_eggs.settings_ui`, `...icon_shape`, `...views.theme`).
  `com.dede.android_eggs.util` is the known remaining exception — six modules still share
  it (`:app`, `:core:basic`, `:core:activity-actions`, `:core:composable`,
  `:core:custom-tab-browser`, `:core:theme`), including a `Utils.kt` in two of them.
- **`custom-tab-browser`** is the only non-Compose core module with browser responsibility;
  do not add Compose UI dependents to it.
- **`local-provider`** owns Compose provider logic and URI handling that needs Compose.
- **`settings-ui`** owns the settings widget kit, not preference storage (`:core:basic`).
- **`icon-shape`** owns icon masking shapes. Its `shapeSpecs` list is **append-only**: the
  selected shape is stored as an index into it (`pref_key_override_icon_shape`), so
  inserting a shape in the middle renumbers later entries and silently changes the shape
  of existing installs. Both `IconShapePrefUtil.getIconShape()` and `IconShapePref`
  read/write `AppSettings.iconShape` directly via `rememberPrefIntState` in
  `:core:settings-state`.
- **`resources`** owns shared non-code Android resources; avoid putting strings here that
  should be feature-local.

## Settings Keys

`core/basic/src/main/java/com/dede/android_eggs/preferences/` is the single source of
truth for every setting persisted in the `app_settings` Preferences DataStore
(`AppSettingsStore`, migrated on first read via a key whitelist from
`<packageName>_preferences`):

- `PrefKey<T>` — storage key, default value, and typed accessors (`get` / `isSet` / `set`
  / `flow`). Synchronous reads (`get` / `isSet`) hit `AppSettingsStore`'s in-memory
  snapshot cache (preloaded during `ApplicationInitializer`), while writes are serialized
  on `ioScope` with optimistic cache updates.
- `AppSettings` — all keys grouped by owning module, plus the extra SharedPreferences file
  names that backup has to flush. Its `init` block rejects duplicate key names.

Rules when adding or changing a setting:

- Declare the key in `AppSettings`; do not write a string literal at the call site.
- Read and write through `PrefKey.get` / `PrefKey.set` (or `AppSettings.edit` for
  multi-key transactions):
  ```kotlin
  val enabled = AppSettings.retainInRecents.get(context)
  AppSettings.retainInRecents.set(context, true)
  ```
  Build keys with `PrefKey.boolean` / `PrefKey.int` / `PrefKey.long` / `PrefKey.string`
  factories rather than the constructor (preserves nullable default support). For Compose
  state use `rememberPrefValue` (read-only) or `rememberPrefBoolState` /
  `rememberPrefIntState` / `rememberPrefColorState` in `:core:settings-state`.
- Key names are part of the on-disk format. Renaming one resets that setting on every
  existing install, so a rename must ship with a migration.
- The registry lives in `:core:basic` because convention plugins inject it into every APP
  and LIBRARY module. Keep it free of `:core:theme` / `:core:system-colors`; keep
  device-capability defaults in the owning module (see `ColorSourcePrefUtil.DEFAULT_SOURCE`).
- `SpEx.kt` keeps the string-keyed `Context.getLong` / `putLong` on
  `<packageName>_preferences` (`Context.pref`) for AOSP-derived `PlatLogoActivity` classes
  (`SpUtils` in Java). Leave them alone.
- Not in the registry: AOSP-derived `N_mPrefs` / `R_mPrefs` / `S_mPrefs` / `T_mPrefs` neko
  state, the two per-widget DataStore files, launcher icon state (`PackageManager` component
  state), app language (`AppCompatDelegate` locales), and play history (`egg_stats.db`).
- Resetting to defaults is `suspend fun AppSettings.reset(context)` (one DataStore
  transaction awaiting disk commit before process restart); `AppSettings.flush()` awaits
  pending writes before backup/restore. Settings outside the registry have their own reset
  in `DefaultSettings.restore` (`:app`). Do not add a second, partial reset path.

## Key Search Targets

- **Shortcuts**: `core/shortcut/`,
  `core/shortcut/src/main/java/com/dede/android_eggs/views/main/util/EasterEggShortcutsHelp.kt`
- **Icon masking shapes**: `core/icon-shape/src/main/java/com/dede/android_eggs/icon_shape/`
- **Play statistics**: `core/egg-stats/src/main/java/com/dede/android_eggs/egg_stats/`
- **Neko seed & bitmap sharing**:
  `core/basic/src/main/java/com/dede/basic/utils/CatRandom.kt`,
  `core/basic/src/main/java/com/dede/basic/utils/ShareCatUtils.kt`
- **Settings keys & Compose state**:
  `core/basic/src/main/java/com/dede/android_eggs/preferences/`,
  `core/basic/src/main/java/com/dede/android_eggs/util/Pref.kt`,
  `core/settings-state/src/main/java/com/dede/android_eggs/settings_state/PrefMutableState.kt`,
  `core/settings-ui/src/main/java/com/dede/android_eggs/settings_ui/basic/`
