rootProject.name = "project-nebula"

pluginManagement {
    repositories {
        gradlePluginPortal()
    }

    includeBuild("dev-toolkt/gradle-plugins")
}

include("applications:example")
