plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.data.auth"
}

dependencies {
    implementation(libs.kakao.sdk.user)
    implementation(project(path = ":core:common"))
    implementation(project(path = ":core:network"))
    implementation(project(path = ":core:datastore"))

    testImplementation(libs.junit)
}
