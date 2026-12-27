plugins {
    id("scoop.android.library")
    id("scoop.android.compose")
}

android {
    namespace = "com.hachiware.scoop.core.ui"
}

dependencies {
    api(project(":core:common"))
    api(libs.lifecycle.viewmodel)
    api(libs.kotlinx.coroutines.core)

    implementation(libs.navigation3.ui)

    testImplementation(libs.junit)
}
