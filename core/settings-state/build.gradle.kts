plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.settings_state"
}

dependencies {
    implementation(libs.androidx.compose.runtime)
}
