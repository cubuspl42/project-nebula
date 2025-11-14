plugins {
    `kotlin-dsl`
}

group = "dev.toolkt.gradlePlugins"
version = "0.0.1"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(24)
}

dependencies {
    implementation(libs.kotlinGradlePlugin)
    implementation(libs.kotlinGradlePlugin.api)
}

gradlePlugin {
    plugins {
        create("kotlinExtraPlugin") {
            id = "dev.toolkt.kotlin.extra"
            implementationClass = ""
        }
    }
}
