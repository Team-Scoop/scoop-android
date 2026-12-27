plugins {
    id("scoop.android.feature")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.feature.mypage.impl"
}

dependencies {
    implementation(project(path = ":domain:auth"))
    implementation(project(path = ":feature:mypage:api"))

    testImplementation(libs.junit)
}
