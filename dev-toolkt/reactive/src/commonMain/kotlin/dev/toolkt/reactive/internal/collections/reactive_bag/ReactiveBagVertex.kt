package dev.toolkt.reactive.internal.collections.reactive_bag

import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange

interface ReactiveBagVertex<out ElementT> : ReactiveCollectionVertex<ElementT> {
    data class BagChange<out ElementT>(
        val addedEntries: Collection<ElementT>,
        val removedEntries: Collection<ElementT>,
    ) {
        companion object {
            fun <ElementT> ofSetChange(
                setChange: SetChange<ElementT>,
            ): BagChange<ElementT> = BagChange(
                addedEntries = setChange.addedElements,
                removedEntries = setChange.removedElements,
            )

            fun <ElementT> of(
                addedEntries: Collection<ElementT>,
                removedEntries: Collection<ElementT>,
            ): BagChange<ElementT>? = when {
                addedEntries.isEmpty() && removedEntries.isEmpty() -> null

                else -> BagChange(
                    addedEntries = addedEntries,
                    removedEntries = removedEntries,
                )
            }
        }

        init {
            require(addedEntries.isNotEmpty() || removedEntries.isNotEmpty()) {
                "A change must have at least one added or removed entry."
            }
        }

        fun <TransformedElementT> map(
            transform: (ElementT) -> TransformedElementT,
        ): BagChange<TransformedElementT> = BagChange(
            addedEntries = addedEntries.map(transform),
            removedEntries = removedEntries.map(transform),
        )

        val sizeDelta: Int
            get() = addedEntries.size - removedEntries.size
    }
}
