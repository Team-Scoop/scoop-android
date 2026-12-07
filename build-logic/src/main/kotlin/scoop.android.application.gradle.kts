plugins {
    id("com.android.application")
    id("scoop.android.base")
}

android {
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    defaultConfig {
        targetSdk = 36
    }
}
