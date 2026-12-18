plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.icon_shape"
}

dependencies {
    implementation(project(":core:settings-state"))

    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.shapes)
    implementation(libs.squircle.shape)
}
