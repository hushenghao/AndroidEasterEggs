plugins {
    id("easter.eggs.basic.library")
}

android {
    namespace = "com.dede.android_eggs.system_colors"
}

dependencies {
    implementation(project(":core:basic"))
    implementation(libs.material.kolor.utilities)
    implementation(libs.androidx.core)
    implementation(libs.androidx.startup)
    testImplementation(libs.junit)
}
