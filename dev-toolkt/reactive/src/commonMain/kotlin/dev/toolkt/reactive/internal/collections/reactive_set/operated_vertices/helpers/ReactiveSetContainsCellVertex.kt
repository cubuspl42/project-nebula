package dev.toolkt.reactive.internal.collections.reactive_set.operated_vertices.helpers

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex.Update
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.WarmReactiveSetVertex
import dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices.AbstractReactiveSetProxyCellVertex

class ReactiveSetContainsCellVertex<ElementT>(
    sourceVertex: WarmReactiveSetVertex<ElementT>,
    private val element: ElementT,
) : AbstractReactiveSetProxyCellVertex<ElementT, Boolean>(
    sourceVertex = sourceVertex,
) {
    override fun buildUpdate(
        propagationContext: Transactions.PropagationContext,
        sourceChange: ReactiveSetVertex.SetChange<ElementT>,
    ): Update<Boolean>? = when {
        sourceChange.addedElements.contains(element) -> Update(
            updatedValue = true,
        )

        sourceChange.removedElements.contains(element) -> Update(
            updatedValue = false,
        )

        else -> null
    }

    override fun computeOldValue(
        oldContentView: Set<ElementT>,
    ): Boolean = oldContentView.contains(element)
}
