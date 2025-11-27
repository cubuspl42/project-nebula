package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex

abstract class AbstractFrozenReactiveSetVertex<ElementT> : FrozenReactiveSetVertex<ElementT> {
    final override fun getOldBagView(): Collection<ReactiveBagVertex.Entry<ElementT>> =
        ReactiveSetVertex.buildOldBagView(
            oldSetView = getOldSetView(),
        )

    override val ongoingBagChange: ReactiveBagVertex.BagChange<ElementT>?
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
