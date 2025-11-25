package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.cell.FrozenCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex.Observer
import dev.toolkt.reactive.internal.cell.WarmCellVertex.ObserverHandle
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractStatelessWarmCellVertex
import dev.toolkt.reactive.internal.cell.utils.WarmCellVertexUtils.unregisterUpstreamSourceObserver

class SwitchedCellVertex<ValueT>(
    private val outerSourceVertex: WarmCellVertex<Cell<ValueT>>,
) : AbstractStatelessWarmCellVertex<ValueT>(), Observer<Cell<ValueT>> {
    /**
     * The outer vertex observer handle.
     *
     * If the vertex is inactive: `null`
     *
     * If the vertex is active: A handle to the observer registered in [outerSourceVertex].
     */
    private var upstreamOuterObserverHandle: ObserverHandle? = null

    /**
     * The stable cell vertex.
     *
     * If the vertex is inactive: `null`
     *
     * If the vertex is active: A current stable cell vertex.
     */
    private var stableInnerSourceVertex: CellVertex<ValueT>? = null

    /**
     * The updated inner cell vertex.
     *
     * If the vertex is inactive: `null`
     *
     * If the vertex is active:
     * - If the [outerSourceVertex] has an ongoing update: The updated value of [outerSourceVertex].
     * - Otherwise: `null`
     */
    private var updatedInnerSourceVertex: CellVertex<ValueT>? = null

    /**
     * The handle to the new (updated or stable otherwise) inner cell vertex.
     *
     * If the vertex is inactive: `null`
     *
     * If the vertex is inactive:
     * - If [updatedInnerSourceVertex] is non-null:
     *     - If [updatedInnerSourceVertex] is warm: a handle registered in [updatedInnerSourceVertex]
     *     - Otherwise: `null`
     * - Else:
     *     - If [stableInnerSourceVertex] is warm: a handle registered in [stableInnerSourceVertex]
     *     - Otherwise: `null`
     */
    private var upstreamNewInnerObserverHandle: ObserverHandle? = null

    private val innerSourceObserver = object : Observer<ValueT> {
        /**
         * Handle the update of the inner source cell.
         */
        override fun handleUpdate(
            propagationContext: Transactions.PropagationContext,
            update: Update<ValueT>?,
        ) {
            exposeAndPropagateUpdate(
                propagationContext = propagationContext,
                update = update,
            )
        }
    }

    /**
     * Handle the update of the outer source vertex.
     */
    override fun handleUpdate(
        propagationContext: Transactions.PropagationContext,
        update: Update<Cell<ValueT>>?,
    ) {
        val previousNewInnerSourceVertex = updatedInnerSourceVertex ?: stableInnerSourceVertex
        ?: throw IllegalStateException("Vertex doesn't seem to be active")

        when (update) {
            null -> { // The outer source vertex update is revoked
                when (val ongoingInnerUpdate = previousNewInnerSourceVertex.ongoingUpdate) {
                    null -> { // The inner cell doesn't have an ongoing update, so revoke the update of this vertex
                        exposeAndPropagateUpdate(
                            propagationContext = propagationContext,
                            update = null,
                        )
                    }

                    else -> { // The inner cell has an ongoing update, so let's use it for the correction
                        exposeAndPropagateUpdate(
                            propagationContext = propagationContext,
                            update = ongoingInnerUpdate,
                        )
                    }
                }
            }

            else -> { // The inner source vertex has a proper update (potentially a correction)
                val updatedInnerSourceCell: Cell<ValueT> = update.updatedValue
                val handledUpdatedInnerSourceVertex = updatedInnerSourceCell.vertex

                if (handledUpdatedInnerSourceVertex == previousNewInnerSourceVertex) {
                    // If the source inner vertex doesn't effectively change, we can just ignore the update.
                    // TODO: Clarify the CellVertex-level contract
                    return
                }

                this.updatedInnerSourceVertex = handledUpdatedInnerSourceVertex

                val previousUpstreamNewInnerObserverHandle = this.upstreamNewInnerObserverHandle

                unregisterUpstreamSourceObserver(
                    sourceVertex = previousNewInnerSourceVertex,
                    upstreamObserverHandle = previousUpstreamNewInnerObserverHandle,
                )

                this.upstreamNewInnerObserverHandle =
                    (handledUpdatedInnerSourceVertex as? WarmCellVertex<ValueT>)?.registerObserver(
                        propagationContext = propagationContext,
                        observer = innerSourceObserver,
                    )

                val handledInnerNewValue =
                    when (val ongoingInnerUpdate = handledUpdatedInnerSourceVertex.ongoingUpdate) {
                        null -> handledUpdatedInnerSourceVertex.getOldValue()
                        else -> ongoingInnerUpdate.updatedValue
                    }

                exposeAndPropagateUpdate(
                    propagationContext = propagationContext,
                    update = Update(
                        updatedValue = handledInnerNewValue,
                    ),
                )
            }
        }
    }

    override fun activate(
        propagationContext: Transactions.PropagationContext,
    ): Update<ValueT>? {
        if (upstreamOuterObserverHandle != null || stableInnerSourceVertex != null || upstreamNewInnerObserverHandle != null || upstreamNewInnerObserverHandle != null) {
            throw IllegalStateException("Vertex seems to be already active")
        }

        // Register the outer observer

        this.upstreamOuterObserverHandle = outerSourceVertex.registerObserver(
            propagationContext = propagationContext,
            observer = this,
        )

        // Resolve the stable / updated inner source cells

        val stableInnerSourceCell: Cell<ValueT> = outerSourceVertex.getOldValue()
        val updatedInnerSourceCell: Cell<ValueT>? = outerSourceVertex.ongoingUpdate?.updatedValue
        val newInnerSourceCell: Cell<ValueT> = updatedInnerSourceCell ?: outerSourceVertex.getOldValue()

        val stableInnerSourceVertex = stableInnerSourceCell.vertex
        val updatedInnerSourceVertex = updatedInnerSourceCell?.vertex
        val newInnerSourceVertex = newInnerSourceCell.vertex

        // Store the links to the stable / updated source inner vertices

        this.stableInnerSourceVertex = stableInnerSourceVertex
        this.updatedInnerSourceVertex = updatedInnerSourceVertex

        // Register the inner source vertex observer (to the new inner source vertex)

        this.upstreamNewInnerObserverHandle = (newInnerSourceVertex as? WarmCellVertex<ValueT>)?.registerObserver(
            propagationContext = propagationContext,
            observer = innerSourceObserver,
        )

        return newInnerSourceVertex.ongoingUpdate
    }

    override fun deactivate() {
        val upstreamOuterObserverHandle = this.upstreamOuterObserverHandle
        val stableInnerSourceVertex = this.stableInnerSourceVertex

        if (upstreamOuterObserverHandle == null || stableInnerSourceVertex == null) {
            throw IllegalStateException("Vertex doesn't seem to be active")
        }

        // Unregister the outer source vertex observer

        outerSourceVertex.unregisterObserver(
            handle = upstreamOuterObserverHandle,
        )

        this.upstreamOuterObserverHandle = null

        // Unregister the inner source vertex observer

        val updatedInnerSourceVertex = this.updatedInnerSourceVertex
        val upstreamNewInnerObserverHandle = this.upstreamNewInnerObserverHandle

        val newInnerSourceVertex = updatedInnerSourceVertex ?: stableInnerSourceVertex

        unregisterUpstreamSourceObserver(
            sourceVertex = newInnerSourceVertex,
            upstreamObserverHandle = upstreamNewInnerObserverHandle,
        )

        this.stableInnerSourceVertex = null
        this.updatedInnerSourceVertex = null
        this.upstreamNewInnerObserverHandle = null
    }

    override fun getOldValue(): ValueT {
        val oldInnerSourceVertex = when (val oldInnerSourceVertex = this.stableInnerSourceVertex) {
            null -> {
                // When the vertex is inactive, (potentially) recompute the old cell. This might trigger user-provided
                // transformations.
                val oldCell = outerSourceVertex.getOldValue()

                oldCell.vertex
            }

            // When the vertex is active, use the stored link
            else -> oldInnerSourceVertex
        }

        return oldInnerSourceVertex.getOldValue()
    }

    override fun commit(
        ongoingUpdate: Update<ValueT>?,
    ) {
        val updatedInnerSourceVertex = this.updatedInnerSourceVertex ?: return

        this.stableInnerSourceVertex = updatedInnerSourceVertex
        this.updatedInnerSourceVertex = null
    }
}
