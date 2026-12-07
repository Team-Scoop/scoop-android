plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.gradle.android)
    implementation(libs.gradle.compose)

    implementation(libs.gradle.hilt)
    implementation(libs.gradle.ksp)
}
