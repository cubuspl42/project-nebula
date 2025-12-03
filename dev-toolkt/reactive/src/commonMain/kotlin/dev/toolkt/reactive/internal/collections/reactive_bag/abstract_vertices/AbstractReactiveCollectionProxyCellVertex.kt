package dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractCachingCellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserver
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionObserverHandle

abstract class AbstractReactiveCollectionProxyCellVertex<ElementT, ValueT>(
    private val sourceVertex: ReactiveCollectionVertex<ElementT>,
) : AbstractCachingCellVertex<ValueT>(
    cacheType = CacheType.Active,
), CollectionObserver<ElementT> {
    private var upstreamObserverHandle: CollectionObserverHandle? = null

    final override fun handleChange(
        propagationContext: Transactions.PropagationContext,
        change: CollectionChange<ElementT>?,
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

        upstreamObserverHandle = sourceVertex.registerCollectionObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingCollectionChange?.let { sourceOngoingChange ->
            buildUpdate(
                propagationContext = propagationContext, sourceChange = sourceOngoingChange
            )
        }
    }

    final override fun deactivate() {
        val upstreamObserverHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterCollectionObserver(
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

        return buildOldValue(
            oldContentView = oldContentView,
        )
    }

    abstract fun buildUpdate(
        propagationContext: Transactions.PropagationContext,
        sourceChange: CollectionChange<ElementT>,
    ): CellVertex.Update<ValueT>?

    abstract fun buildOldValue(
        oldContentView: Collection<ElementT>,
    ): ValueT
}
