plugins {
    id("scoop.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.hachiware.scoop.domain.auth"
}

dependencies {
    api(project(path = ":data:auth"))
    implementation(libs.dagger.runtime)
    ksp(libs.dagger.compiler)
}
