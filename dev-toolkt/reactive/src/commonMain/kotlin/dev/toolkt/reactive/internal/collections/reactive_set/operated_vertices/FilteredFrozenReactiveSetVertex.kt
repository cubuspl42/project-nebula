package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices

import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices.AbstractFrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.FilteredSetView

class FilteredFrozenReactiveSetVertex<ElementT>(
    private val sourceVertex: FrozenReactiveSetVertex<ElementT>,
    private val predicate: (ElementT) -> Boolean,
) : AbstractFrozenReactiveSetVertex<ElementT>() {
    override fun getOldContentView(): Set<ElementT> = FilteredSetView(
        baseSet = sourceVertex.getOldContentView(),
        predicate = predicate,
    )
}
