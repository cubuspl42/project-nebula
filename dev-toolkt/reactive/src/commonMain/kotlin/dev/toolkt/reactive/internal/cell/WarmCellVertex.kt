package dev.toolkt.reactive.internal.cell

import dev.toolkt.reactive.internal.Transactions

interface WarmCellVertex<out ValueT> : CellVertex<ValueT> {
    interface Observer<in ValueT> {
        fun handleUpdate(
            propagationContext: Transactions.PropagationContext,
            update: CellVertex.Update<ValueT>?,
        )
    }

    interface ObserverHandle

    fun registerObserver(
        propagationContext: Transactions.PropagationContext,
        observer: Observer<ValueT>,
    ): ObserverHandle

    fun unregisterObserver(
        handle: ObserverHandle,
    )
}
