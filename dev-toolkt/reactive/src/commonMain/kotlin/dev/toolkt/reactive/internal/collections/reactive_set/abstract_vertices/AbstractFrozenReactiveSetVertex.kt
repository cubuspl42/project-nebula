package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserverHandle

abstract class AbstractFrozenReactiveSetVertex<ElementT> : FrozenReactiveSetVertex<ElementT> {
    private object NoopSetObserverHandle : SetObserverHandle

    final override fun registerCollectionObserver(
        propagationContext: Transactions.PropagationContext,
        observer: CollectionObserver<ElementT>,
    ): CollectionObserverHandle = NoopSetObserverHandle

    final override fun unregisterCollectionObserver(
        handle: CollectionObserverHandle,
    ) {
    }

    final override fun registerSetObserver(
        propagationContext: Transactions.PropagationContext,
        observer: ReactiveSetVertex.SetObserver<ElementT>,
    ): SetObserverHandle {
        return NoopSetObserverHandle
    }

    final override fun unregisterSetObserver(
        handle: SetObserverHandle,
    ) {
    }

    final override val ongoingCollectionChange: CollectionChange<ElementT>?
        get() = null

    final override fun buildContainsVertex(
        propagationContext: Transactions.PropagationContext,
        element: ElementT,
    ): CellVertex<Boolean> {
        val oldContentView = getOldContentView(
            propagationContext = propagationContext,
        )

        return PureCellVertex(
            value = oldContentView.contains(element),
        )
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

    final override val ongoingSetChange: Nothing?
        get() = null
}
