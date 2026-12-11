// 공용 템플릿 도메인 모델과 유스케이스를 제공한다.
plugins {
    id("scoop.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.hachiware.scoop.domain.template"
}

dependencies {
    api(project(":data:template"))
    implementation(libs.dagger.runtime)
    ksp(libs.dagger.compiler)
}
