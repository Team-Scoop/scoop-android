plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.onboarding.impl"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(project(":feature:onboarding:api"))

    implementation(libs.lottie.compose)
}
