package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractStatefulWarmCellVertex
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.registerLooseSubscriber

class HeldCellVertex<ValueT>(
    propagationContext: Transactions.PropagationContext,
    sourceVertex: LiveEventStreamVertex<ValueT>,
    initialValue: ValueT,
) : AbstractStatefulWarmCellVertex<ValueT>(
    initialValue = initialValue,

    ), LiveEventStreamVertex.BasicSubscriber<ValueT> {
    companion object {
        fun <ValueT> buildUpdate(
            sourceEmission: EventStreamVertex.Emission<ValueT>,
        ): CellVertex.Update<ValueT> = CellVertex.Update(
            updatedValue = sourceEmission.emittedEvent,
        )
    }

    /**
     * Handle the source event stream vertex emission.
     */
    override fun handleEmission(
        propagationContext: Transactions.PropagationContext,
        emission: EventStreamVertex.Emission<ValueT>?,
    ) {
        exposeAndPropagateUpdate(
            propagationContext = propagationContext,
            update = when (emission) {
                null -> null
                else -> buildUpdate(sourceEmission = emission)
            },
        )
    }

    init {
        sourceVertex.registerLooseSubscriber(
            propagationContext = propagationContext,
            dependentVertex = this,
            subscriber = this,
        )

        sourceVertex.ongoingEmission?.let { sourceOngoingEmission ->
            exposeUpdate(
                propagationContext = propagationContext,
                update = buildUpdate(sourceEmission = sourceOngoingEmission),
            )
        }
    }
}
