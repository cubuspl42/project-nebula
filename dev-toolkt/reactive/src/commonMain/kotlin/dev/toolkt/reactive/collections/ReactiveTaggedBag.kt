package dev.toolkt.reactive.collections

import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex

typealias ReactiveTaggedBagVertex<ElementT> = ReactiveBagVertex<TaggedEntry<ElementT>>

interface ReactiveTaggedBag<out ElementT> : ReactiveTaggedCollection<ElementT> {
    class Ordinary<out ElementT> internal constructor(
        override val taggedVertex: ReactiveTaggedBagVertex<ElementT>,
    ) : ReactiveTaggedBag<ElementT>

    override val taggedVertex: ReactiveTaggedBagVertex<ElementT>
}

fun <ElementT> ReactiveTaggedBag<ElementT>.untagged(): ReactiveBag<ElementT> = TODO()
