rootProject.name = "dev-toolkt"

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }

    includeBuild("build-logic")
}

include("collections")
