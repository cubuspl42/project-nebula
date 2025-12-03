package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserver
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices.AbstractStatelessWarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.FilteredSetView

class FilteredWarmReactiveSetVertex<ElementT>(
    private val sourceVertex: WarmReactiveSetVertex<ElementT>,
    private val predicate: (ElementT) -> Boolean,
) : AbstractStatelessWarmReactiveSetVertex<ElementT>(), SetObserver<ElementT> {
    private var upstreamObserverHandle: SetObserverHandle? = null

    /**
     * Handle the change of the source cell.
     */
    override fun handleChange(
        propagationContext: Transactions.PropagationContext,
        change: SetChange<ElementT>?,
    ) {
        when (change) {
            null -> {
                if (ongoingSetChange != null) {
                    exposeAndPropagateChange(
                        propagationContext = propagationContext,
                        change = null,
                    )
                }
            }

            else -> {
                when (val filteredChange = change.filter(predicate)) {
                    null -> {
                        if (ongoingSetChange != null) {
                            exposeAndPropagateChange(
                                propagationContext = propagationContext,
                                change = null,
                            )
                        }
                    }

                    else -> {
                        exposeAndPropagateChange(
                            propagationContext = propagationContext,
                            change = filteredChange,
                        )
                    }
                }
            }
        }
    }

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): SetChange<ElementT>? {
        if (upstreamObserverHandle != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        upstreamObserverHandle = sourceVertex.registerSetObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        return sourceVertex.ongoingSetChange?.filter(predicate)
    }

    override fun deactivate() {
        val upstreamObserverHandle =
            this.upstreamObserverHandle ?: throw IllegalStateException("Vertex doesn't seem to be active")

        sourceVertex.unregisterSetObserver(
            handle = upstreamObserverHandle,
        )

        this.upstreamObserverHandle = null
    }

    override fun getOldContentView(
        propagationContext: Transactions.PropagationContext,
    ): Set<ElementT> {
        val oldContentView = sourceVertex.getOldContentView(
            propagationContext = propagationContext,
        )

        return FilteredSetView(
            baseSet = oldContentView,
            predicate = predicate,
        )
    }
}
