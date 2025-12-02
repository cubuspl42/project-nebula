package dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange

abstract class AbstractStatelessWarmReactiveBagVertex<ElementT> : AbstractWarmReactiveBagVertex<ElementT>() {
    final override fun onFirstObserverActivated(
        propagationContext: Transactions.PropagationContext,
    ) {
        val changeOnActivation = activate(
            propagationContext = propagationContext,
        )

        exposeChange(
            propagationContext = propagationContext,
            change = changeOnActivation,
        )
    }

    final override fun onLastObserverDeactivated() {
        deactivate()

        clearExposedChange()
    }

    abstract fun activate(
        propagationContext: Transactions.PropagationContext,
    ): CollectionChange<ElementT>?

    abstract fun deactivate()
}
