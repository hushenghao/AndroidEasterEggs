@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        includeBuild("build-logic")
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        maven("https://jitpack.io") { name = "JitPack" }
    }
}

include(
    ":app",
    ":baselineprofile",

    ":core:composable",
    ":core:theme",
    ":core:navigation",
    ":core:local-provider",
    ":core:resources",
    ":core:icons",
    ":core:activity-actions",
    ":core:icon-shape",
    ":core:color-picker",
    ":core:settings-state",
    ":core:settings-ui",
    ":core:shortcut",
    ":core:egg-stats",
    ":core:alterable-adaptive-icon",
    ":core:custom-tab-browser",
    ":core:system-colors",
    ":core:analog-clock",
    ":core:provider",
    ":core:basic",

    ":feature:cat-editor",
    ":feature:analog-clock-widget",
    ":feature:neko-controls-widget",
    ":feature:crash",
    ":feature:libraries-info",
    ":feature:my-eggs",

    ":jvm-basic",

    ":eggs:Base",
    ":eggs:Gingerbread",
    ":eggs:Honeycomb",
    ":eggs:IceCreamSandwich",
    ":eggs:JellyBean",
    ":eggs:KitKat",
    ":eggs:Lollipop",
    ":eggs:Marshmallow",
    ":eggs:Nougat",
    ":eggs:Oreo",
    ":eggs:Pie",
    ":eggs:Q",
    ":eggs:R",
    ":eggs:S",
    ":eggs:Tiramisu",
    ":eggs:UpsideDownCake",
    ":eggs:VanillaIceCream",
    ":eggs:Baklava",
    ":eggs:CinnamonBun",
    ":eggs:AndroidNext",
    ":eggs:RocketLauncher",

    ":script:compose-material-icons-generator",
    ":script:emoji-svg-xml-convertor",
)
rootProject.name = "AndroidEasterEggs"
