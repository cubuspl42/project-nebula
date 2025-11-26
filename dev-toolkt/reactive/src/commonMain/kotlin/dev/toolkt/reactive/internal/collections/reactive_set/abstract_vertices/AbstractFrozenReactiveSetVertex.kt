package dev.toolkt.reactive.internal.collections.reactive_set.abstract_vertices

import dev.toolkt.reactive.internal.cell.CellVertex
import dev.toolkt.reactive.internal.cell.PureCellVertex
import dev.toolkt.reactive.internal.collections.reactive_set.FrozenReactiveSetVertex

abstract class AbstractFrozenReactiveSetVertex<ElementT> : FrozenReactiveSetVertex<ElementT> {
    final override fun buildSizeVertex(): CellVertex<Int> = PureCellVertex(
        value = getOldContentView().size
    )

    final override val ongoingChange: Nothing?
        get() = null
}
