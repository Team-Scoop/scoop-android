// 보관함 화면만 단독으로 실행하는 데모 앱이다. 로그인 없이 로컬 데이터로 동작한다.
plugins {
    id("scoop.android.application")
    id("scoop.android.hilt")
    id("scoop.android.compose")
}

android {
    namespace = "com.hachiware.scoop.feature.archive.demo"

    defaultConfig {
        applicationId = "com.hachiware.scoop.archive.demo"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:resource"))
    implementation(project(":domain:sticker"))
    implementation(project(":data:sticker"))
    implementation(project(":domain:template"))
    implementation(project(":data:template"))
    implementation(project(":feature:archive:api"))
    implementation(project(":feature:archive:impl"))

    implementation(libs.activity.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.navigation3)
}
