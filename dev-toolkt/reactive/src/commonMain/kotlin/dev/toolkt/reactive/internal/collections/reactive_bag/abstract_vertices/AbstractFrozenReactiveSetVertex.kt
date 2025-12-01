package dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagObserverHandle

abstract class AbstractFrozenReactiveBagVertex<ElementT> : ReactiveBagVertex<ElementT> {
    private object NoopBagObserverHandle : BagObserverHandle

    override fun registerBagObserver(
        propagationContext: Transactions.PropagationContext,
        observer: ReactiveBagVertex.BagObserver<ElementT>,
    ): BagObserverHandle = NoopBagObserverHandle

    override fun unregisterBagObserver(
        handle: BagObserverHandle,
    ) {
    }

    final override fun buildSizeVertex(): CellVertex<Int> = PureCellVertex(
        value = getOldBagView().size
    )

    final override val ongoingBagChange: Nothing?
        get() = null
}
