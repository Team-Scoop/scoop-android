// 본 앱과 같은 스플래시 피처를 독립적으로 실행한다.
plugins {
    id("scoop.android.application")
    id("scoop.android.compose")
}

android {
    namespace = "com.hachiware.scoop.feature.splash.demo"

    defaultConfig {
        applicationId = "com.hachiware.scoop.splash.demo"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":feature:splash:api"))
    implementation(project(":feature:splash:impl"))

    implementation(libs.activity.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
}
