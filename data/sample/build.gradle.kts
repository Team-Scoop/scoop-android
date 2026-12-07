// 샘플의 데이터 소스와 저장소 구현을 제공한다.
plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
}

android {
    namespace = "com.hachiware.scoop.data.sample"
}

dependencies {
    implementation(libs.paging.runtime)
}
