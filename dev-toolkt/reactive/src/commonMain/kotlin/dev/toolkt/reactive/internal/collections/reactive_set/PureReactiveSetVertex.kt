package dev.toolkt.reactive.internal.collections.reactive_set

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices.AbstractFrozenReactiveSetVertex

class PureReactiveSetVertex<ElementT>(
    val elements: Set<ElementT>,
) : AbstractFrozenReactiveSetVertex<ElementT>() {
    override fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Set<ElementT> = elements
}
