plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.alterable_adaptive_icon"
}

dependencies {
    implementation(libs.androidx.core)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.google.accompanist.drawablepainter)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)
}