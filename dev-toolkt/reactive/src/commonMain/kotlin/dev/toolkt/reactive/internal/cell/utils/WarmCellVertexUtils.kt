package dev.toolkt.reactive.internal.cell.utils

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.FrozenCellVertex
import dev.toolkt.reactive.internal.cell.WarmCellVertex

object WarmCellVertexUtils {
    /**
     * Unregister [unregisterUpstreamSourceObserver] from [sourceVertex] (if it's warm).
     *
     * Verifies the following invariant
     * - Either [sourceVertex] is [dev.toolkt.reactive.internal.cell.WarmCellVertex] and it's observed ([upstreamObserverHandle] is non-null)...
     * - ...or [sourceVertex] is [dev.toolkt.reactive.internal.cell.FrozenCellVertex] and it's not observed ([upstreamObserverHandle] is null)
     */
    fun <ValueT> unregisterUpstreamSourceObserver(
        sourceVertex: CellVertex<ValueT>,
        upstreamObserverHandle: WarmCellVertex.ObserverHandle?,
    ) {
        when (sourceVertex) {
            is FrozenCellVertex -> {
                if (upstreamObserverHandle != null) {
                    throw IllegalStateException("A frozen source cell vertex should not have an upstream observer handle")
                }
            }

            is WarmCellVertex -> {
                if (upstreamObserverHandle == null) {
                    throw IllegalStateException("A warm source cell vertex doesn't have an upstream observer handle")
                }

                sourceVertex.unregisterObserver(
                    handle = upstreamObserverHandle,
                )
            }
        }
    }
}
