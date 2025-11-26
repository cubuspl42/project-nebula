package dev.toolkt.reactive.internal.collections.reactive_set.utils

import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.Change

fun <ElementT> Change<ElementT>.applyTo(
    mutableSet: MutableSet<ElementT>,
) {
    for (removedElement in this.removedElements) {
        mutableSet.remove(removedElement)
    }

    for (addedElement in this.addedElements) {
        mutableSet.add(addedElement)
    }
}

fun <ElementT> Change<ElementT>.toBagChange(): ReactiveBagVertex.Change<ElementT> = ReactiveBagVertex.Change(
    addedEntries = addedElements.map {
        ReactiveBagVertex.Entry.ofSetElement(it)
    },
    removedEntries = removedElements.map {
        ReactiveBagVertex.Entry.ofSetElement(it)
    },
)
