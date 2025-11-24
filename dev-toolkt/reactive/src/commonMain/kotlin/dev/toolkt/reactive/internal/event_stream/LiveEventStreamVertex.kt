package dev.toolkt.reactive.internal.event_stream

import dev.toolkt.platform.PlatformWeakReference
import dev.toolkt.reactive.internal.FinalizationTransactionRegistry
import dev.toolkt.reactive.internal.Transaction
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex.BasicSubscriber

interface LiveEventStreamVertex<out EventT> : EventStreamVertex<EventT> {
    interface Subscriber<in EventT> {
        fun handleEmissionWithStatus(
            propagationContext: Transactions.PropagationContext,
            emission: EventStreamVertex.Emission<EventT>?,
        ): SubscriberStatus
    }

    interface BasicSubscriber<in EventT> : Subscriber<EventT> {
        override fun handleEmissionWithStatus(
            propagationContext: Transactions.PropagationContext,
            emission: EventStreamVertex.Emission<EventT>?,
        ): SubscriberStatus {
            handleEmission(
                propagationContext = propagationContext,
                emission = emission,
            )

            return SubscriberStatus.Reachable
        }

        fun handleEmission(
            propagationContext: Transactions.PropagationContext,
            emission: EventStreamVertex.Emission<EventT>?,
        )
    }

    class WeaklyReferencedSubscriber<EventT>(
        basicSubscriber: BasicSubscriber<EventT>,
    ) : Subscriber<EventT> {
        private val basicSubscriberWeakReference = PlatformWeakReference(basicSubscriber)

        override fun handleEmissionWithStatus(
            propagationContext: Transactions.PropagationContext,
            emission: EventStreamVertex.Emission<EventT>?,
        ): SubscriberStatus {
            when (val basicSubscriber = basicSubscriberWeakReference.get()) {
                null -> {
                    return SubscriberStatus.Unreachable
                }

                else -> {
                    basicSubscriber.handleEmission(
                        propagationContext = propagationContext,
                        emission = emission,
                    )


                    return SubscriberStatus.Reachable
                }
            }
        }
    }

    enum class SubscriberStatus {
        Reachable,
        Unreachable,
    }

    interface SubscriberHandle

    fun registerSubscriber(
        propagationContext: Transactions.PropagationContext,
        subscriber: Subscriber<EventT>,
    ): SubscriberHandle

    fun unregisterSubscriber(
        handle: SubscriberHandle,
    )
}

fun <EventT> BasicSubscriber<EventT>.weaklyReferenced(): LiveEventStreamVertex.WeaklyReferencedSubscriber<EventT> =
    LiveEventStreamVertex.WeaklyReferencedSubscriber(
        basicSubscriber = this,
    )

/**
 * Register a [subscriber] related to a [facade] object. When the [facade] object is garbage collected, the subscriber
 * will be unregistered. The subscriber will be registered indirectly (via a weakly-referencing wrapper), so it may
 * safely reference the [facade] object without creating a strong reference cycle.
 */
fun <EventT> LiveEventStreamVertex<EventT>.registerLooseSubscriber(
    propagationContext: Transactions.PropagationContext,
    facade: Any,
    subscriber: BasicSubscriber<EventT>,
) {
    val weakSubscriberHandle = registerSubscriber(
        propagationContext = propagationContext,
        subscriber = subscriber.weaklyReferenced(),
    )

    FinalizationTransactionRegistry.register(
        target = facade,
        finalizationTransaction = object : Transaction<Unit>() {
            override fun propagate(
                propagationContext: Transactions.PropagationContext,
            ) {
                unregisterSubscriber(
                    weakSubscriberHandle,
                )
            }
        },
    )
}
