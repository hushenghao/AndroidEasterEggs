package com.dede.android_eggs.plugins

import Versions
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.dede.android_eggs.dls.android
import com.dede.android_eggs.dls.javaExtension
import com.dede.android_eggs.dls.library
import com.dede.android_eggs.dls.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension
import org.jetbrains.kotlin.gradle.dsl.kotlinExtension

abstract class AbsConfigurablePlugin(
    protected val configurable: Configurable
) : Plugin<Project> {

    constructor(
        moduleType: ModuleType,
        isHiltEnable: Boolean = false,
        isComposeEnabled: Boolean = false,
        isBaselineEnabled: Boolean = false,
    ) : this(
        Configurable(
            moduleType = moduleType,
            isHiltEnable = isHiltEnable,
            isComposeEnabled = isComposeEnabled,
            isBaselineEnabled = isBaselineEnabled,
        )
    )

    enum class ModuleType {
        APP,
        LIBRARY,
        BASIC,
    }

    data class Configurable(
        val moduleType: ModuleType,

        val isHiltEnable: Boolean = false,
        val isComposeEnabled: Boolean = false,

        val isBaselineEnabled: Boolean = false,
    )

    final override fun apply(target: Project) {
        with(target) {
            applyPlugins(configurable)

            setupToolchains(configurable)

            configureAndroid(configurable)

            // Gradle 9 fails a test task that discovers no tests. Compose modules always
            // get resource-enabled unit test components, so even modules without tests
            // have candidate classes and would fail here.
            tasks.withType<Test>().configureEach {
                failOnNoDiscoveredTests.set(false)
            }

            addDependencies(configurable)

            onApply()
        }
    }

    protected open fun Project.onApply() {}

    private fun Project.applyPlugins(configurable: Configurable) {
        with(pluginManager) {
            when (configurable.moduleType) {
                ModuleType.APP -> {
                    apply("com.android.application")
                }
                ModuleType.LIBRARY,
                ModuleType.BASIC -> {
                    apply("com.android.library")
                }
            }
            if (configurable.isHiltEnable) {
                apply("com.google.devtools.ksp")
                apply("com.google.dagger.hilt.android")
            }
            if (configurable.isComposeEnabled) {
                apply("org.jetbrains.kotlin.plugin.compose")
            }
        }
    }

    @Suppress("UNUSED_PARAMETER")
    private fun Project.setupToolchains(configurable: Configurable) {
        javaExtension.toolchain {
            languageVersion.set(Versions.JAVA_VERSION)
        }

        kotlinExtension.jvmToolchain {
            languageVersion.set(Versions.JAVA_VERSION)
        }

        extensions.configure<KotlinAndroidExtension>("kotlin") {
            compilerOptions {
                freeCompilerArgs.add(
                    // https://kotlinlang.org/docs/whatsnew24.html#support-for-collection-literals
                    "-Xcollection-literals",
                )
            }
        }
    }

    private fun Project.configureAndroid(configurable: Configurable) {
        android<CommonExtension> {
            compileSdk(Versions.compileSdk)

            // java.time needs API 26; core library desugaring backports it to
            // minSdk. Declaring it here also makes lint's fatal NewApi check
            // accept desugared API usage in every module.
            compileOptions.isCoreLibraryDesugaringEnabled = true

            with(defaultConfig) {
                minSdk = Versions.MIN_SDK
            }

            with(buildFeatures) {
                buildConfig = configurable.moduleType == ModuleType.APP
                compose = configurable.isComposeEnabled
            }

            // AGP 9.5 registers GenerateComposePreviewRunfilesTask on every
            // Compose-enabled module and the task requires a resource-enabled
            // unit test component for every variant. Keep this even though AGP
            // 9.5.2 fixed the registration crash (#572377862): without it the
            // preview task fails with "Android resources are excluded from
            // unit tests". Property chain: CommonExtension has no
            // testOptions{} DSL function.
            if (configurable.isComposeEnabled) {
                testOptions.unitTests.isIncludeAndroidResources = true
            }

            when (configurable.moduleType) {
                ModuleType.APP -> {
                    with(this as ApplicationExtension) {
                        defaultConfig {
                            targetSdk(Versions.targetSdk)
                        }
                    }
                }
                ModuleType.LIBRARY,
                ModuleType.BASIC -> {
                    with(this as LibraryExtension) {
                        val consumerRulesFile = file("consumer-rules.pro")
                        if (consumerRulesFile.exists()) {
                            defaultConfig {
                                consumerProguardFiles("consumer-rules.pro")
                            }
                        }

                        buildTypes {
                            release {
                                isMinifyEnabled = false
                                proguardFiles(
                                    getDefaultProguardFile("proguard-android-optimize.txt"),
                                    "proguard-rules.pro"
                                )
                            }
                        }
                    }
                }
            }

            with(lint) {
                fatal += listOf("NewApi", "InlinedApi")
                //checkReleaseBuilds = false
                if (configurable.isBaselineEnabled) {
                    baseline = project.file("lint-baseline.xml")
                }
            }

        }
    }

    private fun Project.addDependencies(configurable: Configurable) {
        dependencies {
            "coreLibraryDesugaring"(libs.library("desugar.jdk.libs"))

            when (configurable.moduleType) {
                ModuleType.APP,
                ModuleType.LIBRARY -> {
                    "implementation"(project(":core:basic"))
                }
                ModuleType.BASIC -> {
                    "api"(project(":jvm-basic"))
                }
            }
            if (configurable.isHiltEnable) {
                "implementation"(libs.library("hilt.android"))
                "ksp"(libs.library("hilt.compiler"))
            }
            if (configurable.isComposeEnabled) {
                "implementation"(platform(libs.library("androidx.compose.bom")))
                "implementation"("androidx.compose.foundation:foundation")
                "implementation"("androidx.compose.ui:ui")
            }
        }
    }
}
