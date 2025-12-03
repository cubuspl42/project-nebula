package dev.toolkt.reactive.collections

import dev.toolkt.reactive.Cell
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.operated_vertices.FusedWarmReactiveBagVertex

typealias ReactiveTaggedBagVertex<ElementT> = ReactiveBagVertex<TaggedEntry<ElementT>>

interface ReactiveTaggedBag<out ElementT> : ReactiveTaggedCollection<ElementT> {
    class Ordinary<out ElementT> internal constructor(
        override val taggedVertex: ReactiveTaggedBagVertex<ElementT>,
    ) : ReactiveTaggedBag<ElementT>

    override val taggedVertex: ReactiveTaggedBagVertex<ElementT>
}

fun <ElementT> ReactiveTaggedBag<ElementT>.untagged(): ReactiveBag<ElementT> = TODO()

fun <ElementT> ReactiveTaggedBag<Cell<ElementT>>.fuse(): ReactiveBag<ElementT> = ReactiveBag.Ordinary(
    vertex = FusedWarmReactiveBagVertex(
        outerBagVertex = this.taggedVertex,
    ),
)
