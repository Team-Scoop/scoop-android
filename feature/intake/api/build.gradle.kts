// 스티커 가져오기 목적지 키를 사용하는 모듈에 NavKey 타입을 공개한다. 키 직렬화도 이 모듈에서 처리한다.
plugins {
    id("scoop.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.feature.intake.api"
}

dependencies {
    api(libs.navigation3.runtime)
}
