// 본 앱과 별도로 설치할 수 있는 실행 모듈이다. 데모에서 같은 피처의 api와 impl을 조합한다.
plugins {
    id("scoop.android.application")
    id("scoop.android.hilt")
    id("scoop.android.compose")
}

android {
    namespace = "com.hachiware.scoop.feature.mypage.demo"

    defaultConfig {
        applicationId = "com.hachiware.scoop.mypage.demo"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(path = ":domain:auth"))
    implementation(project(path = ":feature:mypage:api"))
    implementation(project(path = ":feature:mypage:impl"))

    implementation(libs.activity.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.navigation3)
}
