package dev.toolkt.reactive.internal.event_stream.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex.Subscriber
import dev.toolkt.reactive.internal.event_stream.abstract_vertices.AbstractStatelessEventStreamVertex

class MappedEventStreamVertex<EventT, TransformedEventT>(
    private val sourceVertex: LiveEventStreamVertex<EventT>,
    private val transform: (EventT) -> TransformedEventT,
) : AbstractStatelessEventStreamVertex<TransformedEventT>(), Subscriber<EventT> {
    /**
     * Handle the emission of the source event stream.
     */
    override fun handleEmission(
        propagationContext: Transactions.PropagationContext,
        emission: EventStreamVertex.Emission<EventT>?,
    ) {
        when (emission) {
            null -> {
                exposeAndPropagateEmission(
                    propagationContext = propagationContext,
                    emission = null,
                )
            }

            else -> {
                exposeAndPropagateEmission(
                    propagationContext = propagationContext,
                    emission = emission.map(transform),
                )
            }
        }
    }

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): EventStreamVertex.Emission<TransformedEventT>? {
        sourceVertex.registerStrongSubscriber(
            propagationContext = propagationContext,
            subscriber = this,
        )

        return sourceVertex.ongoingEmission?.map(transform)
    }

    override fun deactivate() {
        sourceVertex.unregisterStrongSubscriber(
            subscriber = this,
        )
    }
}
