package dev.toolkt.reactive.internal.cell.abstract_vertices

import dev.toolkt.reactive.internal.cell.FrozenCellVertex

abstract class AbstractFrozenCellVertex<ValueT> : FrozenCellVertex<ValueT> {
    final override val ongoingUpdate: Nothing?
        get() = null
}
