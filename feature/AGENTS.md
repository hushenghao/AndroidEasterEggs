# Feature Modules (`:feature:*`)

All feature modules use `easter.eggs.compose.library`.

## Module Overview

| Module | Namespace | Key Dependencies | Purpose |
|--------|-----------|------------------|---------|
| `:feature:analog-clock-widget` | `com.dede.android_eggs.views.widget` | DataStore | Analog clock app widget, widget configuration activity, XML metadata, preview resources. |
| `:feature:cat-editor` | `com.dede.android_eggs.cat_editor` | Room, Navigation3, Capturable | Neko cat editor UI with local Room database, plus unified Cat Gallery (`gallery/`) combining editor favorites and read-only Neko egg collections. Seed→appearance generation must stay aligned with the AOSP Neko `Cat` implementations; the contract lives in `feature/cat-editor/README.md`. Schemas exported to `feature/cat-editor/schemas/`. |
| `:feature:crash` | `com.dede.android_eggs.crash` | Curtains, Startup | Crash test / display feature. Initialized at app startup. |
| `:feature:libraries-info` | `com.dede.android_eggs.libraries_info` | AboutLibraries compose-m3 | Open source libraries information UI, external link handling. |
| `:feature:my-eggs` | `com.dede.android_eggs.my_eggs` | DataStore, ExifInterface, Navigation3 | User-created custom Easter egg editor, settings-drawer card list (`MyEggsPref` via `MyEggCard`), and wallpaper-themed `PlatLogoActivity` playback. |
| `:feature:neko-controls-widget` | `com.dede.android_eggs.neko_controls_widget` | DataStore, Material | Neko controls app widget with RemoteViews layouts and night-mode theming. |

## Key Paths & Constraints

- **Analog clock widget**:
  - `feature/analog-clock-widget/src/main/java/com/dede/android_eggs/views/widget/`
  - `feature/analog-clock-widget/src/main/res/xml/analog_clock_widget_info.xml`
  - `feature/analog-clock-widget/src/main/res/layout*/`
- **Neko controls widget**:
  - `feature/neko-controls-widget/src/main/java/`
  - `feature/neko-controls-widget/src/main/res/layout/`, `values/`, `values-night/`, `xml/`
- **Cat editor & gallery**:
  - `feature/cat-editor/src/main/java/`
  - `feature/cat-editor/schemas/` — Room schema exports for migration testing.
  - `feature/cat-editor/README.md` — seed→appearance parity contract with the Neko egg
    `Cat` implementations (`CatPartColors` RNG order, color tables, and the invisible `back`
    draw). Read this before changing color tables or random consumption.
- **Widget & resource rules**:
  - RemoteViews widget layouts must use concrete resource values rather than runtime-only
    Compose or theme assumptions.
  - Keep XML-driven widget metadata as the source of truth when existing flows read from XML.
  - Keep feature-specific resources inside the owning feature module; avoid adding
    cross-module `R` references when copying a small local resource is the established
    pattern.
