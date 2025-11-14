import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

private const val usedJvmToolchainVersion = 24

fun KotlinMultiplatformExtension.jvmWithDefaults() {
    jvm()

    jvmToolchain(usedJvmToolchainVersion)
}
