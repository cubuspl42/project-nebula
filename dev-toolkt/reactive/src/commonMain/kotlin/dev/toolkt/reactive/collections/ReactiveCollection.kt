package dev.toolkt.reactive.collections

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.MappedWarmReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.helpers.ReactiveCollectionSumCellVertex

interface ReactiveCollection<out ElementT> {
    val vertex: ReactiveCollectionVertex<ElementT>
}

val <ElementT> ReactiveCollection<ElementT>.size: Cell<Int>
    get() = Cell.Ordinary { propagationContext ->
        vertex.buildSizeVertex(
            propagationContext = propagationContext,
        )
    }

fun <ElementT, TransformedElementT> ReactiveCollection<ElementT>.map(
    transform: (ElementT) -> TransformedElementT,
): ReactiveBag<TransformedElementT> = ReactiveBag.Ordinary(
    vertex = MappedWarmReactiveBagVertex(
        sourceVertex = vertex,
        transform = transform,
    ),
)

fun ReactiveCollection<Int>.sum(): Cell<Int> = Cell.Ordinary {
    ReactiveCollectionSumCellVertex(
        sourceVertex = vertex,
    )
}

fun <ElementT> ReactiveBag<ElementT>.sumOf(
    selector: (ElementT) -> Int,
): Cell<Int> = map(selector).sum()
