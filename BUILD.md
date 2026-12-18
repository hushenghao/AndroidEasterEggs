# Building and Installing

## Modularization

<!-- modularization-graph:start -->
```mermaid
flowchart LR
    app(":app")
    baselineprofile(":baselineprofile")
    jvm_basic(":jvm-basic")

    subgraph core[":core"]
        core_activity_actions(":core:activity-actions")
        core_alterable_adaptive_icon(":core:alterable-adaptive-icon")
        core_analog_clock(":core:analog-clock")
        core_basic(":core:basic")
        core_color_picker(":core:color-picker")
        core_composable(":core:composable")
        core_custom_tab_browser(":core:custom-tab-browser")
        core_egg_stats(":core:egg-stats")
        core_icon_shape(":core:icon-shape")
        core_icons(":core:icons")
        core_local_provider(":core:local-provider")
        core_navigation(":core:navigation")
        core_provider(":core:provider")
        core_resources(":core:resources")
        core_settings_state(":core:settings-state")
        core_settings_ui(":core:settings-ui")
        core_shortcut(":core:shortcut")
        core_system_colors(":core:system-colors")
        core_theme(":core:theme")
    end

    subgraph feature[":feature"]
        feature_analog_clock_widget(":feature:analog-clock-widget")
        feature_cat_editor(":feature:cat-editor")
        feature_crash(":feature:crash")
        feature_libraries_info(":feature:libraries-info")
        feature_my_eggs(":feature:my-eggs")
        feature_neko_controls_widget(":feature:neko-controls-widget")
    end

    subgraph eggs[":eggs"]
        eggs_android_next(":eggs:AndroidNext")
        eggs_baklava(":eggs:Baklava")
        eggs_base(":eggs:Base")
        eggs_cinnamon_bun(":eggs:CinnamonBun")
        eggs_gingerbread(":eggs:Gingerbread")
        eggs_honeycomb(":eggs:Honeycomb")
        eggs_ice_cream_sandwich(":eggs:IceCreamSandwich")
        eggs_jelly_bean(":eggs:JellyBean")
        eggs_kit_kat(":eggs:KitKat")
        eggs_lollipop(":eggs:Lollipop")
        eggs_marshmallow(":eggs:Marshmallow")
        eggs_nougat(":eggs:Nougat")
        eggs_oreo(":eggs:Oreo")
        eggs_pie(":eggs:Pie")
        eggs_q(":eggs:Q")
        eggs_r(":eggs:R")
        eggs_rocket_launcher(":eggs:RocketLauncher")
        eggs_s(":eggs:S")
        eggs_tiramisu(":eggs:Tiramisu")
        eggs_upside_down_cake(":eggs:UpsideDownCake")
        eggs_vanilla_ice_cream(":eggs:VanillaIceCream")
    end

    subgraph script[":script"]
        script_compose_material_icons_generator(":script:compose-material-icons-generator")
        script_emoji_svg_xml_convertor(":script:emoji-svg-xml-convertor")
    end

    classDef appModule fill:#ffebee,stroke:#ff1744,color:#ff1744,rx:8,ry:8
    classDef baseModule fill:#f9fafb,stroke:#6b7280,color:#6b7280,rx:8,ry:8
    classDef coreModule fill:#eff6ff,stroke:#2f80ed,color:#2f80ed,rx:8,ry:8
    classDef featureModule fill:#f0fdf4,stroke:#27ae60,color:#27ae60,rx:8,ry:8
    classDef eggsModule fill:#fff7ed,stroke:#f2994a,color:#f2994a,rx:8,ry:8
    classDef scriptModule fill:#faf5ff,stroke:#9b51e0,color:#9b51e0,rx:8,ry:8

    class app appModule
    class baselineprofile,jvm_basic baseModule
    class core_activity_actions,core_alterable_adaptive_icon,core_analog_clock,core_basic,core_color_picker,core_composable,core_custom_tab_browser,core_egg_stats,core_icon_shape,core_icons,core_local_provider,core_navigation,core_provider,core_resources,core_settings_state,core_settings_ui,core_shortcut,core_system_colors,core_theme coreModule
    class feature_analog_clock_widget,feature_cat_editor,feature_crash,feature_libraries_info,feature_my_eggs,feature_neko_controls_widget featureModule
    class eggs_android_next,eggs_baklava,eggs_base,eggs_cinnamon_bun,eggs_gingerbread,eggs_honeycomb,eggs_ice_cream_sandwich,eggs_jelly_bean,eggs_kit_kat,eggs_lollipop,eggs_marshmallow,eggs_nougat,eggs_oreo,eggs_pie,eggs_q,eggs_r,eggs_rocket_launcher,eggs_s,eggs_tiramisu,eggs_upside_down_cake,eggs_vanilla_ice_cream eggsModule
    class script_compose_material_icons_generator,script_emoji_svg_xml_convertor scriptModule

    style core fill:#f8fbff,stroke:#2f80ed,color:#2f80ed,rx:8,ry:8
    style feature fill:#f8fffa,stroke:#27ae60,color:#27ae60,rx:8,ry:8
    style eggs fill:#fffaf4,stroke:#f2994a,color:#f2994a,rx:8,ry:8
    style script fill:#fdfaff,stroke:#9b51e0,color:#9b51e0,rx:8,ry:8

    app --> baselineprofile
    app --> core_activity_actions
    app --> core_alterable_adaptive_icon
    app --> core_basic
    app --> core_color_picker
    app --> core_composable
    app --> core_custom_tab_browser
    app --> core_egg_stats
    app --> core_icon_shape
    app --> core_icons
    app --> core_local_provider
    app --> core_navigation
    app --> core_provider
    app --> core_resources
    app --> core_settings_state
    app --> core_settings_ui
    app --> core_shortcut
    app --> core_system_colors
    app --> core_theme
    app --> eggs_android_next
    app --> eggs_baklava
    app --> eggs_base
    app --> eggs_cinnamon_bun
    app --> eggs_gingerbread
    app --> eggs_honeycomb
    app --> eggs_ice_cream_sandwich
    app --> eggs_jelly_bean
    app --> eggs_kit_kat
    app --> eggs_lollipop
    app --> eggs_marshmallow
    app --> eggs_nougat
    app --> eggs_oreo
    app --> eggs_pie
    app --> eggs_q
    app --> eggs_r
    app --> eggs_rocket_launcher
    app --> eggs_s
    app --> eggs_tiramisu
    app --> eggs_upside_down_cake
    app --> eggs_vanilla_ice_cream
    app --> feature_analog_clock_widget
    app --> feature_cat_editor
    app --> feature_crash
    app --> feature_libraries_info
    app --> feature_my_eggs
    app --> feature_neko_controls_widget
    baselineprofile --> app
    core_activity_actions --> core_basic
    core_activity_actions --> core_composable
    core_activity_actions --> core_egg_stats
    core_activity_actions --> core_resources
    core_activity_actions --> core_shortcut
    core_activity_actions --> eggs_baklava
    core_activity_actions --> eggs_cinnamon_bun
    core_activity_actions --> eggs_ice_cream_sandwich
    core_activity_actions --> eggs_jelly_bean
    core_activity_actions --> eggs_kit_kat
    core_activity_actions --> eggs_lollipop
    core_activity_actions --> eggs_marshmallow
    core_activity_actions --> eggs_nougat
    core_activity_actions --> eggs_oreo
    core_activity_actions --> eggs_r
    core_activity_actions --> eggs_s
    core_activity_actions --> eggs_tiramisu
    core_alterable_adaptive_icon --> core_basic
    core_analog_clock --> jvm_basic
    core_analog_clock --> core_basic
    core_analog_clock --> core_system_colors
    core_basic --> jvm_basic
    core_basic --> core_provider
    core_color_picker --> core_basic
    core_color_picker --> core_composable
    core_color_picker --> core_icon_shape
    core_composable --> core_basic
    core_composable --> core_local_provider
    core_composable --> core_navigation
    core_composable --> core_resources
    core_composable --> core_theme
    core_custom_tab_browser --> core_basic
    core_custom_tab_browser --> core_system_colors
    core_egg_stats --> core_basic
    core_icon_shape --> core_basic
    core_icon_shape --> core_settings_state
    core_icons --> core_basic
    core_local_provider --> core_basic
    core_local_provider --> core_custom_tab_browser
    core_navigation --> core_basic
    core_navigation --> core_local_provider
    core_provider --> jvm_basic
    core_resources --> core_basic
    core_settings_state --> core_basic
    core_settings_ui --> core_basic
    core_settings_ui --> core_icon_shape
    core_shortcut --> core_alterable_adaptive_icon
    core_shortcut --> core_basic
    core_shortcut --> core_resources
    core_system_colors --> jvm_basic
    core_system_colors --> core_basic
    core_theme --> core_basic
    core_theme --> core_settings_state
    core_theme --> core_system_colors
    eggs_android_next --> core_alterable_adaptive_icon
    eggs_android_next --> core_basic
    eggs_android_next --> core_composable
    eggs_android_next --> core_custom_tab_browser
    eggs_android_next --> core_icon_shape
    eggs_android_next --> core_navigation
    eggs_baklava --> core_basic
    eggs_base --> core_basic
    eggs_base --> core_composable
    eggs_base --> core_theme
    eggs_cinnamon_bun --> core_basic
    eggs_gingerbread --> core_basic
    eggs_honeycomb --> core_basic
    eggs_ice_cream_sandwich --> core_basic
    eggs_jelly_bean --> core_basic
    eggs_jelly_bean --> core_system_colors
    eggs_kit_kat --> core_basic
    eggs_lollipop --> core_basic
    eggs_marshmallow --> core_basic
    eggs_nougat --> core_basic
    eggs_oreo --> core_basic
    eggs_pie --> core_basic
    eggs_q --> core_basic
    eggs_q --> core_system_colors
    eggs_r --> core_basic
    eggs_rocket_launcher --> core_basic
    eggs_rocket_launcher --> core_composable
    eggs_rocket_launcher --> core_resources
    eggs_s --> core_analog_clock
    eggs_s --> core_basic
    eggs_s --> core_system_colors
    eggs_tiramisu --> jvm_basic
    eggs_tiramisu --> core_analog_clock
    eggs_tiramisu --> core_basic
    eggs_tiramisu --> core_system_colors
    eggs_upside_down_cake --> core_basic
    eggs_vanilla_ice_cream --> core_basic
    feature_analog_clock_widget --> core_basic
    feature_analog_clock_widget --> core_composable
    feature_analog_clock_widget --> core_icons
    feature_analog_clock_widget --> core_resources
    feature_analog_clock_widget --> core_settings_ui
    feature_analog_clock_widget --> core_system_colors
    feature_analog_clock_widget --> core_theme
    feature_cat_editor --> core_basic
    feature_cat_editor --> core_color_picker
    feature_cat_editor --> core_composable
    feature_cat_editor --> core_icons
    feature_cat_editor --> core_local_provider
    feature_cat_editor --> core_navigation
    feature_cat_editor --> core_resources
    feature_cat_editor --> core_settings_ui
    feature_cat_editor --> core_theme
    feature_crash --> core_basic
    feature_crash --> core_theme
    feature_libraries_info --> core_basic
    feature_libraries_info --> core_composable
    feature_libraries_info --> core_custom_tab_browser
    feature_libraries_info --> core_navigation
    feature_libraries_info --> core_resources
    feature_libraries_info --> core_theme
    feature_my_eggs --> core_basic
    feature_my_eggs --> core_color_picker
    feature_my_eggs --> core_composable
    feature_my_eggs --> core_egg_stats
    feature_my_eggs --> core_icon_shape
    feature_my_eggs --> core_icons
    feature_my_eggs --> core_navigation
    feature_my_eggs --> core_resources
    feature_my_eggs --> core_settings_state
    feature_my_eggs --> core_settings_ui
    feature_my_eggs --> core_theme
    feature_neko_controls_widget --> core_basic
    feature_neko_controls_widget --> core_settings_ui
    feature_neko_controls_widget --> core_theme
    script_emoji_svg_xml_convertor --> jvm_basic

    linkStyle 0,46 stroke:#6b7280,stroke-width:2px
    linkStyle 1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,47,48,49,50,51,52,53,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100 stroke:#2f80ed,stroke-width:2px
    linkStyle 19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,101,102,103,104,105,106,107,108,109,110,111,112,113,114,115,116,117,118,119,120,121,122,123,124,125,126,127,128,129,130,131,132,133,134,135,136,137 stroke:#f2994a,stroke-width:2px
    linkStyle 40,41,42,43,44,45,138,139,140,141,142,143,144,145,146,147,148,149,150,151,152,153,154,155,156,157,158,159,160,161,162,163,164,165,166,167,168,169,170,171,172,173,174,175 stroke:#27ae60,stroke-width:2px
    linkStyle 176 stroke:#9b51e0,stroke-width:2px
```
<!-- modularization-graph:end -->

## Requested

* Java 17
* Android SDK

Specify your Android SDK path either using the `ANDROID_HOME` environment variable, or by filling out the `sdk.dir` property in `local.properties`.

Signing can be done automatically using `key.properties` as follows:

```properties
storeFile=path/to/keystore.jks
storePassword=store-password
keyAlias=key-alias
keyPassword=key-password
```

## Build

Run `./gradlew app:assembleFossProductRelease` to build the package, which can be installed using the Android package manager.
