// 보관함 화면에서 고른 설정의 데이터 소스와 저장소 구현을 제공한다.
plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
    id("scoop.android.coroutines")
}

android {
    namespace = "com.hachiware.scoop.data.archive"
}

dependencies {
    implementation(project(":core:datastore"))

    testImplementation(libs.junit)
}
