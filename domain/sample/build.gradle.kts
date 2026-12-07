// 데이터 레이어의 저장소를 사용하는 도메인 모델과 유스케이스를 제공한다.
plugins {
    id("scoop.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.hachiware.scoop.domain.sample"
}

dependencies {
    api(project(":data:sample"))
    implementation(libs.dagger.runtime)
    ksp(libs.dagger.compiler)
}
