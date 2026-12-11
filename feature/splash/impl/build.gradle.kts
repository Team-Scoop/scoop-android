plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.splash.impl"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }
}

dependencies {
    implementation(project(":feature:splash:api"))

    implementation(libs.lottie.compose)
}
