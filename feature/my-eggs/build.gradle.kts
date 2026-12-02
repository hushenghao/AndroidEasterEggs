plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.my_eggs"
}

dependencies {
    implementation(project(":core:theme"))
    implementation(project(":core:resources"))
    implementation(project(":core:navigation"))
    implementation(project(":core:composable"))
    implementation(project(":core:icons"))
    implementation(project(":core:icon-shape"))
    implementation(project(":core:color-picker"))
    implementation(project(":core:egg-stats"))
    implementation(project(":core:settings-state"))
    implementation(project(":core:settings-ui"))

    implementation(libs.androidx.core)
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.exifinterface)

    implementation(libs.androidx.compose.activity)
    implementation(libs.androidx.compose.lifecycle)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.compose.hilt.viewmodel)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.google.accompanist.drawablepainter)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
