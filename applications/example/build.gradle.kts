import dev.toolkt.gradlePlugins.kotlinExtra.ExperimentalLanguageFeature
import dev.toolkt.gradlePlugins.kotlinExtra.experimentalLanguageFeatures

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

repositories {
    mavenCentral()
}

kotlin {
    jvm()

    jvmToolchain(24)

    js(IR) {
        browser()
        nodejs()
    }

    compilerOptions {
        experimentalLanguageFeatures.addAll(
            ExperimentalLanguageFeature.ConsistentDataClassCopyVisibility,
        )
    }

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
