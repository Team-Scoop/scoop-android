import com.android.build.api.dsl.CommonExtension

extensions.configure<CommonExtension> {
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig.minSdk = 30
}
