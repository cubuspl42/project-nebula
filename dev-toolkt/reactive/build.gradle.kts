import kotlin.time.Duration.Companion.seconds

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

repositoriesWithDefaults()

setDevToolktGroup()

kotlin {
    jvmWithDefaults()

    jsWithDefaults(
        testTimeoutDuration = 15.seconds,
    )

    compilerOptionsWithDefaults()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":collections"))
            implementation(project(":platform"))
        }

        jsMain.dependencies {
            implementation(project(":js-api-compat"))
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
