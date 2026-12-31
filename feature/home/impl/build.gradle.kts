// 홈 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.home.impl"
}

dependencies {
    implementation(project(":domain:sticker"))
    implementation(project(":domain:template"))
    implementation(project(":feature:home:api"))

    implementation(libs.activity.compose)
}
