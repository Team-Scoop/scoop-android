plugins {
    id("com.android.test")
    alias(libs.plugins.baseline.profile)
}

android {
    namespace = "com.hachiware.scoop.baselineprofile"
    targetProjectPath = ":app"

    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 30
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions.managedDevices.localDevices {
        create("pixel6Api36") {
            device = "Pixel 6"
            apiLevel = 36
            systemImageSource = "aosp"
        }
    }
}

baselineProfile {
    managedDevices += "pixel6Api36"
    useConnectedDevices = false
}

dependencies {
    implementation(libs.androidx.test.junit)
    implementation(libs.benchmark.macro)
}
