package dev.toolkt.reactive

import dev.toolkt.reactive.async_test_utils.GarbageCollectionPressureTestSuite
import dev.toolkt.reactive.event_stream.EventStream_hold_garbageCollection_testSuite
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@Suppress("ClassName")
data object Reactive_garbageCollection_testSuite : GarbageCollectionPressureTestSuite() {
    override val timeout: Duration = 10.seconds

    override val groups = listOf(
        EventStream_hold_garbageCollection_testSuite,
    )
}
