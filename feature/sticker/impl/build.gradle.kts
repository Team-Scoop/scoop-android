// 스티커 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.sticker.impl"
}

dependencies {
    implementation(project(path = ":domain:sticker"))
    implementation(project(path = ":domain:template"))
    implementation(project(path = ":feature:sticker:api"))

    implementation(libs.activity.compose)
    implementation(libs.lottie.compose)
}
