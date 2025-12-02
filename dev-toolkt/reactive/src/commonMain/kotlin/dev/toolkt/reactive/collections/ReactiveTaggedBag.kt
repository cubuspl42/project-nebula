package dev.toolkt.reactive.collections

import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagChange
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange

typealias ReactiveTaggedBagVertex<ElementT> = ReactiveBagVertex<TaggedEntry<ElementT>>

interface ReactiveTaggedBag<out ElementT> : ReactiveTaggedCollection<ElementT> {
    class Ordinary<out ElementT> internal constructor(
        override val vertex: ReactiveTaggedBagVertex<ElementT>,
    ) : ReactiveTaggedBag<ElementT>

    companion object {
        fun <ElementT> ofSetChange(
            setChange: SetChange<ElementT>,
        ): BagChange<TaggedEntry<ElementT>> = BagChange(
            addedEntries = setChange.addedElements.map {
                TaggedEntry.ofSetElement(it)
            },
            removedEntries = setChange.removedElements.map {
                TaggedEntry.ofSetElement(it)
            },
        )
    }

    override val vertex: ReactiveTaggedBagVertex<ElementT>
}

fun <ElementT> ReactiveTaggedBag<ElementT>.untagged(): ReactiveBag<ElementT> = TODO()
