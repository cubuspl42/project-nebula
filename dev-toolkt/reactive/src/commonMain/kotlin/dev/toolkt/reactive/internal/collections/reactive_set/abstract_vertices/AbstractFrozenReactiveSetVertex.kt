package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagObserverHandle
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserverHandle

abstract class AbstractFrozenReactiveSetVertex<ElementT> : FrozenReactiveSetVertex<ElementT> {
    private object NoopSetObserverHandle : SetObserverHandle

    final override fun getOldBagView(): Collection<TaggedEntry<ElementT>> =
        ReactiveSetVertex.buildOldBagView(
            oldSetView = getOldSetView(),
        )

    final override fun registerBagObserver(
        propagationContext: Transactions.PropagationContext,
        observer: ReactiveBagVertex.BagObserver<ElementT>,
    ): BagObserverHandle = NoopSetObserverHandle

    final override fun unregisterBagObserver(
        handle: BagObserverHandle,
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

    final override val ongoingBagChange: ReactiveBagVertex.BagChange<ElementT>?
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
