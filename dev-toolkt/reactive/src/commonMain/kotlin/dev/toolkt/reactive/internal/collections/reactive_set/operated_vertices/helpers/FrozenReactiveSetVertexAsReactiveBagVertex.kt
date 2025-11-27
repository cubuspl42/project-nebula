package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.FrozenReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex

class FrozenReactiveSetVertexAsReactiveBagVertex<ElementT>(
    private val sourceVertex: FrozenReactiveSetVertex<ElementT>,
) : FrozenReactiveBagVertex<ElementT> {
    override fun buildSizeVertex(): CellVertex<Int> = sourceVertex.buildSizeVertex()

    override fun getOldBagView(): Collection<ReactiveBagVertex.Entry<ElementT>> =
        sourceVertex.getOldSetView().map {
            ReactiveBagVertex.Entry.ofSetElement(it)
        }

    override val ongoingBagChange: Nothing?
        get() = null
}
