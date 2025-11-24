package dev.toolkt.reactive

import dev.toolkt.reactive.async_test_utils.runTestAsyncSuite
import kotlin.test.Test

@Suppress("ClassName")
class Reactive_garbageCollection_tests {
    @Test
    fun test_garbageCollection() = runTestAsyncSuite(
        suite = Reactive_garbageCollection_testSuite,
    )
}
