package dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices

import dev.toolkt.reactive.internal.CommittableVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.utils.weak_bag.MutableBag
import kotlin.jvm.JvmInline

abstract class AbstractWarmReactiveBagVertex<ElementT>() : ReactiveBagVertex<ElementT>, CommittableVertex {
    @JvmInline
    private value class ObserverHandleImpl<ElementT>(
        val internalHandle: MutableBag.Handle<CollectionObserver<ElementT>>,
    ) : CollectionObserverHandle

    private val _registeredObservers: MutableBag<CollectionObserver<ElementT>> = MutableBag()

    private var _ongoingBagChange: CollectionChange<ElementT>? = null

    private var _isEnqueuedForCommitment = false

    final override fun buildSizeVertex(
        propagationContext: Transactions.PropagationContext,
    ): CellVertex<Int> = TODO()

    final override val ongoingCollectionChange: CollectionChange<ElementT>?
        get() = _ongoingBagChange

    final override fun registerCollectionObserver(
        propagationContext: Transactions.PropagationContext,
        observer: CollectionObserver<ElementT>,
    ): CollectionObserverHandle = registerObserverImpl(
        propagationContext = propagationContext,
        observer = observer,
    )

    final override fun unregisterCollectionObserver(
        handle: CollectionObserverHandle,
    ) {
        unregisterObserverImpl(handle)
    }

    final override fun commit() {
        commit(
            ongoingBagChange = _ongoingBagChange,
        )

        _ongoingBagChange = null
        _isEnqueuedForCommitment = false
    }

    protected fun exposeAndPropagateEffectiveChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<ElementT>,
    ) {
        exposeChange(
            propagationContext = propagationContext,
            change = change,
        )

        propagateChange(
            propagationContext = propagationContext,
            change = change,
        )
    }

    protected fun exposeAndPossiblyPropagateCorrectedChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<ElementT>?,
    ) {
        val previousOngoingChange = _ongoingBagChange

        exposeChange(
            propagationContext = propagationContext,
            change = change,
        )

        when (change) {
            null -> {
                if (previousOngoingChange != null) {
                    propagateChange(
                        propagationContext = propagationContext,
                        change = null,
                    )
                }
            }

            else -> {
                propagateChange(
                    propagationContext = propagationContext,
                    change = change,
                )
            }
        }
    }

    protected fun exposeAndPropagateChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<ElementT>?,
    ) {
        exposeChange(
            propagationContext = propagationContext,
            change = change,
        )

        propagateChange(
            propagationContext = propagationContext,
            change = change,
        )
    }

    protected fun exposeChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<ElementT>?,
    ) {
        _ongoingBagChange = change

        if (!_isEnqueuedForCommitment) {
            propagationContext.enqueueForCommitment(this)

            _isEnqueuedForCommitment = true
        }
    }

    protected fun clearExposedChange() {
        _ongoingBagChange = null
    }

    private fun registerObserverImpl(
        propagationContext: Transactions.PropagationContext,
        observer: CollectionObserver<ElementT>,
    ): ObserverHandleImpl<ElementT> {
        val internalHandle = _registeredObservers.add(observer)

        if (_registeredObservers.size == 1) {
            onFirstObserverRegistered(
                propagationContext = propagationContext,
            )
        }

        return ObserverHandleImpl(
            internalHandle = internalHandle,
        )
    }

    private fun unregisterObserverImpl(
        handle: CollectionObserverHandle,
    ) {
        @Suppress("UNCHECKED_CAST") val handleImpl =
            handle as? ObserverHandleImpl<ElementT> ?: throw IllegalArgumentException("Invalid handle")

        _registeredObservers.remove(handleImpl.internalHandle)

        if (_registeredObservers.size == 0) {
            onLastObserverUnregistered()
        }
    }

    private fun propagateChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<ElementT>?,
    ) {
        _registeredObservers.forEach { observer ->
            observer.handleChange(
                propagationContext = propagationContext,
                change = change,
            )

            // Do not remove the observer
            false
        }
    }

    protected open fun onFirstObserverRegistered(
        propagationContext: Transactions.PropagationContext,
    ) {
    }

    protected open fun onLastObserverUnregistered() {
    }

    protected open fun commit(
        ongoingBagChange: CollectionChange<ElementT>?,
    ) {
    }
}
