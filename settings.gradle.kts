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
include(":data:sample", ":data:edit", ":data:template", ":data:sticker", ":data:archive")
include(":domain:sample", ":domain:edit", ":domain:template", ":domain:sticker", ":domain:archive")
include(
    ":feature:sample:api", ":feature:sample:impl", ":feature:sample:demo",
    ":feature:edit:api", ":feature:edit:impl", ":feature:edit:demo",
    ":feature:splash:api", ":feature:splash:impl", ":feature:splash:demo",
    ":feature:onboarding:api", ":feature:onboarding:impl",
    ":feature:home:api", ":feature:home:impl",
    ":feature:archive:api", ":feature:archive:impl", ":feature:archive:demo",
    ":feature:sticker:api", ":feature:sticker:impl", ":feature:sticker:demo",
    ":feature:intake:api", ":feature:intake:impl", ":feature:intake:demo",
)
