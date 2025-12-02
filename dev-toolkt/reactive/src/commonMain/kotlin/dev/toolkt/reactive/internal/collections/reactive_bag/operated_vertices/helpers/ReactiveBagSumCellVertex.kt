package dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.helpers

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.abstract_vertices.AbstractReactiveBagProxyCellVertex

class ReactiveBagSumCellVertex(
    sourceVertex: ReactiveBagVertex<Int>,
) : AbstractReactiveBagProxyCellVertex<Int, Int>(
    sourceVertex = sourceVertex,
) {
    override fun buildUpdate(
        propagationContext: Transactions.PropagationContext,
        sourceChange: ReactiveBagVertex.BagChange<Int>,
    ): CellVertex.Update<Int>? {
        val positiveDelta = sourceChange.addedEntries.sumOf { it.element }
        val negativeDelta = sourceChange.removedEntries.sumOf { it.element }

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
        oldContentView: Collection<TaggedEntry<Int>>,
    ): Int {
        return oldContentView.sumOf { it.element }
    }
}
