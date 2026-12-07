plugins {
    id("scoop.android.library")
}

android {
    namespace = "com.hachiware.scoop.core.ui"
}

dependencies {
    api(project(":core:common"))
    api(libs.lifecycle.viewmodel)
    api(libs.kotlinx.coroutines.core)
}
