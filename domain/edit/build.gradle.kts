plugins {
    id("scoop.android.library")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.hachiware.scoop.domain.edit"
}

dependencies {
    api(project(":data:edit"))
    implementation(libs.dagger.runtime)
    ksp(libs.dagger.compiler)
}
