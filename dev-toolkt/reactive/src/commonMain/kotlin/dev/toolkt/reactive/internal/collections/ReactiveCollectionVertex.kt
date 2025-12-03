package dev.toolkt.reactive.internal.collections

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.Vertex
import dev.toolkt.reactive.internal.cell.CellVertex

interface ReactiveCollectionVertex<out ElementT> : Vertex {
    interface CollectionChange<out ElementT> {
        val addedElements: Collection<ElementT>
        val removedElements: Collection<ElementT>
    }

    interface CollectionObserver<in ElementT> {
        fun handleChange(
            propagationContext: Transactions.PropagationContext,
            change: CollectionChange<ElementT>?,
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

    val ongoingCollectionChange: CollectionChange<ElementT>?

    fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Collection<ElementT>

    fun buildSizeVertex(
        propagationContext: Transactions.PropagationContext,
    ): CellVertex<Int>
}
