// 본 앱과 별도로 설치할 수 있는 실행 모듈이다. 데모에서 같은 피처의 api와 impl을 조합한다.
plugins {
    id("scoop.android.application")
    id("scoop.android.hilt")
    id("scoop.android.compose")
}

android {
    namespace = "com.hachiware.scoop.feature.sample.demo"

    defaultConfig {
        applicationId = "com.hachiware.scoop.sample.demo"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":domain:sample"))
    implementation(project(":data:sample"))

    implementation(project(":feature:sample:api"))
    implementation(project(":feature:sample:impl"))

    implementation(libs.activity.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.navigation3)
}
