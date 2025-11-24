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
        jsMain.dependencies {
            implementation(libs.devToolkt.jsApiCompat)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
