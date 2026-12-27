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
        maven { url = uri(path = "https://devrepo.kakao.com/nexus/content/groups/public/") }
    }
}

rootProject.name = "Depromeet"
include(":app", ":baselineprofile")

include(":core:common", ":core:datastore", ":core:designsystem", ":core:network", ":core:resource", ":core:ui")
include(":data:sample", ":data:edit", ":data:template", ":data:sticker", ":data:archive", ":data:auth")
include(":domain:sample", ":domain:edit", ":domain:template", ":domain:sticker", ":domain:archive", ":domain:auth")
include(
    ":feature:sample:api", ":feature:sample:impl", ":feature:sample:demo",
    ":feature:edit:api", ":feature:edit:impl", ":feature:edit:demo",
    ":feature:splash:api", ":feature:splash:impl", ":feature:splash:demo",
    ":feature:onboarding:api", ":feature:onboarding:impl",
    ":feature:login:api", ":feature:login:impl",
    ":feature:mypage:api", ":feature:mypage:impl", ":feature:mypage:demo",
    ":feature:home:api", ":feature:home:impl",
    ":feature:archive:api", ":feature:archive:impl", ":feature:archive:demo",
    ":feature:sticker:api", ":feature:sticker:impl", ":feature:sticker:demo",
    ":feature:intake:api", ":feature:intake:impl", ":feature:intake:demo",
)
