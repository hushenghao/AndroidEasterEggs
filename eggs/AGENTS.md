# Easter Egg Modules (`:eggs:*`)

These modules preserve or adapt Android platform Easter egg implementations. Prefer minimal
changes when editing AOSP-derived code, and preserve original package structure and behavior
unless compatibility (`minSdk`, API changes) requires otherwise.

## Module Reference Table

| Module | Android Version | API | Egg Name | Plugin | Resource Prefix | Build File Type |
|--------|-----------------|-----|----------|--------|-----------------|-----------------|
| `:eggs:Gingerbread` | 2.3 | 9–10 | — | library | `g_` | Groovy `.gradle` |
| `:eggs:Honeycomb` | 3.0–3.2 | 11–13 | — | library | `h_` | Groovy `.gradle` |
| `:eggs:IceCreamSandwich` | 4.0 | 14–15 | Nyandroid | library | `i_` | Groovy `.gradle` |
| `:eggs:JellyBean` | 4.1–4.3 | 16–18 | BeanBag | library | `j_` | Groovy `.gradle` |
| `:eggs:KitKat` | 4.4–4.4W | 19–20 | Dessert Case | library | `k_` | Groovy `.gradle` |
| `:eggs:Lollipop` | 5.0–5.1 | 21–22 | L Land | library | `l_` | Groovy `.gradle` |
| `:eggs:Marshmallow` | 6.0 | 23 | Marshmallow Land | library | `m_` | Groovy `.gradle` |
| `:eggs:Nougat` | 7.0–7.1 | 24–25 | Neko | library | `n_` | Groovy `.gradle` |
| `:eggs:Oreo` | 8.0–8.1 | 26–27 | Octopus | library | `o_` | Groovy `.gradle` |
| `:eggs:Pie` | 9 | 28 | PAINT.APK | library | `p_` | Groovy `.gradle` |
| `:eggs:Q` | 10 | 29 | Icon Quiz | library | `q_` | Groovy `.gradle` |
| `:eggs:R` | 11 | 30 | Cat Controls | library | `r_` | Groovy `.gradle` |
| `:eggs:S` | 12–12L | 31–32 | Paint Chips | library | `s_` | Groovy `.gradle` |
| `:eggs:Tiramisu` | 13 | 33 | Paint Chips | library | `t_` | Groovy `.gradle` |
| `:eggs:UpsideDownCake` | 14 | 34 | Landroid | compose.library | `u_` | Kotlin `.gradle.kts` |
| `:eggs:VanillaIceCream` | 15 | 35 | Landroid | compose.library | `v_` | Kotlin `.gradle.kts` |
| `:eggs:Baklava` | 16–16.1 | 36–36.1 | Landroid | compose.library | `baklava_` | Kotlin `.gradle.kts` |
| `:eggs:CinnamonBun` | 17–17.2 | 37–37.2 | Cinnamon Bun | compose.library | `cinnamon_bun_` | Kotlin `.gradle.kts` |
| `:eggs:AndroidNext` | (future) | — | — | compose.library | — | Kotlin `.gradle.kts` |
| `:eggs:Base` | 1.0–2.2 | 1–8 | Shared base code | compose.library | `b_` | Kotlin `.gradle.kts` |
| `:eggs:RocketLauncher` | — | — | Legacy launcher | library | — | Kotlin `.gradle.kts` |

## Key Notes

- **Plugin & build-file threshold**: `Gingerbread` through `Tiramisu` use
  `easter.eggs.library` (non-Compose) and Groovy `build.gradle`. `UpsideDownCake` and later
  use `easter.eggs.compose.library` (Compose) and Kotlin `build.gradle.kts`.
- **`:eggs:AndroidNext`**: always included in `settings.gradle.kts`, but `:app` only depends
  on it when `eggs.androidNext.enable=true` in `gradle.properties` (`EasterEggsApp.kt`).
- **`:eggs:RocketLauncher`**: launcher/dream-related legacy code used by older eggs.
- **`:eggs:Base`**: shared base module for egg-internal utilities.
- **Local READMEs**: 18 eggs have local `README.md` files with version-specific context
  (including [AndroidNext/README.md](AndroidNext/README.md); `Base`, `CinnamonBun`, and
  `RocketLauncher` do not).
- **Neko eggs (`Nougat`, `R`, `S`, `Tiramisu`)**: keep `Cat.java` seed/color consumption
  aligned with `feature/cat-editor/README.md`.

## Adding or Syncing an Easter Egg

Use the `.agents/skills/sync-android-egg/SKILL.md` skill for the full end-to-end checklist
and AOSP sync workflow (module creation, `minSdk` compatibility guards, resource prefixes,
Hilt/DI wiring, permissions, `settings.gradle.kts`, `app/build.gradle.kts`, and
`baselineprofile/.../Eggs.kt`). Update the table above when a new egg module is added.
