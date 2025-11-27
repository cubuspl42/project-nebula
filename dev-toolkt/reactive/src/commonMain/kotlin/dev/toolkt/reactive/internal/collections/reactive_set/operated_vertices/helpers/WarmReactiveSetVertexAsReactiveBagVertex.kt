package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.WarmReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.utils.toBagChange
import kotlin.jvm.JvmInline

class WarmReactiveSetVertexAsReactiveBagVertex<ElementT>(
    private val sourceVertex: WarmReactiveSetVertex<ElementT>,
) : WarmReactiveBagVertex<ElementT> {
    @JvmInline
    value class ObserverHandleImpl(
        val innerHandle: WarmReactiveSetVertex.ObserverHandle,
    ) : WarmReactiveBagVertex.ObserverHandle

    override fun registerObserver(
        propagationContext: Transactions.PropagationContext,
        observer: WarmReactiveBagVertex.Observer<ElementT>,
    ): WarmReactiveBagVertex.ObserverHandle {
        val innerHandle = sourceVertex.registerObserver(
            propagationContext = propagationContext,
            observer = object : WarmReactiveSetVertex.Observer<ElementT> {
                override fun handleChange(
                    propagationContext: Transactions.PropagationContext,
                    change: ReactiveSetVertex.SetChange<ElementT>?,
                ) {
                    observer.handleChange(
                        propagationContext = propagationContext,
                        change = change?.toBagChange(),
                    )
                }
            },
        )

        return ObserverHandleImpl(
            innerHandle = innerHandle,
        )
    }

    override fun unregisterObserver(
        handle: WarmReactiveBagVertex.ObserverHandle,
    ) {
        @Suppress("UNCHECKED_CAST") val handleImpl =
            handle as? ObserverHandleImpl ?: throw IllegalArgumentException("Invalid handle")

        sourceVertex.unregisterObserver(
            handle = handleImpl.innerHandle,
        )
    }

    override fun buildSizeVertex(): CellVertex<Int> = sourceVertex.buildSizeVertex()

    override val ongoingBagChange: ReactiveBagVertex.BagChange<ElementT>?
        get() = sourceVertex.ongoingSetChange?.toBagChange()

    override fun getOldContentView(): Collection<ReactiveBagVertex.Entry<ElementT>> =
        sourceVertex.getOldContentView().map {
            ReactiveBagVertex.Entry.ofSetElement(it)
        }
}
