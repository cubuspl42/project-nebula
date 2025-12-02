package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserverHandle

abstract class AbstractFrozenReactiveSetVertex<ElementT> : FrozenReactiveSetVertex<ElementT> {
    private object NoopSetObserverHandle : SetObserverHandle

    final override fun getOldCollectionView(): Collection<ElementT> = getOldSetView()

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

    final override val ongoingCollectionChange: ReactiveBagVertex.BagChange<ElementT>?
        get() = null

    final override fun buildContainsVertex(
        element: ElementT,
    ): CellVertex<Boolean> = PureCellVertex(
        value = getOldSetView().contains(element),
    )

    final override fun buildSizeVertex(): CellVertex<Int> = PureCellVertex(
        value = getOldSetView().size
    )

    final override val ongoingSetChange: Nothing?
        get() = null
}
