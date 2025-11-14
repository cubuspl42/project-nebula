package dev.toolkt.gradlePlugins.kotlinExtra

enum class ExperimentalLanguageFeature(
    val id: String,
) {
    /**
     * Consistent `copy` visibility
     *
     * https://kotlinlang.org/api/core/kotlin-stdlib/kotlin/-consistent-copy-visibility/
     */
    ConsistentDataClassCopyVisibility("consistent-data-class-copy-visibility"),

    /**
     * Expected and actual declarations
     *
     * https://www.jetbrains.com/help/kotlin-multiplatform-dev/multiplatform-expect-actual.html
     */
    ExpectActualClasses("expect-actual-classes"),

    /**
     * Context parameters
     *
     * https://kotlinlang.org/docs/context-parameters.html
     */
    ContextParameters("context-parameters"),
}

internal fun ExperimentalLanguageFeature.toFlagString(): String = "-X$id"
