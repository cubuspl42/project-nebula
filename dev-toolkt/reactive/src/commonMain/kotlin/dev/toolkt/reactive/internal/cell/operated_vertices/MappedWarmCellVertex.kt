package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.cell.WarmCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex.Observer
import dev.toolkt.reactive.internal.cell.WarmCellVertex.ObserverHandle
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractStatelessWarmCellVertex

class MappedWarmCellVertex<ValueT, TransformedValueT>(
    private val sourceVertex: WarmCellVertex<ValueT>,
    private val transform: (ValueT) -> TransformedValueT,
) : AbstractStatelessWarmCellVertex<TransformedValueT>(), Observer<ValueT> {
    private var upstreamObserverHandle: ObserverHandle? = null

    /**
     * Handle the update of the source event stream.
     */
    override fun handleUpdate(
        propagationContext: Transactions.PropagationContext,
        update: Update<ValueT>?,
    ) {
        when (update) {
            null -> {
                exposeAndPropagateUpdate(
                    propagationContext = propagationContext,
                    update = null,
                )
            }

            else -> {
                exposeAndPropagateUpdate(
                    propagationContext = propagationContext,
                    update = update.map(transform),
                )
            }
        }
    }

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): Update<TransformedValueT>? {
        if (upstreamObserverHandle != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        upstreamObserverHandle = sourceVertex.registerObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingUpdate?.map(transform)
    }

    override fun deactivate() {
        val subscriptionHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterObserver(
            handle = subscriptionHandle,
        )

        this.upstreamObserverHandle = null
    }

    override fun getOldValue(): TransformedValueT = transform(
        sourceVertex.getOldValue(),
    )
}
