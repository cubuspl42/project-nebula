plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

repositoriesWithDefaults()

kotlin {
    jvmWithDefaults()

    jsWithDefaults()

    compilerOptionsWithDefaults()

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
