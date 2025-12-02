package dev.toolkt.reactive.collections

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.MappedWarmReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.helpers.ReactiveBagSumCellVertex

interface ReactiveTaggedBag<out ElementT> : ReactiveCollection<ElementT> {
    class Ordinary<out ElementT> internal constructor(
        override val vertex: ReactiveBagVertex<ElementT>,
    ) : ReactiveTaggedBag<ElementT>

    override val vertex: ReactiveBagVertex<ElementT>
}

fun ReactiveTaggedBag<Int>.sum(): Cell<Int> = Cell.Ordinary(
    vertex = ReactiveBagSumCellVertex(
        sourceVertex = vertex,
    ),
)

fun <ElementT> ReactiveTaggedBag<ElementT>.sumOf(
    selector: (ElementT) -> Int,
): Cell<Int> = map(selector).sum()

fun <ElementT, TransformedElementT> ReactiveTaggedBag<ElementT>.map(
    transform: (ElementT) -> TransformedElementT,
): ReactiveTaggedBag<TransformedElementT> = ReactiveTaggedBag.Ordinary(
    vertex = MappedWarmReactiveBagVertex(
        sourceVertex = vertex,
        transform = transform,
    ),
)
