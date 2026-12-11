import com.android.build.api.dsl.CommonExtension

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

extensions.configure<CommonExtension> {
    buildFeatures.compose = true
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("implementation", platform(catalog.findLibrary("compose-bom").get()))
    add("implementation", catalog.findBundle("compose").get())
    add("debugImplementation", catalog.findLibrary("compose-ui-tooling").get())
}
