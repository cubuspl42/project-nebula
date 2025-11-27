package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.internal.Transactions
import dev.toolkt.reactive.internal.cell.FrozenCellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractFrozenCellVertex

class MappedFrozenCellVertex<ValueT, TransformedValueT>(
    private val sourceVertex: FrozenCellVertex<ValueT>,
    private val transform: (ValueT) -> TransformedValueT,
) : AbstractFrozenCellVertex<TransformedValueT>() {
    override fun getOldValue(propagationContext: Transactions.PropagationContext): TransformedValueT = transform(
        sourceVertex.getOldValue(propagationContext),
    )

    override fun computeFrozenValue(): TransformedValueT = transform(
        sourceVertex.computeFrozenValue(),
    )
}
