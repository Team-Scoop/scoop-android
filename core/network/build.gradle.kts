import com.android.build.api.dsl.LibraryBuildType
import groovy.json.JsonOutput
import java.util.Properties

plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
}

val localProperties = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText.map { text -> Properties().apply { load(text.reader()) } }

fun LibraryBuildType.configureBaseUrl(propertyKey: String) {
    val baseUrl = providers.gradleProperty(propertyKey)
        .orElse(localProperties.map { it.getProperty(propertyKey, "").removeSurrounding("\"") })
        .getOrElse("")

    buildConfigField("String", "BASEURL", JsonOutput.toJson(baseUrl))
}

android {
    namespace = "com.hachiware.scoop.core.network"

    buildTypes {
        debug {
            configureBaseUrl(propertyKey = "DEBUG_BASE_URL")
        }
        release {
            configureBaseUrl(propertyKey = "RELEASE_BASE_URL")
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    api(libs.retrofit)
    api(libs.okhttp)
    api(libs.kotlinx.serialization.json)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit.kotlinx.serialization)

    testImplementation(libs.junit)
}
