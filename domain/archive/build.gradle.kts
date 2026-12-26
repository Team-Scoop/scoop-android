// 보관함 화면에서 고른 설정의 도메인 모델과 유스케이스를 제공한다.
plugins {
    id("scoop.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.hachiware.scoop.domain.archive"
}

dependencies {
    api(project(":data:archive"))
    implementation(libs.dagger.runtime)
    ksp(libs.dagger.compiler)
}
