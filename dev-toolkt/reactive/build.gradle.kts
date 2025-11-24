plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

repositoriesWithDefaults()

setDevToolktGroup()

kotlin {
    jvmWithDefaults()

    jsWithDefaults()

    compilerOptionsWithDefaults()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":platform"))
        }

        jsMain.dependencies {
            implementation(project(":js-api-compat"))
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
