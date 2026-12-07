plugins {
    id("scoop.android.application") apply false
    id("scoop.android.library") apply false
    id("scoop.android.compose") apply false
    id("scoop.android.hilt") apply false
    id("scoop.android.coroutines") apply false

    alias(libs.plugins.baseline.profile) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
