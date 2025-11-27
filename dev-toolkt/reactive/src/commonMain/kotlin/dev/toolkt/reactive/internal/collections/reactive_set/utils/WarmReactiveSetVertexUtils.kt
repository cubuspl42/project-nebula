package dev.toolkt.reactive.internal.collections.reactive_set.utils

import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetObserverHandle
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.WarmReactiveSetVertexUtils.unregisterUpstreamSourceObserver

object WarmReactiveSetVertexUtils {
    /**
     * Unregister [unregisterUpstreamSourceObserver] from [sourceVertex] (if it's warm).
     *
     * Verifies the following invariant
     * - Either [sourceVertex] is [WarmReactiveSetVertex] and it's observed ([upstreamObserverHandle] is non-null)...
     * - ...or [sourceVertex] is [FrozenReactiveSetVertex] and it's not observed ([upstreamObserverHandle] is null)
     */
    fun <ElementT> unregisterUpstreamSourceObserver(
        sourceVertex: ReactiveSetVertex<ElementT>,
        upstreamObserverHandle: SetObserverHandle?,
    ) {
        when (sourceVertex) {
            is FrozenReactiveSetVertex -> {
                if (upstreamObserverHandle != null) {
                    throw IllegalStateException("A frozen source reactive set vertex should not have an upstream observer handle")
                }
            }

            is WarmReactiveSetVertex -> {
                if (upstreamObserverHandle == null) {
                    throw IllegalStateException("A warm source reactive set vertex doesn't have an upstream observer handle")
                }

                sourceVertex.unregisterSetObserver(
                    handle = upstreamObserverHandle,
                )
            }
        }
    }
}
