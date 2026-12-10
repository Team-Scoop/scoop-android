plugins {
    id("scoop.android.library")
    id("scoop.android.compose")
    id("scoop.android.coroutines")
}

android {
    namespace = "com.hachiware.scoop.feature.splash.impl"
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":feature:splash:api"))

    api(libs.navigation3.runtime)
}
