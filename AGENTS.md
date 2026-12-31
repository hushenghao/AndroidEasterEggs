# AndroidEasterEggs Project Guide

Multi-module Android project (`com.dede.android_eggs`, Kotlin DSL Gradle). This root guide
holds universal rules and a top-level map; domain-specific details live in the scoped
`AGENTS.md` and `README.md` files linked below.

## Repository Rules

- Do not revert unrelated working tree changes.
- Prefer focused fixes in the module or method named by the task.
- Use `rg` / `rg --files` (or `grep` / `find` if unavailable) for code search.
- For Android changes, verify with the most relevant Gradle module task when possible.
- When changing shared infrastructure (`:core:*`, navigation/result passing, state holders,
  parsers, or persistence) or fixing a non-trivial bug/regression, add or update JVM unit
  tests (`src/test/`) in the owning module covering the affected contract (including async
  suspension, recomposition, and repeated-trigger edge cases for Compose state/effect
  changes), and run the module's `:testDebugUnitTest` task rather than compile-only
  checks. Prefer lightweight JUnit 4 tests (`testImplementation(libs.junit)`); Compose
  runtime effects can be tested directly with `Recomposer` + `BroadcastFrameClock`
  (enabling `testOptions.unitTests.isReturnDefaultValues = true` in that module if
  `android.os.Trace` is hit).
- Every commit must carry a detailed message: a conventional-commit summary line
  (`<type>(<scope>): <subject>`, where `<scope>` is optional) followed by a body that
  explains what changed and why, referencing the affected modules or issue numbers when
  relevant. Do not commit with a bare summary line or an empty body.
  Commit types follow `script/changelogs/generate_release_notes.py`:
  - `feat`: new features or user-facing capabilities (including new UI styles/layouts)
  - `fix`: bug fixes (including UI visual, alignment, or layout fixes)
  - `perf`: performance improvements (`pref` is also accepted by the script, prefer `perf`)
  - `refactor`: code refactoring without changing external behavior (including UI component cleanup)
  - `style`: **code style only** (formatting, whitespace, lint suppressions, or naming/style
    cleanups that do not change code semantics or UI appearance). **Do not** use `style:`
    for UI visual/design/layout tweaks — use `feat:`, `fix:`, or `refactor:` instead
  - `docs` (or `doc`): documentation changes (`AGENTS.md`, `README`, `CHANGELOG`, etc.)
  - `build`: build system, Gradle configuration, or dependency updates
  - `chore`: routine maintenance, release prep, or IDE/tooling config sync
  - `del`: removal of features, modules, or deprecated code
  - `ci` / `test`: CI workflows or tests (excluded from generated release notes)
- Keep `CHANGELOG.md` and `CHANGELOG_zh.md` in the same order, grouped by change type
  (features, fixes, then other changes), and append the related issue/PR Markdown link
  to each entry. See [script/changelogs/README.md](script/changelogs/README.md) for the
  full convention.

## Maintenance

- Treat source code and Gradle configuration as the source of truth when docs conflict.
- Keep this root file thin (~200 lines); place module tables, dependency rules, and key
  paths in the owning subdirectory `AGENTS.md` or `README.md`.
- Update the owning doc whenever modules, plugins, or responsibilities change.
- Do not record temporary implementation details, one-off bug context, or volatile
  internal method behavior.

## Coding & Resource Conventions

### Kotlin / Java

- Follow **Kotlin official code style** (`kotlin.code.style=official` in `gradle.properties`).
- **4-space indentation**, **UTF-8** source files, **one statement per line**.
- **K&R bracing**; braces are always required after `if`, `for`, `while`.
- **Avoid non-local returns inside scope functions** (e.g. `foo()?.let { return it }`):
  prefer an explicit `if` guard or an Elvis expression (`return foo() ?: fallback`).
- **Import order**: static imports first, then `android`, `androidx`, `com`, `junit`, `net`,
  `org`, `java`, `javax`, all others.
- No `.editorconfig`, ktlint, detekt, or spotless configured; rely on IDE formatting
  (`.idea/codeStyles/`) and lint baselines.

### Resources & Localization

- Resource files must be **UTF-8** and well-formed XML; live under each module's
  `src/main/res`.
- Prefer Compose Material `Icons` (or `:core:icons` `ImageVector` assets) for UI icons;
  avoid new XML vector drawables unless required by non-Compose Views, RemoteViews, or
  AOSP-derived eggs.
- Keep feature-specific resources inside that feature module; avoid cross-module `R`
  references when copying a small local resource is the established pattern.
- RemoteViews widgets must use concrete resource values, not Compose theme references.
- Egg modules use **resource prefixes** (`g_`, `h_`, …, `baklava_`, `cinnamon_bun_`, `b_`)
  to prevent cross-module collisions (see [eggs/AGENTS.md](eggs/AGENTS.md)).
- Localized strings go in `core/resources` unless feature-specific.
- When adding a new string, add AI translations to every `core/resources` locale directory.
  Escape XML special characters (`\'`, `&amp;`, `&lt;`). Insert each translation at the
  **same position** as in the source `values/` file (after the same preceding key) with
  **no blank lines or group separators** in `values-*` files (Crowdin exports in source
  order and strips blank lines). This applies to every source in `crowdin.yml`
  (`core/resources` `strings.xml` and `languages.xml`, `eggs/AndroidNext`,
  `eggs/RocketLauncher`, `feature/analog-clock-widget`).

### Comments, Secrets & AOSP-Derived Code

- Write comments in **English**, and only when conveying non-obvious intent.
- Never commit secrets, keys, or tokens.
- For AOSP-derived Easter egg code, preserve original package structure and behavior;
  only modify when necessary for compatibility (`minSdk`, API changes).

## Build & Verification Quickstart

### Sources of Truth

- **SDK / Java versions**: `build-logic/convention/src/main/kotlin/Versions.kt`
- **Dependencies & toolchain versions**: `gradle/libs.versions.toml`
- **App ID, versionName, versionCode**: `app/build.gradle.kts`
- **Registered Gradle modules**: `settings.gradle.kts` (visual graph in [BUILD.md](BUILD.md))

### Product Flavors & Lint

- Two flavor dimensions: `app` (`foss`, `market`) and `track` (`beta`, `product`).
  `market` is enabled only when `track=product`.
- **`NewApi` and `InlinedApi` are fatal.** Core library desugaring is enabled across all
  modules by `AbsConfigurablePlugin` so `java.time` works below API 26.

### Common Verification Commands

Prefer the smallest module-specific command that covers your change:

```sh
./gradlew :core:local-provider:compileDebugKotlin
./gradlew :feature:analog-clock-widget:compileDebugKotlin
./gradlew :eggs:Baklava:compileDebugKotlin
./gradlew testDebugUnitTest        # all library modules; modules without tests pass
./gradlew :core:system-colors:testDebugUnitTest
./gradlew :app:compileFossProductDebugKotlin
./gradlew :app:assembleFossProductRelease
./gradlew :app:checkReleaseManifestPermissions
```

## Project Map

| Area | Scope | Documentation |
|------|-------|---------------|
| `:app` | Main entry point, navigation, settings UI, AppFunctions, release allowlist | [app/AGENTS.md](app/AGENTS.md) |
| `:core:*`, `:jvm-basic` | Shared core libraries, dependency boundaries, `AppSettings` / `PrefKey` registry | [core/AGENTS.md](core/AGENTS.md) |
| `:feature:*` | Feature modules, widgets, Cat Editor & Gallery (`feature/cat-editor/README.md`) | [feature/AGENTS.md](feature/AGENTS.md) |
| `:eggs:*` | Android version Easter eggs, resource prefixes, AOSP sync workflow | [eggs/AGENTS.md](eggs/AGENTS.md), [sync-android-egg](.agents/skills/sync-android-egg/SKILL.md) |
| `build-logic/` | Convention plugins, Gradle properties, lint baselines, dependency rules | [build-logic/AGENTS.md](build-logic/AGENTS.md) |
| `:baselineprofile` | Baseline/Startup Profiles, macrobenchmarks, `SmokeTest` | [baselineprofile/README.md](baselineprofile/README.md) |
| `DESIGN.md` | Visual tokens, theming, typography, shapes, spacing, and UI conventions | [DESIGN.md](DESIGN.md) |
| `script/`, `assets/`, `wiki/` | Build/asset scripts, GitHub Pages, Crowdin & Fastlane changelogs | [script/README.md](script/README.md), [script/changelogs/README.md](script/changelogs/README.md) |
