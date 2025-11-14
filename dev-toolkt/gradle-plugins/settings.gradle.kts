rootProject.name = "dev-toolkt-gradle-plugins"

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            from(files("../../gradle/libs.versions.toml"))
        }
    }
}

include("kotlin-gradle-plugin-extra")
