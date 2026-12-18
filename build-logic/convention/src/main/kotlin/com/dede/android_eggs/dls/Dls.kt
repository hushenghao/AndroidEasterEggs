@file:Suppress("SpellCheckingInspection", "ObjectPropertyName", "UnstableApiUsage")

package com.dede.android_eggs.dls

import com.android.build.api.dsl.CommonExtension
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.getByName
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.io.readProperties
import java.io.File
import java.util.Properties

fun Project.loadRootProperties(path: String): Properties {
    return loadProperties(isolated.rootProject.projectDirectory.file(path).asFile)
}

fun loadProperties(file: File): Properties {
    return if (file.exists()) file.toPath().readProperties() else Properties()
}

fun Properties.getBoolean(key: String, defaultValue: Boolean = false): Boolean {
    return getProperty(key)?.toBooleanStrictOrNull() ?: defaultValue
}

val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

fun VersionCatalog.library(name: String) = findLibrary(name).get()

fun DependencyHandler.marketImplementation(dependencyNotation: Any): Dependency? =
    add("marketImplementation", dependencyNotation)

val Project.javaExtension: JavaPluginExtension
    get() = extensions.getByName<JavaPluginExtension>("java")

fun Project.androidAppComponent(): ApplicationAndroidComponentsExtension? =
    extensions.findByType(ApplicationAndroidComponentsExtension::class.java)

fun <T : CommonExtension> Project.android(action: Action<out T>) {
    extensions.configure("android", action)
}

const val EGG_TASK_GROUP = "egg"
