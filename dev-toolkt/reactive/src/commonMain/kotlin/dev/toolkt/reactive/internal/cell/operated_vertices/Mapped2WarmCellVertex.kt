package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.cell.FrozenCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex.Observer
import dev.toolkt.reactive.internal.cell.WarmCellVertex.ObserverHandle
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractStatelessWarmCellVertex

class Mapped2WarmCellVertex<ValueT1, ValueT2, TransformedValueT>(
    private val sourceVertex1: CellVertex<ValueT1>,
    private val sourceVertex2: CellVertex<ValueT2>,
    private val transform: (ValueT1, ValueT2) -> TransformedValueT,
) : AbstractStatelessWarmCellVertex<TransformedValueT>(), Observer<Any?> {
    private var upstreamObserverHandle1: ObserverHandle? = null
    private var upstreamObserverHandle2: ObserverHandle? = null

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): Update<TransformedValueT>? {
        if (upstreamObserverHandle1 != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        if (upstreamObserverHandle2 != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        this.upstreamObserverHandle1 = registerSourceObserver(
            propagationContext = propagationContext,
            sourceVertex = sourceVertex1,
        )

        this.upstreamObserverHandle2 = registerSourceObserver(
            propagationContext = propagationContext,
            sourceVertex = sourceVertex2,
        )

        return buildTransformedUpdate()
    }

    override fun deactivate() {
        unregisterSourceObserver(
            sourceVertex = sourceVertex1,
            upstreamObserverHandle = this.upstreamObserverHandle1,
        )

        this.upstreamObserverHandle1 = null

        unregisterSourceObserver(
            sourceVertex = sourceVertex2,
            upstreamObserverHandle = this.upstreamObserverHandle2,
        )

        this.upstreamObserverHandle2 = null
    }

    /**
     * Handle an update of one of the source vertices.
     */
    override fun handleUpdate(
        propagationContext: Transactions.PropagationContext,
        update: Update<Any?>?,
    ) {
        exposeAndPropagateTransformedUpdate(
            propagationContext = propagationContext,
        )
    }

    private fun exposeAndPropagateTransformedUpdate(
        propagationContext: Transactions.PropagationContext,
    ) {
        val transformedUpdate = buildTransformedUpdate()

        exposeAndPropagateUpdate(
            propagationContext = propagationContext,
            update = transformedUpdate,
        )
    }

    private fun buildTransformedUpdate(): Update<TransformedValueT>? {
        val ongoingSourceUpdate1 = sourceVertex1.ongoingUpdate
        val ongoingSourceUpdate2 = sourceVertex2.ongoingUpdate

        run {
            if (ongoingSourceUpdate1 != null) return@run
            if (ongoingSourceUpdate2 != null) return@run
            return null
        }

        val newSourceValue1 = when (ongoingSourceUpdate1) {
            null -> sourceVertex1.getOldValue()
            else -> ongoingSourceUpdate1.updatedValue
        }

        val newSourceValue2 = when (ongoingSourceUpdate2) {
            null -> sourceVertex2.getOldValue()
            else -> ongoingSourceUpdate2.updatedValue
        }

        return Update(
            updatedValue = transform(
                newSourceValue1,
                newSourceValue2,
            ),
        )
    }

    private fun <ValueT> registerSourceObserver(
        propagationContext: Transactions.PropagationContext,
        sourceVertex: CellVertex<ValueT>,
    ): ObserverHandle? = when (sourceVertex) {
        is FrozenCellVertex -> null

        is WarmCellVertex<*> -> sourceVertex.registerObserver(
            propagationContext = propagationContext,
            observer = this,
        )
    }

    private fun <ValueT> unregisterSourceObserver(
        sourceVertex: CellVertex<ValueT>,
        upstreamObserverHandle: ObserverHandle?,
    ) {
        when (sourceVertex) {
            is FrozenCellVertex -> {
                if (upstreamObserverHandle != null) {
                    throw IllegalStateException("A frozen source cell vertex should not have an upstream observer")
                }
            }

            is WarmCellVertex -> {
                if (upstreamObserverHandle == null) {
                    throw IllegalStateException("A warm source cell vertex doesn't have an upstream observer")
                }

                sourceVertex.unregisterObserver(
                    handle = upstreamObserverHandle,
                )
            }
        }
    }

    override fun getOldValue(): TransformedValueT = transform(
        sourceVertex1.getOldValue(),
        sourceVertex2.getOldValue(),
    )
}
