package dev.toolkt.reactive.internal.event_stream

import dev.toolkt.reactive.internal.Transactions

interface LiveEventStreamVertex<out EventT> : EventStreamVertex<EventT> {
    interface Subscriber<in EventT> {
        fun handleEmission(
            propagationContext: Transactions.PropagationContext,
            emission: EventStreamVertex.Emission<EventT>?,
        )
    }

    enum class SubscriberState {
        Active,
        Inactive,
    }

    fun registerSubscriber(
        propagationContext: Transactions.PropagationContext,
        subscriber: Subscriber<EventT>,
    )

    fun unregisterSubscriber(
        subscriber: Subscriber<EventT>,
    )
}
