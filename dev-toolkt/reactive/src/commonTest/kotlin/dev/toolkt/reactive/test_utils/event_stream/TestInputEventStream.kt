package dev.toolkt.reactive.test_utils.event_stream

import dev.toolkt.reactive.test_utils.TestInputStimulation
import dev.toolkt.reactive.EventStream
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.internal.event_stream.abstract_vertices.AbstractLiveEventStreamVertex

internal class TestInputEventStream<EventT>() : EventStream<EventT>() {
    private val _vertex = object : AbstractLiveEventStreamVertex<EventT>() {
        fun exposeAndPropagateEmittedEvent(
            propagationContext: Transactions.PropagationContext,
            emittedEvent: EventT,
        ) {
            exposeAndPropagateEmission(
                propagationContext,
                emission = EventStreamVertex.Emission(
                    emittedEvent = emittedEvent,
                ),
            )
        }
    }

    fun emit(
        emittedEvent: EventT,
    ): TestInputStimulation = object : TestInputStimulation {
        override fun stimulate(
            propagationContext: Transactions.PropagationContext,
        ) {
            _vertex.exposeAndPropagateEmittedEvent(
                propagationContext = propagationContext,
                emittedEvent = emittedEvent,
            )
        }
    }

    override val vertex: EventStreamVertex<EventT>
        get() = _vertex
}
