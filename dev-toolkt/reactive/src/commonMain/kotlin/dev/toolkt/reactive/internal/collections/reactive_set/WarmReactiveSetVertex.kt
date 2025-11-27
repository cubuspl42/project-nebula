package dev.toolkt.reactive.internal.collections.reactive_set

import dev.toolkt.reactive.internal.Transactions

interface WarmReactiveSetVertex<out ElementT> : ReactiveSetVertex<ElementT> {
    interface Observer<in ElementT> {
        fun handleChange(
            propagationContext: Transactions.PropagationContext,
            change: ReactiveSetVertex.SetChange<ElementT>?,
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
