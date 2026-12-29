import java.util.Properties

plugins {
    id("scoop.android.feature")
}

// 인스타그램 스토리 공유에 필요한 Facebook App ID다. 저장소에 올리지 않는 local.properties의 facebook.app.id에서 읽는다.
val facebookAppId: String = providers
    .fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText
    .map { text ->
        Properties().apply { load(text.reader()) }.getProperty("facebook.app.id", "").trim()
    }
    .getOrElse("")

android {
    namespace = "com.hachiware.scoop.feature.edit.impl"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField(type = "String", name = "FACEBOOK_APP_ID", value = "\"$facebookAppId\"")
    }
}

dependencies {
    implementation(project(":domain:edit"))
    implementation(project(":domain:sticker"))
    implementation(project(":domain:template"))
    implementation(project(":feature:edit:api"))

    implementation(libs.activity.compose)

    testImplementation(libs.junit)
}
