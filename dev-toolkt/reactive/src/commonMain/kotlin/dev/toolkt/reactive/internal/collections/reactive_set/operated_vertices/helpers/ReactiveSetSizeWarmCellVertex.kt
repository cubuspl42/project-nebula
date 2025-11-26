package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractStatelessWarmCellVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex

class ReactiveSetSizeWarmCellVertex<ElementT>(
    private val sourceVertex: WarmReactiveSetVertex<ElementT>,
) : AbstractStatelessWarmCellVertex<Int>() {
    private var upstreamObserverHandle: WarmReactiveSetVertex.ObserverHandle? = null

    private var _stableSize: Int = -1

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): CellVertex.Update<Int>? {
        if (upstreamObserverHandle != null || _stableSize > 0) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        upstreamObserverHandle = sourceVertex.registerObserver(
            propagationContext = propagationContext,
            observer = object : WarmReactiveSetVertex.Observer<ElementT> {
                override fun handleChange(
                    propagationContext: Transactions.PropagationContext,
                    change: ReactiveSetVertex.Change<ElementT>?,
                ) {
                    when (change) {
                        null -> {
                            if (ongoingUpdate != null) {
                                exposeAndPropagateUpdate(
                                    propagationContext = propagationContext,
                                    update = null,
                                )
                            }
                        }

                        else -> {
                            val oldSize = _stableSize

                            if (oldSize < 0) {
                                throw IllegalStateException("Vertex doesn't seem to be active")
                            }

                            val sizeDelta = change.sizeDelta

                            when {
                                sizeDelta == 0 -> {
                                    if (ongoingUpdate != null) {
                                        exposeAndPropagateUpdate(
                                            propagationContext = propagationContext,
                                            update = null,
                                        )
                                    }
                                }

                                else -> {
                                    val newSize = oldSize + sizeDelta

                                    exposeAndPropagateUpdate(
                                        propagationContext = propagationContext,
                                        update = CellVertex.Update(
                                            updatedValue = newSize,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            },
        )

        val initialOldSize = sourceVertex.getOldContentView().size

        _stableSize = initialOldSize

        return sourceVertex.ongoingChange?.let { sourceOngoingChange ->
            val newSize = initialOldSize + sourceOngoingChange.sizeDelta

            CellVertex.Update(
                updatedValue = newSize,
            )
        }
    }

    override fun deactivate() {
        val subscriptionHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterObserver(
            handle = subscriptionHandle,
        )

        this.upstreamObserverHandle = null

        if (_stableSize < 0) {
            throw IllegalStateException("Vertex doesn't seem to be active")
        }

        this._stableSize = -1
    }

    override fun getOldValue(): Int = when (upstreamObserverHandle) {
        null -> sourceVertex.getOldContentView().size

        else -> {
            val oldSize = _stableSize

            if (oldSize < 0) {
                throw IllegalStateException("Vertex doesn't seem to be active")
            }

            oldSize
        }
    }

    override fun commit(
        ongoingUpdate: CellVertex.Update<Int>?,
    ) {
        if (ongoingUpdate != null) {
            _stableSize = ongoingUpdate.updatedValue
        }
    }
}