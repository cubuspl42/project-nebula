package dev.toolkt.reactive.test_utils.event_stream

import dev.toolkt.reactive.test_utils.TestInputStimulation
import dev.toolkt.reactive.EventStream
import dev.toolkt.reactive.test_utils.event_stream.TestInputEventStream

internal object EventStreamTestUtils {
    fun <EventT> createInputEventStream(): TestInputEventStream<EventT> = TestInputEventStream()

    /**
     * Verify that, under the given [inputStimulation], the [subjectEventStream] emits [expectedEmittedEvent].
     */
    fun <EventT> verifyEmitsAsExpected(
        subjectEventStream: EventStream<EventT>,
        inputStimulation: TestInputStimulation,
        expectedEmittedEvent: EventT,
    ) {
        TODO()
    }

    /**
     * Verify that, in spite of the given [inputStimulation], the [subjectEventStream] does not emit any event.
     */
    fun <EventT> verifyDoesNotEmit(
        subjectEventStream: EventStream<EventT>,
        inputStimulation: TestInputStimulation,
    ) {
        TODO()
    }
}
