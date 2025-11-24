package dev.toolkt.reactive.internal.cell.operated_vertices

import dev.toolkt.reactive.internal.cell.FrozenCellVertex
import dev.toolkt.reactive.internal.cell.abstract_vertices.AbstractFrozenCellVertex

class MappedFrozenCellVertex<ValueT, TransformedValueT>(
    private val sourceVertex: FrozenCellVertex<ValueT>,
    private val transform: (ValueT) -> TransformedValueT,
) : AbstractFrozenCellVertex<TransformedValueT>() {
    override fun getOldValue(): TransformedValueT = transform(
        sourceVertex.getOldValue(),
    )
}
