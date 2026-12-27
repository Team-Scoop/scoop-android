plugins {
    id("scoop.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.feature.mypage.api"
}

dependencies {
    api(libs.navigation3.runtime)
}
