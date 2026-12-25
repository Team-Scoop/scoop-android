// Compose 화면을 구현하는 :feature:xxx:impl 모듈의 공통 설정이다.
plugins {
    id("scoop.android.library")
    id("scoop.android.compose")
    id("scoop.android.hilt")
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("implementation", project(path = ":core:designsystem"))
    add("implementation", project(path = ":core:resource"))
    add("implementation", project(path = ":core:ui"))

    add("implementation", catalog.findLibrary("hilt-viewmodel-compose").get())
    add("implementation", catalog.findLibrary("lifecycle-runtime-compose").get())
    add("implementation", catalog.findLibrary("navigation3-ui").get())
    add("api", catalog.findLibrary("navigation3-runtime").get())
}
