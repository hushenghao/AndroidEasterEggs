plugins {
    id("easter.eggs.compose.library")
}

android {
    namespace = "com.dede.android_eggs.composable"
}

dependencies {
    implementation(project(":core:basic"))
    implementation(project(":core:theme"))
    implementation(project(":core:resources"))
    implementation(project(":core:navigation"))
    implementation(project(":core:local-provider"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.compose.activity)
    implementation(libs.google.accompanist.drawablepainter)

    implementation(libs.haze.blur)
    implementation(libs.dionsegijn.konfetti)

    testImplementation(libs.junit)
}
