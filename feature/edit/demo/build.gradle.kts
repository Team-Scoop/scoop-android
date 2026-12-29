plugins {
    id("scoop.android.application")
    id("scoop.android.hilt")
    id("scoop.android.compose")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop.feature.edit.demo"

    defaultConfig {
        applicationId = "com.hachiware.scoop.edit.demo"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":core:datastore"))
    implementation(project(":core:resource"))
    implementation(project(":core:ui"))

    implementation(project(":domain:edit"))
    implementation(project(":data:edit"))
    implementation(project(":domain:sticker"))
    implementation(project(":data:sticker"))
    implementation(project(":domain:template"))
    implementation(project(":data:template"))

    implementation(project(":feature:edit:api"))
    implementation(project(":feature:edit:impl"))
    implementation(project(":feature:intake:api"))
    implementation(project(":feature:intake:impl"))

    implementation(libs.activity.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.navigation3)
}
