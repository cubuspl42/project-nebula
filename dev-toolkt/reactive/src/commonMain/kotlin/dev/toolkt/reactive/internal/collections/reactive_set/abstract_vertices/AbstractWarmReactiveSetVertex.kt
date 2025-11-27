package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.CommittableVertex
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserver
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers.ReactiveSetContainsCellVertex
import dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers.ReactiveSetSizeCellVertex
import dev.toolkt.reactive.internal.utils.weak_bag.MutableBag
import kotlin.jvm.JvmInline

// Thought: -> AbstractAutonomousReactiveSetVertex
abstract class AbstractWarmReactiveSetVertex<ElementT>() : WarmReactiveSetVertex<ElementT>, CommittableVertex {
    @JvmInline
    private value class ObserverHandleImpl<ElementT>(
        val internalHandle: MutableBag.Handle<SetObserver<ElementT>>,
    ) : SetObserverHandle

    private val _registeredObservers: MutableBag<SetObserver<ElementT>> = MutableBag()

    private var _ongoingSetChange: SetChange<ElementT>? = null

    private var _isEnqueuedForCommitment = false

    final override fun registerBagObserver(
        propagationContext: Transactions.PropagationContext,
        observer: ReactiveBagVertex.BagObserver<ElementT>,
    ): BagObserverHandle = registerSetObserver(
        propagationContext = propagationContext,
        observer = object : SetObserver<ElementT> {
            override fun handleChange(
                propagationContext: Transactions.PropagationContext,
                change: SetChange<ElementT>?,
            ) {
                observer.handleChange(
                    propagationContext = propagationContext,
                    change = change?.let {
                        ReactiveBagVertex.BagChange.ofSetChange(
                            setChange = it,
                        )
                    },
                )
            }
        },
    )

    final override fun unregisterBagObserver(
        handle: BagObserverHandle,
    ) {
        unregisterObserverImpl(
            handle = handle,
        )
    }

    final override fun getOldBagView(): Collection<ReactiveBagVertex.Entry<ElementT>> =
        ReactiveSetVertex.buildOldBagView(
            oldSetView = getOldSetView(),
        )

    override val ongoingBagChange: ReactiveBagVertex.BagChange<ElementT>?
        get() = ongoingSetChange?.let {
            ReactiveBagVertex.BagChange.ofSetChange(
                setChange = it,
            )
        }

    final override fun buildSizeVertex(): CellVertex<Int> = ReactiveSetSizeCellVertex(
        sourceVertex = this,
    )

    final override fun buildContainsVertex(
        element: ElementT,
    ): CellVertex<Boolean> = ReactiveSetContainsCellVertex(
        sourceVertex = this,
        element = element,
    )

    final override val ongoingSetChange: SetChange<ElementT>?
        get() = _ongoingSetChange

    final override fun registerSetObserver(
        propagationContext: Transactions.PropagationContext,
        observer: SetObserver<ElementT>,
    ): SetObserverHandle = registerObserverImpl(
        propagationContext = propagationContext,
        observer = observer,
    )


    final override fun unregisterSetObserver(
        handle: SetObserverHandle,
    ) {
        unregisterObserverImpl(handle)
    }

    final override fun commit() {
        commit(
            ongoingSetChange = _ongoingSetChange,
        )

        _ongoingSetChange = null
        _isEnqueuedForCommitment = false
    }

    protected fun exposeAndPropagateChange(
        propagationContext: Transactions.PropagationContext,
        change: SetChange<ElementT>?,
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
        change: SetChange<ElementT>?,
    ) {
        _ongoingSetChange = change

        if (!_isEnqueuedForCommitment) {
            propagationContext.enqueueForCommitment(this)

            _isEnqueuedForCommitment = true
        }
    }

    protected fun clearExposedChange() {
        _ongoingSetChange = null
    }

    private fun registerObserverImpl(
        propagationContext: Transactions.PropagationContext,
        observer: SetObserver<ElementT>,
    ): ObserverHandleImpl<ElementT> {
        val internalHandle = _registeredObservers.add(observer)

        if (_registeredObservers.size == 1) {
            onFirstObserverActivated(
                propagationContext = propagationContext,
            )
        }

        return ObserverHandleImpl(
            internalHandle = internalHandle,
        )
    }

    private fun unregisterObserverImpl(
        handle: BagObserverHandle,
    ) {
        @Suppress("UNCHECKED_CAST") val handleImpl =
            handle as? ObserverHandleImpl<ElementT> ?: throw IllegalArgumentException("Invalid handle")

        _registeredObservers.remove(handleImpl.internalHandle)

        if (_registeredObservers.size == 0) {
            onLastObserverDeactivated()
        }
    }

    private fun propagateChange(
        propagationContext: Transactions.PropagationContext,
        change: SetChange<ElementT>?,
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

    protected open fun onFirstObserverActivated(
        propagationContext: Transactions.PropagationContext,
    ) {
    }

    protected open fun onLastObserverDeactivated() {
    }

    protected open fun commit(
        ongoingSetChange: SetChange<ElementT>?,
    ) {
    }
}
