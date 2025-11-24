package dev.toolkt.reactive.internal.cell.abstract_vertices

import dev.toolkt.reactive.internal.CommittableVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.cell.WarmCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex.Observer

abstract class AbstractWarmCellVertex<ValueT>(
    initialOngoingUpdate: Update<ValueT>?,
) : WarmCellVertex<ValueT>, CommittableVertex {
    private var _registeredObservers: MutableSet<Observer<ValueT>> = mutableSetOf<Observer<ValueT>>()

    private var _ongoingUpdate: Update<ValueT>? = initialOngoingUpdate

    private var _isEnqueuedForCommitment = false

    final override val ongoingUpdate: Update<ValueT>?
        get() = _ongoingUpdate

    final override fun registerObserver(
        propagationContext: Transactions.PropagationContext,
        observer: Observer<ValueT>,
    ) {
        val registeredObservers = this._registeredObservers

        val wasAdded = registeredObservers.add(
            observer
        )

        if (!wasAdded) {
            throw IllegalStateException("Observer is already registered.")
        }

        if (registeredObservers.size == 1) {
            onFirstObserverActivated(
                propagationContext = propagationContext,
            )
        }
    }

    final override fun unregisterObserver(
        observer: Observer<ValueT>,
    ) {
        val wasRemoved = _registeredObservers.remove(observer)

        if (!wasRemoved) {
            throw IllegalStateException("Observer is not registered.")
        }

        if (_registeredObservers.isEmpty()) {
            onLastObserverDeactivated()
        }
    }

    final override fun commit() {
        commit(
            ongoingUpdate = _ongoingUpdate,
        )

        _ongoingUpdate = null
        _isEnqueuedForCommitment = false
    }

    protected fun exposeAndPropagateUpdate(
        propagationContext: Transactions.PropagationContext,
        update: Update<ValueT>?,
    ) {
        exposeUpdate(
            propagationContext = propagationContext,
            update = update,
        )

        propagateUpdate(
            propagationContext = propagationContext,
            update = update,
        )
    }

    protected fun exposeUpdate(
        propagationContext: Transactions.PropagationContext,
        update: Update<ValueT>?,
    ) {
        _ongoingUpdate = update

        if (!_isEnqueuedForCommitment) {
            propagationContext.enqueueForCommitment(this)

            _isEnqueuedForCommitment = true
        }
    }

    protected fun clearExposedUpdate() {
        _ongoingUpdate = null
    }

    private fun propagateUpdate(
        propagationContext: Transactions.PropagationContext,
        update: Update<ValueT>?,
    ) {
        _registeredObservers.forEach { observer ->
            observer.handleUpdate(
                propagationContext = propagationContext,
                update = update,
            )
        }
    }

    protected open fun onFirstObserverActivated(
        propagationContext: Transactions.PropagationContext,
    ) {
    }

    protected open fun onLastObserverDeactivated() {
    }

    protected open fun commit(
        ongoingUpdate: Update<ValueT>?,
    ) {
    }
}
