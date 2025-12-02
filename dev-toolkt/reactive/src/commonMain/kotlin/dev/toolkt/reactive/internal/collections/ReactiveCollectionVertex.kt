package dev.toolkt.reactive.internal.collections

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.Vertex
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagChange

interface ReactiveCollectionVertex<out ElementT> : Vertex {
    interface CollectionObserver<in ElementT> {
        fun handleChange(
            propagationContext: Transactions.PropagationContext,
            change: BagChange<ElementT>?,
        )
    }

    interface CollectionObserverHandle

    fun registerCollectionObserver(
        propagationContext: Transactions.PropagationContext,
        observer: CollectionObserver<ElementT>,
    ): CollectionObserverHandle

    fun unregisterCollectionObserver(
        handle: CollectionObserverHandle,
    )

    val ongoingCollectionChange: BagChange<ElementT>?

    fun getOldCollectionView(): Collection<ElementT>

    fun buildSizeVertex(): CellVertex<Int>
}
