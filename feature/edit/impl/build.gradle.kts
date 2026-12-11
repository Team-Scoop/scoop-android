// 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.feature")
}

android {
    namespace = "com.hachiware.scoop.feature.edit.impl"
}

dependencies {
    implementation(project(":domain:edit"))
    implementation(project(":feature:edit:api"))

    implementation(libs.activity.compose)
}
