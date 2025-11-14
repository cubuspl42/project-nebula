import dev.toolkt.gradlePlugins.kotlinExtra.ExperimentalLanguageFeature
import dev.toolkt.gradlePlugins.kotlinExtra.experimentalLanguageFeatures
import org.jetbrains.kotlin.gradle.dsl.HasConfigurableKotlinCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinCommonCompilerOptions

private val enabledExperimentalCompilerFeatures = listOf(
    ExperimentalLanguageFeature.ConsistentDataClassCopyVisibility,
    ExperimentalLanguageFeature.ExpectActualClasses,
    ExperimentalLanguageFeature.ContextParameters,
)

fun <CO : KotlinCommonCompilerOptions> HasConfigurableKotlinCompilerOptions<CO>.compilerOptionsWithDefaults() {
    compilerOptions {
        experimentalLanguageFeatures.addAll(enabledExperimentalCompilerFeatures)
    }
}
