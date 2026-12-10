// 화면과 Navigation 3 등록 함수를 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.library")
    id("scoop.android.compose")
    id("scoop.android.hilt")
}

android {
    namespace = "com.hachiware.scoop.feature.edit.impl"
}

dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:resource"))
    implementation(project(":core:ui"))
    implementation(project(":domain:edit"))
    implementation(libs.activity.compose)
    implementation(libs.hilt.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)

    api(libs.navigation3.runtime)
    implementation(project(":feature:edit:api"))
}
