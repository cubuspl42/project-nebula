package dev.toolkt.reactive.internal.event_stream.abstract_vertices

import dev.toolkt.reactive.internal.CommittableVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.event_stream.EventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex
import dev.toolkt.reactive.internal.event_stream.LiveEventStreamVertex.Subscriber
import dev.toolkt.reactive.internal.utils.weak_bag.MutableWeakBag
import kotlin.jvm.JvmInline

abstract class AbstractLiveEventStreamVertex<EventT> : LiveEventStreamVertex<EventT>, CommittableVertex {
    @JvmInline
    private value class WeakSubscriberHandleImpl<EventT>(
        val internalHandle: MutableWeakBag.Handle<Subscriber<EventT>>,
    ) : LiveEventStreamVertex.WeakSubscriberHandle

    private val _registeredStrongSubscribers: MutableSet<Subscriber<EventT>> = mutableSetOf<Subscriber<EventT>>()

    private val _registeredWeakSubscribers: MutableWeakBag<Subscriber<EventT>> = MutableWeakBag<Subscriber<EventT>>()

    private var _ongoingEmission: EventStreamVertex.Emission<EventT>? = null

    private var _isEnqueuedForCommitment = false

    final override val ongoingEmission: EventStreamVertex.Emission<EventT>?
        get() = _ongoingEmission

    final override fun registerStrongSubscriber(
        propagationContext: Transactions.PropagationContext,
        subscriber: Subscriber<EventT>,
    ) {
        val registeredSubscribers = this._registeredStrongSubscribers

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

    final override fun unregisterStrongSubscriber(
        subscriber: Subscriber<EventT>,
    ) {
        val wasRemoved = _registeredStrongSubscribers.remove(subscriber)

        if (!wasRemoved) {
            throw IllegalStateException("Subscriber is not registered.")
        }

        if (_registeredStrongSubscribers.isEmpty()) {
            onLastSubscriberDeactivated()
        }
    }

    final override fun registerWeakSubscriber(
        propagationContext: Transactions.PropagationContext,
        subscriber: Subscriber<EventT>,
    ): LiveEventStreamVertex.WeakSubscriberHandle {
        val internalHandle = _registeredWeakSubscribers.add(subscriber)

        return WeakSubscriberHandleImpl(
            internalHandle = internalHandle,
        )
    }

    final override fun unregisterWeakSubscriber(
        handle: LiveEventStreamVertex.WeakSubscriberHandle,
    ) {
        @Suppress("UNCHECKED_CAST") val handleImpl =
            handle as? WeakSubscriberHandleImpl<EventT> ?: throw IllegalArgumentException("Invalid handle")

        _registeredWeakSubscribers.remove(
            handleImpl.internalHandle,
        )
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
        _registeredStrongSubscribers.forEach { subscriber ->
            subscriber.handleEmission(
                propagationContext = propagationContext,
                emission = emission,
            )
        }

        _registeredWeakSubscribers.forEach { subscriber ->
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
