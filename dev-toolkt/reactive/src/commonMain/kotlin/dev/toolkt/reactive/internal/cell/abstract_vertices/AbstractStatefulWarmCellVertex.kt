package dev.toolkt.reactive.internal.cell.abstract_vertices

import dev.toolkt.reactive.internal.cell.CellVertex.Update

abstract class AbstractStatefulWarmCellVertex<ValueT>(
    initialValue: ValueT,
) : AbstractAutonomousCellVertex<ValueT>() {
    private var _stableValue: ValueT = initialValue

    final override fun commit(
        ongoingUpdate: Update<ValueT>?,
    ) {
        if (ongoingUpdate != null) {
            _stableValue = ongoingUpdate.updatedValue
        }
    }

    final override fun getOldValue(): ValueT = _stableValue
}

