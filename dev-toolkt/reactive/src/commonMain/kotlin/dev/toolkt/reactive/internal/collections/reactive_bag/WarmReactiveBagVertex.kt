package dev.toolkt.reactive.internal.collections.reactive_bag

import dev.toolkt.reactive.internal.Transactions

interface WarmReactiveBagVertex<out ElementT> : ReactiveBagVertex<ElementT> {
    interface Observer<in ElementT> {
        fun handleChange(
            propagationContext: Transactions.PropagationContext,
            change: ReactiveBagVertex.Change<ElementT>?,
        )
    }

    interface ObserverHandle

    fun registerObserver(
        propagationContext: Transactions.PropagationContext,
        observer: Observer<ElementT>,
    ): ObserverHandle

    fun unregisterObserver(
        handle: ObserverHandle,
    )
}
