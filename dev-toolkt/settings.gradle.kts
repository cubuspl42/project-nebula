rootProject.name = "dev-toolkt"

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }

    includeBuild("build-logic") {
        name = "dev-toolkt-build-logic"
    }
}

include(
    "collections",
    "reactive",
    "js-api-compat",
    "platform",
)
