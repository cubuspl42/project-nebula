package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers.FrozenReactiveSetVertexAsReactiveBagVertex

abstract class AbstractFrozenReactiveSetVertex<ElementT> : FrozenReactiveSetVertex<ElementT> {
    final override fun asReactiveBagVertex(): ReactiveBagVertex<ElementT> = FrozenReactiveSetVertexAsReactiveBagVertex(
        sourceVertex = this,
    )

    final override fun buildContainsVertex(
        element: ElementT,
    ): CellVertex<Boolean> = PureCellVertex(
        value = getOldContentView().contains(element),
    )

    final override fun buildSizeVertex(): CellVertex<Int> = PureCellVertex(
        value = getOldContentView().size
    )

    final override val ongoingSetChange: Nothing?
        get() = null
}
