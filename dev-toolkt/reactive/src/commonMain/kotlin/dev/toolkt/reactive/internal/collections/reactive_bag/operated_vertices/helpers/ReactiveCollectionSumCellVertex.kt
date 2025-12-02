package dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.helpers

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices.AbstractReactiveCollectionProxyCellVertex

class ReactiveCollectionSumCellVertex(
    sourceVertex: ReactiveCollectionVertex<Int>,
) : AbstractReactiveCollectionProxyCellVertex<Int, Int>(
    sourceVertex = sourceVertex,
) {
    override fun buildUpdate(
        propagationContext: Transactions.PropagationContext,
        sourceChange: CollectionChange<Int>,
    ): CellVertex.Update<Int>? {
        val positiveDelta = sourceChange.addedElements.sum()
        val negativeDelta = sourceChange.removedElements.sum()

        val totalDelta = positiveDelta - negativeDelta

        return when {
            totalDelta == 0 -> null

            else -> {
                val oldSum = getOldValue(
                    propagationContext = propagationContext,
                )

                val newSum = oldSum + totalDelta

                CellVertex.Update(
                    updatedValue = newSum,
                )
            }
        }
    }

    override fun buildOldValue(
        oldContentView: Collection<Int>,
    ): Int = oldContentView.sum()
}
