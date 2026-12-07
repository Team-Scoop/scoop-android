plugins {
    id("scoop.android.library")
    id("scoop.android.hilt")
}

android {
    namespace = "com.hachiware.scoop.core.datastore"
}

dependencies {
    api(libs.datastore.preferences)
}
