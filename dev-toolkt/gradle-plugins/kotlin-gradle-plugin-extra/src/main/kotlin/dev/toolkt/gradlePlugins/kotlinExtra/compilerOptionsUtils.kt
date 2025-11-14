package dev.toolkt.gradlePlugins.kotlinExtra

import dev.toolkt.gradlePlugins.kotlinExtra.internal.TransformingHasMultipleValuesProxy
import org.jetbrains.kotlin.gradle.dsl.KotlinCommonCompilerOptions

/**
 * A simple proxy over [KotlinCommonCompilerOptions.optIn].
 */
val KotlinCommonCompilerOptions.optInApis: HasMultipleValuesProxy<OptInApi>
    get() = object : TransformingHasMultipleValuesProxy<OptInApi, String>(
        target = optIn,
    ) {
        override fun transform(element: OptInApi): String = element.id
    }

/**
 * A simple proxy over [KotlinCommonCompilerOptions.freeCompilerArgs] for experimental language features (`-Xsome-feature` flags).
 */
val KotlinCommonCompilerOptions.experimentalLanguageFeatures: HasMultipleValuesProxy<ExperimentalLanguageFeature>
    get() = object : TransformingHasMultipleValuesProxy<ExperimentalLanguageFeature, String>(
        target = freeCompilerArgs,
    ) {
        override fun transform(element: ExperimentalLanguageFeature): String = element.toFlagString()
    }
