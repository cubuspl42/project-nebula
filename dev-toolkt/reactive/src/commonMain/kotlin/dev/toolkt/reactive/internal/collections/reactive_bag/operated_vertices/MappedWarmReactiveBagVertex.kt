package dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagChange
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagObserver
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagObserverHandle
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices.AbstractStatelessWarmReactiveBagVertex

class MappedWarmReactiveBagVertex<ElementT, TransformedElementT>(
    private val sourceVertex: ReactiveBagVertex<ElementT>,
    private val transform: (ElementT) -> TransformedElementT,
) : AbstractStatelessWarmReactiveBagVertex<TransformedElementT>(), BagObserver<ElementT> {
    private var upstreamObserverHandle: BagObserverHandle? = null

    /**
     * Handle the change of the source cell.
     */
    override fun handleChange(
        propagationContext: Transactions.PropagationContext,
        change: BagChange<ElementT>?,
    ) {
        when (change) {
            null -> {
                if (ongoingBagChange != null) {
                    exposeAndPropagateChange(
                        propagationContext = propagationContext,
                        change = null,
                    )
                }
            }

            else -> {
                exposeAndPropagateChange(
                    propagationContext = propagationContext,
                    change = change.map(transform),
                )
            }
        }
    }

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): BagChange<TransformedElementT>? {
        if (upstreamObserverHandle != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        upstreamObserverHandle = sourceVertex.registerBagObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingBagChange?.map(transform)
    }

    override fun deactivate() {
        val upstreamObserverHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterBagObserver(
            handle = upstreamObserverHandle,
        )

        this.upstreamObserverHandle = null
    }

    override fun getOldBagView(): Collection<TaggedEntry<TransformedElementT>> =
        sourceVertex.getOldBagView().map { entry ->
            entry.map(transform)
        }
}
