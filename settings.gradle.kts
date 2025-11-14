rootProject.name = "project-nebula"

pluginManagement {
    repositories {
        gradlePluginPortal()
    }

    includeBuild("build-logic")
}

include("applications:example")
