package dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractCachingCellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.Entry

abstract class AbstractReactiveBagProxyCellVertex<ElementT, ValueT>(
    private val sourceVertex: ReactiveBagVertex<ElementT>,
) : AbstractCachingCellVertex<ValueT>(
    cacheType = CacheType.Active,
), ReactiveBagVertex.BagObserver<ElementT> {
    private var upstreamObserverHandle: BagObserverHandle? = null

    final override fun handleChange(
        propagationContext: Transactions.PropagationContext,
        change: ReactiveBagVertex.BagChange<ElementT>?,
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

        upstreamObserverHandle = sourceVertex.registerBagObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingBagChange?.let { sourceOngoingChange ->
            buildUpdate(
                propagationContext = propagationContext, sourceChange = sourceOngoingChange
            )
        }
    }

    final override fun deactivate() {
        val upstreamObserverHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterBagObserver(
            handle = upstreamObserverHandle,
        )

        this.upstreamObserverHandle = null
    }

    final override fun computeOldValue(
        propagationContext: Transactions.PropagationContext,
    ): ValueT = buildOldValue(
        oldContentView = sourceVertex.getOldBagView(),
    )

    abstract fun buildUpdate(
        propagationContext: Transactions.PropagationContext,
        sourceChange: ReactiveBagVertex.BagChange<ElementT>,
    ): CellVertex.Update<ValueT>?

    abstract fun buildOldValue(
        oldContentView: Collection<Entry<ElementT>>,
    ): ValueT
}
