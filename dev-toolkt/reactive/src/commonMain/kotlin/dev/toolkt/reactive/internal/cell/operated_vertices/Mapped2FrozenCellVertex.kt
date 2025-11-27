package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.FrozenCellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractFrozenCellVertex

class Mapped2FrozenCellVertex<ValueT1, ValueT2, TransformedValueT>(
    private val sourceVertex1: FrozenCellVertex<ValueT1>,
    private val sourceVertex2: FrozenCellVertex<ValueT2>,
    private val transform: (ValueT1, ValueT2) -> TransformedValueT,
) : AbstractFrozenCellVertex<TransformedValueT>() {
    override fun getOldValue(propagationContext: Transactions.PropagationContext): TransformedValueT = transform(
        sourceVertex1.getOldValue(propagationContext),
        sourceVertex2.getOldValue(propagationContext),
    )

    override fun computeFrozenValue(): TransformedValueT = transform(
        sourceVertex1.computeFrozenValue(),
        sourceVertex2.computeFrozenValue(),
    )
}
