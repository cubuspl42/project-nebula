package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.cell.WarmCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex.Observer
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractStatelessWarmCellVertex

class MappedWarmCellVertex<ValueT, TransformedValueT>(
    private val sourceVertex: WarmCellVertex<ValueT>,
    private val transform: (ValueT) -> TransformedValueT,
) : AbstractStatelessWarmCellVertex<TransformedValueT>(), Observer<ValueT> {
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
        sourceVertex.registerObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingUpdate?.map(transform)
    }

    override fun deactivate() {
        sourceVertex.unregisterObserver(
            observer = this,
        )
    }

    override fun getOldValue(): TransformedValueT = transform(
        sourceVertex.getOldValue(),
    )
}
