// 내 스티커의 데이터 소스와 저장소 구현을 제공한다.
plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
    id("scoop.android.coroutines")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.data.sticker"
}

dependencies {
    implementation(project(":core:datastore"))
    implementation(project(path = ":core:network"))
    implementation(project(":core:resource"))
    implementation(libs.androidx.core)

    testImplementation(libs.junit)
}
