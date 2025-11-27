package dev.toolkt.reactive.internal.collections

import dev.toolkt.reactive.internal.Vertex
import dev.toolkt.reactive.internal.cell.CellVertex

interface ReactiveCollectionVertex<out Element> : Vertex {
    fun buildSizeVertex(): CellVertex<Int>
}
