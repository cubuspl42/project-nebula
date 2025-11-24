package dev.toolkt.reactive.async_test_utils

import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

abstract class GarbageCollectionPressureTestSuite : AsyncTestSuite() {
    companion object {
        private const val minSize = 128 * 1024 // 128 KiB
        private const val maxSize = 8 * 1024 * 1024 // 8 MiB

        private val minDelay = 1.milliseconds
        private val maxDelay = 100.milliseconds
    }

    /**
     * Put stress on the garbage collector by continuously allocating memory. If we didn't do this, the garbage
     * collector might not run at all during the tests.
     */
    @Suppress("AssignedValueIsNeverRead")
    final override suspend fun runInBackground() {
        @Suppress("VariableNeverRead") var garbageArray: Any? = null

        var delay = minDelay
        var size = minSize

        while (true) {
            garbageArray = List(size) { 0 }

            delay(delay)

            size = (size * 2).coerceAtMost(maxSize)
            delay = (delay * 2).coerceAtMost(maxDelay)
        }
    }
}
