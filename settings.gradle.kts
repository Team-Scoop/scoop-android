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
include(":data:sample", ":data:edit")
include(":domain:sample", ":domain:edit")
include(
    ":feature:sample:api", ":feature:sample:impl", ":feature:sample:demo",
    ":feature:edit:api", ":feature:edit:impl", ":feature:edit:demo",
    ":feature:splash:api", ":feature:splash:impl", ":feature:splash:demo",
    ":feature:sticker:api", ":feature:sticker:impl", ":feature:sticker:demo",
)
