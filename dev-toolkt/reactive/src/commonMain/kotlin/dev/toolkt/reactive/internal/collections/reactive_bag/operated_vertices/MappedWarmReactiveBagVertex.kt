package dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices.AbstractStatelessWarmReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.map

class MappedWarmReactiveBagVertex<ElementT, TransformedElementT>(
    private val sourceVertex: ReactiveCollectionVertex<ElementT>,
    private val transform: (ElementT) -> TransformedElementT,
) : AbstractStatelessWarmReactiveBagVertex<TransformedElementT>(), CollectionObserver<ElementT> {
    private var upstreamObserverHandle: CollectionObserverHandle? = null

    /**
     * Handle the change of the source cell.
     */
    override fun handleChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<ElementT>?,
    ) {
        when (change) {
            null -> {
                if (ongoingCollectionChange != null) {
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
    ): CollectionChange<TransformedElementT>? {
        if (upstreamObserverHandle != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        upstreamObserverHandle = sourceVertex.registerCollectionObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingCollectionChange?.map(transform)
    }

    override fun deactivate() {
        val upstreamObserverHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterCollectionObserver(
            handle = upstreamObserverHandle,
        )

        this.upstreamObserverHandle = null
    }

    override fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Collection<TransformedElementT> {
        val oldContentView = sourceVertex.getOldContentView(
            propagationContext = propagationContext,
        )

        return oldContentView.map(transform)
    }
}
