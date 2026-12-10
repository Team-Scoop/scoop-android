plugins {
    id("scoop.android.library")
    id("scoop.android.compose")
}

android {
    namespace = "com.hachiware.scoop.feature.splash.impl"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:resource"))
    implementation(project(":feature:splash:api"))

    implementation(libs.lottie.compose)
    api(libs.navigation3.runtime)
}
