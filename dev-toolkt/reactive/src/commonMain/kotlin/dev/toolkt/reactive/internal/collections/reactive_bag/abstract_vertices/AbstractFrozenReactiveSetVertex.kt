package dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex

abstract class AbstractFrozenReactiveBagVertex<ElementT> : ReactiveBagVertex<ElementT> {
    private object NoopBagObserverHandle : CollectionObserverHandle

    override fun registerCollectionObserver(
        propagationContext: Transactions.PropagationContext,
        observer: CollectionObserver<ElementT>,
    ): CollectionObserverHandle = NoopBagObserverHandle

    override fun unregisterCollectionObserver(
        handle: CollectionObserverHandle,
    ) {
    }

    final override fun buildSizeVertex(
        propagationContext: Transactions.PropagationContext,
    ): CellVertex<Int> {
        val oldContentView = getOldContentView(
            propagationContext = propagationContext,
        )

        return PureCellVertex(
            value = oldContentView.size
        )
    }

    final override val ongoingCollectionChange: Nothing?
        get() = null
}
