rootProject.name = "project-nebula"

pluginManagement {
    repositories {
        gradlePluginPortal()
    }

    includeBuild("build-logic")
}

includeBuild("dev-toolkt")

include("applications:example")
