package dev.toolkt.reactive.internal.collections.reactive_bag

import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex
import dev.toolkt.reactive.internal.collections.ReactiveCollectionVertex.CollectionChange
import dev.toolkt.reactive.internal.collections.reactive_bag.ReactiveBagVertex.BagChange
import dev.toolkt.reactive.internal.collections.reactive_set.ReactiveSetVertex.SetChange

interface ReactiveBagVertex<out ElementT> : ReactiveCollectionVertex<ElementT> {
    data class BagChange<out ElementT>(
        override val addedElements: Collection<ElementT>,
        override val removedElements: Collection<ElementT>,
    ) : CollectionChange<ElementT> {
        companion object {
            fun <ElementT> ofSetChange(
                setChange: SetChange<ElementT>,
            ): BagChange<ElementT> = BagChange(
                addedElements = setChange.addedElements,
                removedElements = setChange.removedElements,
            )

            fun <ElementT> of(
                addedEntries: Collection<ElementT>,
                removedEntries: Collection<ElementT>,
            ): BagChange<ElementT>? = when {
                addedEntries.isEmpty() && removedEntries.isEmpty() -> null

                else -> BagChange(
                    addedElements = addedEntries,
                    removedElements = removedEntries,
                )
            }
        }

        init {
            require(addedElements.isNotEmpty() || removedElements.isNotEmpty()) {
                "A change must have at least one added or removed entry."
            }
        }

        fun <TransformedElementT> map(
            transform: (ElementT) -> TransformedElementT,
        ): BagChange<TransformedElementT> = BagChange(
            addedElements = addedElements.map(transform),
            removedElements = removedElements.map(transform),
        )

        val sizeDelta: Int
            get() = addedElements.size - removedElements.size
    }
}

fun <ElementT, TransformedElementT> CollectionChange<ElementT>.map(
    transform: (ElementT) -> TransformedElementT,
): BagChange<TransformedElementT> = BagChange(
    addedElements = addedElements.map(transform),
    removedElements = removedElements.map(transform),
)
