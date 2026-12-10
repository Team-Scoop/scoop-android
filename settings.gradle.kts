pluginManagement {
    includeBuild("build-logic")

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Depromeet"
include(":app", ":baselineprofile")

include(":core:common", ":core:datastore", ":core:designsystem", ":core:network", ":core:resource", ":core:ui")
include(":data:sample")
include(":domain:sample")
include(
    ":feature:sample:api", ":feature:sample:impl", ":feature:sample:demo",
    ":feature:splash:api", ":feature:splash:impl", ":feature:splash:demo",
    ":feature:sticker:api", ":feature:sticker:impl", ":feature:sticker:demo",
)
