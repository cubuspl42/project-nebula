package dev.toolkt.reactive.internal.cell

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractFrozenCellVertex

class PureCellVertex<ValueT>(
    val value: ValueT,
) : AbstractFrozenCellVertex<ValueT>() {
    override fun getOldValue(propagationContext: Transactions.PropagationContext): ValueT = value

    override fun computeFrozenValue(): ValueT = value
}
