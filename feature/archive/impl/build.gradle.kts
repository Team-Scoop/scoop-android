// 보관함 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.archive.impl"
}

dependencies {
    implementation(project(":feature:archive:api"))
    implementation(project(":domain:archive"))
    implementation(project(":domain:sticker"))
    implementation(project(":domain:template"))
    implementation(libs.activity.compose)
    implementation(libs.androidx.core)

    testImplementation(libs.junit)
}
