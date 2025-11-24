package dev.toolkt.reactive.test_utils.event_stream

import dev.toolkt.reactive.test_utils.TestInputStimulation
import dev.toolkt.reactive.EventStream
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex.Emission
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex.Subscriber
import dev.toolkt.reactive.test_utils.event_stream.TestInputEventStream
import kotlin.test.assertEquals
import kotlin.test.assertIs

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
        val subjectVertex = subjectEventStream.vertex

        assertIs<LiveEventStreamVertex<EventT>>(
            value = subjectVertex,
            message = "Subject event stream vertex is already terminated",
        )

        var receivedEmission: Emission<EventT>? = null

        // Register a subscriber within a separate transaction, as this is the most natural scenario. It would be worth
        // testing the case when the subscriber is registered within the same transaction as the stimulation, though.
        Transactions.execute { propagationContext ->
            subjectVertex.registerSubscriber(
                propagationContext = propagationContext,
                subscriber = object : Subscriber<EventT> {
                    override fun handleEmission(
                        propagationContext: Transactions.PropagationContext,
                        emission: Emission<EventT>?,
                    ) {
                        receivedEmission = emission
                    }
                },
            )
        }

        Transactions.execute { propagationContext ->
            inputStimulation.stimulate(
                propagationContext = propagationContext,
            )
        }

        assertEquals(
            expected = Emission(
                emittedEvent = expectedEmittedEvent,
            ),
            actual = receivedEmission,
        )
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
