# App Module (`:app`)

Application entry point (`applicationId = "com.dede.android_eggs"`). Wires together
`:core:*`, `:feature:*`, and `:eggs:*` modules.

## Module Dependency List

`app/build.gradle.kts` lists every `:core:*`, `:feature:*`, and `:eggs:*` module in that
order, with three exceptions:

- `:core:basic` — injected into every APP and LIBRARY module by the convention plugins.
- `:core:analog-clock` — reached transitively via `:eggs:S` and `:eggs:Tiramisu`.
- `:eggs:AndroidNext` — added by `build-logic` (`EasterEggsApp.kt`) only when
  `eggs.androidNext.enable=true` in `gradle.properties`.

`:baselineprofile` is wired through `baselineProfile(project(":baselineprofile"))`, not
`implementation`.

## Flavor-Specific Source Sets

| Source Set             | Purpose |
|------------------------|---------|
| `app/src/main/`        | Shared app code |
| `app/src/foss/`        | FOSS variant overrides |
| `app/src/market/`      | Market variant overrides (Play Review/Update APIs) |
| `app/src/debug/`       | Debug-only code (LeakCanary, Compose tooling) |
| `app/src/androidTest/` | Instrumentation tests (`AndroidJUnitRunner`) |

## Important Paths & Search Targets

- **Manifest & launcher icon aliases**: `app/src/main/AndroidManifest.xml` (activities,
  `Android15/16/17IconAlias`, providers, receivers, AppFunctions service registration).
- **Application / Hilt entry point**:
  `app/src/main/java/com/dede/android_eggs/EasterEggsApp.kt`.
- **Main navigation & home flow**:
  - `app/src/main/java/com/dede/android_eggs/views/main/EasterEggsActivity.kt` (single
    launcher activity; splash activities live beside it)
  - `app/src/main/java/com/dede/android_eggs/views/main/EasterEggsNavHost.kt`
  - `app/src/main/java/com/dede/android_eggs/views/main/compose/` (`EasterEggScreen.kt`,
    `EggScreenScaffold*`, `EasterEggList.kt`, `EasterEggItems.kt`, `MainTitleBar.kt`,
    `BottomSearchBar.kt`)
- **Settings screen & backup**:
  - `app/src/main/java/com/dede/android_eggs/views/settings/SettingsScreen.kt`
  - `app/src/main/java/com/dede/android_eggs/views/settings/compose/prefs/` (`AppIconPref.kt`,
    `IconShapePref.kt`, `DataBackupPref.kt`, etc.)
  - `app/src/main/java/com/dede/android_eggs/views/settings/backup/` (`DataBackupManager.kt`,
    `DefaultSettings.kt`)
- **Easter egg play statistics sheet**:
  `app/src/main/java/com/dede/android_eggs/views/stats/EggStatsDialog.kt`.
- **AppFunctions / AI agent entry points**:
  - `app/src/main/java/com/dede/android_eggs/appfunctions/`
    (`EasterEggAppFunctionService.kt`, serializable request/response types, id/API-level
    egg lookup, `generateRandomCat` seed entry point)
  - `app/src/main/res/xml/app_metadata.xml` (app-level instructions for AppFunctions agents)
- **Resources & launcher icons**: `app/src/main/res/` (`mipmap-*`).
- **ProGuard/R8 rules**: `app/proguard-rules.pro`.
- **Merged release permissions allowlist**: `app/manifest-permissions-allowlist.txt`
  (verified by `./gradlew :app:checkReleaseManifestPermissions`).
- **Baseline & Startup Profiles**: `app/src/main/generated/baselineProfiles/` — generated
  by `:app:generateBaselineProfile`; do not edit by hand.
