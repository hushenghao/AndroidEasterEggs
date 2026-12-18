plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.android_cinnamon_bun.egg"
    resourcePrefix = "cinnamon_bun_"
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core)
    implementation(libs.androidx.window)

    implementation(libs.androidx.compose.activity)
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
