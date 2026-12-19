// 스티커 가져오기 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.intake.impl"
}

dependencies {
    implementation(project(":feature:intake:api"))

    implementation(libs.activity.compose)
}
