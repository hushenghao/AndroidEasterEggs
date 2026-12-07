plugins {
    id("easter.eggs.basic.library")
}

android {
    namespace = "com.dede.basic.provider"
}

dependencies {
    implementation(libs.androidx.annotation)
    testImplementation(libs.junit)
}
