package dev.toolkt.reactive.event_stream

import dev.toolkt.reactive.map
import dev.toolkt.reactive.test_utils.event_stream.EventStreamTestUtils
import kotlin.test.Test

@Suppress("ClassName")
class EventStream_map_tests {
    @Test
    fun test_emission() {
        val sourceEventStream = EventStreamTestUtils.createInputEventStream<Int>()

        val subjectEventStream = sourceEventStream.map { it.toString() }

        EventStreamTestUtils.verifyEmitsAsExpected(
            subjectEventStream = subjectEventStream,
            inputStimulation = sourceEventStream.emit(
                emittedEvent = 11,
            ),
            expectedEmittedEvent = "11",
        )
    }
}
