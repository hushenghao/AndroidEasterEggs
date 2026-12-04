plugins {
    id("easter.eggs.compose.library")
    id("androidx.room3")
}

android {
    namespace = "com.dede.android_eggs.cat_editor"

    room3 {
        schemaDirectory("$projectDir/schemas")
    }
}

dependencies {
    implementation(project(":core:theme"))
    implementation(project(":core:resources"))
    implementation(project(":core:local-provider"))
    implementation(project(":core:navigation"))
    implementation(project(":core:icons"))
    implementation(project(":core:settings-ui"))
    implementation(project(":core:composable"))
    implementation(project(":core:color-picker"))

    implementation(libs.androidx.core)
    implementation(libs.androidx.print)
    implementation(libs.google.material)
    implementation(libs.androidx.room)
    implementation(libs.androidx.sqlite.framework)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.compose.hilt.viewmodel)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.google.accompanist.permissions)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.shreyaspatil.capturable)

    testImplementation(libs.junit)
}
