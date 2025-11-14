plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
}

dependencies {
    implementation(libs.kotlinGradlePlugin)
    implementation(libs.kotlinGradlePlugin.api)
    implementation(libs.kotlinGradlePlugin.extra)
}

gradlePlugin {
    plugins {
        create("buildLogicPlugin") {
            id = "build-logic"
            implementationClass = ""
        }
    }
}
