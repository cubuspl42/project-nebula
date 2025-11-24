package dev.toolkt.reactive.internal.event_stream.abstract_vertices

import dev.toolkt.reactive.internal.CommittableVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex.Subscriber

abstract class AbstractLiveEventStreamVertex<EventT> : LiveEventStreamVertex<EventT>, CommittableVertex {
    private var _registeredSubscribers: MutableSet<Subscriber<EventT>> = mutableSetOf<Subscriber<EventT>>()

    private var _ongoingEmission: EventStreamVertex.Emission<EventT>? = null

    private var _isEnqueuedForCommitment = false

    final override val ongoingEmission: EventStreamVertex.Emission<EventT>?
        get() = _ongoingEmission

    final override fun registerSubscriber(
        propagationContext: Transactions.PropagationContext,
        subscriber: Subscriber<EventT>,
    ) {
        val registeredSubscribers = this._registeredSubscribers

        val wasAdded = registeredSubscribers.add(
            subscriber
        )

        if (!wasAdded) {
            throw IllegalStateException("Subscriber is already registered.")
        }

        if (registeredSubscribers.size == 1) {
            onFirstSubscriberActivated(
                propagationContext = propagationContext,
            )
        }
    }

    final override fun unregisterSubscriber(
        subscriber: Subscriber<EventT>,
    ) {
        val wasRemoved = _registeredSubscribers.remove(subscriber)

        if (!wasRemoved) {
            throw IllegalStateException("Subscriber is not registered.")
        }

        if (_registeredSubscribers.isEmpty()) {
            onLastSubscriberDeactivated()
        }
    }

    final override fun commit() {
        commit(
            ongoingEmission = _ongoingEmission,
        )

        _ongoingEmission = null
        _isEnqueuedForCommitment = false
    }

    protected fun exposeAndPropagateEmission(
        propagationContext: Transactions.PropagationContext,
        emission: EventStreamVertex.Emission<EventT>?,
    ) {
        exposeEmission(
            propagationContext = propagationContext,
            emission = emission,
        )

        propagateEmission(
            propagationContext = propagationContext,
            emission = emission,
        )
    }

    protected fun exposeEmission(
        propagationContext: Transactions.PropagationContext,
        emission: EventStreamVertex.Emission<EventT>?,
    ) {
        _ongoingEmission = emission

        if (!_isEnqueuedForCommitment) {
            propagationContext.enqueueForCommitment(this)

            _isEnqueuedForCommitment = true
        }
    }

    protected fun clearExposedEmission() {
        _ongoingEmission = null
    }

    private fun propagateEmission(
        propagationContext: Transactions.PropagationContext,
        emission: EventStreamVertex.Emission<EventT>?,
    ) {
        _registeredSubscribers.forEach { subscriber ->
            subscriber.handleEmission(
                propagationContext = propagationContext,
                emission = emission,
            )
        }
    }

    protected open fun onFirstSubscriberActivated(
        propagationContext: Transactions.PropagationContext,
    ) {
    }

    protected open fun onLastSubscriberDeactivated() {
    }

    protected open fun commit(
        ongoingEmission: EventStreamVertex.Emission<EventT>?,
    ) {
    }
}
