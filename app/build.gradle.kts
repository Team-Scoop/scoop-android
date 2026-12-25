plugins {
    id("scoop.android.application")
    id("scoop.android.compose")
    id("scoop.android.hilt")
    id("scoop.android.coroutines")
    alias(libs.plugins.baseline.profile)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.hachiware.scoop"

    defaultConfig {
        applicationId = "com.hachiware.scoop"
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":domain:sample"))
    implementation(project(":data:sample"))
    implementation(project(":domain:edit"))
    implementation(project(":data:edit"))
    implementation(project(":domain:sticker"))
    implementation(project(":data:sticker"))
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
}
