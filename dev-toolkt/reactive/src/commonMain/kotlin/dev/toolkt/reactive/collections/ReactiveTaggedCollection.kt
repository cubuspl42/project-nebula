package dev.toolkt.reactive.collections

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.MappedWarmReactiveBagVertex

typealias ReactiveTaggedCollectionVertex<ElementT> = ReactiveCollectionVertex<TaggedEntry<ElementT>>

interface ReactiveTaggedCollection<out ElementT> {
    val taggedVertex: ReactiveTaggedCollectionVertex<ElementT>
}

val <ElementT> ReactiveTaggedCollection<ElementT>.size: Cell<Int>
    get() = Cell.Ordinary { propagationContext ->
        taggedVertex.buildSizeVertex(
            propagationContext = propagationContext,
        )
    }

fun <ElementT, TransformedElementT> ReactiveTaggedCollection<ElementT>.mapTagged(
    transform: (ElementT) -> TransformedElementT,
): ReactiveTaggedBag<TransformedElementT> = ReactiveTaggedBag.Ordinary(
    taggedVertex = MappedWarmReactiveBagVertex(
        sourceVertex = taggedVertex,
    ) { taggedEntry ->
        taggedEntry.map(transform)
    },
)
