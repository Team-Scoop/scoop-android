// 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.library")
    id("scoop.android.compose")
    id("scoop.android.hilt")
}

android {
    namespace = "com.hachiware.scoop.feature.sample.impl"
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":domain:sample"))
    implementation(libs.hilt.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    implementation(libs.paging.compose)
    api(libs.navigation3.runtime)
    implementation(project(":feature:sample:api"))
}
