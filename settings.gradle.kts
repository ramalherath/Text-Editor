rootProject.name = "text_editor"

include("application_host",
        "application_api",
        "date_plugin",
        "find_plugin")

pluginManagement {
        includeBuild("build_src")
        repositories {
                gradlePluginPortal()
                mavenCentral()
        }
}

dependencyResolutionManagement {
        repositoriesMode.set(
                RepositoriesMode.FAIL_ON_PROJECT_REPOS
        )
        repositories{
                mavenCentral()
        }
}