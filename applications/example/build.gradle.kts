plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

repositoriesWithDefaults()

kotlin {
    jvmWithDefaults()

    jsWithDefaults()

    compilerOptionsWithDefaults()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.devToolkt.collections)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
