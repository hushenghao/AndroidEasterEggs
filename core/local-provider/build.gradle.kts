plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.local_provider"
}

dependencies {
    implementation(project(":core:custom-tab-browser"))

}
