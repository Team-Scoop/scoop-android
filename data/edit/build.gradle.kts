plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
    id("scoop.android.coroutines")
}

android {
    namespace = "com.hachiware.scoop.data.edit"
}

dependencies {
    implementation(libs.androidx.core)
}
