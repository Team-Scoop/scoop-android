plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.login.impl"

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(path = ":feature:login:api"))
    implementation(project(path = ":domain:auth"))
    implementation(libs.kakao.sdk.user)
}
