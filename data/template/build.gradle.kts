// 템플릿 키워드와 이미지 리소스 저장소 구현을 제공한다.
plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
}

android {
    namespace = "com.hachiware.scoop.data.template"
}

dependencies {
    implementation(project(":core:resource"))
}
