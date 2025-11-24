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
            implementation(libs.devToolkt.platform)
        }

        jsMain.dependencies {
            implementation(libs.devToolkt.jsApiCompat)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
