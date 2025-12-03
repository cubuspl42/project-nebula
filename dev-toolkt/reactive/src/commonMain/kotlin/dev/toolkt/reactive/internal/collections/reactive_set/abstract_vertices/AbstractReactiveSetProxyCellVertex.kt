package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractCachingCellVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex

abstract class AbstractReactiveSetProxyCellVertex<ElementT, ValueT>(
    private val sourceVertex: WarmReactiveSetVertex<ElementT>,
) : AbstractCachingCellVertex<ValueT>(
    cacheType = CacheType.Active,
), ReactiveSetVertex.SetObserver<ElementT> {
    private var upstreamObserverHandle: SetObserverHandle? = null

    final override fun handleChange(
        propagationContext: Transactions.PropagationContext,
        change: ReactiveSetVertex.SetChange<ElementT>?,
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
                val builtUpdate = buildUpdate(
                    propagationContext = propagationContext,
                    sourceChange = change,
                )

                when (builtUpdate) {
                    null -> {
                        if (ongoingUpdate != null) {
                            exposeAndPropagateUpdate(
                                propagationContext = propagationContext,
                                update = builtUpdate,
                            )
                        }
                    }

                    else -> {
                        exposeAndPropagateUpdate(
                            propagationContext = propagationContext,
                            update = builtUpdate,
                        )
                    }
                }
            }
        }
    }

    final override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): CellVertex.Update<ValueT>? {
        if (upstreamObserverHandle != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        upstreamObserverHandle = sourceVertex.registerSetObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingSetChange?.let { sourceOngoingChange ->
            buildUpdate(
                propagationContext = propagationContext, sourceChange = sourceOngoingChange
            )
        }
    }

    final override fun deactivate() {
        val upstreamObserverHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterSetObserver(
            handle = upstreamObserverHandle,
        )

        this.upstreamObserverHandle = null
    }

    final override fun computeOldValue(
        propagationContext: Transactions.PropagationContext,
    ): ValueT {
        val oldContentView = sourceVertex.getOldContentView(
            propagationContext = propagationContext,
        )

        return computeOldValue(
            oldContentView = oldContentView,
        )
    }

    abstract fun buildUpdate(
        propagationContext: Transactions.PropagationContext,
        sourceChange: ReactiveSetVertex.SetChange<ElementT>,
    ): CellVertex.Update<ValueT>?

    abstract fun computeOldValue(
        oldContentView: Set<ElementT>,
    ): ValueT
}
