package dev.toolkt.reactive.test_utils.event_stream

import dev.toolkt.reactive.test_utils.TestInputStimulation
import dev.toolkt.reactive.EventStream
import dev.toolkt.reactive.internal.Transactions

internal class TestInputEventStream<EventT>() : EventStream<EventT>() {
    fun emit(
        emittedEvent: EventT,
    ): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            TODO()
        }
    }
}
