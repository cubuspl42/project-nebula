package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices.AbstractFrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.FilteredSetView

class FilteredFrozenReactiveSetVertex<ElementT>(
    private val sourceVertex: FrozenReactiveSetVertex<ElementT>,
    private val predicate: (ElementT) -> Boolean,
) : AbstractFrozenReactiveSetVertex<ElementT>() {
    override fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Set<ElementT> {
        val oldContentView = sourceVertex.getOldContentView(
            propagationContext = propagationContext,
        )

        return FilteredSetView(
            baseSet = oldContentView,
            predicate = predicate,
        )
    }
}
