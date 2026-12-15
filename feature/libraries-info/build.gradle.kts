plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.libraries_info"
}

dependencies {
    implementation(project(":core:theme"))
    implementation(project(":core:resources"))
    implementation(project(":core:navigation"))
    implementation(project(":core:composable"))
    implementation(project(":core:custom-tab-browser"))

    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.compose.lifecycle)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.aboutlibraries.m3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
