package dev.toolkt.reactive.collections

import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.MappedWarmReactiveBagVertex

interface ReactiveBag<out ElementT> : ReactiveCollection<ElementT> {
    class Ordinary<out ElementT> internal constructor(
        override val vertex: ReactiveBagVertex<ElementT>,
    ) : ReactiveBag<ElementT>

    override val vertex: ReactiveBagVertex<ElementT>
}

fun <ElementT, TransformedElementT> ReactiveBag<ElementT>.map(
    transform: (ElementT) -> TransformedElementT,
): ReactiveBag<TransformedElementT> = ReactiveBag.Ordinary(
    vertex = MappedWarmReactiveBagVertex(
        sourceVertex = vertex,
        transform = transform,
    ),
)
