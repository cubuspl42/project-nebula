package dev.toolkt.reactive.internal.event_stream

import dev.toolkt.reactive.internal.FinalizationTransactionRegistry
import dev.toolkt.reactive.internal.Transaction
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex.Subscriber

interface LiveEventStreamVertex<out EventT> : EventStreamVertex<EventT> {
    interface Subscriber<in EventT> {
        fun handleEmission(
            propagationContext: Transactions.PropagationContext,
            emission: EventStreamVertex.Emission<EventT>?,
        )
    }

    interface WeakSubscriberHandle

    fun registerStrongSubscriber(
        propagationContext: Transactions.PropagationContext,
        subscriber: Subscriber<EventT>,
    )

    fun unregisterStrongSubscriber(
        subscriber: Subscriber<EventT>,
    )

    fun registerWeakSubscriber(
        propagationContext: Transactions.PropagationContext,
        subscriber: Subscriber<EventT>,
    ): WeakSubscriberHandle

    fun unregisterWeakSubscriber(
        handle: WeakSubscriberHandle,
    )
}

/**
 * Register a weak [subscriber] related to some [facade] object. When the [facade] object is garbage collected, the
 * subscriber will be unregistered.
 */
fun <EventT> LiveEventStreamVertex<EventT>.registerLooseSubscriber(
    propagationContext: Transactions.PropagationContext,
    facade: Any,
    subscriber: Subscriber<EventT>,
) {
    val weakSubscriberHandle = registerWeakSubscriber(
        propagationContext = propagationContext,
        subscriber = subscriber,
    )

    FinalizationTransactionRegistry.register(
        target = facade,
        finalizationTransaction = object : Transaction<Unit>() {
            override fun propagate(
                propagationContext: Transactions.PropagationContext,
            ) {
                unregisterWeakSubscriber(
                    handle = weakSubscriberHandle,
                )
            }
        },
    )
}
