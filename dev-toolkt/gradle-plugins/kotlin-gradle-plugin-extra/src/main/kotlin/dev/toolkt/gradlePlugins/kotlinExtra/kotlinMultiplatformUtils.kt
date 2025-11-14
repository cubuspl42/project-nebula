package dev.toolkt.gradlePlugins.kotlinExtra

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

private const val kotlinMultiplatformPluginId = "org.jetbrains.kotlin.multiplatform"

fun Project.configureKotlinMultiplatform(
    configuration: KotlinMultiplatformExtension.() -> Unit,
) {
    plugins.withId(kotlinMultiplatformPluginId) {
        configure<KotlinMultiplatformExtension> {
            configuration()
        }
    }
}
