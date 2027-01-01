import groovy.json.JsonOutput
import java.util.Properties

plugins {
    id("scoop.android.application")
    id("scoop.android.compose")
    id("scoop.android.hilt")
    id("scoop.android.coroutines")
    alias(libs.plugins.baseline.profile)
    alias(libs.plugins.kotlin.serialization)
}

val localProperties = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText.map { text -> Properties().apply { load(text.reader()) } }

val kakaoNativeAppKey = providers.gradleProperty("KAKAO_NATIVE_APP_KEY")
    .orElse(localProperties.map { properties -> properties.getProperty("KAKAO_NATIVE_APP_KEY", "").removeSurrounding(delimiter = "\"") })
    .getOrElse("")

fun releaseSigningProperty(key: String): String? = providers.gradleProperty(key)
    .orElse(localProperties.map { properties -> properties.getProperty(key, "").removeSurrounding(delimiter = "\"") })
    .orNull
    ?.takeIf { value -> value.isNotBlank() }

android {
    namespace = "com.hachiware.scoop"

    defaultConfig {
        applicationId = "com.hachiware.scoop"
        versionCode = 3
        versionName = "2027.1.1"
        buildConfigField("String", "KAKAO_NATIVE_APP_KEY", JsonOutput.toJson(kakaoNativeAppKey))
        manifestPlaceholders["KAKAO_NATIVE_APP_KEY"] = kakaoNativeAppKey
    }

    val releaseSigningConfig = releaseSigningProperty(key = "RELEASE_STORE_FILE")?.let { path ->
        signingConfigs.create("release") {
            storeFile = file(path)
            storePassword = releaseSigningProperty(key = "RELEASE_STORE_PASSWORD")
            keyAlias = releaseSigningProperty(key = "RELEASE_KEY_ALIAS")
            keyPassword = releaseSigningProperty(key = "RELEASE_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            releaseSigningConfig?.let { config -> signingConfig = config }
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(project(":domain:sample"))
    implementation(project(":data:sample"))
    implementation(project(":domain:edit"))
    implementation(project(":data:edit"))
    implementation(project(":domain:sticker"))
    implementation(project(":data:sticker"))
    implementation(project(path = ":domain:auth"))
    implementation(project(path = ":data:auth"))
    implementation(project(":domain:archive"))
    implementation(project(":data:archive"))

    // Baseline Profile
    baselineProfile(project(":baselineprofile"))
    implementation(libs.profileinstaller)

    // Core modules
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:network"))
    implementation(project(":core:resource"))
    implementation(project(":core:ui"))

    // Feature navigation
    implementation(project(":feature:sample:api"))
    implementation(project(":feature:sample:impl"))
    implementation(project(":feature:edit:api"))
    implementation(project(":feature:edit:impl"))
    implementation(project(":feature:splash:api"))
    implementation(project(":feature:splash:impl"))
    implementation(project(":feature:onboarding:api"))
    implementation(project(":feature:onboarding:impl"))
    implementation(project(":feature:login:api"))
    implementation(project(":feature:login:impl"))
    implementation(project(path = ":feature:mypage:api"))
    implementation(project(path = ":feature:mypage:impl"))
    implementation(project(":feature:home:api"))
    implementation(project(":feature:home:impl"))
    implementation(project(":feature:archive:api"))
    implementation(project(":feature:archive:impl"))
    implementation(project(":feature:sticker:api"))
    implementation(project(":feature:sticker:impl"))
    implementation(project(":feature:intake:api"))
    implementation(project(":feature:intake:impl"))

    // Single Activity
    implementation(libs.activity.compose)

    // Navigation 3
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.navigation3)

    // Image loading
    implementation(libs.coil.network.okhttp)

    // Kakao SDK
    implementation(libs.kakao.sdk.user)
}
