// 템플릿 키워드와 이미지 리소스 저장소 구현을 제공한다.
plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.data.template"
}

dependencies {
    implementation(project(path = ":core:network"))
    implementation(project(path = ":core:resource"))
}
