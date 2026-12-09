// 디자인 시스템(테마와 공용 컴포저블)을 제공하는 Android 라이브러리다.
plugins {
    id("scoop.android.library")
    id("scoop.android.compose")
}

android {
    namespace = "com.hachiware.scoop.feature.designsystem"
}

dependencies {
    implementation(project(":core:resource"))
}
