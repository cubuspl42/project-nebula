package dev.toolkt.reactive.internal.collections.reactive_set.utils

import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.TaggedEntry
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange

fun <ElementT> SetChange<ElementT>.applyTo(
    mutableSet: MutableSet<ElementT>,
) {
    for (removedElement in this.removedElements) {
        mutableSet.remove(removedElement)
    }

    for (addedElement in this.addedElements) {
        mutableSet.add(addedElement)
    }
}

fun <ElementT> SetChange<ElementT>.toBagChange(): ReactiveBagVertex.BagChange<ElementT> = ReactiveBagVertex.BagChange(
    addedEntries = addedElements.map {
        TaggedEntry.ofSetElement(it)
    },
    removedEntries = removedElements.map {
        TaggedEntry.ofSetElement(it)
    },
)
