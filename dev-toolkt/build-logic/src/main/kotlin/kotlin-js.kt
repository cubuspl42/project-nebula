import org.jetbrains.kotlin.gradle.dsl.KotlinTargetContainerWithJsPresetFunctions
import org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinJsSubTargetDsl
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

fun KotlinTargetContainerWithJsPresetFunctions.jsWithDefaults(
    testTimeoutDuration: Duration = 2.seconds,
) {
    js(IR) {
        browser {
            testTaskCustom(
                timeoutDuration = testTimeoutDuration,
            )
        }

        nodejs {
            testTaskCustom(
                timeoutDuration = testTimeoutDuration,
            )
        }
    }
}

private fun KotlinJsSubTargetDsl.testTaskCustom(
    timeoutDuration: Duration,
) {
    testTask {
        useMocha {
            timeout = "${timeoutDuration.inWholeSeconds}s"
        }
    }
}
