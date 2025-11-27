package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.FrozenReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex

class FrozenReactiveSetVertexAsReactiveBagVertex<ElementT>(
    private val sourceVertex: FrozenReactiveSetVertex<ElementT>,
) : FrozenReactiveBagVertex<ElementT> {
    override fun buildSizeVertex(): CellVertex<Int> = sourceVertex.buildSizeVertex()

    override fun getOldContentView(): Collection<ReactiveBagVertex.Entry<ElementT>> =
        sourceVertex.getOldContentView().map {
            ReactiveBagVertex.Entry.ofSetElement(it)
        }

    override val ongoingBagChange: Nothing?
        get() = null
}
