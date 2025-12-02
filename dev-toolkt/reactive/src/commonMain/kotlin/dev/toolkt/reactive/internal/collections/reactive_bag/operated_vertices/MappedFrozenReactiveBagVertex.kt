package dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices

import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices.AbstractFrozenReactiveBagVertex

class MappedFrozenReactiveBagVertex<ElementT, TransformedElementT>(
    private val sourceVertex: ReactiveBagVertex<ElementT>,
    private val transform: (ElementT) -> TransformedElementT,
) : AbstractFrozenReactiveBagVertex<TransformedElementT>() {
    override fun getOldBagView(): Collection<TaggedEntry<TransformedElementT>> =
        sourceVertex.getOldBagView().map { entry ->
            entry.map(transform)
        }
}
