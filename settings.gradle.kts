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

include(":feature:sample:api", ":feature:sample:impl", ":feature:sample:demo")
include(":feature:edit:api", ":feature:edit:impl", ":feature:edit:demo")
include(":data:sample", ":domain:sample")
include(":data:edit", ":domain:edit")

