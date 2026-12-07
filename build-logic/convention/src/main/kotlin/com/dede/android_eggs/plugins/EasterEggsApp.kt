package com.dede.android_eggs.plugins

import com.android.build.api.dsl.ApplicationExtension
import com.dede.android_eggs.dls.android
import com.dede.android_eggs.dls.keyprops
import com.dede.android_eggs.tasks.CheckManifestPermissionsTask
import com.dede.android_eggs.tasks.UpdateChangelogsTask
import com.dede.android_eggs.tasks.UpdateModularizationGraphTask
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class EasterEggsApp : AbsConfigurablePlugin(
    moduleType = ModuleType.APP,
    isHiltEnable = true,
    isComposeEnabled = true
) {

    override fun Project.onApply() {
        android<ApplicationExtension> {

            signingConfigs {
                if (keyprops.isEmpty) return@signingConfigs
                create("release") {
                    keyAlias = keyprops.getProperty("keyAlias")
                    keyPassword = keyprops.getProperty("keyPassword")
                    storeFile = file(keyprops.getProperty("storeFile"))
                    storePassword = keyprops.getProperty("storePassword")
                    enableV3Signing = true
                    enableV4Signing = true
                }
            }

            buildTypes {
                val config =
                    signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
                debug {
                    signingConfig = config
                    // vcsInfo.include = true
                }
                release {
                    isShrinkResources = true
                    isMinifyEnabled = true
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro"
                    )
                    signingConfig = config
                }
            }

            packaging {
                resources.excludes += listOf(
                    "META-INF/NOTICE.*",
                    "META-INF/LICENSE",
                    "META-INF/**/LICENSE.txt",
                    "META-INF/**/*.properties",
                    "kotlin/**.kotlin_builtins",
                    "DebugProbesKt.bin",
                )
            }

            dependenciesInfo {
                // https://developer.android.com/build/dependencies#dependency-info-play
                // Disables dependency metadata when building APKs.
                includeInApk = false
            }
        }

        dependencies {
            val enableAndroidNext = providers.gradleProperty(KEY_ENABLE_ANDROID_NEXT).orNull?.toBoolean()
            println("Enable Android Next: $enableAndroidNext")
            if (enableAndroidNext == true) {
                add("implementation", project(":eggs:AndroidNext"))
            }
        }

        registerTasks()
    }

    private fun Project.registerTasks() {
        UpdateChangelogsTask.register(this)
        UpdateModularizationGraphTask.register(rootProject)
        CheckManifestPermissionsTask.register(this)
    }


    companion object {
        private const val KEY_ENABLE_ANDROID_NEXT = "eggs.androidNext.enable"
    }
}
