package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange
import dev.toolkt.reactive.internal.collections.reactive_set.utils.applyTo

abstract class AbstractStatefulWarmReactiveSetVertex<ElementT>(
    initialElements: MutableSet<ElementT>,
) : AbstractWarmReactiveSetVertex<ElementT>() {
    private var _stableElements: MutableSet<ElementT> = initialElements

    final override fun commit(
        ongoingSetChange: SetChange<ElementT>?,
    ) {
        if (ongoingSetChange != null) {
            ongoingSetChange.applyTo(_stableElements)
        }
    }

    final override fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Set<ElementT> = _stableElements
}
