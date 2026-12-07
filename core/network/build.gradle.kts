import groovy.json.JsonOutput
import java.util.Properties

plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
}

val localProperties = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties"))
    .asText.map { text -> Properties().apply { load(text.reader()) } }

android {
    namespace = "com.hachiware.scoop.core.network"

    buildTypes {
        debug {
            val baseUrl = providers.gradleProperty("BASE_URL")
                .orElse(localProperties.map { it.getProperty("BASE_URL", "").removeSurrounding("\"") })
                .getOrElse("")

            buildConfigField("String", "BASE_URL", JsonOutput.toJson(baseUrl))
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

    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit.kotlinx.serialization)
}
