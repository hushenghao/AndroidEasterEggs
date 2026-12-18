package com.dede.android_eggs.plugins

import com.android.build.api.dsl.ApplicationExtension
import com.dede.android_eggs.dls.android
import com.dede.android_eggs.dls.loadRootProperties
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
        // key.properties lives in the root project directory. Read it through the
        // isolated root view so Isolated Projects never observes another project's
        // mutable state.
        val keyProperties = loadRootProperties("key.properties")

        android<ApplicationExtension> {

            signingConfigs {
                if (keyProperties.isEmpty) return@signingConfigs
                create("release") {
                    keyAlias = keyProperties.getProperty("keyAlias")
                    keyPassword = keyProperties.getProperty("keyPassword")
                    storeFile = file(keyProperties.getProperty("storeFile"))
                    storePassword = keyProperties.getProperty("storePassword")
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
                    optimization {
                        enable = true
                    }
                    proguardFiles("proguard-rules.pro")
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
        // The modularization graph task reads every project's configurations and
        // therefore cannot run with Isolated Projects enabled.
        if (!isIsolatedProjectsEnabled()) {
            UpdateModularizationGraphTask.register(rootProject)
        }
        CheckManifestPermissionsTask.register(this)
    }

    private fun Project.isIsolatedProjectsEnabled(): Boolean {
        return listOf(
            "org.gradle.isolated-projects",
            "org.gradle.unsafe.isolated-projects",
        ).any { property ->
            val value = providers.systemProperty(property).orNull
                ?: providers.gradleProperty(property).orNull
            value?.toBoolean() == true
        }
    }

    companion object {
        private const val KEY_ENABLE_ANDROID_NEXT = "eggs.androidNext.enable"
    }
}
