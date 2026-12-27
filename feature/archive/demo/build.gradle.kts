// 보관함 화면만 단독으로 실행하는 데모 앱이다. 로그인이 없어 서버에 보관한 항목은 비어 있고, 나만의 스티커만 동작한다.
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

    // 스티커 복사에 쓰는 FileProvider 경로를 본 앱과 같은 파일에서 읽는다.
    sourceSets {
        getByName("main") {
            res.directories.add("../../../app/src/main/res")
        }
    }
}

dependencies {
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:resource"))
    implementation(project(":core:ui"))
    implementation(project(":domain:sticker"))
    implementation(project(":data:sticker"))
    implementation(project(":domain:archive"))
    implementation(project(":data:archive"))
    implementation(project(":domain:template"))
    implementation(project(":data:template"))
    implementation(project(":domain:edit"))
    implementation(project(":data:edit"))
    implementation(project(":feature:edit:api"))
    implementation(project(":feature:edit:impl"))
    implementation(project(":feature:intake:api"))
    implementation(project(":feature:intake:impl"))
    implementation(project(":feature:archive:api"))
    implementation(project(":feature:archive:impl"))

    implementation(libs.activity.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.navigation3)
}
