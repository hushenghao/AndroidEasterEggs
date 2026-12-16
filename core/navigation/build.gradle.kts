plugins {
    id("easter.eggs.compose.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.dede.android_eggs.navigation"

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(project(":core:local-provider"))

    implementation(libs.androidx.navigation3.runtime)

    testImplementation(libs.junit)
}