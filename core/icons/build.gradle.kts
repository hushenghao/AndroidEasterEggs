plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.ui.composes.icons"
}

dependencies {
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
}
