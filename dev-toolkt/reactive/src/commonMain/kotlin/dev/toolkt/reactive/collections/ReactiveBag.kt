package dev.toolkt.reactive.collections

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.MappedWarmReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.helpers.ReactiveBagSumCellVertex

interface ReactiveBag<out ElementT> : ReactiveCollection<ElementT> {
    class Ordinary<out ElementT> internal constructor(
        override val vertex: ReactiveBagVertex<ElementT>,
    ) : ReactiveBag<ElementT>

    override val vertex: ReactiveBagVertex<ElementT>
}


fun ReactiveBag<Int>.sum(): Cell<Int> = Cell.Ordinary(
    vertex = ReactiveBagSumCellVertex(
        sourceVertex = vertex,
    ),
)

fun <ElementT> ReactiveBag<ElementT>.sumOf(
    selector: (ElementT) -> Int,
): Cell<Int> = map(selector).sum()

fun <ElementT, TransformedElementT> ReactiveBag<ElementT>.map(
    transform: (ElementT) -> TransformedElementT,
): ReactiveBag<TransformedElementT> = ReactiveBag.Ordinary(
    vertex = MappedWarmReactiveBagVertex(
        sourceVertex = vertex,
        transform = transform,
    ),
)
