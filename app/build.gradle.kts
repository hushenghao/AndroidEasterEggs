@file:Suppress("UnstableApiUsage", "AvoidDuplicateDependencies")

import com.android.build.api.variant.HostTestBuilder
import com.dede.android_eggs.dls.marketImplementation

plugins {
    id("easter.eggs.app")
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.aboutlibraries)
    alias(libs.plugins.stability.analyzer)
    alias(libs.plugins.androidx.baselineprofile)
}

android {
    namespace = "com.dede.android_eggs"

    androidResources {
        localeFilters += listOf(
            "zh", "zh-rTW", "ru", "uk-rUA",
            "en", "it", "de", "fr", "nl-rNL", "hu-rHU",
            "es", "pt", "pt-rBR", "pl-rPL", "tr-rTR", "fi-rFI",
            "in-rID", "hr-rHR", "la-rLA", "el-rGR", "no-rNO",
            "ja-rJP", "ko-rKR", "vi-rVN", "th-rTH", "fil-rPH", "lo-rLA",
            "ar-rSA", "cs-rCZ", "ta-rIN", "ro-rRO", "sv-rSE", "my-rMM",
            "bn-rBD", "sq", "bg-rBG", "fa",
        )
    }

    defaultConfig {
        applicationId = "com.dede.android_eggs"
        versionCode = 84
        versionName = "5.7.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        base.archivesName.set("easter_eggs_${versionName}_${versionCode}")

        // Language configuration only
        buildConfigField("int", "LANGUAGE_RES", androidResources.localeFilters.size.toString())
    }

    flavorDimensions += listOf("app", "track")

    productFlavors {
        create("foss") {
            dimension = "app"
        }
        create("market") {
            dimension = "app"
        }

        create("beta") {
            dimension = "track"
            versionNameSuffix = "-beta"
        }
        create("product") {
            dimension = "track"
        }
    }

    with(androidComponents) {
        onVariants(selector().withBuildType("release")) { variant ->
            with(variant.packaging.resources.excludes) {
                // Keep compose ui version for layout inspector on debug
                // https://issuetracker.google.com/issues/246355403
                add("META-INF/*.version")
            }
        }

        beforeVariants(
            selector().withFlavor("app", "market")
        ) { variantBuilder ->
            val track = variantBuilder.productFlavors[1].second
            // Enable product only for market build
            variantBuilder.enable = track == "product"
        }

        // The Baseline Profile plugin turns unit tests off on its nonMinified/benchmark variants,
        // but AGP 9.5's Compose Preview task requires them on every variant. Registered after
        // the plugin's own callback so that this one wins.
        beforeVariants { variantBuilder ->
            variantBuilder.hostTests[HostTestBuilder.UNIT_TEST_TYPE]?.enable = true
        }
    }

}

baselineProfile {
    // The rules are class/method based, so one profile in src/main/generated/baselineProfiles
    // serves every flavor; without this each variant gets its own copy in src/<variant>/.
    mergeIntoMain = true
    warnings {
        // The disabled market + beta variants are intentional, see beforeVariants above.
        disabledVariants = false
    }
}

dependencies {
    ksp(libs.kotlin.metadata.jvm)
    implementation(libs.androidx.appfunctions)
    ksp(libs.androidx.appfunctions.compiler)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.lifecycle)
    implementation(libs.androidx.viewmodel)
    implementation(libs.androidx.livedata)
    implementation(libs.androidx.startup)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.dynamicanimation)
    implementation(libs.androidx.compose.activity)
    implementation(libs.androidx.compose.lifecycle)
    implementation(libs.androidx.compose.viewmodel)
    implementation(libs.androidx.compose.hilt.viewmodel)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigationevent.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.livedata)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.google.accompanist.drawablepainter)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.dionsegijn.konfetti)
    implementation(libs.squareup.okio)
    implementation(libs.blurhash.android)
    implementation(libs.squircle.shape)
    implementation(libs.haze.blur)
    implementation(libs.material.kolor.utilities)
    debugImplementation(libs.squareup.leakcanary)
    implementation(libs.ktor.core)
    implementation(libs.ktor.android)
    implementation(libs.ktor.content.negotiation)
    implementation(libs.ktor.logging)
    implementation(libs.ktor.json)

    implementation(project(":core:local-provider"))
    implementation(project(":core:navigation"))
    implementation(project(":core:theme"))
    implementation(project(":core:icons"))
    implementation(project(":core:icon-shape"))
    implementation(project(":core:color-picker"))
    implementation(project(":core:settings-state"))
    implementation(project(":core:settings-ui"))
    implementation(project(":core:composable"))
    implementation(project(":core:shortcut"))
    implementation(project(":core:egg-stats"))
    implementation(project(":core:activity-actions"))
    implementation(project(":core:resources"))
    implementation(project(":core:alterable-adaptive-icon"))
    implementation(project(":core:custom-tab-browser"))
    implementation(project(":core:system-colors"))
    implementation(project(":core:provider"))

    implementation(project(":feature:cat-editor"))
    implementation(project(":feature:analog-clock-widget"))
    implementation(project(":feature:neko-controls-widget"))
    implementation(project(":feature:crash"))
    implementation(project(":feature:libraries-info"))
    implementation(project(":feature:my-eggs"))

    implementation(project(":eggs:RocketLauncher"))
    implementation(project(":eggs:CinnamonBun"))
    implementation(project(":eggs:Baklava"))
    implementation(project(":eggs:VanillaIceCream"))
    implementation(project(":eggs:UpsideDownCake"))
    implementation(project(":eggs:Tiramisu"))
    implementation(project(":eggs:S"))
    implementation(project(":eggs:R"))
    implementation(project(":eggs:Q"))
    implementation(project(":eggs:Pie"))
    implementation(project(":eggs:Oreo"))
    implementation(project(":eggs:Nougat"))
    implementation(project(":eggs:Marshmallow"))
    implementation(project(":eggs:Lollipop"))
    implementation(project(":eggs:KitKat"))
    implementation(project(":eggs:JellyBean"))
    implementation(project(":eggs:IceCreamSandwich"))
    implementation(project(":eggs:Honeycomb"))
    implementation(project(":eggs:Gingerbread"))
    implementation(project(":eggs:Base"))

    marketImplementation(libs.google.play.review)
    marketImplementation(libs.google.play.update)

    implementation(libs.androidx.profileinstaller)
    baselineProfile(project(":baselineprofile"))

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.nanohttpd)
    androidTestImplementation(libs.bundles.android.test)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
