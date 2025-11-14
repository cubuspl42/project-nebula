import org.jetbrains.kotlin.gradle.dsl.KotlinTargetContainerWithJsPresetFunctions

fun KotlinTargetContainerWithJsPresetFunctions.jsWithDefaults() {
    js(IR) {
        browser()
        nodejs()
    }
}
