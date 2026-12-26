plugins {
    id("scoop.android.application")
    id("scoop.android.hilt")
    id("scoop.android.compose")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.feature.intake.demo"

    defaultConfig {
        applicationId = "com.hachiware.scoop.intake.demo"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":core:datastore"))
    implementation(project(":core:ui"))
    implementation(project(":domain:sticker"))
    implementation(project(":data:sticker"))
    implementation(project(":feature:intake:api"))
    implementation(project(":feature:intake:impl"))

    implementation(libs.activity.compose)
    implementation(libs.hilt.viewmodel.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.navigation3)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.mediapipe.tasks.vision)

    testImplementation(libs.junit)
}
